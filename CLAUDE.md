# CLAUDE.md — Tugas Masa Depan (TMD) DPBO: Eco Warrior

Konteks proyek untuk Claude Code. Ringkasan keputusan dari diskusi sebelumnya (claude.ai).
Komunikasi dengan pemilik proyek (Dani Eka Saputra, NIM 2501158) dalam **Bahasa Indonesia**.

---
## 1. Info Tugas
- Mata kuliah: IK-212 Desain dan Pemrograman Berorientasi Objek (DPBO), Ilmu Komputer FPMIPA UPI
- Dosen: Rosa Ariani Sukamto — dikumpulkan via email rosa.ariani@upi.edu
- Sifat: **perorangan**, bobot 20% nilai akhir
- Deadline: **10 Desember 2026, 23.59 WIB** (terlambat = −2 poin per menit)
- Spesifikasi lengkap: `TugasMasaDepanIndividuIK-212.pdf` di folder ini

### Aturan keaslian (PENTING untuk Claude)
- Penggunaan AI **diperbolehkan secara bertanggung jawab: "tidak murni AI, ada pemikiran manusia"**.
- Nilai TMD dibandingkan dengan nilai UAS; jika jauh berbeda, mahasiswa dimintai klarifikasi.
- Maka Claude **membantu lewat desain, penjelasan konsep, review, dan debugging** — pastikan Dani paham
  dan bisa menjelaskan setiap bagian kode. Jangan menyerahkan game utuh siap kumpul.
- Janji wajib ditulis sebagai komentar di kode dan dibacakan di video:
  > Saya Dani Eka Saputra dengan NIM 2501158 sebagai manusia yang berTuhan, saya mengerjakan evaluasi Tugas Masa Depan
  > dalam mata kuliah Desain dan Pemrograman Berorientasi Objek untuk keberkahanNya maka saya
  > tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.

---

## 2. Preferensi Penulisan Kode
- Setiap kode **selalu diberi komentar dan penjelasan**.
- OOP: **satu kelas = satu file**.
- Alasan desain dijelaskan berdasarkan **konsep teknis** (bukan alasan sosial/sehari-hari).
- Kerjakan bertahap; jangan menulis kode sebelum diminta.

---

## 3. Teknologi & Arsitektur
- Bahasa: **Java**, GUI desktop **Swing (JFrame)**, database **MySQL** (via XAMPP) + **MySQL Connector/J**.
- Arsitektur: **MVP (Model–View–Presenter)**. Alasan: struktur modul soal (Model/proses bisnis/View)
  sudah berbentuk MVP; Swing tidak punya data binding (MVVM kurang cocok); MVI boros alokasi state
  immutable per frame; game loop natural di Presenter.
- Animasi/game loop: **Thread dengan `implements Runnable`** di Presenter (bukan di EDT).
  View hanya menggambar (`paintComponent`) dan meneruskan input ke Presenter.
- Aset: 3D boleh jika di-pre-render jadi sprite 2D. Aset luar wajib lisensi gratis + cantumkan kredit.
- IDE: VS Code / IntelliJ, tetapi **kompilasi manual** (ditunjukkan di video):
  ```
  javac -d bin -cp "lib/*" src/Main.java src/model/database/*.java src/model/entity/*.java src/presenter/*.java src/view/*.java
  java -cp "bin;lib/*" Main        (Windows; Linux/macOS pakai ":")
  ```

### Struktur folder
```
TMD/
├── src/
│   ├── Main.java            (kelas Main yang memanggil View)
│   ├── model/
│   │   ├── database/        koneksi DB & akses tabel tachievement
│   │   └── entity/          state objek game (bunker, destroyer, api, warrior, tembakan, pohon)
│   ├── presenter/           KontrakXxxPresenter (interface) + game loop (Runnable), logika, input
│   └── view/                KontrakXxxView (interface) + JFrame, panel menu awal, panel game
Konvensi dari contoh MVP dosen (1790920474_mvp-revisi-2.pdf): interface berawalan "Kontrak" di package
masing-masing, dan setiap file diawali header komentar (Filename, Programmer, Date, Email, Deskripsi).
├── assets/ (images, sounds, fonts)
├── lib/                     mysql-connector-j-*.jar
├── database/                file .sql pembuatan tabel
└── bin/                     hasil .class — JANGAN ikut di-zip
```

---

## 4. Spesifikasi Wajib (dari soal)
- Tabel `tachievement`: `username`, `destroyer`, `fire`, `achievement` — **diakumulasi** tiap permainan.
- Menu awal: input username, tabel semua isi `tachievement` (bisa di-scroll), tombol **Play** & **Quit**.
  Username baru disimpan hanya jika Play diklik; jika sudah ada, cukup akumulasi nilai.
- Layar game: HUD kiri atas (achievement, destroyer, fire). Posisi bunker **tidak diwajibkan** soal (hanya ada
  gambar contoh): Bunker Destroyer kiri bawah, Bunker Eco Warrior **kanan atas** (dipindah 2 Des).
- **Klik mouse menentukan target** (destroyer/api) → ditangani **Eco Warrior terdekat**.
- **Space** = hentikan permainan, kembali ke menu awal.
- Game Over didefinisikan sendiri. Warna objek harus bisa dibedakan.
- Bonus (20): musik legal sesuai tema di menu, pengaturan volume, efek suara (dinilai jika utama selesai).

---

## 5. Konsep Game yang Dipilih
Tema: **hutan (Eco Warrior asli) — FINAL** (diputuskan 24 Nov 2026). Alasan: pemetaan 1:1 dengan soal
(pembakar hutan → destroyer, api → fire, pohon, pemadam + air), risiko keluar spesifikasi nol, aset gratis paling banyak.
Alternatif yang sempat dibandingkan lalu ditolak: Rice Field Protector, Immune Defense, Ocean Guardian,
Cyber Defender, Anti-Corruption, Space Clean-Up.

