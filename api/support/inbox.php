<?php
require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";
requireMethod("GET");
requireAdmin();
$r = $conn->query("SELECT u.id_user, u.username, u.email, m.isi_pesan AS pesan_terakhir, m.sent_at AS waktu
  FROM support_messages m JOIN users u ON u.id_user = m.id_user
  WHERE m.id_message IN (SELECT MAX(id_message) FROM support_messages GROUP BY id_user)
  ORDER BY m.id_message DESC");
response(true, "OK", $r->fetch_all(MYSQLI_ASSOC));
