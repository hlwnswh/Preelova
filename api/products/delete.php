<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("POST");

$user = authenticateUser();
$input = getJsonInput();

$idProduct = (int) ($input["id_product"] ?? 0);

if ($idProduct <= 0) {
    response(false, "Data tidak valid.", null, 400);
}

$stmt = $conn->prepare("SELECT id_user FROM products WHERE id_product = ? LIMIT 1");
$stmt->bind_param("i", $idProduct);
$stmt->execute();
$produk = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$produk) {
    response(false, "Produk tidak ditemukan.", null, 404);
}

if ((int) $produk["id_user"] !== (int) $user["id_user"]) {
    response(false, "Ini bukan produk milikmu.", null, 403);
}

// Produk yang sudah punya percakapan tidak boleh dihapus (riwayat chat harus aman)
$c = $conn->prepare("SELECT 1 FROM chats WHERE id_product = ? LIMIT 1");
$c->bind_param("i", $idProduct);
$c->execute();
$adaChat = $c->get_result()->num_rows > 0;
$c->close();

if ($adaChat) {
    response(false, "Barang ini sudah punya percakapan, jadi tidak bisa dihapus. Tandai terjual saja.", null, 409);
}

// Catat path foto dulu, hapus file setelah baris database terhapus
$i = $conn->prepare("SELECT image_path FROM product_images WHERE id_product = ?");
$i->bind_param("i", $idProduct);
$i->execute();
$paths = array_column($i->get_result()->fetch_all(MYSQLI_ASSOC), "image_path");
$i->close();

$d = $conn->prepare("DELETE FROM products WHERE id_product = ?");
$d->bind_param("i", $idProduct);
$d->execute();
$d->close();

hapusFileFoto($paths);

response(true, "Produk dihapus.", ["id_product" => $idProduct]);

?>
