<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("POST");
$me = (int) authenticateUser()["id_user"];
$id = (int) (getJsonInput()["id_product"] ?? 0);
if ($id <= 0) response(false, "Produk tidak valid.", null, 400);
// Arsipkan produk agar percakapan lama dan foto tetap tersimpan.
$s = $conn->prepare("UPDATE products SET deleted_at = COALESCE(deleted_at, NOW()) WHERE id_product = ? AND id_user = ?");
$s->bind_param("ii", $id, $me);
$s->execute();
if ($s->affected_rows === 0) {
    $cek = $conn->prepare("SELECT 1 FROM products WHERE id_product = ? AND id_user = ?");
    $cek->bind_param("ii", $id, $me);
    $cek->execute();
    if (!$cek->get_result()->fetch_row()) response(false, "Produk tidak ditemukan.", null, 404);
}
response(true, "Produk dihapus dari katalog.", ["id_product" => $id]);
