<?php

header("Content-Type: application/json; charset=UTF-8");

function response($success, $message, $data = null, $statusCode = 200) {
    http_response_code($statusCode);

    echo json_encode([
        "success" => $success,
        "message" => $message,
        "data" => $data
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

?>