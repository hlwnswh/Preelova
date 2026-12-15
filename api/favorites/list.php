<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("GET");

$user = authenticateUser();

// Daftar id produk yang difavoritkan user ini (hanya produk yang masih disetujui)
$stmt = $conn->prepare(
    "SELECT f.id_product
     FROM favorites f
     INNER JOIN products p ON p.id_product = f.id_product
     WHERE f.id_user = ? AND p.status = 'approved'
     ORDER BY f.created_at DESC"
);
$stmt->bind_param("i", $user["id_user"]);
$stmt->execute();
$result = $stmt->get_result();

$ids = [];
while ($row = $result->fetch_assoc()) {
    $ids[] = (int) $row["id_product"];
}
$stmt->close();

response(true, "Daftar favorit berhasil diambil.", $ids);

?>
