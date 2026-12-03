<?php

require_once __DIR__ . "/../../config/database.php";
require_once __DIR__ . "/../../helpers/response.php";

// Hanya menerima POST
if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    response(false, "Metode request tidak diizinkan.", null, 405);
}

// Ambil JSON
$input = json_decode(file_get_contents("php://input"), true);

if (!is_array($input)) {
    response(false, "Format JSON tidak valid.", null, 400);
}

$email = trim($input["email"] ?? "");
$password = $input["password"] ?? "";

if ($email === "" || $password === "") {
    response(false, "Email dan password wajib diisi.", null, 400);
}

// Cari akun berdasarkan email
$stmt = $conn->prepare(
    "SELECT id_user, username, email, password_hash, auth_provider, role
     FROM users
     WHERE email = ?
     LIMIT 1"
);

$stmt->bind_param("s", $email);
$stmt->execute();

$result = $stmt->get_result();
$user = $result->fetch_assoc();

$stmt->close();

// Periksa akun dan password
if (
    !$user ||
    $user["auth_provider"] !== "email" ||
    empty($user["password_hash"]) ||
    !password_verify($password, $user["password_hash"])
) {
    response(false, "Email atau password salah.", null, 401);
}

// Buat token sesi
$token = bin2hex(random_bytes(32));
$tokenHash = hash("sha256", $token);

// Masa berlaku token: 30 hari
$expiresAt = date("Y-m-d H:i:s", time() + (30 * 24 * 60 * 60));

// Simpan hash token ke database
$session = $conn->prepare(
    "INSERT INTO user_sessions (id_user, token_hash, expires_at)
     VALUES (?, ?, ?)"
);

$session->bind_param(
    "iss",
    $user["id_user"],
    $tokenHash,
    $expiresAt
);

if (!$session->execute()) {
    response(false, "Gagal membuat sesi login.", null, 500);
}

$session->close();

// Kirim token asli kepada aplikasi Android
response(
    true,
    "Login berhasil.",
    [
        "token" => $token,
        "expires_at" => $expiresAt,
        "user" => [
            "id_user" => $user["id_user"],
            "username" => $user["username"],
            "email" => $user["email"],
            "role" => $user["role"]
        ]
    ]
);

?>