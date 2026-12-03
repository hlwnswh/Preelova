
<?php

require_once __DIR__ . "/../../helpers/auth.php";

// Periksa token dan ambil data pengguna
$user = authenticateUser();

// Kirim data pengguna
response(
    true,
    "Autentikasi berhasil.",
    [
        "id_user" => $user["id_user"],
        "username" => $user["username"],
        "email" => $user["email"],
        "role" => $user["role"]
    ]
);

?>
