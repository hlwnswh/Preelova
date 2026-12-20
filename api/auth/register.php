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

$usernameInput = $input["username"] ?? "";
$emailInput = $input["email"] ?? "";
$username = is_string($usernameInput) ? trim($usernameInput) : "";
$email = is_string($emailInput) ? strtolower(trim($emailInput)) : "";
$password = $input["password"] ?? "";

if ($username === "" || $email === "" || !is_string($password) || $password === "") {
    response(false, "Username, email, dan password wajib diisi.", null, 400);
}
if (strlen($username) < 3 || strlen($username) > 50) {
    response(false, "Username harus terdiri dari 3 sampai 50 karakter.", null, 400);
}
if (!filter_var($email, FILTER_VALIDATE_EMAIL) || strlen($email) > 100) {
    response(false, "Format email tidak valid.", null, 400);
}
if (strlen($password) < 8) {
    response(false, "Password minimal 8 karakter.", null, 400);
}

$check = $conn->prepare(
    "SELECT id_user, email_verified_at
     FROM users
     WHERE email = ?
     LIMIT 1"
);
if (!$check) {
    response(false, "Gagal memeriksa email.", null, 500);
}
$check->bind_param("s", $email);
if (!$check->execute()) {
    $check->close();
    response(false, "Gagal memeriksa email.", null, 500);
}
$existing = $check->get_result()->fetch_assoc();
$check->close();

if ($existing) {
    if ($existing["email_verified_at"] === null) {
        response(
            false,
            "Pendaftaran dengan email ini sudah pernah dilakukan tetapi belum diverifikasi. Gunakan fitur kirim ulang OTP.",
            ["email" => $email],
            409
        );
    }
    response(false, "Email sudah terdaftar.", null, 409);
}

$passwordHash = password_hash($password, PASSWORD_DEFAULT);
$otp = (string) random_int(1000, 9999);
$otpHash = password_hash($otp, PASSWORD_DEFAULT);
if ($passwordHash === false || $otpHash === false) {
    response(false, "Pendaftaran gagal. Silakan coba kembali.", null, 500);
}

try {
    $conn->begin_transaction();

    $stmt = $conn->prepare(
        "INSERT INTO users
            (username, email, password_hash, auth_provider, role, email_verified_at)
         VALUES (?, ?, ?, 'email', 'user', NULL)"
    );
    if (!$stmt) {
        throw new RuntimeException("Gagal menyiapkan data akun.");
    }
    $stmt->bind_param("sss", $username, $email, $passwordHash);
    if (!$stmt->execute()) {
        $stmt->close();
        throw new RuntimeException("Gagal menyimpan akun.");
    }
    $newUserId = (int) $conn->insert_id;
    $stmt->close();

    $otpStmt = $conn->prepare(
        "INSERT INTO otp_verifications
            (id_user, email, otp_hash, purpose, expires_at, attempts)
         VALUES (?, ?, ?, 'register', DATE_ADD(NOW(), INTERVAL 8 MINUTE), 0)"
    );
    if (!$otpStmt) {
        throw new RuntimeException("Gagal menyiapkan OTP.");
    }
    $otpStmt->bind_param("iss", $newUserId, $email, $otpHash);
    if (!$otpStmt->execute()) {
        $otpStmt->close();
        throw new RuntimeException("Gagal menyimpan OTP.");
    }
    $otpStmt->close();

    $conn->commit();
} catch (Throwable $e) {
    try {
        $conn->rollback();
    } catch (Throwable $ignored) {
    }
    error_log("Registrasi Preelova gagal: " . $e->getMessage());
    response(false, "Pendaftaran gagal. Silakan coba kembali.", null, 500);
}

// Email dikirim setelah transaksi tersimpan. Endpoint ini tidak dijalankan saat lint.
$emailSent = sendOtpEmail($email, $otp);

response(
    true,
    $emailSent
        ? "Pendaftaran berhasil. Kode OTP telah dikirim ke email kamu."
        : "Akun sementara berhasil dibuat, tetapi email OTP belum terkirim. Gunakan fitur kirim ulang OTP.",
    [
        "id_user" => $newUserId,
        "username" => $username,
        "email" => $email,
        "email_sent" => $emailSent
    ],
    201
);

?>
