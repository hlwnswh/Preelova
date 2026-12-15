<?php

require_once __DIR__ . "/../../config/database.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("GET");

// Katalog publik: hanya produk yang sudah disetujui admin
$produk = ambilDaftarProduk($conn, "WHERE p.status = 'approved'");

// Email penjual tidak ditampilkan ke publik
foreach ($produk as &$p) {
    $p["email_penjual"] = null;
}

response(true, "Data produk berhasil diambil.", $produk);

?>
