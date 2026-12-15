<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("POST");
$u = authenticateUser();
$in = getJsonInput();
$admin = $u["role"] === "admin" ? 1 : 0;
$id = $admin ? (int) ($in["id_user"] ?? 0) : (int) $u["id_user"];
$teks = trim($in["isi_pesan"] ?? "");
if ($id <= 0 || $teks === "" || panjangTeks($teks) > 2000) response(false, "Data tidak valid.", null, 400);
$s = $conn->prepare("INSERT INTO support_messages (id_user, dari_admin, isi_pesan) VALUES (?, ?, ?)");
$s->bind_param("iis", $id, $admin, $teks); $s->execute();
response(true, "Terkirim.", null, 201);
