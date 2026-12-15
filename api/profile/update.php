<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("POST");
$me = (int) authenticateUser()["id_user"];
$nama = trim(getJsonInput()["username"] ?? "");
if ($nama === "" || panjangTeks($nama) > 50) response(false, "Nama wajib diisi (maks. 50).", null, 400);
$s = $conn->prepare("UPDATE users SET username = ? WHERE id_user = ?");
$s->bind_param("si", $nama, $me); $s->execute();
response(true, "Profil diperbarui.", ["username" => $nama]);