**RTS peta terbuka ala Age of Empires + deploy kartu ala Clash Royale:**
- Peta terbuka, pohon tersebar; posisi kontinu `double (x, y)`, gerak dengan vektor arah.
  **Sebar pohon = grid bergeser (5 Des, pilihan Dani):** `GamePresenterImpl.sebarPohon` membagi area hutan 10 × 5 sel,
  satu pohon per sel digeser acak (jarak ≥ 45 dijamin geometri), sel di zona aman bunker dibuang, lalu diambil acak 40.
  Menggantikan dart throwing acak murni (gumpalan → api menyebar berantai tak merata, skor antarpermainan kurang sebanding).
  Lolos javac + uji headless 2000 peta (selalu 40 pohon, jarak min 45,9, jarak bunker ≥ 140); BELUM uji bot/GUI.
- Destroyer di-generate otomatis dari bunkernya: cari pohon terdekat → jalan → bakar → ulangi.
  "Terdekat" dihitung dari titik wilayah acak yang diundi saat lahir (`Destroyer.setWilayah`, 1 Des), bukan dari
  posisi destroyer: dulu semua lahir di kiri bawah sehingga hanya hutan kiri yang terbakar.
  **Spawn pakai kantong acak / shuffle bag (5 Des, pilihan Dani "opsi B"):** `KantongAcak<T>` (komposisi tetap, urutan
  acak, isi ulang dari cetakan saat habis). (1) Jenis destroyer: `Wave.isiKantongDestroyer` = kuota jumlah × peluang
  dibulatkan ke bawah, pecahan dibawa ke wave berikutnya (wave 1 selalu 0 spesial + 1 penembak + 5 penyembur; dulu
  ±47% game punya spesial di wave 1); factory `enum JenisDestroyer`. (2) Wilayah destroyer: area hutan 4 × 2 sektor
  (`SEKTOR_KOLOM/BARIS`), sektor dari kantong, titik dalam sektor acak. (3) Jenis warrior: kantong 4 Pemadam + 3 Penjaga
  (bobot `JenisWarrior` = jumlah salinan), `undiJenisWarrior` dihapus. Tetap acak: titik lahir warrior, pos jaga, patroli.
  Ditolak: pola tetap (bisa dihafal), seed tetap (tak berefek ke pemain). Lolos javac + uji komposisi 12 wave (total
  spesial 59 vs harapan 59,2) + game headless 25 s; BELUM uji bot (efek ke wave 1 bimodal belum diukur) & GUI.
- Eco Warrior **di-generate otomatis** (soal hlm. 7): bunker mengeluarkan warrior **per wave seperti destroyer** (jumlah & jeda ikut tabel), jenis diundi berbobot; energi air dihapus
  (terisi otomatis), keluar dari Bunker Eco Warrior.
