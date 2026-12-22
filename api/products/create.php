<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("POST");

$user = authenticateUser();

if (empty($_POST) && (int) ($_SERVER["CONTENT_LENGTH"] ?? 0) > 0) {
    response(false, "Ukuran foto terlalu besar. Coba foto yang lebih kecil.", null, 413);
}

$ambilTeks = function ($key, $default = "") {
    $value = $_POST[$key] ?? $default;

    if (!is_string($value)) {
        response(false, "Format data tidak valid.", null, 400);
    }

    return trim($value);
};

$namaBarang = $ambilTeks("nama_barang");
$harga      = $ambilTeks("harga");
$lokasi     = $ambilTeks("lokasi");
$deskripsi  = $ambilTeks("deskripsi");
$kondisi    = $ambilTeks("kondisi", "good");
$kategori   = $ambilTeks("kategori");

if ($namaBarang === "" || panjangTeks($namaBarang) > 150) {
    response(false, "Nama barang wajib diisi (maksimal 150 karakter).", null, 400);
}

if (
    !preg_match('/^\d+(\.\d{1,2})?$/', $harga) ||
    (float) $harga <= 0 ||
    (float) $harga > 9999999999
) {
    response(false, "Harga tidak valid.", null, 400);
}

if ($lokasi === "" || panjangTeks($lokasi) > 150) {
    response(false, "Lokasi wajib diisi (maksimal 150 karakter).", null, 400);
}

if (!in_array($kondisi, KONDISI_VALID, true)) {
    response(false, "Kondisi barang tidak valid.", null, 400);
}

// Validasi kategori.
$idCategoryInput = $_POST["id_category"] ?? "";

if (!is_string($idCategoryInput)) {
    response(false, "Kategori tidak valid.", null, 400);
}

$idCategoryInput = trim($idCategoryInput);
$idCategory = 0;

if ($idCategoryInput !== "") {
    if (!ctype_digit($idCategoryInput) || (int) $idCategoryInput <= 0) {
        response(false, "Kategori tidak valid.", null, 400);
    }

    $idCategory = (int) $idCategoryInput;
} elseif ($kategori !== "") {
    $stmt = $conn->prepare(
        "SELECT id_category FROM categories
         WHERE nama_kategori = ? LIMIT 1"
    );

    if (!$stmt) {
        throw new Exception("Gagal menyiapkan pemeriksaan kategori.");
    }

    $stmt->bind_param("s", $kategori);

    if (!$stmt->execute()) {
        $stmt->close();
        throw new Exception("Gagal memeriksa kategori.");
    }

    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    $idCategory = $row ? (int) $row["id_category"] : 0;
}

if ($idCategory <= 0) {
    response(false, "Kategori tidak ditemukan.", null, 400);
}

$stmt = $conn->prepare(
    "SELECT 1 FROM categories WHERE id_category = ? LIMIT 1"
);

if (!$stmt) {
    throw new Exception("Gagal menyiapkan validasi kategori.");
}

$stmt->bind_param("i", $idCategory);

if (!$stmt->execute()) {
    $stmt->close();
    throw new Exception("Gagal memvalidasi kategori.");
}

$kategoriAda = $stmt->get_result()->num_rows > 0;
$stmt->close();

if (!$kategoriAda) {
    response(false, "Kategori tidak ditemukan.", null, 400);
}

// Validasi foto.
$fotoMasuk = [];

if (isset($_FILES["foto"])) {
    $f = $_FILES["foto"];

    if (
        !isset($f["name"], $f["tmp_name"], $f["error"], $f["size"]) ||
        !is_array($f["name"]) ||
        !is_array($f["tmp_name"]) ||
        !is_array($f["error"]) ||
        !is_array($f["size"])
    ) {
        response(false, "Format upload foto tidak valid.", null, 400);
    }

    foreach ($f["name"] as $i => $nama) {
        if (
            !array_key_exists($i, $f["tmp_name"]) ||
            !array_key_exists($i, $f["error"]) ||
            !array_key_exists($i, $f["size"])
        ) {
            response(false, "Data foto tidak lengkap.", null, 400);
        }

        $fotoMasuk[] = [
            "tmp" => $f["tmp_name"][$i],
            "error" => (int) $f["error"][$i],
            "size" => (int) $f["size"][$i]
        ];
    }
}

$fotoMasuk = array_values(array_filter(
    $fotoMasuk,
    fn($x) => $x["error"] !== UPLOAD_ERR_NO_FILE
));

