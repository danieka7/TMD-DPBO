# Penjelasan Kode `src/` — Eco Warrior (TMD DPBO)

Dokumen ini menjelaskan setiap file di `src/`: perannya, isi pentingnya, dan konsep OOP / teknis di baliknya.
Tujuannya sebagai bahan belajar dan bahan penjelasan di video (bagian "alur framework & mekanisme animasi").
Urutan: gambaran besar → `Main` → Model → Presenter → View.

---

## 0. Gambaran Besar

### Arsitektur MVP

```
Main ──▶ JendelaUtama (View, JFrame + CardLayout)
              ├── PanelMenu  ◀──▶ MenuPresenterImpl ──▶ TabelAchievement ──▶ KoneksiDB ──▶ MySQL
              │      └── PanelOpsi (slider volume → PemutarSuara)
              └── PanelGame  ◀──▶ GamePresenterImpl (Thread game loop) ──▶ model.entity.*
                                                                  └──▶ TabelAchievement (simpan skor)
```

- **Model** (`model.database`, `model.entity`): data dan aturan per objek. Tidak boleh meng-import Swing/AWT.
- **Presenter** (`presenter`): logika permainan, game loop, menerjemahkan input. Hanya mengenal View lewat
  interface `KontrakXxxView`, jadi Presenter bebas dari kelas Swing.
- **View** (`view`): menggambar dan meneruskan input ke Presenter. Hanya mengenal Presenter lewat
  interface `KontrakXxxPresenter`.

Pola ini = **Dependency Inversion**: kedua sisi bergantung pada interface (kontrak), bukan kelas konkret.

### Alur program singkat

1. `Main` membuat `JendelaUtama` di EDT.
2. Menu tampil → `MenuPresenterImpl.muatData()` mengambil isi `tachievement` → tabel.
3. Klik **Play** → Presenter memvalidasi username, `INSERT IGNORE` ke DB, lalu View pindah ke kartu game.
4. `GamePresenterImpl.mulai()` menyiapkan peta dan menjalankan **Thread** `game-loop` (`run()`).
5. Tiap ±16 ms: `perbarui(dt)` mengubah state → salinan objek dikirim ke `PanelGame.gambar()` → `repaint()`.
6. Klik mouse / tombol → View memanggil `presenter.mouseDiklik()` / `tombolDitekan()`.
7. Game Over atau **Space** → loop berhenti → skor diakumulasi ke DB → layar Game Over → kembali ke menu.

### Dua thread dan cara mengamankannya

| Thread | Siapa | Apa yang dikerjakan |
|---|---|---|
| EDT (Event Dispatch Thread) | Swing | event mouse/keyboard, `paintComponent` |
| `game-loop` | `GamePresenterImpl.run()` | `perbarui(dt)`, memanggil `view.gambar()` |

- State bersama (list objek) dibungkus `synchronized (kunci)`.
- Flag `berjalan` dan `dijeda` bertipe `volatile` agar perubahan dari EDT langsung terlihat thread game.
- View menerima **salinan** list (`salinObjek()`), jadi `paintComponent` tidak mengiterasi list yang sedang diubah.

---

## 1. `Main.java`

- Titik masuk program. Sesuai soal, `Main` hanya memanggil View.
- `SwingUtilities.invokeLater(() -> new JendelaUtama().setVisible(true))`: komponen Swing harus dibuat di EDT.
- Berisi komentar janji (wajib dibacakan di video) dan perintah kompilasi manual.

---

## 2. Model — `model/database/`

### `KoneksiDB.java`
- Satu-satunya tempat yang tahu URL, user, dan password database (`jdbc:mysql://localhost:3306/dbecowarrior`, root tanpa password — bawaan XAMPP).
- `getKoneksi()` static: membuka koneksi baru tiap dipanggil; pemanggil menutupnya dengan *try-with-resources*.
- Konstruktor `private` → kelas utilitas, tidak bisa di-`new`.
- `Class.forName` tidak perlu karena Connector/J (JDBC 4) mendaftar otomatis dari `lib/`.

### `TabelAchievement.java`
Semua query ke tabel `tachievement`, selalu lewat `PreparedStatement` (username dari input pengguna → mencegah SQL injection).

