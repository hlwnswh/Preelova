<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("GET");
$u = authenticateUser();
$id = $u["role"] === "admin" ? (int) ($_GET["id_user"] ?? 0) : (int) $u["id_user"];
// Tandai pesan dari lawan bicara sudah dibaca
$lawan = $u["role"] === "admin" ? 0 : 1;
$b = $conn->prepare("UPDATE support_messages SET dibaca = 1 WHERE id_user = ? AND dari_admin = ?");
$b->bind_param("ii", $id, $lawan); $b->execute();
$s = $conn->prepare("SELECT id_message, dari_admin, dibaca, isi_pesan, sent_at FROM support_messages WHERE id_user = ? ORDER BY id_message");
$s->bind_param("i", $id); $s->execute();
response(true, "OK", $s->get_result()->fetch_all(MYSQLI_ASSOC));