if (count($fotoMasuk) > MAKS_FOTO) {
    response(false, "Maksimal " . MAKS_FOTO . " foto per barang.", null, 400);
}

$jenisDiizinkan = [
    "image/jpeg" => "jpg",
    "image/png" => "png",
    "image/webp" => "webp"
];

$finfo = new finfo(FILEINFO_MIME_TYPE);

foreach ($fotoMasuk as $i => $x) {
    if ($x["error"] !== UPLOAD_ERR_OK) {
        response(false, "Foto gagal diunggah. Coba lagi.", null, 400);
    }

    if ($x["size"] <= 0 || $x["size"] > MAKS_UKURAN_FOTO) {
        response(false, "Ukuran satu foto maksimal 5 MB.", null, 400);
    }

    if (
        !is_string($x["tmp"]) ||
        $x["tmp"] === "" ||
        !is_uploaded_file($x["tmp"])
    ) {
        response(false, "File foto tidak valid.", null, 400);
    }

    $mime = $finfo->file($x["tmp"]);

    if (
        !isset($jenisDiizinkan[$mime]) ||
        @getimagesize($x["tmp"]) === false
    ) {
        response(false, "Foto harus berformat JPG, PNG, atau WEBP.", null, 400);
    }

    $fotoMasuk[$i]["ext"] = $jenisDiizinkan[$mime];
}

// Persiapan folder.
$folder = __DIR__ . "/../../uploads/products";

if (!is_dir($folder) && !mkdir($folder, 0755, true) && !is_dir($folder)) {
    response(false, "Folder upload tidak dapat dibuat.", null, 500);
}

$pathTersimpan = [];

try {
    if (!$conn->begin_transaction()) {
        throw new Exception("Gagal memulai transaksi.");
    }

    // Produk langsung diterbitkan.
    $stmt = $conn->prepare(
        "INSERT INTO products
            (id_user, id_category, nama_barang, harga, lokasi, deskripsi, kondisi, status)
         VALUES (?, ?, ?, ?, ?, ?, ?, 'approved')"
    );

    if (!$stmt) {
        throw new Exception("Gagal menyiapkan penyimpanan produk.");
    }

    $idUser = (int) $user["id_user"];

    $stmt->bind_param(
        "iisssss",
        $idUser,
        $idCategory,
        $namaBarang,
        $harga,
        $lokasi,
        $deskripsi,
        $kondisi
    );

    if (!$stmt->execute()) {
        $stmt->close();
        throw new Exception("Gagal menyimpan produk.");
    }

    $idProduct = (int) $conn->insert_id;
    $stmt->close();

    foreach ($fotoMasuk as $x) {
        $namaFile = $idProduct . "_" . bin2hex(random_bytes(8)) . "." . $x["ext"];
        $tujuan = $folder . "/" . $namaFile;

        if (!move_uploaded_file($x["tmp"], $tujuan)) {
            throw new Exception("Gagal menyimpan file foto.");
        }

        $path = "uploads/products/" . $namaFile;
        $pathTersimpan[] = $path;

        $img = $conn->prepare(
            "INSERT INTO product_images (id_product, image_path)
             VALUES (?, ?)"
        );

        if (!$img) {
            throw new Exception("Gagal menyiapkan penyimpanan foto.");
        }

        $img->bind_param("is", $idProduct, $path);

        if (!$img->execute()) {
            $img->close();
            throw new Exception("Gagal menyimpan data foto.");
        }

        $img->close();
    }

    if (!$conn->commit()) {
        throw new Exception("Gagal menyelesaikan penyimpanan produk.");
    }

} catch (Throwable $e) {
    try {
        $conn->rollback();
    } catch (Throwable $rollbackError) {
        error_log("Preelova rollback: " . $rollbackError->getMessage());
    }

    hapusFileFoto($pathTersimpan);

    error_log("Preelova create product: " . $e->getMessage());

    response(false, "Gagal menyimpan produk.", null, 500);
}

// Ambil hasil produk.
$hasil = ambilDaftarProduk(
    $conn,
    "WHERE p.id_product = ?",
    "i",
    [$idProduct]
);

if (empty($hasil)) {
    response(false, "Produk berhasil disimpan, tetapi data tidak dapat ditampilkan.", null, 500);
}

response(true, "Produk berhasil diterbitkan.", $hasil[0], 201);

?>
