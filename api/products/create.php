<?php

require_once __DIR__ . "/../../helpers/auth.php";
require_once __DIR__ . "/../../helpers/product.php";

requireMethod("POST");

$user = authenticateUser();

// Jika total upload melebihi post_max_size, PHP mengosongkan $_POST
if (empty($_POST) && (int) ($_SERVER["CONTENT_LENGTH"] ?? 0) > 0) {
    response(false, "Ukuran foto terlalu besar. Coba foto yang lebih kecil.", null, 413);
}

$namaBarang = trim($_POST["nama_barang"] ?? "");
$harga      = trim($_POST["harga"] ?? "");
$lokasi     = trim($_POST["lokasi"] ?? "");
$deskripsi  = trim($_POST["deskripsi"] ?? "");
$kondisi    = trim($_POST["kondisi"] ?? "good");
$kategori   = trim($_POST["kategori"] ?? "");
$idCategory = (int) ($_POST["id_category"] ?? 0);

// ---------- Validasi teks ----------
if ($namaBarang === "" || panjangTeks($namaBarang) > 150) {
    response(false, "Nama barang wajib diisi (maksimal 150 karakter).", null, 400);
}

if (!preg_match('/^\d+(\.\d{1,2})?$/', $harga) || (float) $harga <= 0 || (float) $harga > 9999999999) {
    response(false, "Harga tidak valid.", null, 400);
}

if ($lokasi === "" || panjangTeks($lokasi) > 150) {
    response(false, "Lokasi wajib diisi (maksimal 150 karakter).", null, 400);
}

if (!in_array($kondisi, KONDISI_VALID, true)) {
    response(false, "Kondisi barang tidak valid.", null, 400);
}

// Kategori boleh dikirim sebagai id atau nama
if ($idCategory <= 0 && $kategori !== "") {
    $s = $conn->prepare("SELECT id_category FROM categories WHERE nama_kategori = ? LIMIT 1");
    $s->bind_param("s", $kategori);
    $s->execute();
    $row = $s->get_result()->fetch_assoc();
    $s->close();
    $idCategory = $row ? (int) $row["id_category"] : 0;
}

$s = $conn->prepare("SELECT 1 FROM categories WHERE id_category = ? LIMIT 1");
$s->bind_param("i", $idCategory);
$s->execute();
$kategoriAda = $s->get_result()->num_rows > 0;
$s->close();

if (!$kategoriAda) {
    response(false, "Kategori tidak ditemukan.", null, 400);
}

// ---------- Validasi foto ----------
$fotoMasuk = [];

if (!empty($_FILES["foto"])) {
    $f = $_FILES["foto"];

    if (is_array($f["name"])) {
        foreach ($f["name"] as $i => $nama) {
            $fotoMasuk[] = [
                "tmp"   => $f["tmp_name"][$i],
                "error" => $f["error"][$i],
                "size"  => $f["size"][$i]
            ];
        }
    } else {
        $fotoMasuk[] = ["tmp" => $f["tmp_name"], "error" => $f["error"], "size" => $f["size"]];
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
    "image/png"  => "png",
    "image/webp" => "webp"
];

$finfo = new finfo(FILEINFO_MIME_TYPE);

foreach ($fotoMasuk as $i => $x) {
    if ($x["error"] !== UPLOAD_ERR_OK) {
        response(false, "Foto gagal diunggah. Coba lagi.", null, 400);
    }

    if ($x["size"] > MAKS_UKURAN_FOTO) {
        response(false, "Ukuran satu foto maksimal 5 MB.", null, 400);
    }

    $mime = $finfo->file($x["tmp"]);

    if (!isset($jenisDiizinkan[$mime]) || @getimagesize($x["tmp"]) === false) {
        response(false, "Foto harus berformat JPG, PNG, atau WEBP.", null, 400);
    }

    $fotoMasuk[$i]["ext"] = $jenisDiizinkan[$mime];
}

// ---------- Simpan ke database + folder ----------
$folder = __DIR__ . "/../../uploads/products";

if (!is_dir($folder) && !mkdir($folder, 0755, true)) {
    response(false, "Folder upload tidak dapat dibuat.", null, 500);
}

$pathTersimpan = [];

$conn->begin_transaction();

try {
    $stmt = $conn->prepare(
        "INSERT INTO products
            (id_user, id_category, nama_barang, harga, lokasi, deskripsi, kondisi, status)
         VALUES (?, ?, ?, ?, ?, ?, ?, 'pending')"
    );
    $stmt->bind_param(
        "iisdsss",
        $user["id_user"], $idCategory, $namaBarang, $harga, $lokasi, $deskripsi, $kondisi
    );
    $stmt->execute();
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

        $img = $conn->prepare("INSERT INTO product_images (id_product, image_path) VALUES (?, ?)");
        $img->bind_param("is", $idProduct, $path);
        $img->execute();
        $img->close();
    }

    $conn->commit();
} catch (Throwable $e) {
    $conn->rollback();
    hapusFileFoto($pathTersimpan);
    error_log("Preelova create product: " . $e->getMessage());
    response(false, "Gagal menyimpan produk.", null, 500);
}

$hasil = ambilDaftarProduk($conn, "WHERE p.id_product = ?", "i", [$idProduct]);

response(true, "Produk berhasil diunggah dan menunggu persetujuan admin.", $hasil[0], 201);

?>
