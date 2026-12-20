<?php

require_once __DIR__ . "/../../config/db_config.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("GET");

// Katalog publik hanya menampilkan produk yang telah disetujui admin.
$produk = ambilDaftarProduk($conn, "WHERE p.status = 'approved'");

// Email penjual tidak ditampilkan pada katalog publik.
foreach ($produk as &$item) {
    $item["email_penjual"] = null;
}
unset($item);

response(true, "Data produk berhasil diambil.", $produk);

?>