| Method | Query | Dipakai saat |
|---|---|---|
| `ambilSemua()` | `SELECT ... ORDER BY achievement DESC` | menu tampil |
| `daftarkanJikaBelum(username)` | `INSERT IGNORE INTO tachievement (username)` | Play diklik (username lama dibiarkan) |
| `ambilAchievement(username)` | `SELECT achievement WHERE username = ?` | game mulai, untuk menentukan Pangkat |
| `akumulasi(...)` | `UPDATE ... SET destroyer = destroyer + ?, ...` | game berakhir (nilai **ditambah**, bukan ditimpa) |

`SQLException` dilempar ke Presenter, yang memutuskan pesan untuk pengguna.

---

## 3. Model — `model/entity/`

### 3.1 Hierarki kelas (inheritance)

```
ObjekGame (abstract)            posisi x,y, radius, aktif, jarakKe, mengenai, bisaDitarget
├── Pohon
├── Api
├── Bunker
├── Tembakan
└── Unit (abstract)             kecepatan, hp, bergerakMenuju, terimaKerusakan
    ├── Destroyer (abstract)    FSM StatusDestroyer, bakar() abstract
    │   ├── DestroyerJarakDekat (penyembur api)
    │   └── DestroyerPenembak   (bola api; bisa spesial)
    ├── EcoWarrior (abstract)   FSM StatusWarrior, tembak()/airKe()/lebihSuka() abstract
    │   ├── Pemadam
    │   └── PenjagaHutan
    └── BantuanUdara (abstract) perbarui()/sedangMenyiram() abstract
        ├── Helikopter
        └── Pesawat
```

### 3.2 Kelas induk

#### `ObjekGame.java` (abstract)
- Atribut `protected double x, y` (pusat objek; `double` agar gerak pecahan per frame tidak hilang), `radius` (hitbox lingkaran), `aktif`.
- `jarakKe(...)`: jarak Euclidean `sqrt(dx² + dy²)`. Sengaja bukan `Math.hypot` karena ±3,7× lebih lambat dan dipanggil ribuan kali per frame.
- `mengenai(px, py)`: titik di dalam lingkaran → untuk klik dan tabrakan.
- `bisaDitarget()`: bawaan `aktif`; di-**override** oleh `Destroyer`, `Pohon`, `BantuanUdara` → **polymorphism**, pemanggil tak perlu `instanceof`.
- `nonaktifkan()`: hanya menandai. Penghapusan dari list dilakukan Presenter setelah loop (`removeIf`) agar tidak terjadi `ConcurrentModificationException`.

#### `Unit.java` (abstract, extends ObjekGame)
- Objek yang bergerak dan ber-HP. Dipisah dari `ObjekGame` karena pohon/api/bunker diam.
- `kecepatan` dalam **piksel per detik** (bukan per frame) → gerak tidak bergantung FPS.
- `bergerakMenuju(tx, ty, dt)`: langkah = `kecepatan × dt`; arah = vektor satuan `(tx − x) / jarak`. Jika sisa jarak ≤ langkah, unit diletakkan tepat di tujuan (tidak bolak-balik melewati tujuan). Mengembalikan `true` saat sampai.
- Mencatat `jarakTempuh` dan `menghadapKiri` untuk animasi jalan di View (keadaan unit, jadi disimpan di Model).
- `pindahKe` (dipakai Presenter saat mendorong unit bertumpuk), `terimaKerusakan` (HP tidak di bawah 0).

### 3.3 Objek peta

#### `Pohon.java`
- Status `StatusPohon`: SEHAT → TERBAKAR → HANGUS → (disiram) TUNAS → (10 s) SEHAT.
- Status hanya berubah lewat method (`bakar`, `padamkan`, `hanguskan`, `siram`, `perbarui`) → **enkapsulasi**.
- `terimaBolaApi()`: pohon baru menyala setelah 3 bola api penembak (`KEBUTUHAN_BOLA_API`).
- `siram(air)`: hanya untuk HANGUS; air terkumpul 6 → TUNAS.
- Override `bisaDitarget()`: TUNAS tidak bisa ditarget (kebal api, tidak perlu disiram).

#### `Api.java`
- Menempel di satu `Pohon`. HP = jumlah air sampai padam (Presenter memberi 8).
- `perbarui(dt, jedaSebar)`: dua timer — `timerHangus` (12 s → pohon HANGUS, api hilang) dan `timerSebar` (mengembalikan `true` saat waktunya menyebar).
- Penyebaran ke pohon tetangga dikerjakan Presenter, karena butuh daftar semua pohon.
- `terimaAir()`: mengembalikan `true` saat padam (Presenter menambah skor fire). Api yang sudah nonaktif diabaikan agar skor tidak ganda.

