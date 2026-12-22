
<?php

require_once __DIR__ . "/../../config/db_config.php";
require_once __DIR__ . "/../../helpers/response.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    response(false, "Metode request tidak diizinkan.", null, 405);
}

$input = json_decode(file_get_contents("php://input"), true);
if (!is_array($input)) {
    response(false, "Format JSON tidak valid.", null, 400);
}

$emailInput = $input["email"] ?? "";
$email = is_string($emailInput) ? strtolower(trim($emailInput)) : "";
$password = $input["password"] ?? "";

if (
    $email === "" ||
    !filter_var($email, FILTER_VALIDATE_EMAIL) ||
    !is_string($password) ||
    $password === ""
) {
    response(false, "Email dan password wajib diisi dengan format yang benar.", null, 400);
}

$emailHash = hash("sha256", $email);
$lockName = "preelova_login_" . substr($emailHash, 0, 48);
$lockAcquired = false;

try {
    // Kunci per email agar pemeriksaan percobaan login tidak berlomba.
    $lockStmt = $conn->prepare("SELECT GET_LOCK(?, 5) AS lock_status");
    if (!$lockStmt) {
        response(false, "Gagal memproses login.", null, 500);
    }

    $lockStmt->bind_param("s", $lockName);

    if (!$lockStmt->execute()) {
        $lockStmt->close();
        throw new RuntimeException("Gagal memperoleh kunci login.");
    }

    $lockResult = $lockStmt->get_result()->fetch_assoc();
    $lockStmt->close();

    if ((int) ($lockResult["lock_status"] ?? 0) !== 1) {
        response(false, "Login sedang diproses. Silakan coba kembali.", null, 429);
    }

    $lockAcquired = true;

    // Hapus catatan percobaan yang sudah melewati jendela 15 menit.
    $cleanup = $conn->prepare(
        "DELETE FROM login_attempts
         WHERE email_hash = ?
           AND attempted_at < DATE_SUB(NOW(), INTERVAL 15 MINUTE)"
    );
    if (!$cleanup) {
        throw new RuntimeException("Gagal memeriksa percobaan login.");
    }

    $cleanup->bind_param("s", $emailHash);

    if (!$cleanup->execute()) {
        $cleanup->close();
        throw new RuntimeException("Gagal membersihkan percobaan login lama.");
    }

    $cleanup->close();

    // Periksa jumlah percobaan gagal dalam 15 menit terakhir.
    $countStmt = $conn->prepare(
        "SELECT COUNT(*) AS total
         FROM login_attempts
         WHERE email_hash = ?
           AND attempted_at >= DATE_SUB(NOW(), INTERVAL 15 MINUTE)"
    );
    if (!$countStmt) {
        throw new RuntimeException("Gagal memeriksa batas login.");
    }

    $countStmt->bind_param("s", $emailHash);

    if (!$countStmt->execute()) {
        $countStmt->close();
        throw new RuntimeException("Gagal menghitung percobaan login.");
    }

    $attemptData = $countStmt->get_result()->fetch_assoc();
    $countStmt->close();

    if ((int) ($attemptData["total"] ?? 0) >= 5) {
        $releaseLock = $conn->prepare("SELECT RELEASE_LOCK(?)");
        if ($releaseLock) {
            $releaseLock->bind_param("s", $lockName);
            $releaseLock->execute();
            $releaseLock->close();
        }
        $lockAcquired = false;

        response(false, "Terlalu banyak percobaan login. Silakan coba lagi setelah beberapa saat.", null, 429);
    }

    // Cari akun.
    $stmt = $conn->prepare(
        "SELECT id_user, username, email, password_hash, auth_provider, role, email_verified_at
         FROM users
         WHERE email = ?
         LIMIT 1"
    );

    if (!$stmt) {
        throw new RuntimeException("Gagal memeriksa akun.");
    }

    $stmt->bind_param("s", $email);

    if (!$stmt->execute()) {
        $stmt->close();
        throw new RuntimeException("Gagal memeriksa akun.");
    }

    $user = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    // Verifikasi kredensial.
    if (
        !$user ||
        $user["auth_provider"] !== "email" ||
        empty($user["password_hash"]) ||
        !password_verify($password, $user["password_hash"])
    ) {
        $record = $conn->prepare(
            "INSERT INTO login_attempts (email_hash)
             VALUES (?)"
        );

        if (!$record) {
            throw new RuntimeException("Gagal mencatat percobaan login.");
        }

        $record->bind_param("s", $emailHash);

        if (!$record->execute()) {
            $record->close();
            throw new RuntimeException("Gagal menyimpan percobaan login.");
        }

        $record->close();

        $releaseLock = $conn->prepare("SELECT RELEASE_LOCK(?)");
        if ($releaseLock) {
            $releaseLock->bind_param("s", $lockName);
            $releaseLock->execute();
            $releaseLock->close();
        }
        $lockAcquired = false;

        response(false, "Email atau password salah.", null, 401);
    }

    if ($user["email_verified_at"] === null) {
        $releaseLock = $conn->prepare("SELECT RELEASE_LOCK(?)");
        if ($releaseLock) {
            $releaseLock->bind_param("s", $lockName);
            $releaseLock->execute();
            $releaseLock->close();
        }
        $lockAcquired = false;

        response(false, "Email harus diverifikasi melalui OTP terlebih dahulu.", null, 403);
    }

    // Hapus percobaan gagal setelah kredensial valid.
    $clearAttempts = $conn->prepare(
        "DELETE FROM login_attempts WHERE email_hash = ?"
    );

    if (!$clearAttempts) {
        throw new RuntimeException("Gagal memperbarui catatan login.");
    }

    $clearAttempts->bind_param("s", $emailHash);

    if (!$clearAttempts->execute()) {
        $clearAttempts->close();
        throw new RuntimeException("Gagal menghapus riwayat percobaan login.");
    }

    $clearAttempts->close();

    // Buat sesi baru.
    $token = bin2hex(random_bytes(32));
    $tokenHash = hash("sha256", $token);
    $expiresAt = date("Y-m-d H:i:s", time() + (30 * 24 * 60 * 60));

    $session = $conn->prepare(
        "INSERT INTO user_sessions (id_user, token_hash, expires_at)
         VALUES (?, ?, ?)"
    );

    if (!$session) {
        throw new RuntimeException("Gagal membuat sesi login.");
    }

    $session->bind_param("iss", $user["id_user"], $tokenHash, $expiresAt);

    if (!$session->execute()) {
        $session->close();
        throw new RuntimeException("Gagal membuat sesi login.");
    }

    $session->close();

    $releaseLock = $conn->prepare("SELECT RELEASE_LOCK(?)");

    if ($releaseLock) {
        $releaseLock->bind_param("s", $lockName);

        if (!$releaseLock->execute()) {
            error_log("Gagal melepas login lock.");
        }

        $releaseLock->close();
    } else {
        error_log("Gagal menyiapkan pelepasan login lock.");
    }

    $lockAcquired = false;

    response(true, "Login berhasil.", [
        "token" => $token,
        "expires_at" => $expiresAt,
        "user" => [
            "id_user" => (int) $user["id_user"],
            "username" => $user["username"],
            "email" => $user["email"],
            "role" => $user["role"]
        ]
    ]);

} catch (Throwable $e) {
    error_log("Login error: " . $e->getMessage());

    if ($lockAcquired) {
        $release = $conn->prepare("SELECT RELEASE_LOCK(?)");

        if ($release) {
            $release->bind_param("s", $lockName);

            if (!$release->execute()) {
                error_log("Gagal melepas login lock setelah error.");
            }

            $release->close();
        } else {
            error_log("Gagal menyiapkan pelepasan login lock setelah error.");
        }

        $lockAcquired = false;
    }

    response(false, "Terjadi kesalahan saat login.", null, 500);
}
