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

// Hanya produk aktif yang boleh difavoritkan.
$cek = $conn->prepare("SELECT id_user FROM products WHERE id_product = ? AND status = 'approved' AND deleted_at IS NULL LIMIT 1");
$cek->bind_param("i", $idProduct);
$cek->execute();
$produk = $cek->get_result()->fetch_assoc();
$cek->close();

if (!$produk) {
    response(false, "Produk tidak ditemukan.", null, 404);
}

// Sudah favorit? -> hapus. Belum? -> tambah.
$ada = $conn->prepare("SELECT id_favorite FROM favorites WHERE id_user = ? AND id_product = ? LIMIT 1");
$ada->bind_param("ii", $user["id_user"], $idProduct);
$ada->execute();
$sudah = $ada->get_result()->num_rows > 0;
$ada->close();

if ($sudah) {
    $q = $conn->prepare("DELETE FROM favorites WHERE id_user = ? AND id_product = ?");
} else {
    $q = $conn->prepare("INSERT IGNORE INTO favorites (id_user, id_product) VALUES (?, ?)");
}
$q->bind_param("ii", $user["id_user"], $idProduct);
$q->execute();
$q->close();

response(
    true,
    $sudah ? "Dihapus dari favorit." : "Ditambahkan ke favorit.",
    ["id_product" => $idProduct, "favorit" => !$sudah]
);

?>