#### `Bunker.java`
- Satu kelas untuk kedua bunker (atribut & perilaku sama; peran dibedakan posisi).
- `terimaKerusakan` mereset `waktuSejakDiserang`; `sedangDiserang()` = < 2 s → View menampilkan peringatan.
- `perbaiki(poin)`: repair oleh Penjaga Hutan, 3 poin = 1 HP, **diabaikan selama bunker sedang diserang**.
- `getSisaPerbaikan()` dipakai Presenter untuk memilih Penjaga Hutan tercepat. `hancur()` = syarat Game Over.

#### `Tembakan.java`
- Proyektil, dipakai untuk air warrior dan bola api destroyer (`dariDestroyer`). Tanpa subkelas karena perbedaannya hanya angka, bukan perilaku.
- **Mengejar target** (arah dihitung ulang tiap frame), karena destroyer terus bergerak.
- Target sudah tidak bisa ditarget → tembakan hilang tanpa efek.
- `radiusEfek > 0` = bom air (mengenai area). Dua konstruktor (**overloading**).

### 3.4 Destroyer

#### `Destroyer.java` (abstract)
- **FSM** dengan `switch (status)` di `perbarui(dt)`:
  - `MENCARI_POHON` → (Presenter memberi pohon) `BERJALAN` → pohon masuk jangkauan → `MEMBAKAR` (2 s) → `bakar()` → `MENCARI_POHON`.
  - Penembak: `MENYERANG_WARRIOR` (warrior masuk radius incar) dan `MENYERANG_BUNKER`.
  - Dari mana pun, HP habis → `LUMPUH` (1 s) → nonaktif.
- `bisaMenyerang()` bawaan `false`, `serang()` bawaan `null` → di-override `DestroyerPenembak`.
- `bakar(Pohon)` **abstract** → tiap subkelas mengisi cara membakarnya (**dynamic binding**).
- `setWilayah(x, y)`: "pohon terdekat" dihitung dari titik wilayah acak, bukan posisi destroyer, agar hutan tidak terbakar hanya di sisi kiri.
- Anti spawn kill: `beriKebal(detik)`; selama kebal `bisaDitarget()` = false. `getFraksiKebal()` dipakai View untuk perisai.
- `ambilTembakan()`: Presenter mengambil tembakan baru setelah `perbarui` (nilai kembali `perbarui` sudah dipakai untuk "pohon menyala").
- `getSasaranAktif()`: dibaca View untuk menggambar semburan.

#### `DestroyerJarakDekat.java` — penyembur api
- Jangkauan 40 px. Hanya membakar pohon (`bisaMenyerang()` tetap `false`).
- `bakar()` mengembalikan `null` → pohon langsung menyala setelah 2 s menyembur.

#### `DestroyerPenembak.java` — penembak
- Jangkauan 120 px (lebih jauh dari warrior 80–90 px → warrior harus mendekat sambil ditembak).
- Override `bisaMenyerang()` = `true`, `serang()` dan `bakar()` membuat `Tembakan` bola api.
- `spesial = true` → sejak lahir menuju dan menembaki Bunker Eco Warrior.

### 3.5 Eco Warrior

#### `EcoWarrior.java` (abstract)
- **FSM** `StatusWarrior`: `PATROLI` (jalan pelan di sekitar pos jaga) → `BERGERAK` (target di luar jangkauan) → `MENYERANG` (dalam jangkauan, menembak tiap `jedaTembak`).
- Target padam/lumpuh → lokasi target menjadi pos jaga baru (`jagaDi`), tidak pulang.
- `setTarget()` dipanggil saat klik pemain; `lanjutKe()` untuk sasaran lanjutan otomatis, dibatasi `MAKS_LANJUT = 3` agar Pemadam tidak terjebak memadamkan api tanpa akhir.
- `pilihTitikPatroli()`: titik acak merata dalam lingkaran (`sqrt(random) × radius` agar tidak menumpuk di tengah).
- Tembakan pertama ke target baru menunggu satu jeda (`sudahSampaiTarget`).
- Method abstract / bisa di-override (**polymorphism**, Presenter tidak perlu `instanceof`):
  - `tembak()`, `airKe(sasaran)` — cara dan kekuatan menembak per jenis.
  - `lebihSuka(sasaran)` — sasaran favorit (dipakai untuk lanjutan dan kunci tugas).
  - `bisaMenangani(sasaran)`, `bisaMemperbaiki()`.
