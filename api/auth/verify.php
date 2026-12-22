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
$otpInput = $input["otp"] ?? "";

$email = is_string($emailInput) ? strtolower(trim($emailInput)) : "";
$otp = is_string($otpInput) ? trim($otpInput) : "";

if (!filter_var($email, FILTER_VALIDATE_EMAIL) || !preg_match('/^\d{4}$/', $otp)) {
    response(false, "Email atau kode OTP tidak valid.", null, 400);
}

try {
    $conn->begin_transaction();

    $stmt = $conn->prepare(
        "SELECT id_otp, id_user, otp_hash, expires_at, attempts, locked_until
         FROM otp_verifications
         WHERE email = ?
           AND purpose = 'register'
           AND used_at IS NULL
         ORDER BY id_otp DESC
         LIMIT 1
         FOR UPDATE"
    );

    if (!$stmt) {
        throw new RuntimeException("Gagal memeriksa OTP.");
    }

    $stmt->bind_param("s", $email);

    if (!$stmt->execute()) {
        $stmt->close();
        throw new RuntimeException("Gagal memeriksa OTP.");
    }

    $verification = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (!$verification) {
        $conn->commit();
        response(false, "Kode OTP tidak ditemukan atau sudah digunakan. Silakan minta kode baru.", null, 404);
    }

    if (
        !empty($verification["locked_until"]) &&
        strtotime($verification["locked_until"]) > time()
    ) {
        $conn->commit();
        response(false, "Terlalu banyak percobaan. Silakan coba kembali setelah masa penguncian berakhir.", null, 429);
    }

    if ((int) $verification["attempts"] >= 5) {
        $conn->commit();
        response(false, "Batas percobaan tercapai. Silakan minta OTP baru.", null, 429);
    }

    if (strtotime($verification["expires_at"]) <= time()) {
        $conn->commit();
        response(false, "Kode OTP sudah kedaluwarsa. Silakan minta kode baru.", null, 400);
    }

    if (!password_verify($otp, $verification["otp_hash"])) {
        $update = $conn->prepare(
            "UPDATE otp_verifications
             SET attempts = attempts + 1,
                 locked_until = CASE
                     WHEN attempts + 1 >= 5
                     THEN DATE_ADD(NOW(), INTERVAL 1 HOUR)
                     ELSE locked_until
                 END
             WHERE id_otp = ?
               AND used_at IS NULL"
        );

        if (!$update) {
            throw new RuntimeException("Gagal memperbarui percobaan OTP.");
        }

        $update->bind_param("i", $verification["id_otp"]);

        if (!$update->execute() || $update->affected_rows !== 1) {
            $update->close();
            throw new RuntimeException("Gagal memperbarui percobaan OTP.");
        }

        $update->close();

        $attemptsUsed = (int) $verification["attempts"] + 1;
        $attemptsLeft = max(0, 5 - $attemptsUsed);

        $conn->commit();

        response(
            false,
            $attemptsLeft > 0
                ? "Kode OTP salah. Sisa percobaan: " . $attemptsLeft . "."
                : "Batas percobaan tercapai. Verifikasi dikunci selama 1 jam.",
            null,
            $attemptsLeft > 0 ? 400 : 429
        );
    }

    $markOtp = $conn->prepare(
        "UPDATE otp_verifications
         SET used_at = NOW()
         WHERE id_otp = ?
           AND used_at IS NULL"
    );

    if (!$markOtp) {
        throw new RuntimeException("Gagal memperbarui status OTP.");
    }

    $markOtp->bind_param("i", $verification["id_otp"]);

    if (!$markOtp->execute() || $markOtp->affected_rows !== 1) {
        $markOtp->close();
        throw new RuntimeException("Kode OTP sudah digunakan.");
    }

    $markOtp->close();

    $activate = $conn->prepare(
        "UPDATE users
         SET email_verified_at = NOW()
         WHERE id_user = ?
           AND email = ?
           AND email_verified_at IS NULL"
    );

    if (!$activate) {
        throw new RuntimeException("Gagal mengaktifkan akun.");
    }

    $activate->bind_param("is", $verification["id_user"], $email);

    if (!$activate->execute() || $activate->affected_rows !== 1) {
        $activate->close();
        throw new RuntimeException("Akun tidak dapat diaktifkan.");
    }

    $activate->close();
    $conn->commit();

    response(
        true,
        "Email berhasil diverifikasi. Silakan login ke akun Preelova.",
        ["email" => $email]
    );

} catch (Throwable $e) {
    try {
        $conn->rollback();
    } catch (Throwable $rollbackError) {
        error_log("OTP rollback error: " . $rollbackError->getMessage());
    }

    error_log("Verifikasi OTP gagal: " . $e->getMessage());
    response(false, "Verifikasi gagal. Silakan coba kembali.", null, 500);
}

?>