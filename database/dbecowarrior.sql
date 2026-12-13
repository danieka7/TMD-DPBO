-- =====================================================================
-- File    : db_ecowarrior.sql
-- Proyek  : TMD DPBO - Eco Warrior
-- Isi     : Skrip pembuatan database dan tabel tachievement (Modul Model).
-- Cara pakai:
--   1. Nyalakan modul MySQL di XAMPP Control Panel.
--   2. phpMyAdmin -> tab Import -> pilih file ini -> Go
--      atau lewat terminal: mysql -u root < database/db_ecowarrior.sql
-- Skrip ini AMAN dijalankan berulang kali: tidak menghapus data lama.
-- =====================================================================

-- Buat database hanya jika belum ada.
-- utf8mb4 = encoding Unicode penuh (4 byte), sehingga username dengan
-- karakter apa pun (huruf aksen, emoji) tetap tersimpan dengan benar.
CREATE DATABASE IF NOT EXISTS dbecowarrior
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

-- Pilih database tersebut sebagai target perintah-perintah berikutnya.
USE dbecowarrior;

-- ---------------------------------------------------------------------
-- Tabel tachievement (nama dan kolom sesuai spesifikasi soal)
-- Menyimpan AKUMULASI hasil semua permainan per username.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tachievement (
    -- username sebagai PRIMARY KEY:
    --  * menjamin satu username hanya punya satu baris (unik),
    --    sesuai aturan "jika sudah ada, tidak perlu dimasukkan lagi";
    --  * otomatis membuat index, sehingga pencarian WHERE username = ?
    --    (cek ada/tidak, lalu UPDATE akumulasi) berjalan cepat.
    -- Collation _ci (case-insensitive): "Dani" dan "dani" dianggap SAMA.
    username    VARCHAR(50)  NOT NULL,

    -- Jumlah destroyer yang berhasil dilumpuhkan (akumulasi).
    -- NOT NULL DEFAULT 0: username baru otomatis mulai dari 0, dan operasi
    -- penjumlahan (destroyer = destroyer + ?) tidak pernah bertemu NULL.
    destroyer   INT          NOT NULL DEFAULT 0,

    -- Jumlah titik api yang berhasil dipadamkan (akumulasi).
    fire        INT          NOT NULL DEFAULT 0,

    -- Skor total (akumulasi). Rumus skor dihitung di program Java,
    -- database hanya menyimpan hasilnya.
    achievement INT          NOT NULL DEFAULT 0,

    PRIMARY KEY (username)
) ENGINE = InnoDB;
-- InnoDB = storage engine bawaan MySQL/MariaDB yang mendukung transaksi
-- dan penguncian per baris (row-level locking).

-- ---------------------------------------------------------------------
-- Data contoh (opsional), diambil dari contoh tampilan pada soal.
-- INSERT IGNORE: jika username sudah ada (bentrok PRIMARY KEY), baris
-- tersebut dilewati tanpa error, sehingga data lama tidak tertimpa.
-- Hapus bagian ini jika ingin tabel mulai kosong.
-- ---------------------------------------------------------------------
INSERT IGNORE INTO tachievement (username, destroyer, fire, achievement) VALUES
    ('SaveTheTree',      3000, 100, 1000),
    ('SaveTheCountry',   1000,  80,  800),
    ('SaveTheEcosystem', 7000,  40,  700);