- **Klik kiri** target → warrior terdekat (jarak Euclidean) bergerak ke jangkauan lalu menembak air.
  Warrior tidak menyerang otomatis agar klik target tetap inti; satu-satunya pengecualian: melanjutkan ke sasaran dekat
  setelah tugas klik selesai. (Fitur membela teman yang diserang dihapus 28 Nov.)
  Sasaran lanjutan itu memakai prioritas (1 Des, `EcoWarrior.lebihSuka` polymorphic): Pemadam → api, Penjaga Hutan →
  destroyer. Fallback ke sasaran apa saja **dihapus 5 Des** (Penjaga Hutan lanjut memadamkan api padahal Pemadam di
  sebelahnya diam); kini lanjutan hanya ke sasaran favorit, sisanya lewat klik. BELUM diuji bot ulang.
  **Satu api satu Pemadam (5 Des):** api yang sudah dipegang spesialis api (`lebihSuka(api)`) dilewati spesialis api
  lain, baik di lanjutan maupun klik (`GamePresenterImpl.dipegangSpesialis`) → bala bantuan klik ke api jatuh ke
  Penjaga Hutan. **Pohon hangus juga satu Pemadam** (5 Des, lewat klik; destroyer tetap boleh dikeroyok). Lanjutan Penjaga Hutan: destroyer dulu; jika tak ada, boleh *membantu* api yang sedang dipadamkan
  Pemadam (tidak memadamkan api sendirian). Klik tidak melewati Penjaga yang sedang menyerang destroyer (perintah pemain).
  **Kunci Pemadam (5 Des):** Pemadam yang memegang api menyala **atau pohon hangus** (belum tunas) tidak dialihkan oleh
  klik apa pun (destroyer, api lain, pohon hangus lain; `GamePresenterImpl.terkunciPadaTugas`; `Pemadam.lebihSuka` kini
  juga `Pohon`, tanpa efek ke lanjutan karena lanjutan hanya mencari api & destroyer); klik jatuh ke warrior tercepat lain. Pengecualian atas aturan
  "sibuk atau tidak" 2 Des. Penjaga yang membantu api tidak terkunci. Semua warrior terkunci → klik tidak berefek.
  Klik memilih warrior **tercepat** (5 Des, jalan tengah; semula terdekat harfiah): `EcoWarrior.perkiraanWaktuSelesai`
  = max(0, jarak − jangkauan)/kecepatan + ceil(sisaAir / airKe) × jedaTembak (`airKe` abstract, dipakai juga `tembak()`);
  `GamePresenterImpl.cariWarriorTercepat`. Asumsi yang harus disebut di video: "terdekat" = tercepat sampai & selesai.
  Akibat: api HP 8 → Pemadam sejauh ≤ ±415 px masih menang atas Penjaga Hutan yang 100 px; destroyer HP 3 hampir
  seri (1,4 vs 1,5 s) → praktis jarak. Destroyer mengincar warrior tetap jarak harfiah (`cariWarriorTerdekat`).
  **Klik destroyer → Penjaga Hutan dulu (5 Des):** spesialis destroyer (`lebihSuka`) tercepat selalu menang berapa pun
  jaraknya; Pemadam hanya jika tak ada Penjaga Hutan yang memenuhi (mis. semua sudah menangani destroyer itu). Api/pohon
  tetap aturan tercepat. Lolos javac; BELUM uji bot/GUI.
  **Pemadam tidak bisa menyerang destroyer (5 Des, permintaan Dani):** `EcoWarrior.bisaMenangani(sasaran)` (bawaan
  true, override Pemadam: tolak `Destroyer`) dicek di `cariWarriorTercepat`; cabang "spesialis destroyer dulu" dihapus
  karena kini hanya Penjaga Hutan yang memenuhi. `Pemadam.AIR_KE_DESTROYER` dihapus. Tak ada Penjaga Hutan bebas →
  klik destroyer tak berefek. Lolos javac; BELUM cek GUI.
  Uji bot wave 1 (5 Des, 500 game/bot, lama → baru, % kalah di wave 1): diam 100 → 100 · acak 13,2 → 18,4 ·
  fokus-hutan 34,2 → 33,4 · baik 32,0 → 29,6 → bot terarah tak berubah (beda dalam derau ±3%), bot acak sedikit lebih
  buruk. Game tanpa satu pun Penjaga Hutan sepanjang wave 1 selalu kalah di KEDUA versi (baru 35–49 game vs lama 26–32 per 500).
  Klik destroyer tak berefek: lama 12–24% → baru 59–83% (bot mengklik ulang tiap 0,5 s). Wave 1 bimodal masih ada:
  bot baik tetap ±30% kalah wave 1 walau warrior sudah keluar lebih dulu. Harness: `UjiWave1.java` (scratchpad sesi).
  **Jaminan Penjaga Hutan di wave 1 (5 Des, pilihan Dani):** `KantongAcak.jaminDiAwal(nilai, n)` — jika n ambil
  berikutnya tak memuat nilai, satu posisi acak di n terdepan ditukar dengan nilai dari sisa kantong (komposisi 4:3 tetap,
  urutan tetap acak). Dipanggil di `GamePresenterImpl.mulai` untuk `PENJAGA_HUTAN`, n = `JUMLAH_JAMINAN_PENJAGA` (3; dulu bernama `JUMLAH_WARRIOR_WAVE_1`, tetap 3 walau wave 1 kini 6 warrior).
  Uji 100.000 kantong: 3 pertama selalu ada Penjaga, komposisi tetap, posisi Penjaga merata. Uji bot wave 1 (500 game,
  % kalah, tanpa jaminan → dengan jaminan): acak 18,4 → 5,8 · fokus-hutan 33,4 → 27,6 · baik 29,6 → 26,8 (lebih baik
  dari versi sebelum Pemadam diubah). 1–2 game/bot macet di wave 1 sampai batas 10 menit (BATAS_WAKTU), sudah ada di
  versi lama juga; belum diselidiki. BELUM cek GUI.
  **Kunci Penjaga Hutan (5 Des, final):** `terkunciPadaTugas(w, klik)`: Penjaga Hutan yang memegang destroyer
  terkunci terhadap klik api, pohon, dan bunker, tetapi boleh dipindah ke destroyer lain. Pemadam tetap terkunci penuh
  pada api/pohon hangus. (Sempat dicoba kunci penuh, lalu tanpa kunci; keduanya ditolak Dani.) Lolos javac; BELUM uji bot/GUI.
  Ditambah **jalan tengah (5 Des, pilihan Dani)**: klik destroyer mendahulukan Penjaga yang tidak sedang memegang
  destroyer aktif; Penjaga pemburu baru dipindah jika tak ada Penjaga lain (lihat "Varian jalan tengah" di §5 Kesulitan).
  **Penjaga Hutan hanya destroyer & bunker (5 Des):** `PenjagaHutan.bisaMenangani` = Destroyer || Bunker; tidak bisa
  memadamkan api / menyiram pohon hangus (AIR_KE_API dihapus). Cabang lanjutan "Penjaga membantu api Pemadam" di
  `cariSasaranTerdekat` dihapus. Akibat: api & reboisasi sepenuhnya tugas Pemadam; klik api saat semua Pemadam terkunci
  atau klik ulang api yang sudah dipegang Pemadam → tak berefek. Lolos javac.
  Uji bot 5 Des (UjiWave1 200 game; % kalah wave 1 bot fokus-hutan / baik): sebelum perubahan ini 56,5 / 51; sesudah
  89 / 85,5 (±88% klik api tak berefek). Bobot Pemadam:Penjaga 5:3, 6:3, 8:3, 4:2 → tetap 83–89,5% (komposisi bukan
  masalahnya; 3 warrior pertama sudah ±2 Pemadam). Warrior wave 1 = 5 → 63,5–66%, masih lebih buruk dari sebelum.
  Bobot TIDAK diubah (tetap 4:3).
  **Koreksi uji bot (5 Des):** bot lama (fokus-hutan/baik/destroyer-dulu) memilih satu daftar prioritas untuk semua
  klik → satu jenis warrior selalu menganggur; angka 85–89% di atas sebagian besar artefak bot. Bot baru "peran"
  (Penjaga bebas → klik destroyer, Pemadam bebas → klik api; skrip di scratchpad sesi, bukan di proyek) = cara main
  yang dimaksud. Hasil "peran" (kalah wave 1 dari 200 game / median wave kalah dari 40 game):
  Penjaga masih bantu api 7% / 2 · Penjaga tanpa api, jeda 6 s 12,5% / 2 · jeda 8 s 7,5% / 3 · jeda 10 s 5% / 3.
  **Dipakai jeda api menyebar awal 8 s** (`Wave.jedaSebarApi`). Mekanik: api menyebar tiap jeda sampai hangus 12 s →
  jeda ≥ 6 = 1 anak, < 6 = 2 anak (lipat ganda); awal 8 menunda lipat ganda dari wave 2 ke wave 6.
  Masih jauh dari target kalah wave 5–8: mayoritas kalah HUTAN di wave 2–3 (destroyer 8 vs warrior 4). Beberapa game
  bot mencapai batas 40 menit (wave tak selesai) — belum diselidiki.
  Sibuk atau tidak tetap ikut dihitung (2 Des: aturan "warrior bebas didahulukan" §9 no. 6 dihapus). Klik ulang target yang sudah
  ditangani → warrior terdekat berikutnya ikut datang (bala bantuan, 2 Des; `cariWarriorTerdekat(target, true)`
  melewati warrior yang target-nya sudah objek itu). Pohon baru menyala setelah 3 bola api
  penembak (`Pohon.KEBUTUHAN_BOLA_API`, 2 Des).
  Rantai lanjutan dibatasi 3 berturut-turut (`EcoWarrior.MAKS_LANJUT`, diulang tiap klik): tanpa batas, Pemadam bisa
  terjebak memadamkan api baru dari penyembur di sebelahnya tanpa menembak penyembur itu → wave tak pernah selesai
  (uji bot: 4/2000 game macet, versi tanpa prioritas 0/2000).
