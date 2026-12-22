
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

// Ubah baris database menjadi format JSON yang rapi
function rapikanProduk(array $row) {
    return [
        "id_product"       => (int) $row["id_product"],
        "id_user"          => (int) $row["id_user"],
        "id_category"      => (int) $row["id_category"],
        "nama_kategori"    => $row["nama_kategori"] ?? null,
        "nama_barang"      => $row["nama_barang"],
        "harga"            => (float) $row["harga"],
        "lokasi"           => $row["lokasi"],
        "deskripsi"        => $row["deskripsi"],
        "kondisi"          => $row["kondisi"],
        "status"           => $row["status"],
        "created_at"       => $row["created_at"],
        "nama_penjual"     => $row["nama_penjual"] ?? null,
        "email_penjual"    => $row["email_penjual"] ?? null,
        "whatsapp_penjual" => $row["whatsapp_penjual"] ?? null,
        "catatan"          => $row["catatan"] ?? null,
        "foto"             => []
    ];
}

// Ambil semua foto untuk sekumpulan produk sekaligus
function lampirkanFoto($conn, array $produk) {
    if (count($produk) === 0) {
        return $produk;
    }

    $ids = implode(",", array_map(
        fn($p) => (int) $p["id_product"],
        $produk
    ));

    $result = $conn->query(
        "SELECT id_product, image_path
         FROM product_images
         WHERE id_product IN ($ids)
         ORDER BY id_image ASC"
    );

    if (!$result) {
        throw new Exception("Gagal mengambil foto produk.");
    }

    $foto = [];

    while ($r = $result->fetch_assoc()) {
        $foto[(int) $r["id_product"]][] = $r["image_path"];
    }

    foreach ($produk as &$p) {
        $p["foto"] = $foto[$p["id_product"]] ?? [];
    }

    unset($p);

    return $produk;
}

const SQL_PRODUK_DASAR = "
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
        p.created_at,
        u.username AS nama_penjual,
        u.email AS email_penjual,
        u.whatsapp AS whatsapp_penjual,
        (
            SELECT a.catatan
            FROM product_approvals a
            WHERE a.id_product = p.id_product
            ORDER BY a.id_approval DESC
            LIMIT 1
        ) AS catatan
    FROM (
        SELECT *
        FROM products
        WHERE deleted_at IS NULL
    ) p
    INNER JOIN categories c ON p.id_category = c.id_category
    INNER JOIN users u ON p.id_user = u.id_user
";

// Mengambil daftar produk dengan pemeriksaan query
function ambilDaftarProduk($conn, $where = "", $types = "", $params = []) {
    $sql = SQL_PRODUK_DASAR . " $where ORDER BY p.created_at DESC, p.id_product DESC";

    $stmt = $conn->prepare($sql);

    if (!$stmt) {
        throw new Exception("Gagal menyiapkan query daftar produk.");
    }

    if ($types !== "") {
        if (strlen($types) !== count($params)) {
            $stmt->close();
            throw new Exception("Jumlah parameter query tidak sesuai.");
        }

        if (!$stmt->bind_param($types, ...$params)) {
            $stmt->close();
            throw new Exception("Gagal mengikat parameter query.");
        }
    }

    if (!$stmt->execute()) {
        $stmt->close();
        throw new Exception("Gagal mengambil daftar produk.");
    }

    $result = $stmt->get_result();

    if (!$result) {
        $stmt->close();
        throw new Exception("Gagal membaca hasil query produk.");
    }

    $daftar = [];

    while ($row = $result->fetch_assoc()) {
        $daftar[] = rapikanProduk($row);
    }

    $stmt->close();

    return lampirkanFoto($conn, $daftar);
}

// Menghapus file foto dari penyimpanan
function hapusFileFoto(array $paths) {
    $folderDasar = realpath(__DIR__ . "/../uploads");

    if ($folderDasar === false) {
        return;
    }

    foreach ($paths as $path) {
        if (!is_string($path)) {
            continue;
        }

        $path = str_replace("\\", "/", $path);

        if (
            !preg_match(
                '#^uploads/(products|profile)/[a-zA-Z0-9_.-]+$#',
                $path
            )
        ) {
            continue;
        }

        $file = realpath(__DIR__ . "/../" . $path);

        if (
            $file !== false &&
            is_file($file) &&
            strpos($file, $folderDasar . DIRECTORY_SEPARATOR) === 0
        ) {
            @unlink($file);
        }
    }
}

?>
