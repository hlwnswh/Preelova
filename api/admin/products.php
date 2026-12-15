<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("GET");

requireAdmin();

$status = $_GET["status"] ?? "";

if ($status !== "") {
    if (!in_array($status, ["pending", "approved", "rejected", "sold"], true)) {
        response(false, "Status tidak valid.", null, 400);
    }

    $produk = ambilDaftarProduk($conn, "WHERE p.status = ?", "s", [$status]);
} else {
    $produk = ambilDaftarProduk($conn);
}

response(true, "Daftar produk berhasil diambil.", $produk);

?>
