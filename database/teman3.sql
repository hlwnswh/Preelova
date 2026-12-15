-- Akun dummy, password semuanya: dummy12345
INSERT IGNORE INTO users (username,email,password_hash,auth_provider,role) VALUES
('Pengguna Dummy','user@dummy.com','$2y$10$lbRElggb/ZD5zYgEoVEQQuXKqZXQY7rQr9wQCgH9py/ULNIn1lWBe','email','user'),
('Admin Dummy','admin@dummy.com','$2y$10$lbRElggb/ZD5zYgEoVEQQuXKqZXQY7rQr9wQCgH9py/ULNIn1lWBe','email','admin');

CREATE TABLE IF NOT EXISTS support_messages (
  id_message INT AUTO_INCREMENT PRIMARY KEY,
  id_user INT NOT NULL,
  dari_admin TINYINT(1) NOT NULL DEFAULT 0,
  isi_pesan TEXT NOT NULL,
  sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE support_messages ADD COLUMN IF NOT EXISTS dibaca TINYINT(1) NOT NULL DEFAULT 0;
