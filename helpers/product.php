<?php

require_once __DIR__ . "/response.php";

// Error tak terduga selalu dijawab JSON (bukan halaman HTML)
set_exception_handler(function ($e) {
    error_log("Preelova: " . $e->getMessage());
    response(false, "Terjadi kesalahan pada server.", null, 500);
});

function requireMethod($method) {
    if ($_SERVER["REQUEST_METHOD"] !== $method) {
        response(false, "Metode request tidak diizinkan.", null, 405);
    }
}

function getJsonInput() {
    $input = json_decode(file_get_contents("php://input"), true);

    if (!is_array($input)) {
        response(false, "Format JSON tidak valid.", null, 400);
    }

    return $input;
}

// Panjang teks (aman walau ekstensi mbstring tidak aktif)
function panjangTeks($teks) {
    return function_exists("mb_strlen") ? mb_strlen($teks) : strlen($teks);
}

const KONDISI_VALID = ["like_new", "very_good", "good", "fair"];
const MAKS_FOTO = 5;
const MAKS_UKURAN_FOTO = 5 * 1024 * 1024; // 5 MB

// Ubah baris database menjadi format JSON yang rapi (angka sebagai angka)
function rapikanProduk(array $row) {
    return [
        "id_product"    => (int) $row["id_product"],
        "id_user"       => (int) $row["id_user"],
        "id_category"   => (int) $row["id_category"],
        "nama_kategori" => $row["nama_kategori"] ?? null,
        "nama_barang"   => $row["nama_barang"],
        "harga"         => (float) $row["harga"],
        "lokasi"        => $row["lokasi"],
        "deskripsi"     => $row["deskripsi"],
        "kondisi"       => $row["kondisi"],
        "status"        => $row["status"],
        "created_at"    => $row["created_at"],
        "nama_penjual"  => $row["nama_penjual"] ?? null,
        "email_penjual" => $row["email_penjual"] ?? null,
        "catatan"       => $row["catatan"] ?? null,
        "foto"          => []
    ];
}

// Ambil semua foto untuk sekumpulan produk sekaligus (1 query)
function lampirkanFoto($conn, array $produk) {
    if (count($produk) === 0) {
        return $produk;
    }

    $ids = implode(",", array_map(fn($p) => (int) $p["id_product"], $produk));
    $result = $conn->query(
        "SELECT id_product, image_path FROM product_images
         WHERE id_product IN ($ids) ORDER BY id_image ASC"
    );

    $foto = [];
    while ($r = $result->fetch_assoc()) {
        $foto[(int) $r["id_product"]][] = $r["image_path"];
    }

    foreach ($produk as &$p) {
        $p["foto"] = $foto[$p["id_product"]] ?? [];
    }

    return $produk;
}

const SQL_PRODUK_DASAR = "
    SELECT
        p.id_product, p.id_user, p.id_category, c.nama_kategori,
        p.nama_barang, p.harga, p.lokasi, p.deskripsi, p.kondisi,
        p.status, p.created_at,
        u.username AS nama_penjual,
        u.email AS email_penjual,
        (SELECT a.catatan FROM product_approvals a
          WHERE a.id_product = p.id_product
          ORDER BY a.id_approval DESC LIMIT 1) AS catatan
    FROM products p
    INNER JOIN categories c ON p.id_category = c.id_category
    INNER JOIN users u ON p.id_user = u.id_user
";

function ambilDaftarProduk($conn, $where = "", $types = "", $params = []) {
    $sql = SQL_PRODUK_DASAR . " $where ORDER BY p.created_at DESC, p.id_product DESC";
    $stmt = $conn->prepare($sql);

    if ($types !== "") {
        $stmt->bind_param($types, ...$params);
    }

    $stmt->execute();
    $result = $stmt->get_result();

    $daftar = [];
    while ($row = $result->fetch_assoc()) {
        $daftar[] = rapikanProduk($row);
    }
    $stmt->close();

    return lampirkanFoto($conn, $daftar);
}

function hapusFileFoto(array $paths) {
    foreach ($paths as $path) {
        $file = __DIR__ . "/../" . $path;
        if (is_file($file)) {
            @unlink($file);
        }
    }
}

?>
