<?php

require_once __DIR__ . "/../../config/db_config.php";
require_once __DIR__ . "/../../helpers/response.php";
require_once __DIR__ . "/../../helpers/mail.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    response(false, "Metode request tidak diizinkan.", null, 405);
}

$input = json_decode(file_get_contents("php://input"), true);

if (!is_array($input)) {
    response(false, "Format data JSON tidak valid.", null, 400);
}

$email = strtolower(trim($input["email"] ?? ""));

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    response(false, "Format email tidak valid.", null, 400);
}

// Serialkan resend untuk email yang sama, termasuk selama pengiriman SMTP.
$namedLock = "preelova_otp_" . substr(hash("sha256", $email), 0, 48);

try {
    $namedLockStmt = $conn->prepare("SELECT GET_LOCK(?, 10) AS acquired");
    $namedLockStmt->bind_param("s", $namedLock);
    $namedLockStmt->execute();
    $namedLockResult = $namedLockStmt->get_result()->fetch_assoc();
    $namedLockStmt->close();
} catch (Throwable $e) {
    error_log("Gagal memperoleh lock resend OTP.");
    response(false, "Permintaan kirim ulang OTP sedang tidak tersedia. Silakan coba lagi.", null, 503);
}

if ((int) ($namedLockResult["acquired"] ?? 0) !== 1) {
    response(false, "Permintaan kirim ulang OTP sedang diproses. Silakan coba lagi.", null, 429);
}

// Semua response setelah lock didapat melepaskan lock terlebih dahulu.
$respond = function ($success, $message, $data = null, $statusCode = 200) use ($conn, $namedLock) {
    try {
        $releaseStmt = $conn->prepare("SELECT RELEASE_LOCK(?)");
        if ($releaseStmt) {
            $releaseStmt->bind_param("s", $namedLock);
            $releaseStmt->execute();
            $releaseStmt->close();
        }
    } catch (Throwable $e) {
        error_log("Gagal melepaskan lock resend OTP.");
    }

    response($success, $message, $data, $statusCode);
};

// Pastikan akun ada dan belum diverifikasi
$userStmt = $conn->prepare(
    "SELECT id_user
     FROM users
     WHERE email = ?
       AND auth_provider = 'email'
       AND email_verified_at IS NULL
     LIMIT 1"
);

$userStmt->bind_param("s", $email);
$userStmt->execute();
$user = $userStmt->get_result()->fetch_assoc();
$userStmt->close();

if (!$user) {
    $respond(false, "Akun belum terverifikasi tidak ditemukan.", null, 404);
}

// Periksa penguncian OTP berdasarkan waktu percobaan salah kelima.
$attemptLock = $conn->prepare(
    "SELECT locked_until
     FROM otp_verifications
     WHERE email = ?
       AND purpose = 'register'
       AND locked_until IS NOT NULL
       AND locked_until > NOW()
     ORDER BY id_otp DESC
     LIMIT 1"
);

if (!$attemptLock) {
    $respond(false, "Gagal memeriksa penguncian OTP.", null, 500);
}

$attemptLock->bind_param("s", $email);
$attemptLock->execute();
$lockData = $attemptLock->get_result()->fetch_assoc();
$attemptLock->close();

if ($lockData) {
    $respond(false, "Terlalu banyak percobaan. Silakan coba kembali setelah masa penguncian berakhir.", null, 429);
}

// Batasi pengiriman: jeda minimal 60 detik
$cooldown = $conn->prepare(
    "SELECT id_otp
     FROM otp_verifications
     WHERE email = ?
       AND purpose = 'register'
       AND created_at >= DATE_SUB(NOW(), INTERVAL 60 SECOND)
     LIMIT 1"
);

$cooldown->bind_param("s", $email);
$cooldown->execute();
$tooSoon = $cooldown->get_result()->num_rows > 0;
$cooldown->close();

if ($tooSoon) {
    $respond(false, "Tunggu 60 detik sebelum meminta OTP baru.", null, 429);
}

