<?php

require_once __DIR__ . "/../helpers/response.php";

response(
    true,
    "API Preelova berhasil dijalankan!",
    [
        "application" => "Preelova",
        "version" => "1.0"
    ]
);

?>
