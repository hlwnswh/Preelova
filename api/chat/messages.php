<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
require_once __DIR__ . "/_peserta.php";
requireMethod("GET");
$me = (int) authenticateUser()["id_user"];
$idChat = (int) ($_GET["id_chat"] ?? 0);
wajibPeserta($conn, $idChat, $me);
// Pesan dari lawan bicara dianggap sudah dibaca
$b = $conn->prepare("UPDATE messages SET dibaca = 1 WHERE id_chat = ? AND id_sender <> ?");
$b->bind_param("ii", $idChat, $me); $b->execute();
$s = $conn->prepare("SELECT id_message, isi_pesan, sent_at, dibaca, (id_sender = ?) AS dari_saya
  FROM messages WHERE id_chat = ? ORDER BY id_message");
$s->bind_param("ii", $me, $idChat); $s->execute();
response(true, "OK", $s->get_result()->fetch_all(MYSQLI_ASSOC));
