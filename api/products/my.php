<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("GET");

$user = authenticateUser();

// Semua produk milik penjual yang sedang login (semua status)
$produk = ambilDaftarProduk(
    $conn,
    "WHERE p.id_user = ?",
    "i",
    [$user["id_user"]]
);

response(true, "Produk milikmu berhasil diambil.", $produk);

?>
