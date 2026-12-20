<?php

require_once __DIR__ . "/../../config/db_config.php";
require_once __DIR__ . "/../../helpers/response.php";

if ($_SERVER["REQUEST_METHOD"] !== "GET") {
    response(false, "Metode request tidak diizinkan.", null, 405);
}

$result = $conn->query(
    "SELECT id_category, nama_kategori
     FROM categories
     ORDER BY nama_kategori ASC"
);

if (!$result) {
    response(false, "Gagal mengambil data kategori.", null, 500);
}

$categories = [];
while ($row = $result->fetch_assoc()) {
    $categories[] = $row;
}

response(true, "Data kategori berhasil diambil.", $categories);

?>
