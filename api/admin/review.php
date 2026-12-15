<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("POST");

$admin = requireAdmin();
$input = getJsonInput();

$idProduct = (int) ($input["id_product"] ?? 0);
$keputusan = $input["keputusan"] ?? "";
$catatan = trim($input["catatan"] ?? "");

if ($idProduct <= 0 || !in_array($keputusan, ["approved", "rejected"], true)) {
    response(false, "Data tidak valid.", null, 400);
}

if ($keputusan === "rejected" && $catatan === "") {
    response(false, "Alasan penolakan wajib diisi.", null, 400);
}

$stmt = $conn->prepare("SELECT status FROM products WHERE id_product = ? LIMIT 1");
$stmt->bind_param("i", $idProduct);
$stmt->execute();
$produk = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$produk) {
    response(false, "Produk tidak ditemukan.", null, 404);
}

if ($produk["status"] === "sold") {
    response(false, "Produk yang sudah terjual tidak bisa diubah.", null, 409);
}

$catatanSimpan = $catatan === "" ? null : $catatan;

$conn->begin_transaction();

try {
    $upd = $conn->prepare("UPDATE products SET status = ? WHERE id_product = ?");
    $upd->bind_param("si", $keputusan, $idProduct);
    $upd->execute();
    $upd->close();

    $log = $conn->prepare(
        "INSERT INTO product_approvals (id_product, id_admin, keputusan, catatan)
         VALUES (?, ?, ?, ?)"
    );
    $log->bind_param("iiss", $idProduct, $admin["id_user"], $keputusan, $catatanSimpan);
    $log->execute();
    $log->close();

    $conn->commit();
} catch (Throwable $e) {
    $conn->rollback();
    error_log("Preelova review: " . $e->getMessage());
    response(false, "Gagal menyimpan keputusan.", null, 500);
}

response(true, $keputusan === "approved" ? "Produk disetujui." : "Produk ditolak.", [
    "id_product" => $idProduct,
    "status" => $keputusan,
    "catatan" => $catatanSimpan
]);

?>
