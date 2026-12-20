<?php
// Example only. Copy to config/mail.php outside Git and set environment variables.
return [
    'host' => getenv('PRELOVA_SMTP_HOST') ?: '',
    'username' => getenv('PRELOVA_SMTP_USERNAME') ?: '',
    'password' => getenv('PRELOVA_SMTP_PASSWORD') ?: '',
    'port' => (int) (getenv('PRELOVA_SMTP_PORT') ?: '587'),
    'from_email' => getenv('PRELOVA_SMTP_FROM_EMAIL') ?: '',
    'from_name' => getenv('PRELOVA_SMTP_FROM_NAME') ?: 'Preelova'
];
?>