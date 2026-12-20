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
if ($email === "" || !is_string($password) || $password === "") {
    response(false, "Email dan password wajib diisi.", null, 400);
}

$stmt = $conn->prepare(
    "SELECT id_user, username, email, password_hash, auth_provider, role, email_verified_at
     FROM users
     WHERE email = ?
     LIMIT 1"
);
if (!$stmt) {
    response(false, "Gagal memeriksa akun.", null, 500);
}

$stmt->bind_param("s", $email);
if (!$stmt->execute()) {
    $stmt->close();
    response(false, "Gagal memeriksa akun.", null, 500);
}
$user = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (
    !$user ||
    $user["auth_provider"] !== "email" ||
    empty($user["password_hash"]) ||
    !password_verify($password, $user["password_hash"])
) {
    response(false, "Email atau password salah.", null, 401);
}

if ($user["email_verified_at"] === null) {
    response(false, "Email harus diverifikasi melalui OTP terlebih dahulu.", null, 403);
}

$token = bin2hex(random_bytes(32));
$tokenHash = hash("sha256", $token);
$expiresAt = date("Y-m-d H:i:s", time() + (30 * 24 * 60 * 60));

$session = $conn->prepare(
    "INSERT INTO user_sessions (id_user, token_hash, expires_at)
     VALUES (?, ?, ?)"
);
if (!$session) {
    response(false, "Gagal membuat sesi login.", null, 500);
}

$session->bind_param("iss", $user["id_user"], $tokenHash, $expiresAt);
if (!$session->execute()) {
    $session->close();
    response(false, "Gagal membuat sesi login.", null, 500);
}
$session->close();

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

?>