- `perkiraanWaktuSelesai(sasaran, sisaAir)` = waktu jalan + jumlah tembakan × jeda. Dipakai Presenter untuk menafsirkan "warrior terdekat" sebagai **tercepat selesai**.
- Override `terimaKerusakan`: HP 0 → langsung nonaktif (warrior tidak punya fase lumpuh).

#### `Pemadam.java`
- Cepat (90 px/s), HP 3, jangkauan 80, jeda 0,5 s. Air ke api = 2 → api HP 8 padam dalam 2,0 s.
- `tembak()`: tembakan dibuat tepat di posisi target (selang = air langsung sampai), tetap lewat `Tembakan` agar skor dihitung Presenter.
- `bisaMenangani`: menolak `Destroyer`. `lebihSuka`: `Api` dan `Pohon`.

#### `PenjagaHutan.java`
- Lambat (80 px/s), HP 8, jangkauan 90, jeda 0,7 s. Air ke destroyer = 2, ke bunker = 1 poin perbaikan.
- `tembak()`: butiran air terbang dari posisi warrior.
- `bisaMenangani`: hanya `Destroyer` dan `Bunker`. `lebihSuka`: `Destroyer`. `bisaMemperbaiki()` = `true`.

### 3.6 Bantuan udara (manfaat Pangkat)

#### `BantuanUdara.java` (abstract, extends Unit)
- Sengaja **bukan** turunan `EcoWarrior`: tidak masuk daftar warrior → tidak dipilih klik target dan tidak diserang destroyer.
- Menyimpan pangkalan (`asalX/Y`), tujuan (`arahkanKe`), `radiusSiram`, `airPerSiram`, `lamaPendinginan`.
- `perbarui(dt)` abstract: mengembalikan `true` jika frame ini menjatuhkan air. Efek siraman dihitung Presenter (`siramArea`).
- `bisaDitarget()` override = `false`.

#### `Helikopter.java`
- Tiga tahap: terbang ke tujuan → melayang dan menyiram 5 kali tiap 1 s (radius 150, air 4) → pulang lalu nonaktif. Pendinginan 45 s.

#### `Pesawat.java`
- Terbang lurus dari pangkalan melewati titik klik sampai 300 px sesudahnya, menyiram tiap 0,1 s sepanjang lintasan (radius 60, air 8). Pendinginan 60 s.
- `hitungLintasan()` menghitung vektor arah sekali; klik tepat di pangkalan → terbang ke kiri.

#### `KartuBantuan.java`
- Satu kartu = satu jenis bantuan dengan status dan pendinginan sendiri (Helikopter & Pesawat bisa bersamaan).
- Transisi FSM `StatusBantuan`: `pilih()` (SIAP ⇄ MEMBIDIK), `batalBidik()`, `berangkatkan(x, y)` (→ BERTUGAS), `perbarui(dt)` (misi selesai → PENDINGINAN → SIAP).
- `siapkan()` membuat objek bantuan **baru** tiap misi, jadi tidak perlu method reset.

### 3.7 Enum (status, jenis, pangkat)

| File | Isi | Konsep |
|---|---|---|
| `StatusPohon` | SEHAT, TERBAKAR, HANGUS, TUNAS | state pohon |
| `StatusDestroyer` | MENCARI_POHON, BERJALAN, MEMBAKAR, MENYERANG_BUNKER, MENYERANG_WARRIOR, LUMPUH | state FSM |
| `StatusWarrior` | PATROLI, BERGERAK, MENYERANG | state FSM |
| `StatusBantuan` | TERKUNCI, SIAP, MEMBIDIK, BERTUGAS, PENDINGINAN | state kartu |
| `JenisDestroyer` | SPESIAL, PENEMBAK, PENYEMBUR + `buat(...)` | **factory** lewat badan konstanta enum |
| `JenisWarrior` | PEMADAM (bobot 4), PENJAGA_HUTAN (bobot 3) + `buat(...)` | factory + bobot kantong acak |
| `JenisBantuan` | HELIKOPTER ('h', Komandan), PESAWAT ('p', Legenda) + `buat`, `terbukaUntuk` | factory + syarat pangkat |
| `Pangkat` | RELAWAN 0, RANGER_SENIOR 1500, KOMANDAN_HUTAN 3000, LEGENDA_HUTAN 5000 | bonus bertumpuk |

