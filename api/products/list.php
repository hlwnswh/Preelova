<?php

require_once __DIR__ . "/../../config/database.php";
require_once __DIR__ . "/../../helpers/response.php";

$sql = "
    SELECT
        p.id_product,
        p.id_user,
        p.id_category,
        c.nama_kategori,
        p.nama_barang,
        p.harga,
        p.lokasi,
        p.deskripsi,
        p.kondisi,
        p.status,
        p.created_at
    FROM products p
    INNER JOIN categories c ON p.id_category = c.id_category
    WHERE p.status = 'approved'
    ORDER BY p.created_at DESC
";

$result = $conn->query($sql);

if (!$result) {
    response(false, "Gagal mengambil data produk.", null, 500);
}

$products = [];

while ($row = $result->fetch_assoc()) {
    $products[] = $row;
}

response(
    true,
    "Data produk berhasil diambil.",
    $products
);

?>