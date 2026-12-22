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

$email = strtolower(trim($input["email"] ?? ""));
$otp = trim($input["otp"] ?? "");
$password = $input["password"] ?? "";

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    response(false, "Format email tidak valid.", null, 400);
}

if (!preg_match('/^[0-9]{6}$/', $otp)) {
    response(false, "Kode OTP harus terdiri dari 6 digit.", null, 400);
}

if (!is_string($password) || strlen($password) < 8) {
    response(false, "Password baru minimal 8 karakter.", null, 400);
}

try {
    $conn->begin_transaction();

    // Cari akun.
    $userStmt = $conn->prepare(
        "SELECT id_user
         FROM users
         WHERE email = ?
           AND auth_provider = 'email'
           AND password_hash IS NOT NULL
           AND email_verified_at IS NOT NULL
         LIMIT 1"
    );

    $userStmt->bind_param("s", $email);
    $userStmt->execute();
    $user = $userStmt->get_result()->fetch_assoc();
    $userStmt->close();

    if (!$user) {
        $conn->rollback();
        response(false, "Permintaan reset password tidak valid.", null, 400);
    }

    $idUser = (int) $user["id_user"];

    // Kunci OTP terbaru agar tidak digunakan bersamaan.
    $resetStmt = $conn->prepare(
        "SELECT id_reset, token_hash, expires_at, attempts
         FROM password_resets
         WHERE id_user = ?
           AND used_at IS NULL
         ORDER BY id_reset DESC
         LIMIT 1
         FOR UPDATE"
    );

    $resetStmt->bind_param("i", $idUser);
    $resetStmt->execute();
    $reset = $resetStmt->get_result()->fetch_assoc();
    $resetStmt->close();

    if (!$reset) {
        $conn->rollback();
        response(false, "Kode OTP tidak ditemukan atau sudah digunakan.", null, 400);
    }

    $idReset = (int) $reset["id_reset"];
    $attempts = (int) $reset["attempts"];

    if (strtotime($reset["expires_at"]) < time()) {
        $conn->rollback();
        response(false, "Kode OTP sudah kedaluwarsa.", null, 400);
    }

    if ($attempts >= 5) {
        $conn->rollback();
        response(false, "Batas percobaan OTP telah habis.", null, 400);
    }

    // Periksa kembali OTP sebelum mengganti password.
    if (!password_verify($otp, $reset["token_hash"])) {
        $update = $conn->prepare(
            "UPDATE password_resets
             SET attempts = attempts + 1
             WHERE id_reset = ?"
        );

        $update->bind_param("i", $idReset);
        $update->execute();
        $update->close();

        $conn->commit();

        response(false, "Kode OTP salah.", null, 400);
    }

    // Buat hash password baru.
    $passwordHash = password_hash($password, PASSWORD_DEFAULT);

    if ($passwordHash === false) {
        throw new Exception("Gagal membuat hash password.");
    }

    // Simpan password baru.
    $updateUser = $conn->prepare(
        "UPDATE users
         SET password_hash = ?
         WHERE id_user = ?"
    );

    $updateUser->bind_param("si", $passwordHash, $idUser);
    $updateUser->execute();
    $updateUser->close();

    // Tandai OTP sudah digunakan.
    $updateReset = $conn->prepare(
        "UPDATE password_resets
         SET used_at = NOW()
         WHERE id_reset = ?
           AND used_at IS NULL"
    );

    $updateReset->bind_param("i", $idReset);
    $updateReset->execute();

    if ($updateReset->affected_rows !== 1) {
        $updateReset->close();
        throw new Exception("Kode OTP sudah digunakan.");
    }

    $updateReset->close();

    // Cabut seluruh sesi login lama setelah password berhasil diubah.
    $revokeSessions = $conn->prepare(
        "UPDATE user_sessions
         SET revoked_at = NOW()
         WHERE id_user = ?
           AND revoked_at IS NULL"
    );

    $revokeSessions->bind_param("i", $idUser);

    if (!$revokeSessions->execute()) {
        $revokeSessions->close();
        throw new Exception("Gagal mencabut sesi login lama.");
    }

    $revokeSessions->close();

    $conn->commit();

    response(true, "Password berhasil diperbarui. Silakan login kembali.");

} catch (Throwable $e) {
    try {
        $conn->rollback();
    } catch (Throwable $ignored) {
    }

    error_log("Reset password gagal: " . $e->getMessage());

    response(false, "Terjadi kesalahan server. Silakan coba kembali.", null, 500);
}

?>