- Status unit pakai finite state machine (`enum`):
  - Warrior: PATROLI (di sekitar pos jaga) → BERGERAK → MENYERANG → PATROLI di lokasi tugas terakhir (tidak pulang)
  - Destroyer: MENCARI_POHON → BERJALAN → MEMBAKAR → ...; LUMPUH bila terkena air
  - Peran destroyer (28 Nov): penyembur api (`DestroyerJarakDekat`) HANYA membakar pohon (diam jika tak ada pohon sehat);
    penembak (`DestroyerPenembak`, `bisaMenyerang()` = true) membakar pohon + menembak warrior; destroyer spesial selalu
    penembak dan menembaki bunker dengan bola api dari jangkauan 120 px. Warrior tetap bisa menangani api & destroyer
    Warrior: spesialisasi, bukan larangan (28 Nov). Pemadam = selang, air 2 ke api, tidak bisa menyerang destroyer (5 Des; dulu air 1); Penjaga Hutan =
    butiran air, air 1 ke api / 2 ke destroyer. Semua warrior tetap bisa menangani semua target ("terdekat" tetap harfiah).
    HP api 8 + tembakan pertama menunggu satu jeda setelah sampai di target → Pemadam memadamkan api tepat 2,0 s
    (= Destroyer.LAMA_MEMBAKAR), Penjaga Hutan 5,6 s.
- Warrior **hanya manusia**: Pemadam (cepat, jarak dekat) dan Penjaga Hutan (tahan lama). Helikopter & Pesawat
  disimpan sebagai konsep di `docs/konsep-cadangan/` (di luar `src`).
  Turunan dari kelas induk abstrak → polymorphism.
- Api bisa menyebar ke pohon dalam radius tertentu setelah X detik.
- Pohon HANGUS tidak tumbuh otomatis (28 Nov): klik pohon hangus → warrior terdekat menyiram sampai air 6 → TUNAS
  (kebal, tak bisa ditarget) → 10 s → SEHAT. Pemadam air 2 (3 semprotan), Penjaga Hutan air 1 (6 tembakan). Tidak menambah skor.
- Opsional: danau sebagai sumber energi air, upgrade bunker dari achievement.

