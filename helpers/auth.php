
<?php

require_once __DIR__ . "/../config/db_config.php";
require_once __DIR__ . "/response.php";

function authenticateUser() {
    global $conn;

    // Ambil token dari header Authorization
    $headers = getallheaders();

    $authorization = $headers["Authorization"]
        ?? $headers["authorization"]
        ?? "";

    if (!preg_match('/Bearer\s+(\S+)/i', $authorization, $matches)) {
        response(false, "Token autentikasi tidak ditemukan.", null, 401);
    }

    $token = $matches[1];

    // Hash token untuk dicocokkan dengan database
    $tokenHash = hash("sha256", $token);

    // Periksa token dan masa berlakunya
    $stmt = $conn->prepare(
        "SELECT
            u.id_user,
            u.username,
            u.email,
            u.role
         FROM user_sessions s
         INNER JOIN users u ON s.id_user = u.id_user
         WHERE s.token_hash = ?
           AND s.expires_at > NOW()
           AND s.revoked_at IS NULL
         LIMIT 1"
    );

    if (!$stmt) {
        response(false, "Gagal memeriksa autentikasi.", null, 500);
    }

    $stmt->bind_param("s", $tokenHash);
    if (!$stmt->execute()) {
        $stmt->close();
        response(false, "Gagal memeriksa autentikasi.", null, 500);
    }

    $result = $stmt->get_result();
    $user = $result->fetch_assoc();

    $stmt->close();

    if (!$user) {
        response(false, "Token tidak valid atau sudah kedaluwarsa.", null, 401);
    }

    return $user;
}

function requireAdmin() {
    $user = authenticateUser();

    if (strtolower((string) ($user["role"] ?? "")) !== "admin") {
        response(false, "Akses khusus admin.", null, 403);
    }

    return $user;
}

?>