Kenapa `enum`, bukan `int`/`String`: nilainya dicek compiler, bisa dipakai di `switch`, dan bisa membawa data + method.
Pola "factory di enum" (`jenis.buat(...)`) membuat Presenter tidak perlu `switch` per jenis; jenis baru cukup satu konstanta baru.

`Pangkat.dari(total)` memilih pangkat tertinggi yang syaratnya terpenuhi (bergantung pada urutan deklarasi);
`berikutnya()` untuk bar progres di HUD. Bonus: +1 warrior di wave 1 (≥ Ranger senior), HP bunker +20% (≥ Komandan).

### 3.8 Data dan pengatur

#### `DataAchievement.java`
- DTO satu baris `tachievement` (username, destroyer, fire, achievement). Semua field `final` karena hanya dibaca menu.

#### `DataPermainan.java`
- Skor satu sesi: jumlah destroyer dilumpuhkan, api dipadamkan, nomor wave, persentase hutan terbakar.
- `hitungAchievement()` = `destroyer × 10 + fire × 5`.
- Menyimpan `achievementTotal` dari DB saat mulai → `getPangkat()`; daftar `KartuBantuan`; jenis warrior berikutnya.

#### `JadwalSpawn.java`
- Hitung mundur "berapa unit lagi, kapan berikutnya". `perbarui(dt, jeda)` mengembalikan `true` saat satu unit harus keluar.
- Dipakai dua kali di `Wave` (destroyer & warrior) → **komposisi**, logikanya ditulis sekali.

#### `KantongAcak.java` (generic `<T>`)
- **Shuffle bag**: isi = salinan cetakan yang diacak; `ambil()` mengeluarkan satu per satu; habis → diisi ulang.
- Komposisi tiap putaran selalu sama dengan cetakan (adil), hanya urutan yang acak (tidak bisa dihafal).
- Generic karena dipakai untuk tiga hal: `JenisDestroyer`, `JenisWarrior`, nomor sektor (`Integer`).
- `jaminDiAwal(nilai, n)`: menjamin `nilai` muncul di `n` ambil berikutnya dengan menukar posisi (dipakai untuk menjamin Penjaga Hutan di 3 warrior pertama).

#### `Wave.java`
- Kesulitan linear berbatas: `min(awal + (wave−1) × naik, batas)` atau `max(...)` untuk parameter yang turun. Tabel lengkap ada di komentar kelas.
- Memegang dua `JadwalSpawn` dan kantong jenis destroyer per wave.
- `isiKantongDestroyer()`: kuota = jumlah × peluang dibulatkan ke bawah; pecahan dibawa ke wave berikutnya (`+ 1e-9` mencegah galat pembulatan double).
- `waktunyaWarrior(dt, petaKosong)`: wave 1 warrior menunggu destroyer pertama keluar; jika peta kosong dan jatah habis, bunker mengirim satu warrior cadangan (mencegah permainan buntu).
- Jeda 5 s antar-wave hanya menahan destroyer; warrior tetap keluar.

---

## 4. Presenter — `presenter/`

### `KontrakMenuPresenter.java` (interface)
- `muatData()`, `playDiklik(username)`, `quitDiklik()` — aksi yang diteruskan `PanelMenu`.

### `MenuPresenterImpl.java`
- Berjalan di EDT (dipanggil event tombol); query kecil sehingga tidak perlu thread terpisah.
- `muatData()`: `tabel.ambilSemua()` → `view.tampilkanData(...)`; DB gagal → `view.tampilkanPesan(...)`, program tetap jalan.
- `playDiklik()`: `trim`, validasi kosong dan maksimal 50 karakter (sama dengan `VARCHAR(50)`), `daftarkanJikaBelum`, lalu `view.bukaLayarGame(nama)`.
- `quitDiklik()`: `System.exit(0)`.

### `KontrakGamePresenter.java` (interface)
- Konstanta bersama View–Presenter: `LEBAR_PETA` 1280, `TINGGI_PETA` 720, `SKALA_TAMPIL` 2, `BATAS_HUTAN_TERBAKAR` 1, `HUD_BAWAH_X/Y`, `TOMBOL_JEDA` (Esc = char 27).
- Method: `mulai(username)`, `mouseDiklik(x, y)`, `tombolDitekan(char)`.
- Input dikirim sebagai `char`, bukan `KeyEvent`, agar Presenter bebas AWT.

### `GamePresenterImpl.java` — inti permainan
`implements KontrakGamePresenter, Runnable`.