### Kesulitan (wave, linear dengan batas atas)
`nilai(wave) = min(nilaiAwal + (wave-1) × kenaikan, batas)`
| Parameter | Awal | Per wave | Batas |
|---|---|---|---|
| Jumlah destroyer | 6 | +2 | 30 |
| Jeda spawn | 2.5 s | −0.2 s | 0.8 s |
| Kecepatan destroyer | 1.0× | +5% | 2.0× |
| HP destroyer | 3 | +1 tiap 2 wave | 8 |
| Peluang destroyer spesial | 10% | +10% | 30% |
| Peluang destroyer penembak | 20% | +5% | 30% |
| Jeda serang destroyer | 1.0 s | −0.05 s | 0.8 s |
| Jeda api menyebar | 8 s (6 s sebelum 5 Des) | −0.5 s | 3 s |
| Jumlah warrior | 6 (3 sebelum 5 Des) | +2 (+1) | 30 (13) |
| Jeda spawn warrior | 2.5 s | −0.1 s | 1.0 s |
| Bonus HP warrior (saat lahir) | 0 | +1 tiap 3 wave | +3 |
**Spawn 1:1 (5 Des, pilihan Dani; opsi warrior +2/wave batas 15 dan rasio 2:1 batas 15 ditolak):**
`Wave.jumlahWarrior()` = `jumlahDestroyer()`. Warrior yang selamat tetap di peta antar-wave → di lapangan bisa lebih
banyak dari destroyer; risiko terlalu mudah & peta padat (wave 13+: 30 spawn per wave). Jeda spawn warrior tidak diubah
(wave 1: 6 × 2,5 s = 15 s, sama dengan destroyer). Lolos javac + cek jumlah wave 1–14; BELUM cek GUI.
Uji bot 1:1 (5 Des; lama 2:1 → baru 1:1). UjiWave1 500 game, % kalah wave 1: diam 100 → 100 · acak 39 → 2 ·
peran 9,2 → 12,6 · baik 86,6 → 42,4. UjiBot 200 game, median wave kalah (jumlah game sampai wave ≥ 5): acak 2 → 5
(73 → 185) · peran 2 → 2 (1 → 2) · peran+repair 2 → 2 (0 → 0) · baik+repair 1 → 3 (3 → 87) · fokus-hutan 1 → 2 (5 → 63).
Bot acak/baik/fokus-hutan jauh membaik; bot "peran" (cara main yang dimaksud) TIDAK membaik, kalah wave 1 sedikit naik
(selisih ±3,4% dekat derau) → hambatan bot peran bukan jumlah warrior (dugaan: hanya ±20 klik api per game, tak pernah
memanggil bala bantuan; belum diselidiki). Kini bot acak jauh lebih baik dari bot peran. Penyebab kalah masih HUTAN.
Harness: `bot/uji/bot/UjiBot.java`, `UjiWave1.java` di scratchpad sesi (salinan dari sesi sebelumnya).
**Diagnosa bot peran (5 Des):** penyebabnya Penjaga Hutan "dicabut" antar-destroyer. Klik destroyer memilih Penjaga
tercepat, sering yang sedang menyerang destroyer lain di dekatnya; aturan kunci 5 Des membolehkan pindah antar-destroyer
→ destroyer tak pernah lumpuh. 1:1 (200 game, wave ≤ 2): 16.634 dari 18.576 klik destroyer efektif (90%) mencabut
Penjaga dari tugas yang masih berjalan. Bukan karena bot kurang klik: varian bot "peran2" (2 klik per giliran, api &
destroyer terpisah) hasilnya sama. Varian UJI (tidak dipasang) kunci penuh = `terkunciPadaTugas` selalu true untuk
Penjaga yang memegang destroyer. Median wave kalah (p10–p90), 200 game:
1:1 + kunci: peran 10 (9–12), acak 7 (6–9), fokus-hutan 7 (6–9), baik+repair 9 (6–10); kalah wave 1 peran 13% → 0%.
2:1 + kunci: peran 9 (7–11), acak 7 (5–8), fokus-hutan & baik+repair median 1 (±55% kalah wave 1, bimodal).
Kunci penuh pernah ditolak Dani (lihat "Kunci Penjaga Hutan"); keputusan menunggu Dani. Harness diagnosa: `UjiDiagnosa.java`.
**Varian jalan tengah (5 Des) — DIPASANG bersama 1:1 (pilihan Dani; kunci penuh tidak dipasang).** Uji ulang kode
terpasang (median wave kalah, p10–p90 / % kalah wave 1): peran 10 (9–12) / 0% · acak 6 (5–8) / 1,4% · fokus-hutan
6 (4–7) · baik+repair 6 (1–9) / 12% → sesuai varian. BELUM cek GUI. Sisa: bot peran median 10 > target 5–8 (setel
kesulitan). Klik destroyer melewati Penjaga yang memegang destroyer aktif lain,
kecuali tak ada Penjaga lain yang memenuhi (`cariWarriorTercepat(target, lewatiPemburu)` dua lintasan). Median wave kalah
(p10–p90) 200 game, lalu % kalah wave 1 UjiWave1 500 game:
| Bot | 1:1 sekarang | 1:1 + tengah | 1:1 + kunci | 2:1 + tengah | 2:1 + kunci |
| peran | 2 · 13,4% | 10 (9–12) · 0% | 10 (9–12) · 0% | 9 (7–11) · 1% | 9 (7–11) · 1,6% |
| acak | 5 · 2% | 6 (6–8) · 0,4% | 7 (6–9) · 0% | 3 (1–7) · 38,8% | 7 (5–8) · 6,6% |
| fokus-hutan | 2 | 5 (1–6) | 7 (6–9) | 1 (1–5) | 1 |
| baik(+repair) | 3 · 42,4% | 6 (1–9) · 13,8% | 9 (6–10) · 6% | 1 (1–6) · 72,6% | 1 · 52,2% |
Bot peran: tengah = kunci (pencabutan 0). Bot yang mengklik destroyer berulang: tengah sedikit lebih buruk dari kunci
(saat semua Penjaga sibuk, klik ulang tetap mencabut), tetapi klik tak berefek jauh lebih sedikit (bot baik UjiWave1:
tengah 18%, kunci 76%). 1:1 + tengah/kunci: bot peran median 10, di atas target kalah wave 5–8.
Batas jeda serang (0,5→0,8), jumlah warrior (10→13) dan bonus HP warrior disetel 1 Des: semula destroyer menguat di
jumlah × HP × kecepatan serang sedangkan warrior hanya jumlah (berhenti wave 8) → lonjakan kesulitan wave 9–11.
Jeda ±5 detik antar wave; jadwal warrior tidak ditahan istirahat (hanya destroyer) → tiap istirahat bunker sudah
mengirim bala bantuan. **Wave 1 dibuka destroyer (5 Des, pilihan Dani "opsi A", menggantikan "warrior dulu" di hari yang
sama):** wave 1 tanpa istirahat, jadwal warrior wave 1 ditahan sampai destroyer pertama keluar (`Wave.waktunyaWarrior`)
→ destroyer 2,5 s, warrior 5,0 / 7,5 / 10,0 s. Opsi lain yang ditolak: warrior menyusul rapat (0,5 s), garnisun awal.
Risiko wave 1 bimodal (uji bot 1 Des ±45% kalah di wave 1) kembali. Lolos javac + simulasi jadwal headless; BELUM uji bot/GUI.
Nilai awal disetel 28 Nov lewat uji bot (paket 8 destroyer/jeda 2 s terlalu sulit, dipakai varian tengah);
api menghanguskan pohon setelah 12 s.
Anti spawn kill: zona larangan patroli 250 px di sekitar bunker destroyer + destroyer kebal 2 s saat keluar.
HUD menampilkan "Hutan terbakar x% / 60%". Target uji main: akhir wave 1 ±20–30% terbakar, kalah sekitar wave 5–8.
Opsional: achievement tinggi → mulai dari wave lebih tinggi.

