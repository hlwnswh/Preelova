<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("POST");
$me = (int) authenticateUser()["id_user"];
$idProduct = (int) (getJsonInput()["id_product"] ?? 0);

// Serialize chat creation for the same product so simultaneous taps reuse one chat.
$conn->begin_transaction();
try {
    $s = $conn->prepare("SELECT id_user FROM products WHERE id_product = ? AND status = 'approved' FOR UPDATE");
    $s->bind_param("i", $idProduct);
    $s->execute();
    $p = $s->get_result()->fetch_assoc();
    if (!$p) {
        $conn->rollback();
        response(false, "Produk tidak ditemukan.", null, 404);
    }
    $seller = (int) $p["id_user"];
    if ($seller === $me) {
        $conn->rollback();
        response(false, "Ini barangmu sendiri.", null, 400);
    }
    $s = $conn->prepare("SELECT id_chat FROM chats WHERE id_buyer = ? AND id_seller = ? AND id_product = ? ORDER BY id_chat LIMIT 1");
    $s->bind_param("iii", $me, $seller, $idProduct);
    $s->execute();
    $c = $s->get_result()->fetch_assoc();
    if ($c) {
        $idChat = (int) $c["id_chat"];
    } else {
        $s = $conn->prepare("INSERT INTO chats (id_buyer, id_seller, id_product) VALUES (?, ?, ?)");
        $s->bind_param("iii", $me, $seller, $idProduct);
        $s->execute();
        $idChat = (int) $conn->insert_id;
    }
    $conn->commit();
} catch (Throwable $e) {
    $conn->rollback();
    throw $e;
}
response(true, "OK", ["id_chat" => $idChat]);
