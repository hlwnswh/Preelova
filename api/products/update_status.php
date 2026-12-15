<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("POST");

$user = authenticateUser();
$input = getJsonInput();

$idProduct = (int) ($input["id_product"] ?? 0);
$statusBaru = $input["status"] ?? "";

// Penjual hanya boleh menandai barangnya "sold"
if ($idProduct <= 0 || $statusBaru !== "sold") {
    response(false, "Data tidak valid.", null, 400);
}

$stmt = $conn->prepare("SELECT id_user, status FROM products WHERE id_product = ? LIMIT 1");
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

if ($produk["status"] !== "approved") {
    response(false, "Hanya produk yang sudah disetujui yang bisa ditandai terjual.", null, 409);
}

$upd = $conn->prepare("UPDATE products SET status = 'sold' WHERE id_product = ?");
$upd->bind_param("i", $idProduct);
$upd->execute();
$upd->close();

response(true, "Produk ditandai terjual.", ["id_product" => $idProduct, "status" => "sold"]);

?>
