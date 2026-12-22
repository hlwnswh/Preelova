<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("POST");

$user = authenticateUser();
$me = (int) $user["id_user"];

$in = getJsonInput();

$id = (int) ($in["id_product"] ?? 0);
$nama = trim($in["nama_barang"] ?? "");
$harga = $in["harga"] ?? "";
$lokasi = trim($in["lokasi"] ?? "");
$deskripsi = trim($in["deskripsi"] ?? "");
$kategori = trim($in["kategori"] ?? "");

if (
    $id <= 0 ||
    $nama === "" ||
    panjangTeks($nama) > 150 ||
    $lokasi === "" ||
    panjangTeks($lokasi) > 150 ||
    !is_numeric($harga) ||
    (float) $harga <= 0 ||
    (float) $harga > 9999999999
) {
    response(false, "Data produk tidak valid.", null, 400);
}

// Pastikan produk masih aktif dan dimiliki pengguna yang login.
$cekProduk = $conn->prepare(
    "SELECT id_product FROM products
     WHERE id_product = ? AND id_user = ? AND deleted_at IS NULL
     LIMIT 1"
);

$cekProduk->bind_param("ii", $id, $me);
$cekProduk->execute();

$produk = $cekProduk->get_result()->fetch_assoc();
$cekProduk->close();

if (!$produk) {
    response(false, "Produk tidak ditemukan atau tidak dapat diedit.", null, 404);
}

// Validasi kategori.
$s = $conn->prepare(
    "SELECT id_category FROM categories
     WHERE nama_kategori = ? LIMIT 1"
);

$s->bind_param("s", $kategori);
$s->execute();

$category = $s->get_result()->fetch_assoc();
$s->close();

if (!$category) {
    response(false, "Kategori tidak ditemukan.", null, 400);
}

$idCategory = (int) $category["id_category"];
$angka = (float) $harga;

// Update tetap dibatasi berdasarkan pemilik dan status arsip.
$update = $conn->prepare(
    "UPDATE products
     SET id_category = ?, nama_barang = ?, harga = ?,
         lokasi = ?, deskripsi = ?
     WHERE id_product = ?
       AND id_user = ?
       AND deleted_at IS NULL"
);

$update->bind_param(
    "isdssii",
    $idCategory,
    $nama,
    $angka,
    $lokasi,
    $deskripsi,
    $id,
    $me
);

$update->execute();
$update->close();

response(true, "Produk diperbarui.");

?>
