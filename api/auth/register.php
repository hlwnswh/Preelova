<?php

require_once __DIR__ . "/../../config/database.php";
require_once __DIR__ . "/../../helpers/response.php";

// Hanya menerima request POST
if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    response(false, "Metode request tidak diizinkan.", null, 405);
}

// Ambil data JSON
$input = json_decode(file_get_contents("php://input"), true);

if (!is_array($input)) {
    response(false, "Format data JSON tidak valid.", null, 400);
}

$username = trim($input["username"] ?? "");
$email = trim($input["email"] ?? "");
$password = $input["password"] ?? "";

// Validasi input
if ($username === "" || $email === "" || $password === "") {
    response(false, "Username, email, dan password wajib diisi.", null, 400);
}

if (strlen($username) > 50) {
    response(false, "Username maksimal 50 karakter.", null, 400);
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL) || strlen($email) > 100) {
    response(false, "Format email tidak valid.", null, 400);
}

if (strlen($password) < 8) {
    response(false, "Password minimal 8 karakter.", null, 400);
}

// Periksa email yang sudah terdaftar
$check = $conn->prepare(
    "SELECT id_user FROM users WHERE email = ? LIMIT 1"
);

$check->bind_param("s", $email);
$check->execute();
$result = $check->get_result();

if ($result->num_rows > 0) {
    response(false, "Email sudah terdaftar.", null, 409);
}

$check->close();

// Hash password
$passwordHash = password_hash($password, PASSWORD_DEFAULT);

// Simpan akun baru
$stmt = $conn->prepare(
    "INSERT INTO users (username, email, password_hash, auth_provider, role)
     VALUES (?, ?, ?, 'email', 'user')"
);

$stmt->bind_param("sss", $username, $email, $passwordHash);

if (!$stmt->execute()) {
    response(false, "Pendaftaran gagal.", null, 500);
}

$newUserId = $conn->insert_id;

$stmt->close();

response(
    true,
    "Pendaftaran akun berhasil.",
    [
        "id_user" => $newUserId,
        "username" => $username,
        "email" => $email,
        "role" => "user"
    ],
    201
);

?>