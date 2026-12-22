<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
$me = (int) authenticateUser()["id_user"];

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    $s = $conn->prepare("SELECT whatsapp FROM users WHERE id_user = ?");
    $s->bind_param("i", $me);
    $s->execute();
    response(true, "OK", $s->get_result()->fetch_assoc());
}
requireMethod("POST");
$input = getJsonInput()["whatsapp"] ?? "";
if (!is_string($input)) response(false, "Nomor WhatsApp tidak valid.", null, 400);
$nomor = preg_replace('/[\s()\-]/', '', trim($input));
if ($nomor !== "" && !preg_match('/^(?:\+[1-9][0-9]{7,14}|62[0-9]{8,13}|0[0-9]{8,13})$/', $nomor)) {
    response(false, "Gunakan nomor Indonesia 08 atau kode negara, misalnya +62.", null, 400);
}
if (str_starts_with($nomor, "0")) $nomor = "62" . substr($nomor, 1);
$nomor = ltrim($nomor, "+");
$nilai = $nomor === "" ? null : $nomor;
$s = $conn->prepare("UPDATE users SET whatsapp = ? WHERE id_user = ?");
$s->bind_param("si", $nilai, $me);
$s->execute();
response(true, "Nomor WhatsApp diperbarui.", ["whatsapp" => $nilai]);