**`mulai(username)`**
1. Ambil achievement total dari DB (gagal → 0, main sebagai Relawan).
2. Kosongkan semua list, buat kantong warrior (4 Pemadam + 3 Penjaga, jamin Penjaga di 3 pertama) dan kantong sektor (8 sektor).
3. Buat `DataPermainan`, `Wave` (bonus pangkat), dua bunker (HP bunker warrior + bonus pangkat), kartu bantuan.
4. `sebarPohon()`, lalu buat dan `start()` **Thread baru** (objek Thread tidak bisa di-start dua kali).

**`sebarPohon()`** — *jittered grid*: area hutan dibagi 12 × 6 sel, satu calon pohon per sel digeser acak.
Sel dibuang jika dekat bunker, tertutup HUD bawah, atau jatuh di tanah (`PETA_TANAH`, salinan tile jalan dari
`latar_peta.png`). Lalu diambil acak 40 pohon. Hasil: kepadatan rata tetapi letak berbeda tiap main.

**`run()`** — game loop:
```
while (berjalan):
    dt = waktu sejak frame lalu (dibatasi 0,1 s)
    synchronized (kunci):
        if (!dijeda) perbarui(dt)
        salinan = salinObjek()
    view.gambar(salinan, data)      ← di luar kunci
    Thread.sleep(16)                 ← ±60 FPS
akumulasi skor ke DB → view.tampilkanRingkasan(...)
```
- `dt` membuat gerak bergantung waktu, bukan FPS. Saat jeda `waktuLalu` tetap maju, jadi tidak ada lonjakan `dt`.
- Satu-satunya titik akhir permainan (kalah maupun Space) → penyimpanan DB pasti terjadi sekali.

**`perbarui(dt)`** — urutan per frame:
1. Wave: spawn destroyer / naik wave; spawn warrior (maks 12 di peta).
2. Destroyer: penembak mengincar warrior dekat; yang `MENCARI_POHON` diberi pohon sehat terdekat dari titik wilayahnya (tak ada pohon → penembak menyerang bunker); `perbarui` → nyalakan api; ambil bola api.
3. Warrior: lanjutan otomatis ke sasaran favorit dekat; lepas tugas perbaikan bila bunker penuh; jauhkan pos jaga dari zona larangan bunker destroyer; `perbarui` → tembakan.
4. `pisahkanUnit()`: unit bertumpuk didorong menjauh sepanjang garis antar-pusat.
5. Bantuan udara dan kartunya.
6. Tembakan: bola api → lukai warrior / bunker / pohon; air → `kenakanAir`.
7. Api: hanguskan atau menyebar (api baru dikumpulkan dulu, ditambah setelah loop → hindari `ConcurrentModificationException`). Tunas tumbuh.
8. `removeIf(!aktif)` untuk semua list.
9. `cekGameOver()`: bunker hancur atau semua pohon tidak sehat.

**Skor dan efek air**
- `beriAir(sasaran, air)`: satu titik untuk semua sumber air (warrior, bom air, bantuan udara) → skor konsisten. Api padam → `tambahFire`, destroyer lumpuh → `tambahDestroyer`, pohon → siram (tanpa skor), bunker → perbaiki (tanpa skor).
- `siramArea(pusat, radius, air)`: semua api & destroyer dalam radius.

**Input**
- `mouseDiklik(x, y)` (di dalam `synchronized`):
  1. Ada kartu membidik → klik = titik siram, bantuan diberangkatkan.
  2. Cari target dengan prioritas: api → destroyer → pohon hangus → bunker rusak. Hit test memakai jari-jari tampil (`radius × SKALA_TAMPIL`), jadi yang terlihat = yang bisa diklik.
  3. `cariWarriorTercepat(target)` → `setTarget`; tak ada → suara `KLIK_GAGAL`.
- `cariWarriorTercepat`: memilih warrior dengan `perkiraanWaktuSelesai` terkecil, melewati warrior yang sudah memegang target itu (klik ulang = bala bantuan), yang tidak `bisaMenangani`, api/pohon yang sudah dipegang spesialis lain, dan yang `terkunciPadaTugas`. Untuk destroyer ada dua lintasan: Penjaga yang tidak sedang berburu didahulukan ("jalan tengah").
- `terkunciPadaTugas(w, klik)`: spesialis yang memegang sasaran favoritnya tidak dialihkan; pengecualian Penjaga boleh pindah antar-destroyer.
- `cariWarriorTerdekat`: jarak harfiah, dipakai destroyer untuk mengincar warrior.
- `tombolDitekan(char)`: Space → `berjalan = false`; Esc → toggle `dijeda`; 'h'/'p' → pilih kartu (hanya satu kartu membidik).

