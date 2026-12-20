<?php

use PHPMailer\PHPMailer\PHPMailer;
use PHPMailer\PHPMailer\Exception;

require_once __DIR__ . "/../vendor/autoload.php";

function sendOtpEmail($recipientEmail, $otp)
{
    $config = require __DIR__ . "/../config/mail.php";

    $mail = new PHPMailer(true);

    try {
        $mail->isSMTP();
        $mail->Host = $config["host"];
        $mail->SMTPAuth = true;
        $mail->Username = $config["username"];
        $mail->Password = $config["password"];
        $mail->SMTPSecure = PHPMailer::ENCRYPTION_STARTTLS;
        $mail->Port = $config["port"];

        $mail->CharSet = "UTF-8";

        $mail->setFrom(
            $config["from_email"],
            $config["from_name"]
        );

        $mail->addAddress($recipientEmail);

        $mail->isHTML(true);
        $mail->Subject = "Kode Verifikasi Preelova";

        $mail->Body = "
            <div style='font-family:Arial,sans-serif;max-width:500px;margin:auto;padding:24px'>
                <h2 style='color:#8B5CF6'>Verifikasi Email Preelova</h2>
                <p>Terima kasih telah mendaftar di Preelova.</p>
                <p>Gunakan kode OTP berikut untuk memverifikasi email kamu:</p>
                <h1 style='letter-spacing:8px;color:#8B5CF6'>$otp</h1>
                <p>Kode ini berlaku selama <b>8 menit</b>.</p>
                <p>Jangan berikan kode ini kepada siapa pun.</p>
                <p>Salam,<br><b>Tim Preelova</b></p>
            </div>
        ";

        $mail->AltBody = "Kode OTP Preelova: $otp. Kode berlaku selama 8 menit.";

        $mail->send();

        return true;

    } catch (Exception $e) {
        error_log("Pengiriman OTP gagal: " . $mail->ErrorInfo);
        return false;
    }
}

function sendPasswordResetEmail($recipientEmail, $otp)
{
    $config = require __DIR__ . "/../config/mail.php";

    $mail = new PHPMailer(true);

    try {
        $mail->isSMTP();
        $mail->Host = $config["host"];
        $mail->SMTPAuth = true;
        $mail->Username = $config["username"];
        $mail->Password = $config["password"];
        $mail->SMTPSecure = PHPMailer::ENCRYPTION_STARTTLS;
        $mail->Port = $config["port"];

        $mail->CharSet = "UTF-8";

        $mail->setFrom(
            $config["from_email"],
            $config["from_name"]
        );

        $mail->addAddress($recipientEmail);
        $mail->isHTML(true);
        $mail->Subject = "Kode Reset Password Preelova";

        $mail->Body = "
            <div style='font-family:Arial,sans-serif;max-width:500px;margin:auto;padding:24px;background:#F9F3EA;color:#3B241E;border-radius:12px'>
                <h2 style='color:#422922'>Reset Password Preelova</h2>
                <p>Kami menerima permintaan untuk mengatur ulang password akun Preelova kamu.</p>
                <p>Gunakan kode berikut:</p>
                <h1 style='letter-spacing:8px;color:#422922'>$otp</h1>
                <p>Kode berlaku selama <b>8 menit</b>.</p>
                <p>Jika kamu tidak merasa meminta reset password, abaikan email ini.</p>
                <p>Jangan berikan kode ini kepada siapa pun.</p>
                <p>Salam,<br><b>Tim Preelova</b></p>
            </div>
        ";

        $mail->AltBody = "Kode reset password Preelova: $otp. Kode berlaku selama 8 menit.";

        $mail->send();

        return true;

    } catch (Exception $e) {
        error_log("Pengiriman reset password gagal: " . $mail->ErrorInfo);
        return false;
    }
}