### Game Over (mode endless)
- **HP Bunker Eco Warrior habis** ATAU **hutan terbakar > 60%**.
- **Peringatan bunker diserang (5 Des, pilihan Dani "lapis 1 + 2"):** `Bunker.waktuSejakDiserang` (reset di
  `terimaKerusakan`, dimajukan `dt` oleh Presenter; `sedangDiserang()` = < `LAMA_PERINGATAN` 2 s). View: baris HUD
  "Bunker hp / maks" (oranye ≤ 1/3) + "DISERANG!" kedip merah/putih 250 ms; kilatan siluet merah sprite bunker 0,3 s per
  tembakan (`siluetMerah`, AlphaComposite.SrcAtop); bingkai merah tepi layar memudar 2 s (`gambarBingkaiBahaya`).
  Lapis 3 (alarm suara) menyusul di Tahap 7. Lolos javac + assert + render offscreen; BELUM cek GUI.
- **Regen/repair bunker: uji bot 5 Des (100 game/bot, penyebab kalah):** diam 100% hutan (wave 1) · acak 31% bunker ·
  fokus-hutan (penyerang bunker terakhir) 65% bunker (wave 6–12, median 8) · baik (penyerang bunker dulu) 0% bunker,
  HP sisa median 19/20. Artinya kerusakan bunker sudah sepenuhnya bisa dicegah lewat klik; syarat ini menghukum pemain
  yang mengabaikan bunker.
- **Repair bunker oleh Penjaga Hutan (5 Des, pilihan Dani; regen pasif ditolak):** klik Bunker Eco Warrior yang rusak
  (prioritas klik paling akhir, hitbox asli radius 50) → Penjaga Hutan tercepat (`EcoWarrior.bisaMemperbaiki`, override
  hanya di PenjagaHutan; tak ada Penjaga → klik tak berefek). Tembakan = 1 poin, `Bunker.KEBUTUHAN_PERBAIKAN` 3 → 1 HP
  per 2,1 s. **Tidak bekerja selama bunker sedang diserang** (`sedangDiserang`): penyerang harus dilumpuhkan dulu.
  Sengaja bukan `lebihSuka` → Penjaga yang memperbaiki tidak terkunci (bisa dialihkan klik). Bunker tetap `bisaDitarget`
  (bola api harus tetap kena), jadi tugas selesai dilepas Presenter saat `!perluPerbaikan()`. View: "+" hijau geometris.
  Uji bot 100 game: fokus-hutan+repair 71% kalah bunker (tanpa repair 63%) → repair tidak menolong pemain yang
  mengabaikan penyerang (sesuai tujuan); baik+repair HP sisa min 5 → 10, median wave kalah tetap 9. BELUM cek GUI.
- Game Over / Space → hentikan loop, simpan & akumulasi ke `tachievement`, kembali ke menu.
- Rumus: `achievement = destroyer×10 + fire×5` (bonus wave×20 dihapus 28 Nov: soal menyebut achievement hanya dari destroyer & fire)
- Manfaat achievement total (database) = `enum Pangkat` (28 Nov), bonus bertumpuk: Relawan 0 · Ranger senior ≥ 1500 (+1 warrior di wave 1) · Komandan hutan ≥ 3000 (HP Bunker Eco Warrior +20%, Helikopter) · Legenda hutan ≥ 5000 (Pesawat; Helikopter tetap ada). Tampil di HUD & ringkasan.
- **Bantuan udara (2 Des):** Helikopter/Pesawat jadi manfaat Pangkat berbentuk *bantuan udara*, BUKAN jenis warrior
  (warrior tetap hanya manusia): `BantuanUdara extends Unit` (abstract `perbarui`/`sedangMenyiram`), tidak masuk
  daftarWarrior → tak ikut dipilih klik target & tak ditarget destroyer. Siraman lewat `siramArea()` (dipakai juga bom air
  Tembakan) → skor fire/destroyer ikut terhitung. Ditolak: jadi EcoWarrior terbuka per pangkat (mengembalikan sistem unlock
  yang dihapus 1 Des; jangkauan Pesawat 300 > 120 meniadakan DestroyerPenembak).
  **Di-deploy pemain (2 Des, menggantikan pemicu otomatis hutan ≥ 30%).** **Dua kartu terpisah (5 Des, permintaan Dani;
  semula Pesawat menggantikan Helikopter):** `enum JenisBantuan` (HELIKOPTER syarat Komandan tombol 'h', PESAWAT syarat
  Legenda tombol 'p'; `buat()` per konstanta; `terbukaUntuk(pangkat)` = compareTo) dan kelas `KartuBantuan` (status FSM,
  objek bantuan, pendinginan, transisi `pilih/batalBidik/berangkatkan/perbarui`). `DataPermainan.getKartuBantuan()` =
  satu kartu per jenis (urutan enum), diisi Presenter saat mulai; `Pangkat.buatBantuan` dihapus. Kartu berjajar di pita
  atas kanan HUD (`PanelGame.kotakKartu(i)`, x 450 + i × 330, lebar 320; area tanpa pohon, kiri bunker). FSM
  `enum StatusBantuan` per kartu: TERKUNCI · SIAP →(tombol/klik kartu)→ MEMBIDIK (bidikan ikut kursor; tombol lagi =
  batal; kartu lain dipilih → yang ini batal, hanya satu membidik) →(klik peta)→ BERTUGAS → pulang/pergi → PENDINGINAN
  (bar) → SIAP. Kartu yang tak bisa dipilih tidak membatalkan bidikan kartu lain. Helikopter & Pesawat boleh terbang
  bersamaan. Klik kartu dikirim View sebagai `tombolDitekan(tombol kartu)`; saat ada kartu MEMBIDIK, `mouseDiklik` =
  titik siram (bukan target warrior). Pendinginan per jenis (`BantuanUdara.lamaPendinginan`), dihitung setelah misi selesai.
  Uji headless 5 Des (UjiDuaKartu, scratchpad sesi) lolos; BELUM cek GUI.
  - **Helikopter** (Komandan hutan): terbang dari Bunker Eco Warrior, melayang & menyiram di titik klik, pulang; pendinginan
    45 s; bidikan lingkaran. Angka disetel Dani 2 Des: kecepatan 500, radius siram 150, 5 siraman air 4.
  - **Pesawat** (Legenda hutan 5000, kartu sendiri di samping Helikopter; bonus lain tetap bertumpuk): terbang lurus dari pangkalan
    melewati titik klik tanpa berhenti, menyiram tiap 0,1 s selama berada ±300 px dari titik klik (`PANJANG_JALUR` 600,
    radius 60, air 8, kecepatan 450), lalu pergi 400 px dan nonaktif (posisi lintasan dari `Unit.jarakTempuh`, tak perlu
    ukuran peta); pendinginan 60 s; bidikan jalur tebal searah pangkalan → kursor + garis lintasan putus-putus.
  Keduanya digambar geometris (sprite menyusul; pesawat diputar searah terbang dengan `g2.rotate`). Lolos javac + uji
  headless. BELUM: cek GUI dengan akun ≥ 3000 / ≥ 5000, uji bot. File lama di `docs/konsep-cadangan/` usang (boleh dihapus).
