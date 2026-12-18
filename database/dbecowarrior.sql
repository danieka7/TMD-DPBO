-- =====================================================================
-- File    : dbecowarrior.sql
-- Proyek  : TMD DPBO - Eco Warrior
-- Isi     : Skrip pembuatan database dan tabel tachievement (Modul Model).
-- Cara pakai:
--   1. Nyalakan modul MySQL di XAMPP Control Panel.
--   2. phpMyAdmin -> tab Import -> pilih file ini -> Go
--      atau lewat terminal: mysql -u root < database/dbecowarrior.sql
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
    -- Baru daftar: klik Play lalu langsung Space, semua nilai 0
    ('BaruDaftar',        0,    0,     0),
    -- Relawan
    ('pemula_hijau',      4,    6,    70),
    ('TunasMuda',        12,   20,   220),
    ('si_penyiram',      25,   48,   490),
    ('AnakRimba',        40,   75,   775),
    ('PetaniPohon',      63,  110,  1180),
    ('HampirRanger',     70,  159,  1495),  -- 5 poin di bawah Ranger senior
    -- Ranger senior
    ('TepatRanger',     100,  100,  1500),  -- tepat di batas
    ('PenjagaLembah',   118,  190,  2130),
    ('ApiPadam99',       95,  340,  2650),
    ('RimbaRaya',       150,  299,  2995),
    -- Komandan hutan (kartu Helikopter terbuka)
    ('KomandanDaun',    200,  200,  3000),  -- tepat di batas
    ('HutanLestari',    260,  345,  4325),
    ('BaraPadam',       210,  560,  4900),
    -- Legenda hutan (kartu Pesawat terbuka)
    ('LegendaHutan',    300,  400,  5000),  -- tepat di batas
    ('EcoMaster',       512,  777,  9005),
    ('SangPelindung',   999, 1500, 17490);