**Spawn**
- `spawnDestroyer()`: jenis dari kantong wave → `jenis.buat(...)`, kebal 2 s, titik wilayah dari sektor kantong acak (*stratified sampling*).
- `spawnWarrior()`: titik acak di kiri Bunker Eco Warrior, jenis dari kantong, bonus HP wave, `kirimKePosJaga` (dekat pohon sehat di 2/3 kanan peta, berjarak ≥ 60 px dari pos lain).

---

## 5. View — `view/`

### `KontrakMenuView.java` (interface)
- `tampilkanData(list)`, `tampilkanPesan(pesan)` (dialog), `tampilkanPeringatan(pesan)` (teks merah di menu), `bukaLayarGame(username)`.

### `KontrakGameView.java` (interface)
- `gambar(salinanObjek, data)`, `tampilkanRingkasan(alasan, data, tersimpan)`, `tampilkanJeda(boolean)`, `mainkanEfek(JenisSuara)`.
- Semua dipanggil dari thread game; `repaint()` aman dari thread mana pun.

### `JendelaUtama.java` (extends JFrame)
- Satu-satunya JFrame. `PanelMenu` dan `PanelGame` adalah dua kartu **CardLayout**; pindah layar = `tataKartu.show(...)`.
- Wadah selalu 16:9 di tengah, sisa layar pita hitam (`aturUkuranWadah`).
- **F11** = fullscreen (key binding di root pane; `dispose()` dulu karena `setUndecorated` hanya boleh saat jendela tidak displayable).
- Membuat satu `PemutarSuara` untuk kedua layar. `tampilkanMenu()` memuat ulang tabel + musik menu; `tampilkanGame()` musik game + `panelGame.mulai()`.

### `PanelMenu.java` (extends JPanel implements KontrakMenuView)
- Pasif: membuat `MenuPresenterImpl(this)` dan meneruskan klik Play/Quit ke Presenter.
- Isi: judul (sprite), isian username + label peringatan, tabel `JTable` di `JScrollPane` (kolom Username, Achievement, Destroyer, Fire), kartu tengah tabel ⇄ `PanelOpsi`, tombol Play/Option/Quit bersprite (`pasangGambarTombol`, ikon diperbesar `SCALE_REPLICATE` agar pixel art tidak buram).
- `hiasTabel()`: bingkai kayu, header emas, baris zebra, scrollbar digambar sendiri (`BasicScrollBarUI`).
- **Latar bergerak**: `javax.swing.Timer` 33 ms hanya memanggil `repaint()`. Posisi unit dan frame api dihitung dari jam di `paintComponent`, jadi Timer tidak menyimpan state. Skala "cover" + cache latar (`PanelGame.gambarLatarTerskala`).
- Helper static `muatFont()` dipakai ulang oleh `PanelGame`.

### `PanelOpsi.java` (extends JPanel)
- Layar Option: papan kayu, slider Musik dan Efek (`BasicSliderUI` digambar sendiri), tombol Back.
- Slider langsung mengatur `PemutarSuara` (pengecualian MVP yang disengaja: volume murni keluaran View, tanpa data Model).
- Tombol Back memanggil `Runnable saatKembali` milik `PanelMenu` (pindah kartu urusan pemilik kartu).

### `PanelGame.java` (extends JPanel implements KontrakGameView)
Hanya menggambar dan meneruskan input.

**Input**
- `MouseListener.mousePressed` (bukan `mouseClicked`, yang gagal jika kursor bergeser sedikit): koordinat layar dibagi `skala()` → koordinat peta. Urutan: layar Game Over → menu jeda → klik kartu → `presenter.mouseDiklik`.
- `mouseMoved` untuk bidikan bantuan yang mengikuti kursor.
- **Key Bindings** `WHEN_IN_FOCUSED_WINDOW` (Space, Esc, H, P) — tetap jalan walau panel tidak memegang fokus, beda dengan `KeyListener`.

**Aset**
- Sprite `static final`, dibaca sekali saat kelas dimuat (`muatGambar`, `muatFrame`, `muatAnimasiJalan`). File hilang → `null` dan dilewati, game tetap jalan.
- `siluetMerah()`: salinan sprite bunker berwarna merah (`AlphaComposite.SrcAtop`) untuk kilatan saat kena tembak.

