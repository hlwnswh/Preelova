<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
require_once __DIR__ . "/_peserta.php";
requireMethod("POST");
$me = (int) authenticateUser()["id_user"];
$in = getJsonInput();
$idChat = (int) ($in["id_chat"] ?? 0);
$teks = trim($in["isi_pesan"] ?? "");
if ($idChat <= 0 || $teks === "" || panjangTeks($teks) > 2000) response(false, "Data tidak valid.", null, 400);
wajibPeserta($conn, $idChat, $me);
$s = $conn->prepare("INSERT INTO messages (id_chat, id_sender, isi_pesan) VALUES (?, ?, ?)");
$s->bind_param("iis", $idChat, $me, $teks);
$s->execute();
response(true, "Terkirim.", null, 201);