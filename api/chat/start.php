<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("POST");
$me = (int) authenticateUser()["id_user"];
$idProduct = (int) (getJsonInput()["id_product"] ?? 0);
$s = $conn->prepare("SELECT id_user FROM products WHERE id_product = ? AND status = 'approved'");
$s->bind_param("i", $idProduct); $s->execute();
$p = $s->get_result()->fetch_assoc();
if (!$p) response(false, "Produk tidak ditemukan.", null, 404);
$seller = (int) $p["id_user"];
if ($seller === $me) response(false, "Ini barangmu sendiri.", null, 400);
$s = $conn->prepare("SELECT id_chat FROM chats WHERE id_buyer = ? AND id_product = ? LIMIT 1");
$s->bind_param("ii", $me, $idProduct); $s->execute();
$c = $s->get_result()->fetch_assoc();
if (!$c) {
    $s = $conn->prepare("INSERT INTO chats (id_buyer, id_seller, id_product) VALUES (?, ?, ?)");
    $s->bind_param("iii", $me, $seller, $idProduct); $s->execute();
}
response(true, "OK", ["id_chat" => (int) ($c["id_chat"] ?? $conn->insert_id)]);
