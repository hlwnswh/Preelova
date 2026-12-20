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

if (!filter_var($email, FILTER_VALIDATE_EMAIL) || !preg_match('/^\d{4}$/', $otp)) {
    response(false, "Email atau kode OTP tidak valid.", null, 400);
}

// Ambil OTP terbaru yang belum digunakan
$stmt = $conn->prepare(
    "SELECT id_otp, id_user, otp_hash, expires_at, attempts, created_at
     FROM otp_verifications
     WHERE email = ? AND purpose = 'register' AND used_at IS NULL
     ORDER BY id_otp DESC
     LIMIT 1"
);

$stmt->bind_param("s", $email);
$stmt->execute();
$verification = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$verification) {
    response(false, "Kode OTP tidak ditemukan atau sudah digunakan. Silakan minta kode baru.", null, 404);
}

// Kunci percobaan selama 1 jam setelah 5 kali salah
$lock = $conn->prepare(
    "SELECT id_otp
     FROM otp_verifications
     WHERE email = ?
       AND purpose = 'register'
       AND attempts >= 5
       AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
     ORDER BY id_otp DESC
     LIMIT 1"
);

$lock->bind_param("s", $email);
$lock->execute();
$isLocked = $lock->get_result()->num_rows > 0;
$lock->close();

if ($isLocked) {
    response(false, "Terlalu banyak percobaan. Silakan coba kembali setelah 1 jam.", null, 429);
}

if (strtotime($verification["expires_at"]) < time()) {
    response(false, "Kode OTP sudah kedaluwarsa. Silakan minta kode baru.", null, 400);
}

// Periksa kode OTP
if (!password_verify($otp, $verification["otp_hash"])) {
    $update = $conn->prepare(
        "UPDATE otp_verifications
         SET attempts = attempts + 1
         WHERE id_otp = ? AND used_at IS NULL"
    );

    $update->bind_param("i", $verification["id_otp"]);
    $update->execute();
    $update->close();

    $attemptsLeft = max(0, 4 - (int) $verification["attempts"]);

    response(
        false,
        $attemptsLeft > 0
            ? "Kode OTP salah. Sisa percobaan: " . $attemptsLeft . "."
            : "Batas percobaan tercapai. Verifikasi dikunci selama 1 jam.",
        null,
        400
    );
}

// OTP benar: aktifkan akun dan tandai OTP sudah digunakan
try {
    $conn->begin_transaction();

    $markOtp = $conn->prepare(
        "UPDATE otp_verifications
         SET used_at = NOW()
         WHERE id_otp = ? AND used_at IS NULL"
    );

    $markOtp->bind_param("i", $verification["id_otp"]);
    $markOtp->execute();

    if ($markOtp->affected_rows !== 1) {
        throw new Exception("Kode OTP sudah digunakan.");
    }

    $markOtp->close();

    $activate = $conn->prepare(
        "UPDATE users
         SET email_verified_at = NOW()
         WHERE id_user = ? AND email = ? AND email_verified_at IS NULL"
    );

    $activate->bind_param(
        "is",
        $verification["id_user"],
        $email
    );

    $activate->execute();

    if ($activate->affected_rows !== 1) {
        throw new Exception("Akun tidak dapat diaktifkan.");
    }

    $activate->close();

    $conn->commit();

} catch (Throwable $e) {
    $conn->rollback();
    error_log("Verifikasi OTP gagal: " . $e->getMessage());
    response(false, "Verifikasi gagal. Silakan coba kembali.", null, 500);
}

response(
    true,
    "Email berhasil diverifikasi. Silakan login ke akun Preelova.",
    ["email" => $email]
);

?>