-- =====================================================================
-- File    : data_dummy.sql
-- Proyek  : TMD DPBO - Eco Warrior
-- Isi     : Data dummy tabel tachievement untuk uji menu awal (tabel
--           scroll) dan uji Pangkat. Jalankan SETELAH dbecowarrior.sql.
-- Cara pakai:
--   phpMyAdmin -> tab Import -> pilih file ini -> Go
--   atau lewat terminal: mysql -u root < database/data_dummy.sql
--
-- Semua baris mengikuti rumus program:
--   achievement = destroyer x 10 + fire x 5
-- (data contoh dari soal di dbecowarrior.sql TIDAK mengikuti rumus ini).
--
-- Sebaran sengaja mencakup keempat Pangkat, termasuk nilai tepat di batas
-- (1495/1500, 3000, 5000) untuk menguji Pangkat.dari() memakai ">=".
--   Relawan        : < 1500
--   Ranger senior  : >= 1500
--   Komandan hutan : >= 3000
--   Legenda hutan  : >= 5000
-- 17 baris > tinggi tabel menu, sehingga scrollbar ikut teruji.
-- =====================================================================

USE dbecowarrior;

-- INSERT IGNORE: username yang sudah ada dilewati, data lama tidak tertimpa.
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

-- Cek mandiri: harus mengembalikan 0 baris. Jika ada baris, angka
-- achievement-nya tidak sesuai rumus destroyer x 10 + fire x 5.
SELECT username, destroyer, fire, achievement
FROM tachievement
WHERE username IN ('BaruDaftar', 'pemula_hijau', 'TunasMuda', 'si_penyiram',
                   'AnakRimba', 'PetaniPohon', 'HampirRanger', 'TepatRanger',
                   'PenjagaLembah', 'ApiPadam99', 'RimbaRaya', 'KomandanDaun',
                   'HutanLestari', 'BaraPadam', 'LegendaHutan', 'EcoMaster',
                   'SangPelindung')
  AND achievement <> destroyer * 10 + fire * 5;
