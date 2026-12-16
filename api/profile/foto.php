<?php
// GET = ambil, POST = tambah/ganti, DELETE = hapus foto profil
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
$me = (int) authenticateUser()["id_user"];

$s = $conn->prepare("SELECT foto_profil FROM users WHERE id_user = ?");
$s->bind_param("i", $me);
$s->execute();
$lama = $s->get_result()->fetch_assoc()["foto_profil"] ?? null;

if ($_SERVER["REQUEST_METHOD"] === "GET") response(true, "OK", ["foto_profil" => $lama]);
if ($_SERVER["REQUEST_METHOD"] === "DELETE") {
    $s = $conn->prepare("UPDATE users SET foto_profil = NULL WHERE id_user = ?");
    $s->bind_param("i", $me);
    $s->execute();
    if ($lama) hapusFileFoto([$lama]);
    response(true, "Foto profil dihapus.", ["foto_profil" => null]);
}
requireMethod("POST");

$f = $_FILES["foto"] ?? null;
if (!$f || $f["error"] !== UPLOAD_ERR_OK || $f["size"] > MAKS_UKURAN_FOTO) {
    response(false, "Foto gagal diunggah (maksimal 5 MB).", null, 400);
}
$jenis = ["image/jpeg" => "jpg", "image/png" => "png", "image/webp" => "webp"];
$mime = (new finfo(FILEINFO_MIME_TYPE))->file($f["tmp_name"]);
if (!isset($jenis[$mime]) || @getimagesize($f["tmp_name"]) === false) {
    response(false, "Foto harus JPG, PNG, atau WEBP.", null, 400);
}

$folder = __DIR__ . "/../../uploads/profile";
if (!is_dir($folder) && !mkdir($folder, 0755, true)) response(false, "Folder upload tidak dapat dibuat.", null, 500);
$path = "uploads/profile/" . $me . "_" . bin2hex(random_bytes(8)) . "." . $jenis[$mime];
if (!move_uploaded_file($f["tmp_name"], __DIR__ . "/../../" . $path)) response(false, "Gagal menyimpan foto.", null, 500);

$s = $conn->prepare("UPDATE users SET foto_profil = ? WHERE id_user = ?");
$s->bind_param("si", $path, $me);
$s->execute();
if ($lama) hapusFileFoto([$lama]);
response(true, "Foto profil diperbarui.", ["foto_profil" => $path]);