- Upgrade warrior per sesi (`UpgradeWarrior`) **dihapus 28 Nov**: dua sistem progres membingungkan dan bukan syarat soal;
  manfaat achievement cukup lewat Pangkat.
- **Unlock Penjaga Hutan & level Ranger dihapus 1 Des**: Penjaga Hutan counter DestroyerPenembak yang muncul sejak wave 1,
  jadi semua jenis warrior tersedia sejak awal.
- Uji bot 1 Des (20 game/bot, angka lama → baru, median wave kalah): diam 1 → 1, rata-rata 2 → 6–7, sempurna 5 → 12.
  Masalah tersisa: wave 1 bimodal, ±45% game bot rata-rata kalah di wave 1 (hutan habis ±50 s, sama cepat dengan bot diam)
  karena api menyebar berantai sebelum warrior siap; yang selamat hanya ±14% terbakar di akhir wave 1.

---

## 6. Rencana Pengerjaan
| Tahap | Isi | Target |
|---|---|---|
| 1 | Rancangan daftar kelas per folder + interface kontrak View/Presenter | 24–25 Nov |
| 2 | Lingkungan, tabel SQL, uji koneksi JDBC | 25–26 Nov |
| 3 | Menu awal (username, tabel scroll, Play/Quit, simpan username) | 26–28 Nov |
| 4 | Kerangka game: panel, game loop Thread, HUD, Space | 28–30 Nov |
| 5 | Mekanik inti: bunker, pohon, destroyer, klik target, warrior terdekat, tabrakan, simpan DB | 30 Nov–3 Des |
| 6 | Kreatif: deploy kartu, energi air, wave, Game Over | 3–6 Des |
| 7 | Bonus: musik, efek suara, volume | 6–7 Des |
| 8 | Uji, rapikan, janji di komentar, kredit aset | 7–8 Des |
| 9 | Video (~10 menit) → YouTube → email | 8–9 Des |
Prioritas: tahap 3–5 (spesifikasi utama). Jika waktu mepet, pangkas tahap 6–7.

**Status terakhir (24 Nov):** struktur folder sudah dibuat (kosong), tema hutan final.
`database/db_ecowarrior.sql` sudah dibuat (belum diimpor). `lib/mysql-connector-j-26.10.0.jar` sudah ada; JDK 26.
Tahap 1 selesai: rancangan di `docs/tahap1-rancangan-kelas.md` + kerangka 31 file di `src/` (lolos javac,
logika inti berupa `// TODO Tahap N` yang melempar UnsupportedOperationException);
menunggu Dani mereview dan menjawab 7 keputusan terbuka di §9 dokumen itu (mis. apa yang mengurangi HP bunker).

**27 Nov:** Tahap 3 (menu) terisi: KoneksiDB, TabelAchievement.ambilSemua/daftarkanJikaBelum, MenuPresenterImpl,
PanelMenu, JendelaUtama (CardLayout). Validasi & jalur "DB mati" lolos uji View palsu; jalur DB hidup BELUM diuji.
XAMPP ada di `C:\xampp_new` (MySQL belum dinyalakan, SQL belum diimpor). Klik Play memanggil
`JendelaUtama.tampilkanGame` yang masih TODO Tahap 4.

**28 Nov:** Tahap 4–6 terisi (game loop, HUD, Space, FSM destroyer/warrior, api menyebar/hangus, klik target,
spawn warrior per wave, wave, Game Over, akumulasi DB). Keputusan §9 dijawab Dani → dicatat di dokumen rancangan §9.
Lolos javac + uji headless (wave naik, Game Over 60% hutan, Space kembali ke menu). BELUM: uji GUI manual dengan DB hidup,
Tahap 7 (suara), aset gambar (masih bentuk geometris).

