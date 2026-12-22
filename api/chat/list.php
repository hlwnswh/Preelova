<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("GET");
$me = (int) authenticateUser()["id_user"];
$s = $conn->prepare("SELECT c.id_chat, p.nama_barang, p.harga, u.id_user AS id_lawan, u.username AS lawan,
    m.isi_pesan AS pesan_terakhir, COALESCE(m.sent_at, c.created_at) AS waktu,
    (SELECT COUNT(*) FROM messages x WHERE x.id_chat = c.id_chat AND x.id_sender <> ? AND x.dibaca = 0) AS belum_dibaca
  FROM chats c
  JOIN products p ON p.id_product = c.id_product
  JOIN users u ON u.id_user = IF(c.id_buyer = ?, c.id_seller, c.id_buyer)
  LEFT JOIN messages m ON m.id_message = (SELECT MAX(id_message) FROM messages WHERE id_chat = c.id_chat)
  WHERE c.id_buyer = ? OR c.id_seller = ?
  ORDER BY COALESCE(m.sent_at, c.created_at) DESC");
$s->bind_param("iiii", $me, $me, $me, $me); $s->execute();
response(true, "OK", $s->get_result()->fetch_all(MYSQLI_ASSOC));