// Batasi maksimal 5 permintaan dalam 1 jam
$limit = $conn->prepare(
    "SELECT COUNT(*) AS total
     FROM otp_verifications
     WHERE email = ?
       AND purpose = 'register'
       AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)"
);

$limit->bind_param("s", $email);
$limit->execute();
$total = (int) $limit->get_result()->fetch_assoc()["total"];
$limit->close();

if ($total >= 5) {
    $respond(false, "Batas pengiriman OTP tercapai. Coba kembali setelah 1 jam.", null, 429);
}

$otp = (string) random_int(1000, 9999);
$otpHash = password_hash($otp, PASSWORD_DEFAULT);

// Catat permintaan sebagai OTP tidak aktif agar tetap dihitung oleh cooldown/limit.
// OTP lama belum disentuh pada tahap ini.
try {
    $reserve = $conn->prepare(
        "INSERT INTO otp_verifications
            (id_user, email, otp_hash, purpose, expires_at, used_at, attempts)
         VALUES (?, ?, ?, 'register', DATE_ADD(NOW(), INTERVAL 8 MINUTE), NOW(), 0)"
    );

    $reserve->bind_param("iss", $user["id_user"], $email, $otpHash);
    $reserve->execute();
    $newOtpId = (int) $conn->insert_id;
    $reserve->close();
} catch (Throwable $e) {
    error_log("Pencatatan permintaan resend OTP gagal: " . $e->getMessage());
    $respond(false, "Tidak dapat membuat OTP baru.", null, 500);
}

// Jangan menahan transaksi database selama komunikasi dengan SMTP.
try {
    $emailSent = sendOtpEmail($email, $otp);
} catch (Throwable $e) {
    error_log("Pengiriman OTP gagal.");
    $emailSent = false;
}

if (!$emailSent) {
    $respond(false, "Email OTP gagal dikirim. OTP sebelumnya tetap berlaku. Silakan coba lagi nanti.", null, 500);
}

// Aktifkan OTP baru secara atomik hanya setelah SMTP berhasil.
try {
    $conn->begin_transaction();

    // Jika verify berhasil saat SMTP berlangsung, jangan aktifkan OTP baru untuk akun terverifikasi.
    $accountCheck = $conn->prepare(
        "SELECT email_verified_at
         FROM users
         WHERE id_user = ?
           AND auth_provider = 'email'
         LIMIT 1
         FOR UPDATE"
    );
    $accountCheck->bind_param("i", $user["id_user"]);
    $accountCheck->execute();
    $account = $accountCheck->get_result()->fetch_assoc();
    $accountCheck->close();

    if (!$account || $account["email_verified_at"] !== null) {
        $conn->commit();
        $respond(false, "Akun sudah diverifikasi. Silakan login.", null, 409);
    }

    $invalidate = $conn->prepare(
        "UPDATE otp_verifications
         SET used_at = NOW()
         WHERE email = ?
           AND purpose = 'register'
           AND used_at IS NULL"
    );
    $invalidate->bind_param("s", $email);
    $invalidate->execute();
    $invalidate->close();

    $activate = $conn->prepare(
        "UPDATE otp_verifications
         SET expires_at = DATE_ADD(NOW(), INTERVAL 8 MINUTE),
             used_at = NULL,
             attempts = 0,
             locked_until = NULL
         WHERE id_otp = ?
           AND email = ?
           AND purpose = 'register'
           AND used_at IS NOT NULL"
    );
    $activate->bind_param("is", $newOtpId, $email);
    $activate->execute();

    if ($activate->affected_rows !== 1) {
        throw new Exception("OTP baru tidak dapat diaktifkan.");
    }

    $activate->close();
    $conn->commit();
} catch (Throwable $e) {
    $conn->rollback();
    error_log("Aktivasi OTP baru gagal: " . $e->getMessage());
    $respond(false, "Email terkirim, tetapi OTP baru belum dapat diaktifkan. OTP sebelumnya tetap berlaku.", null, 500);
}

$respond(true, "OTP baru berhasil dikirim ke email kamu.", ["email" => $email]);

?>