**1 Des:** sprite pixel art dibuat di Pixelwright (proyek "Eco Warrior"; kredit di `assets/KREDIT.md`) → `assets/images/`:
pohon 4 status, api 6 frame, Pemadam, Penjaga Hutan, 3 destroyer + versi lumpuh. `PanelGame` memuatnya sekali
(`ImageIO`, field static) dan menggambar ukuran asli 1:1 di tengah objek; bunker & tembakan masih geometris (prioritas 2).
Kunci warna `pixels_write` Pixelwright harus huruf kecil/angka (huruf kapital membuat tool gagal).
Animasi jalan: `Unit` mencatat `jarakTempuh` & `menghadapKiri` di `bergerakMenuju`; `PanelGame.gambarUnit` memilih frame
{diam, jalan1, diam, jalan2} tiap 8 px ditempuh dan membalik sprite (drawImage 10 argumen) ke arah sasaran/gerak.
Sprite digambar 2× (`KontrakGamePresenter.SKALA_TAMPIL`); klik (`GamePresenterImpl.kenaKlik`), bar HP & penanda memakai
jari-jari tampil radius × 2, sedangkan tabrakan/tembakan/jangkauan tetap radius asli (keseimbangan uji bot tidak berubah).
**2 Des:** efek api & air juga pixel: `partikel_api_0..2` / `partikel_air_0..2` (8×8). `PanelGame.gambarPancaran` menaruh
partikel tiap 8 px dari tepi sprite ke sasaran, membesar menjauhi moncong, fase digeser jam (mengalir 80 px/s) →
semburan penyembur & selang Pemadam; Tembakan (bola api/butiran air) = partikel terbesar. Pemadam membawa APAR, penyembur tangki gas.
Bunker juga sprite (`bunker_warrior`/`bunker_destroyer`, 64×64 digambar 2× = 128 px; badan bangunan ±100 px = hitbox
radius 50, cerobong/turbin di atasnya hiasan), gaya mengikuti referensi Dani: bunker beton beratap taman vs pabrik berkarat.
Label nama di bawah sprite, bar HP Bunker Eco Warrior di atas puncak turbin.
Bunker beranimasi 4 frame × 150 ms (`bunker_warrior_0..3`, `bunker_destroyer_0..3`; di Pixelwright bilah kincir & asap ada di
layer sendiri "turbin"/"asap"): kincir berputar 30°/frame (3 bilah simetris → 4 frame = 120° = satu siklus), asap bergeser &
membesar. Frame dipilih dari jam (`currentTimeMillis / MS_PER_FRAME_BUNKER % 4`), sama seperti api.
Latar peta (2 Des): `latar_peta.png` 640×368 dari tileset Pixelwright "latar" (peta "Peta" 40×23 tile 16 px), digambar 2× di
`PanelGame.paintComponent` sebelum objek; warna polos WARNA_TANAH tetap jadi cadangan bila file gagal dibaca.
Sisa yang masih geometris: Helikopter.
**5 Des:** aset menu (Pixelwright): `menu_latar` 640×368 = peta "Menu" tileset "latar" (tekstur rumput sama dengan peta
game; versi pemandangan hutan terbakar ditolak Dani, masih ada di sprite Pixelwright "menu_latar"); versi terpasang = sprite "menu_latar_rumput" (peta rumput + layer "hias"
berisi salinan sprite game dari layer tersembunyi "stempel": hutan tepi kiri/kanan, warrior, api, destroyer; tengah x 160–480
kosong untuk UI) (skala "cover" di `PanelMenu.paintComponent`), `menu_judul`
(JLabel icon ×3), `tombol_play/quit` + `_hover` (JButton icon + rolloverIcon ×2, SCALE_REPLICATE). Tabel lebar tetap
600 px di tengah (GridBagLayout) agar bunker di latar terlihat. `PanelGame.muatGambar` jadi package-private untuk dipakai
PanelMenu. Lolos javac + render offscreen 1280×720/1920×1080; hover & DB hidup BELUM dicek di GUI.
Tabel dihias kode (`PanelMenu.hiasTabel`, warna dari palet): bingkai kayu 3 lapis, header kayu teks emas (renderer
sendiri karena renderer LAF mengabaikan setBackground), baris zebra hijau, tanpa grid, kolom tak bisa digeser.
**Crosshair per jenis (5 Des):** `PanelGame.gambarPenandaTarget` → `gambarCrosshair`: Pemadam = 4 busur biru air berputar
+ garis bidik; Penjaga Hutan = 4 siku kuning berdenyut; garis bayang gelap di bawahnya. Satu crosshair per (target, jenis)
walau bala bantuan. `gambarLencanaSisa` di pojok kanan atas: "bebas/total" warrior jenis itu (bebas = tak memegang target
yang `bisaDitarget`), angka merah saat 0. Lolos javac + render offscreen; BELUM cek GUI.
**HUD game dihias (5 Des, Pixelwright):** `hud_papan` 215×76 (bingkai kayu + panel gelap, HUD kini 430×152),
`hud_kartu` 160×26 (warna status = garis di tepi dalam panel, bar pendinginan di kayu bawah), `hud_ikon` strip 9 ikon
10×10 (`IKON_*`, `PanelGame.gambarIkon`/`gambarBarisHud`). Label "Wave"/"Pangkat:"/"Bunker"/"Hutan" diganti ikon
("Terbakar x% / 60%"); achievement/destroyer/fire tetap berlabel. File hilang → kotak hitam lama.
Font teks game = Coolvetica (`PanelGame.FONT_HUD` dari `PanelMenu.muatFont`, kini static; semua PLAIN, tanpa bold/italic
sintetis); dialog ringkasan tetap monospace. Lolos javac + render
offscreen; BELUM cek GUI.
Scrollbar: `BasicScrollBarUI` digambar sendiri (jalur leather.0, pegangan tanah.1 → tanah.2 saat hover, tanpa tombol
panah), pojok kanan header diisi warna kayu.

---

## 7. Pengumpulan
- Subjek email & nama zip: `TMD DPBO Dani <Kelas>` (mis. `TMD DPBO Dani C1`)
- Isi email: nama, NIM, link YouTube (public/unlisted, thumbnail tampil)
- Zip: kode program saja, tanpa .exe/.class
- Video ±10 menit: wajah + baca janji → kompilasi ulang → demo menu sampai akhir (kasus tidak standar,
  sebut semua asumsi) → demo bonus → jelaskan alur framework & mekanisme animasi (thread)
- Judul video: "Ilmu Komputer Universitas Pendidikan Indonesia DPBO 2026 Dani"
