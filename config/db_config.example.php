<?php
// Example only. Copy this file to config/db_config.php outside Git and set environment variables.
mysqli_report(MYSQLI_REPORT_OFF);
$host = getenv('PRELOVA_DB_HOST') ?: '127.0.0.1';
$port = (int) (getenv('PRELOVA_DB_PORT') ?: '3306');
$database = getenv('PRELOVA_DB_NAME') ?: 'preelova';
$username = getenv('PRELOVA_DB_USER') ?: '';
$password = getenv('PRELOVA_DB_PASSWORD') ?: '';
if ($username === '' || $password === '') {
    http_response_code(500);
    header('Content-Type: application/json; charset=UTF-8');
    echo json_encode(['success' => false, 'message' => 'Database configuration is incomplete.', 'data' => null]);
    exit;
}
$conn = @new mysqli($host, $username, $password, $database, $port);
if ($conn->connect_errno) {
    error_log('Preelova database connection failed.');
    http_response_code(500);
    header('Content-Type: application/json; charset=UTF-8');
    echo json_encode(['success' => false, 'message' => 'Koneksi database tidak tersedia.', 'data' => null]);
    exit;
}
if (!$conn->set_charset('utf8mb4')) {
    error_log('Preelova database charset initialization failed.');
    http_response_code(500);
    exit;
}
?>