**Menggambar (`paintComponent`)**
1. `g2.scale(skala)` → semua koordinat memakai ukuran peta 1280 × 720.
2. Latar lewat cache (`gambarLatarTerskala`): diperbesar sekali per ukuran panel, tiap frame hanya disalin (paint 5,1 → ±3,4 ms).
3. `gambarObjek` untuk tiap objek, urutan list = urutan gambar. Jenis dibedakan `instanceof` + pattern matching **di View**, bukan method `gambar()` di entity, agar Model bebas Swing.
4. Penanda target (crosshair per jenis warrior + lencana bebas/total), riak klik, bingkai bahaya saat bunker diserang.
5. Bidikan bantuan, HUD (wave, destroyer, api, achievement + rank, status hutan/bunker), kartu bantuan.
6. Menu jeda paling akhir. Jika `selesai`, layar Game Over menggantikan HUD.

**Animasi**
- Unit: frame langkah dari `jarakTempuh` (ganti tiap 8 px), arah hadap ke sasaran atau arah gerak; sprite dicerminkan lewat `drawImage` 10 argumen (kotak tujuan ditulis kanan → kiri).
- Api, bunker, helikopter, pesawat: frame dipilih dari jam (`currentTimeMillis / ms_per_frame % jumlah`).
- Semburan/selang: partikel di sepanjang garis unit → sasaran, fasenya digeser jam sehingga tampak mengalir.
- Perisai kebal destroyer dari `getFraksiKebal()`.

**Method kontrak**
- `gambar()`: simpan salinan + `repaint()`.
- `tampilkanRingkasan()`: jingle Game Over, suara naik pangkat bila naik, `selesai = true`.
- `kembaliKeMenu()`: diabaikan 0,7 s pertama (klik/Space sisa permainan), lalu `jendela.tampilkanMenu()`.

### `JenisSuara.java` (enum)
- Satu konstanta = satu event bersuara (file WAV, jumlah salinan `Clip`, musik/efek). Presenter cukup menyebut event (`JenisSuara.API_PADAM`); file mana yang diputar urusan View.
- Salinan > 1 untuk event beruntun, karena satu `Clip` tidak bisa diputar tumpang-tindih dengan dirinya sendiri.

### `PemutarSuara.java`
- **Preload**: semua `Clip` dimuat sekali di konstruktor → memutar dari memori tidak menunda game loop.
- `mainkan(jenis)`: pool round-robin; `stop` → `setFramePosition(0)` → `start`.
- `putarMusik(jenis, ulang)`: satu musik aktif; `loop(LOOP_CONTINUOUSLY)` untuk musik, `start()` untuk jingle.
- Volume linear 0..1 diubah ke desibel `20 × log10(v)` (pendengaran logaritmik) lewat `FloatControl.MASTER_GAIN`.
- Method `synchronized` karena dipanggil dari thread game (efek) dan EDT (slider, tombol).
- File hilang / tanpa perangkat audio → dilewati, game tetap jalan.

---

## 6. Ringkasan Konsep OOP untuk Video

| Konsep | Contoh di kode |
|---|---|
| Kelas abstrak | `ObjekGame`, `Unit`, `Destroyer`, `EcoWarrior`, `BantuanUdara` |
| Inheritance | `Pemadam extends EcoWarrior extends Unit extends ObjekGame` |
| Polymorphism / dynamic binding | `tembak()`, `bakar()`, `bisaDitarget()`, `lebihSuka()`, `bisaMenangani()`, `BantuanUdara.perbarui()` |
| Enkapsulasi | atribut `private/protected`, status pohon hanya lewat method |
| Interface | `KontrakMenuView`, `KontrakGameView`, `KontrakMenuPresenter`, `KontrakGamePresenter`, `Runnable` |
| Overloading | dua konstruktor `Tembakan`, dua `jarakKe` |
| Komposisi | `Wave` punya dua `JadwalSpawn`; `KartuBantuan` punya `BantuanUdara` |
| Generic | `KantongAcak<T>` |
| Enum + factory | `JenisWarrior.buat`, `JenisDestroyer.buat`, `JenisBantuan.buat` |
| Finite state machine | `StatusDestroyer`, `StatusWarrior`, `StatusBantuan`, `StatusPohon` |
| Thread & sinkronisasi | `Runnable` game loop, `synchronized (kunci)`, `volatile` |
