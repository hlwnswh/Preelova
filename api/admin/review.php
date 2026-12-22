
<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("POST");

$admin = requireAdmin();
$input = getJsonInput();

$idProduct = (int) ($input["id_product"] ?? 0);
$keputusan = $input["keputusan"] ?? "";
$catatanInput = $input["catatan"] ?? "";

if (
    $idProduct <= 0 ||
    !is_string($keputusan) ||
    !in_array($keputusan, ["approved", "rejected"], true) ||
    !is_string($catatanInput)
) {
    response(false, "Data tidak valid.", null, 400);
}

$catatan = trim($catatanInput);

if ($keputusan === "rejected" && $catatan === "") {
    response(false, "Alasan penolakan wajib diisi.", null, 400);
}

$catatanSimpan = $catatan === "" ? null : $catatan;

try {
    if (!$conn->begin_transaction()) {
        throw new Exception("Gagal memulai transaksi.");
    }

    // Kunci baris produk selama proses review.
    $stmt = $conn->prepare(
        "SELECT status FROM products
         WHERE id_product = ?
         LIMIT 1
         FOR UPDATE"
    );

    if (!$stmt) {
        throw new Exception("Gagal menyiapkan pemeriksaan produk.");
    }

    $stmt->bind_param("i", $idProduct);

    if (!$stmt->execute()) {
        $stmt->close();
        throw new Exception("Gagal memeriksa produk.");
    }

    $produk = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (!$produk) {
        $conn->rollback();
        response(false, "Produk tidak ditemukan.", null, 404);
    }

    if ($produk["status"] === "sold") {
        $conn->rollback();
        response(false, "Produk yang sudah terjual tidak bisa diubah.", null, 409);
    }

    $upd = $conn->prepare(
        "UPDATE products SET status = ? WHERE id_product = ?"
    );

    if (!$upd) {
        throw new Exception("Gagal menyiapkan pembaruan produk.");
    }

    $upd->bind_param("si", $keputusan, $idProduct);

    if (!$upd->execute()) {
        $upd->close();
        throw new Exception("Gagal memperbarui status produk.");
    }

    $upd->close();

    $log = $conn->prepare(
        "INSERT INTO product_approvals
         (id_product, id_admin, keputusan, catatan)
         VALUES (?, ?, ?, ?)"
    );

    if (!$log) {
        throw new Exception("Gagal menyiapkan log persetujuan.");
    }

    $idAdmin = (int) $admin["id_user"];

    $log->bind_param(
        "iiss",
        $idProduct,
        $idAdmin,
        $keputusan,
        $catatanSimpan
    );

    if (!$log->execute()) {
        $log->close();
        throw new Exception("Gagal menyimpan log persetujuan.");
    }

    $log->close();

    if (!$conn->commit()) {
        throw new Exception("Gagal menyelesaikan transaksi.");
    }

} catch (Throwable $e) {
    $conn->rollback();

    error_log("Preelova review: " . $e->getMessage());

    response(false, "Gagal menyimpan keputusan.", null, 500);
}

response(
    true,
    $keputusan === "approved"
        ? "Produk disetujui."
        : "Produk ditolak.",
    [
        "id_product" => $idProduct,
        "status" => $keputusan,
        "catatan" => $catatanSimpan
    ]
);

?>
