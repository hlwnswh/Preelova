<?php

require_once __DIR__ . "/../../config/database.php";
require_once __DIR__ . "/../../helpers/response.php";

$sql = "SELECT id_category, nama_kategori FROM categories ORDER BY nama_kategori ASC";

$result = $conn->query($sql);

if (!$result) {
    response(false, "Gagal mengambil data kategori.", null, 500);
}

$categories = [];

while ($row = $result->fetch_assoc()) {
    $categories[] = $row;
}

response(
    true,
    "Data kategori berhasil diambil.",
    $categories
);

?>