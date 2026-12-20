
<?php

require_once __DIR__ . "/../../helpers/auth.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    response(false, "Metode request tidak diizinkan.", null, 405);
}

// Validasi token dan ambil data pengguna
$user = authenticateUser();

// Ambil token dari header Authorization
$headers = getallheaders();

$authorization = $headers["Authorization"]
    ?? $headers["authorization"]
    ?? "";

preg_match('/Bearer\s+(\S+)/i', $authorization, $matches);

$token = $matches[1];
$tokenHash = hash("sha256", $token);

// Nonaktifkan sesi login
$stmt = $conn->prepare(
    "UPDATE user_sessions
     SET revoked_at = NOW()
     WHERE id_user = ?
       AND token_hash = ?
       AND revoked_at IS NULL"
);

if (!$stmt) {
    response(false, "Gagal memproses logout.", null, 500);
}

$stmt->bind_param("is", $user["id_user"], $tokenHash);

if (!$stmt->execute()) {
    response(false, "Logout gagal.", null, 500);
}

$stmt->close();

response(true, "Logout berhasil.", null);

?>
