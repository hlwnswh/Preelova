<?php
function wajibPeserta($conn, $idChat, $me) {
    $s = $conn->prepare("SELECT 1 FROM chats WHERE id_chat = ? AND (id_buyer = ? OR id_seller = ?)");
    $s->bind_param("iii", $idChat, $me, $me); $s->execute();
    if (!$s->get_result()->fetch_row()) response(false, "Akses ditolak.", null, 403);
}
