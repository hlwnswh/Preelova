<?php

require_once __DIR__ . "/../../config/db_config.php";
require_once __DIR__ . "/../../helpers/response.php";
require_once __DIR__ . "/../../helpers/mail.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    response(false, "Metode request tidak diizinkan.", null, 405);
}

$input = json_decode(file_get_contents("php://input"), true);

if (!is_array($input)) {
    response(false, "Format JSON tidak valid.", null, 400);
}

$email = strtolower(trim($input["email"] ?? ""));

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    response(false, "Format email tidak valid.", null, 400);
}

$genericMessage = "Jika email terdaftar dan memenuhi syarat, kode reset akan dikirim. Periksa kotak masuk atau spam; jika kode belum datang, coba lagi setelah 60 detik.";

try {
    // Cegah permintaan bersamaan untuk email yang sama.
    $lockName = "preelova_reset_" . hash("sha256", $email);
    $lock = $conn->prepare("SELECT GET_LOCK(?, 5) AS acquired");
    $lock->bind_param("s", $lockName);
    $lock->execute();
    $lockResult = $lock->get_result()->fetch_assoc();
    $lock->close();

    if ((int)($lockResult["acquired"] ?? 0) !== 1) {
        response(true, $genericMessage);
    }

    // Hanya akun email/password yang sudah terverifikasi.
    $stmt = $conn->prepare(
        "SELECT id_user
         FROM users
         WHERE email = ?
           AND auth_provider = 'email'
           AND password_hash IS NOT NULL
           AND email_verified_at IS NOT NULL
         LIMIT 1"
    );
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (!$user) {
        $release = $conn->prepare("SELECT RELEASE_LOCK(?)");
        $release->bind_param("s", $lockName);
        $release->execute();
        $release->close();

        response(true, $genericMessage);
    }

    $idUser = (int)$user["id_user"];

    // Maksimal 3 permintaan dalam satu jam.
    $limit = $conn->prepare(
        "SELECT COUNT(*) AS total
         FROM password_resets
         WHERE id_user = ?
           AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)"
    );
    $limit->bind_param("i", $idUser);
    $limit->execute();
    $total = (int)$limit->get_result()->fetch_assoc()["total"];
    $limit->close();

    if ($total >= 3) {
        $release = $conn->prepare("SELECT RELEASE_LOCK(?)");
        $release->bind_param("s", $lockName);
        $release->execute();
        $release->close();

        response(true, $genericMessage);
    }

    // Jeda minimal 60 detik antarpermintaan.
    $cooldown = $conn->prepare(
        "SELECT id_reset
         FROM password_resets
         WHERE id_user = ?
           AND created_at >= DATE_SUB(NOW(), INTERVAL 60 SECOND)
         LIMIT 1"
    );
    $cooldown->bind_param("i", $idUser);
    $cooldown->execute();
    $recentRequest = $cooldown->get_result()->num_rows > 0;
    $cooldown->close();

    if ($recentRequest) {
        $release = $conn->prepare("SELECT RELEASE_LOCK(?)");
        $release->bind_param("s", $lockName);
        $release->execute();
        $release->close();

        response(true, $genericMessage);
    }

    // Buat kode baru dan simpan hash-nya.
    $otp = (string)random_int(100000, 999999);
    $otpHash = password_hash($otp, PASSWORD_DEFAULT);
    $expiresAt = date("Y-m-d H:i:s", time() + 480);

    $conn->begin_transaction();

    // Kode reset lama yang belum digunakan tidak berlaku lagi.
    $invalidate = $conn->prepare(
        "UPDATE password_resets
         SET used_at = NOW()
         WHERE id_user = ? AND used_at IS NULL"
    );
    $invalidate->bind_param("i", $idUser);
    $invalidate->execute();
    $invalidate->close();

    $insert = $conn->prepare(
        "INSERT INTO password_resets
         (id_user, token_hash, expires_at, attempts)
         VALUES (?, ?, ?, 0)"
    );
    $insert->bind_param("iss", $idUser, $otpHash, $expiresAt);
    $insert->execute();
    $insert->close();

    $conn->commit();

    // Kirim kode setelah tersimpan.
    $sent = sendPasswordResetEmail($email, $otp);

    if (!$sent) {
        $conn->begin_transaction();

        $cancel = $conn->prepare(
            "UPDATE password_resets
             SET used_at = NOW()
             WHERE id_user = ?
               AND token_hash = ?
               AND used_at IS NULL"
        );
        $cancel->bind_param("is", $idUser, $otpHash);
        $cancel->execute();
        $cancel->close();

        $conn->commit();

        error_log("Email reset password gagal dikirim.");
    }

    $release = $conn->prepare("SELECT RELEASE_LOCK(?)");
    $release->bind_param("s", $lockName);
    $release->execute();
    $release->close();

    response(true, $genericMessage);

} catch (Throwable $e) {
    if ($conn->errno === 0) {
        // Tidak melakukan rollback jika transaksi sudah selesai.
    }

    try {
        $conn->rollback();
    } catch (Throwable $ignored) {
    }

    if (isset($lockName)) {
        try {
            $release = $conn->prepare("SELECT RELEASE_LOCK(?)");
            $release->bind_param("s", $lockName);
            $release->execute();
            $release->close();
        } catch (Throwable $ignored) {
        }
    }

    error_log("Permintaan reset password gagal: " . $e->getMessage());
    response(false, "Terjadi kesalahan server. Silakan coba kembali.", null, 500);
}

?>
