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

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    response(false, "Format email tidak valid.", null, 400);
}

if (!preg_match('/^[0-9]{6}$/', $otp)) {
    response(false, "Kode OTP harus terdiri dari 6 digit.", null, 400);
}

try {
    $conn->begin_transaction();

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
        response(false, "Kode OTP tidak valid atau sudah kedaluwarsa.", null, 400);
    }

    $idUser = (int) $user["id_user"];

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
        response(false, "Kode OTP sudah kedaluwarsa. Silakan minta kode baru.", null, 400);
    }

    if ($attempts >= 5) {
        $conn->rollback();
        response(false, "Batas percobaan OTP telah habis. Silakan minta kode baru.", null, 400);
    }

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

    $conn->commit();

    response(true, "Kode OTP berhasil diverifikasi.");

} catch (Throwable $e) {
    try {
        $conn->rollback();
    } catch (Throwable $ignored) {
    }

    error_log("Verifikasi OTP reset gagal: " . $e->getMessage());

    response(false, "Terjadi kesalahan server. Silakan coba kembali.", null, 500);
}

?>
