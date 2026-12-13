# Tahap 1 — Rancangan Kelas & Kontrak View–Presenter (Eco Warrior)

> **Status:** draf rancangan untuk direview Dani. Kerangka 31 file sudah ada di `src/` (lolos `javac`):
> deklarasi kelas, atribut, konstruktor, getter, dan isi trivial sudah terisi; logika inti masih
> `// TODO Tahap N` yang melempar `UnsupportedOperationException` sampai diisi.
> Bagian §9 berisi keputusan yang **belum diambil** — wajib kamu putuskan sendiri.

---

## 0. Prinsip pembagian tanggung jawab

| Lapisan | Boleh berisi | Tidak boleh berisi | Alasan teknis |
|---|---|---|---|
| `model/entity` | State objek + perilaku milik objek itu sendiri (bergerak, ganti status, terima kerusakan) | `import java.awt.*` / `javax.swing.*`, SQL | Model bebas dari GUI → bisa diuji tanpa jendela, tidak terikat ke Swing |
| `model/database` | Semua SQL & JDBC | Logika game, Swing | Satu-satunya titik akses DB → perubahan tabel hanya menyentuh satu tempat |
| `Kontrak*` (interface di `view/` & `presenter/`, mengikuti contoh MVP dosen) | Deklarasi method View & Presenter | Implementasi | View dan Presenter saling kenal lewat abstraksi → *loose coupling* |
| `presenter` | Game loop (Thread), koordinasi antar-objek (cari terdekat, tabrakan, spawn, wave, Game Over), terjemahan input | Menggambar, komponen Swing | Logika terpusat, View tetap "bodoh" (*passive view*) |
| `view` | JFrame/JPanel, menggambar, meneruskan input mentah | Aturan game, SQL | View bisa diganti tanpa menyentuh logika |

**Aturan praktis entity vs presenter:** jika sebuah perilaku hanya butuh data milik objek itu sendiri → method di entity
(enkapsulasi). Jika butuh melihat objek lain (pohon terdekat, warrior terdekat, tabrakan) → di Presenter.

---

## 1. Peta file (tanda = tahap mulai dibutuhkan)

```
src/
├── Main.java                         [T3]
├── model/
│   ├── database/
│   │   ├── KoneksiDB.java            [T3]
│   │   └── TabelAchievement.java     [T3]
│   └── entity/
│       ├── DataAchievement.java      [T3]
│       ├── DataPermainan.java        [T4]
│       ├── ObjekGame.java            [T5] abstract
│       ├── Unit.java                 [T5] abstract
│       ├── Destroyer.java            [T5]
│       ├── EcoWarrior.java           [T5] abstract
│       ├── Pemadam.java              [T5]
│       ├── (Helikopter.java)         [cadangan → docs/konsep-cadangan]
│       ├── (Pesawat.java)            [cadangan → docs/konsep-cadangan]
│       ├── PenjagaHutan.java         [T6]
│       ├── Pohon.java                [T5]
│       ├── Api.java                  [T5]
│       ├── Tembakan.java             [T5]
│       ├── Bunker.java               [T5]
│       ├── StatusWarrior.java        [T5] enum
│       ├── StatusDestroyer.java      [T5] enum
│       ├── StatusPohon.java          [T5] enum
│       ├── JenisWarrior.java         [T6] enum
│       └── Wave.java                 [T6]
├── presenter/
│   ├── KontrakMenuPresenter.java     [T3] interface
│   ├── KontrakGamePresenter.java     [T4] interface
│   ├── MenuPresenterImpl.java        [T3]
│   └── GamePresenterImpl.java        [T4] implements KontrakGamePresenter, Runnable
└── view/
    ├── KontrakMenuView.java          [T3] interface
    ├── KontrakGameView.java          [T4] interface
    ├── JendelaUtama.java             [T3] extends JFrame
    ├── PanelMenu.java                [T3] extends JPanel implements KontrakMenuView
    └── PanelGame.java                [T4] extends JPanel implements KontrakGameView
```
Total 31 file. Spesifikasi utama (T3–T5) cukup **26 file**.

---

## 2. `model/entity`

### 2.1 Hierarki pewarisan
```
ObjekGame (abstract)            ← posisi (x, y), radius, aktif
├── Pohon
├── Api
├── Tembakan
├── Bunker
└── Unit (abstract)             ← kecepatan, hp, gerak dengan vektor
    ├── Destroyer
    └── EcoWarrior (abstract)   ← target, jangkauan, tembak() abstrak
        ├── Pemadam
        ├── (Helikopter, cadangan)
        ├── (Pesawat, cadangan)
        └── PenjagaHutan
```
Kenapa dua tingkat abstrak: `ObjekGame` menghilangkan duplikasi posisi/jarak untuk **semua** objek;
`Unit` menghilangkan duplikasi gerak/HP untuk objek yang **bergerak**. Tidak ada objek "ObjekGame murni"
atau "Unit murni" di peta → `abstract` mencegah instansiasi yang tidak bermakna.

### 2.2 Rincian kelas

**ObjekGame** *(abstract)*
| Atribut | Method | Catatan |
|---|---|---|
| `x, y` (double), `radius` (double), `aktif` (boolean) | `jarakKe(ObjekGame lain)`, `jarakKe(x, y)` — Euclidean √(dx²+dy²) | Dipakai cari terdekat & tabrakan |
| | `mengenai(px, py)` — true jika jarak ≤ radius | Dipakai klik mouse (hit test) & tabrakan tembakan |
| | getter, `nonaktifkan()` | `aktif = false` = tandai untuk dihapus **setelah** iterasi list selesai (menghindari `ConcurrentModificationException`) |

**Unit** *(abstract, extends ObjekGame)*
| Atribut | Method | Catatan |
|---|---|---|
| `kecepatan` (piksel/detik), `hp`, `hpMaks` | `bergerakMenuju(tx, ty, dt)` → boolean "sudah sampai" | Vektor arah = (tx−x, ty−y) dinormalisasi × kecepatan × dt |
| | `terimaKerusakan(int)` | |

**Destroyer** *(extends Unit)*
| Atribut | Method | Catatan |
|---|---|---|
| `status` (StatusDestroyer), `targetPohon` (Pohon), `timerBakar`, `timerLumpuh` | `setTargetPohon(Pohon)`, `perbarui(dt)` → boolean "pembakaran selesai", `lumpuhkan()` | FSM: MENCARI_POHON → BERJALAN → MEMBAKAR → MENCARI_POHON; status apa pun → LUMPUH saat hp ≤ 0. Pohon target dicarikan Presenter |

**EcoWarrior** *(abstract, extends Unit)*
| Atribut | Method | Catatan |
|---|---|---|
| `status` (StatusWarrior), `target` (ObjekGame), `jangkauan`, `jedaTembak`, `timerTembak` | `setTarget(ObjekGame)`, `perbarui(dt)` → Tembakan baru atau null | FSM: PATROLI → BERGERAK (target di luar jangkauan) → MENYERANG (di dalam jangkauan) → PATROLI di lokasi tugas terakhir (semula DIAM di pos) |
| | **`tembak()` → Tembakan** *(abstract)* | **Polymorphism:** Presenter cukup memanggil `warrior.tembak()`; tiap subkelas menentukan sendiri jenis tembakannya |

**Pemadam / PenjagaHutan** *(extends EcoWarrior)* (Helikopter & Pesawat disimpan sebagai konsep di `docs/konsep-cadangan/`) — hanya konstruktor (mengisi statistik lewat `super(...)`) + override `tembak()`.
| Kelas | Ciri | Isi `tembak()` |
|---|---|---|
| Pemadam | cepat, jangkauan dekat | semprotan satu target |
| Helikopter | sedang | bom air, `radiusEfek` > 0 (area) |
| Pesawat | lambat menembak, jangkauan jauh | tembakan jauh, kerusakan besar |
| PenjagaHutan | HP besar | semprotan selang ke satu target (air langsung sampai) |

**JenisWarrior** *(enum)* — data jenis warrior: `bobot` (undian), `syaratAchievement`, method `buat(x, y)` → EcoWarrior baru.
Kenapa enum: data kartu terkumpul di satu tempat dan bertindak sebagai *factory*, sehingga Presenter tidak perlu `switch` per jenis.

**Pohon** *(extends ObjekGame)* — `status` (StatusPohon: SEHAT, TERBAKAR, HANGUS); `bakar()`, `padamkan()`, `hanguskan()`.

**Api** *(extends ObjekGame)*
| Atribut | Method | Catatan |
|---|---|---|
| `pohon` (yang dibakar), `hp`, `timerSebar`, `timerHangus` | `terimaAir(int)` → padam jika hp ≤ 0 | |
| | `perbarui(dt, jedaSebar)` → boolean "saatnya menyebar" | Penyebaran ke pohon tetangga dikerjakan Presenter (butuh daftar pohon lain) |

**Tembakan** *(extends ObjekGame)* — `vx, vy` (arah ternormalisasi), `kecepatan`, `kerusakan`, `radiusEfek` (0 = satu target), `target`; `perbarui(dt)` menggerakkan. Cek kena dikerjakan Presenter.
Satu kelas + atribut `radiusEfek` cukup; subkelas tembakan tidak perlu karena perbedaannya hanya angka, bukan perilaku.

**Bunker** *(extends ObjekGame)* — `hp`, `hpMaks`; `terimaKerusakan(int)`, `hancur()`. Satu kelas untuk dua bunker; perannya ditentukan posisi & cara Presenter memakainya.

**StatusWarrior / StatusDestroyer / StatusPohon** *(enum)* — nilai FSM. Kenapa enum, bukan `int`/`String`: nilai terbatas & dicek compiler, bisa dipakai di `switch`.

**DataPermainan** — skor sesi berjalan: `jumlahDestroyer`, `jumlahFire`, `nomorWave`, `achievementTotal`, `jenisBerikutnya`;
`tambahDestroyer()`, `tambahFire()`, `hitungAchievement()` = destroyer×10 + fire×5 (wave×20 dihapus 28 Nov, lihat CLAUDE.md §5).

**Wave** — `nomor`, `sisaSpawn`, `timerSpawn`, `timerJeda`; method parameter per wave (jumlah, jeda spawn, kecepatan, HP, peluang spesial, jeda sebar api).
⚠ **Koreksi rumus CLAUDE.md:** untuk parameter yang **naik** pakai `min(awal + (w−1)×naik, batas)`; untuk yang **turun**
(jeda spawn, jeda api menyebar) harus `max(awal − (w−1)×turun, batas)` — kalau tetap `min`, nilainya langsung jatuh ke batas bawah.

**DataAchievement** — satu baris tabel `tachievement`: `username`, `destroyer`, `fire`, `achievement` + getter. Objek pembawa data (DTO) dari DB ke View.

---

## 3. `model/database`

**KoneksiDB** — konstanta `URL` (`jdbc:mysql://localhost:3306/db_ecowarrior`), `USER` (`root`), `PASSWORD` (kosong); `getKoneksi()` → `Connection`.
Koneksi dibuka per operasi dan ditutup dengan *try-with-resources*: paling sederhana dan tidak bocor. DB hanya diakses di menu & akhir game, jadi biaya buka koneksi tidak berarti.

**TabelAchievement**
| Method | SQL (logika) | Dipanggil saat |
|---|---|---|
| `ambilSemua()` → List&lt;DataAchievement&gt; | SELECT semua baris, urut achievement menurun | Menu tampil |
| `daftarkanJikaBelum(username)` | Sisipkan baris baru; abaikan jika username sudah ada | Play diklik |
| `ambilAchievement(username)` → int | SELECT achievement milik username | Awal game (syarat buka kartu) [T6] |
| `akumulasi(username, destroyer, fire, achievement)` | UPDATE: tiap kolom = nilai lama + nilai sesi | Game selesai (Space / Game Over) |

Semua memakai `PreparedStatement` (username adalah input pengguna → cegah SQL injection).
Method melempar `SQLException` ke atas; Presenter yang menangkap lalu menyuruh View menampilkan pesan → View tidak tahu soal SQL.

---

## 4. Interface kontrak (`view/Kontrak*View`, `presenter/Kontrak*Presenter`)

Mengikuti contoh MVP dosen: interface View berada di package `view`, interface Presenter di package `presenter`,
keduanya berawalan **Kontrak**. Setiap file juga diawali header komentar gaya dosen (Filename, Programmer, Date, Email, Deskripsi).

**KontrakMenuView** *(Presenter → View)*
| Method | Fungsi |
|---|---|
| `tampilkanData(List<DataAchievement>)` | Isi JTable |
| `tampilkanPesan(String)` | Username kosong, DB gagal, dll. |
| `bukaLayarGame(String username)` | Minta jendela pindah ke layar game |

**KontrakMenuPresenter** *(View → Presenter)*
| Method | Fungsi |
|---|---|
| `muatData()` | Saat menu tampil (awal program & setelah game selesai) |
| `playDiklik(String username)` | Validasi → simpan username → buka game |
| `quitDiklik()` | Keluar program |

**KontrakGameView** *(Presenter → View)*
| Method | Fungsi |
|---|---|
| `gambar(List<ObjekGame> salinan, DataPermainan data)` | Kirim salinan objek + HUD, lalu `repaint()` |
| `tampilkanGameOver(String alasan, int achievement)` | Info akhir permainan |
| `kembaliKeMenu()` | Pindah ke layar menu |

**KontrakGamePresenter** *(View → Presenter)*
| Method | Fungsi |
|---|---|
| `mulai(String username)` | Siapkan peta, mulai Thread |
| `mouseDiklik(int x, int y)` | Pilih target → warrior terdekat |
| `tombolDitekan(char tombol)` | `' '` = berhenti. Bertipe char agar Presenter tidak meng-import `KeyEvent` (AWT) |

`KontrakGamePresenter` juga memuat konstanta `LEBAR_PETA` dan `TINGGI_PETA` (1280 × 720, 16:9) sebagai ukuran peta yang disepakati View dan Presenter.

### ⚠ Aturan thread pada kontrak (penting untuk penjelasan video)
- Method **KontrakGameView** dipanggil dari **thread game**, bukan EDT → implementasinya membungkus operasi Swing dengan
  `SwingUtilities.invokeLater(...)` (`repaint()` sendiri aman dipanggil dari thread mana pun).
- Method **KontrakGamePresenter** dipanggil dari **EDT** (event mouse/keyboard) sementara thread game mengubah list yang sama →
  akses ke state game dilindungi `synchronized` pada satu objek kunci.
- View menerima **salinan** list (`new ArrayList<>(...)`) agar `paintComponent` di EDT tidak mengiterasi list yang sedang diubah thread game.

---

## 5. `presenter`

**MenuPresenterImpl** *(implements KontrakMenuPresenter)* — memegang `KontrakMenuView` & `TabelAchievement`.
`playDiklik`: trim username → tolak jika kosong atau > 50 karakter (sesuai `VARCHAR(50)`) → `daftarkanJikaBelum` → `view.bukaLayarGame`.

**GamePresenterImpl** *(implements KontrakGamePresenter, Runnable)*
- Atribut: `KontrakGameView view`, `Thread thread`, `volatile boolean berjalan`, `Object kunci`, list pohon/api/destroyer/warrior/tembakan,
  `Bunker bunkerDestroyer`, `Bunker bunkerWarrior`, `DataPermainan data`, `Wave wave`, `String username`, `TabelAchievement tabel`.
  `volatile` pada `berjalan`: perubahan dari EDT (tombol Space) langsung terlihat oleh thread game.
- `run()` — alur:
  1. Catat waktu awal (`System.nanoTime()`).
  2. Selama `berjalan`: hitung `dt` (detik sejak frame lalu) → dalam `synchronized(kunci)`: `perbarui(dt)` + buat salinan objek → `view.gambar(...)` → `Thread.sleep(±16 ms)` (≈60 FPS).
  3. Setelah loop berhenti (Space **atau** Game Over): `tabel.akumulasi(...)` **sekali di satu tempat** → `view.kembaliKeMenu()`.
  Kenapa pakai `dt`: kecepatan dalam piksel/detik, sehingga gerak tetap sama walau FPS naik-turun.
- `perbarui(dt)` memanggil helper privat berurutan: spawn destroyer & warrior (wave) → perbarui destroyer (cari pohon terdekat) →
  perbarui warrior (tembak jika MENYERANG) → perbarui tembakan + cek kena → api menyebar/menghanguskan → hapus objek tidak aktif → cek Game Over.
- `mouseDiklik(x, y)`: cari api/destroyer yang `mengenai(x, y)` → cari warrior dengan `jarakKe` terkecil → `setTarget`.
- `tombolDitekan(k)`: Space → `berjalan = false`. Warrior tidak di-deploy lewat keyboard, tetapi di-spawn otomatis (lihat §9 tambahan).

Jika kelas ini terlalu panjang nanti, helper bisa dipecah ke kelas lain di `presenter/` — tidak perlu sekarang.

---

## 6. `view`

**JendelaUtama** *(extends JFrame)* — memakai `CardLayout` berisi PanelMenu & PanelGame. Method `tampilkanMenu()`, `tampilkanGame(username)`.
Setiap panel membuat presenter-nya sendiri (`new MenuPresenterImpl(this)`), sehingga tidak perlu setter untuk menghubungkan keduanya.

**PanelMenu** *(extends JPanel implements KontrakMenuView)* — `JTextField` username, `JTable` di dalam `JScrollPane` (syarat scroll),
tombol Play & Quit; `ActionListener` hanya meneruskan ke presenter.

**PanelGame** *(extends JPanel implements KontrakGameView)*
- `MouseListener` → `presenter.mouseDiklik`; Key Bindings / `KeyListener` → `presenter.tombolDitekan`
  (jika KeyListener: panggil `requestFocusInWindow()` saat panel tampil, karena KeyListener hanya menerima event saat fokus).
- `paintComponent`: latar → bunker → pohon → api → unit → tembakan → HUD kiri atas (achievement, destroyer, fire).
- Jenis objek dibedakan dengan `instanceof` di View. *Trade-off:* method polimorfik `gambar(Graphics)` di entity lebih "OOP",
  tetapi menarik Swing ke Model dan melanggar pemisahan MVP — maka dipilih `instanceof` di View.

---

## 7. `Main`
`main()` → `SwingUtilities.invokeLater(() -> new JendelaUtama().setVisible(true))` (GUI Swing wajib dibuat di EDT).
Janji ditulis sebagai komentar di file ini.

---

## 8. Alur utama (untuk dijelaskan di video)
1. **Start:** Main → JendelaUtama → PanelMenu → `MenuPresenterImpl.muatData()` → `TabelAchievement.ambilSemua()` → `view.tampilkanData()`.
2. **Play:** PanelMenu → `playDiklik(username)` → `daftarkanJikaBelum` → `bukaLayarGame` → JendelaUtama ganti kartu → `GamePresenterImpl.mulai()` → `new Thread(this).start()`.
3. **Main game:** thread game: perbarui → salin → `view.gambar()` → `repaint()` → EDT menjalankan `paintComponent`.
4. **Klik:** EDT → `mouseDiklik` → target → warrior terdekat → (frame berikutnya) warrior bergerak & menembak.
5. **Selesai:** Space / Game Over → `berjalan = false` → loop keluar → `akumulasi` → `kembaliKeMenu` → `muatData` (tabel ter-update).

---

## 9. Keputusan yang HARUS kamu ambil (belum ada di rancangan)
1. **Apa yang mengurangi HP Bunker Eco Warrior?** Syarat Game Over bergantung pada ini (mis. destroyer yang sampai ke bunker menyerangnya, atau api di dekat bunker).
2. **Destroyer LUMPUH:** langsung hilang, atau diam N detik lalu pulih? Kapan dihitung ke kolom `destroyer`?
3. **Api tak dipadamkan:** setelah berapa detik pohon HANGUS? Apakah pohon HANGUS dihitung dalam syarat "hutan terbakar > 60%"?
4. **Ukuran peta:** selebar jendela (lebih sederhana) atau lebih besar dengan kamera geser?
5. **Klik di area kosong:** diabaikan, atau warrior terdekat berjalan ke titik itu?
6. **"Warrior terdekat":** dari semua warrior, atau hanya yang sedang DIAM?
7. **Batas:** energi maksimal, jumlah warrior maksimal di peta.

Tuliskan jawabanmu sebagai daftar **asumsi** — nanti juga dibacakan di video.

### Jawaban (28 Nov 2026) — sudah diterapkan di kode
1. **Destroyer menyerang bunker**: destroyer *spesial* (ungu, peluang dari Wave) langsung ke Bunker Eco Warrior;
   destroyer biasa juga ke bunker bila tidak ada pohon sehat. 1 kerusakan/detik, HP bunker 20.
2. **LUMPUH**: diam 1 detik (abu-abu) lalu hilang; skor destroyer +1 saat lumpuh.
3. Api dibiarkan **12 detik** (semula 15) → pohon HANGUS. TERBAKAR + HANGUS dihitung "hutan terbakar".
4. Peta selebar jendela (1280×720, diskalakan), tanpa kamera.
5. Klik area kosong **diabaikan**.
6. ~~Warrior terdekat dipilih dari yang **tanpa target**; jika semua sibuk, dari semua warrior.~~
   **Direvisi 2 Des:** warrior terdekat **harfiah** dari semua warrior, sibuk atau tidak (sesuai soal). Aturan lama membuat
   Penjaga Hutan yang sedang memadamkan api / menyiram pohon tidak bisa dialihkan ke destroyer di sebelahnya.
7. Warrior maks 12 di peta (energi air sudah dihapus, lihat tambahan di bawah).
- Tambahan (sesuai soal hlm. 7, "Eco Warrior di-generate otomatis"): tidak ada deploy tombol 1–4. Bunker otomatis
  mengeluarkan warrior **mengikuti wave seperti destroyer**: wave 1 = 3 warrior berjeda 2,5 s, tiap wave +1 (maks 13, semula 10) dan
  jeda -0,1 s (min 1,0 s). Jenis diundi berbobot (Pemadam 4, Penjaga Hutan 3), semua jenis tersedia sejak awal. Sisa jatah wave hangus saat wave berganti; jadwal tertahan selama peta penuh (12). Tanpa energi air.
  Cadangan: jika jatah wave sudah habis dan **tidak ada warrior di peta**, bunker tetap mengirim satu warrior (jeda biasa),
  agar permainan tidak buntu (tanpa warrior, destroyer tak bisa dilumpuhkan sehingga wave tidak pernah berganti).
- Tambahan: achievement wave = wave yang **selesai** × 20 (Play lalu langsung Space tidak dapat poin).
- Tambahan: target padam/lumpuh (saat menyerang maupun masih di perjalanan) → warrior **tidak pulang ke pos lama**:
  lokasi pohon / destroyer itu menjadi pos jaga baru. Jika sudah dalam 70 px, langsung berpatroli di sekitarnya; jika
  masih jauh, berjalan ke sana dulu (kecepatan penuh) lalu berpatroli. (Menggantikan "kembali ke pos jaga" sebelumnya.)
- **Bagian "membantu teman" DIHAPUS 28 Nov** (lanjut ke sasaran dekat tetap ada) — catatan lama: saat tugas selesai, warrior lebih dulu **membantu teman yang sedang diserang** (menyerang destroyer terdekat
  yang sedang menyembur/menembak warrior, tanpa batas jarak). Jika tidak ada, baru mencari sasaran dekat (di bawah); jika
  tidak ada juga, berpatroli di lokasi tugas itu. Selama berjalan ke pos (baru keluar dari bunker, atau menuju lokasi
  tugas yang masih jauh), warrior tetap
  mengecek tiap frame dan berbelok jika ada teman yang diserang (tanpa batas jarak). Warrior yang berpatroli ikut
  menolong jika penyerangnya dalam 300 px (`RADIUS_JAGA`), termasuk korban yang membalas penyerangnya sendiri; lebih
  jauh dari itu tetap berjaga, agar tidak semua penjaga di peta meninggalkan pos sekaligus. Api tetap hanya lewat klik.
- Tambahan: sebelum berpatroli, warrior mencari api/destroyer terdekat dalam (jangkauan + 100 px) dari posisinya;
  jika ada, langsung diserang (Pemadam 180 px, Penjaga Hutan 190 px). Hanya setelah tugas dari klik, jadi warrior di pos
  tetap tidak menyerang otomatis.
- Tambahan: Pemadam menembakkan butiran air; **Penjaga Hutan menyemprot lewat selang**: air langsung sampai (tanpa butiran
  melayang), pancaran biru digambar selama MENYERANG; jeda 0,7 s, jangkauan 90 px, 1 air per semprotan.
- Tambahan: warrior hanya **manusia** (Pemadam, Penjaga Hutan). Helikopter & Pesawat disimpan sebagai konsep di
  `docs/konsep-cadangan/` (di luar `src`, tidak dikompilasi). **Unlock Penjaga Hutan (achievement ≥ 500) dihapus 1 Des**:
  ia counter DestroyerPenembak yang sudah muncul di wave 1, jadi menguncinya membuat permainan pertama tidak adil.
  Level Pangkat Ranger ikut dihapus; `DataPermainan.jenisTerbuka()` dan syarat di `JenisWarrior` dibuang.
- Tambahan: warrior baru berjalan ke **pos jaga** acak (30 px dari pohon sehat di 2/3 peta kanan, minimal 60 px dari
  pos warrior lain), lalu berpatroli. Selama berjalan ke pos ia tetap dianggap bebas untuk klik target.
- Tambahan (anti spawn kill): (1) **zona larangan** 250 px di sekitar bunker destroyer: pos jaga warrior yang jatuh di
  dalamnya dipindah ke luar (250 + 70 px, searah dari bunker; ke arah tengah peta jika keluar peta). Klik pemain dan
  menolong teman tetap boleh masuk zona, tetapi warrior tidak menetap di sana. (2) destroyer **kebal 2 detik** setelah
  keluar dari bunker (tidak bisa diklik / disemprot), ditandai lingkaran putih. Alasan: uji bot menunjukkan 79% waktu
  warrior berkemah dekat bunker destroyer dan 81% destroyer lumpuh < 3 s setelah keluar.
- Tambahan: warrior tanpa target **berpatroli** (status PATROLI, menggantikan DIAM): berjalan setengah kecepatan ke titik
  acak dalam 70 px dari pos jaga, berhenti 1 detik, lalu ke titik acak berikutnya. Tetap dianggap bebas untuk klik.
- Tambahan: warrior dan destroyer tidak bisa saling menimpa. Tiap frame, pasangan yang bertumpuk didorong menjauh
  sampai tepat bersentuhan (pohon, api, bunker, dan tembakan tidak ikut).
- Tambahan: tembakan air **mengejar** target (bukan lurus) agar tidak meleset dari destroyer yang bergerak.
- Tambahan: destroyer biasa mengincar warrior dalam radius (jangkauan serang + 100 px), 1 kerusakan/detik; warrior tidak membalas otomatis
  dan langsung hilang saat HP 0. Destroyer spesial & yang menuju bunker tidak teralihkan.
- Tambahan: dua jenis destroyer. **Penyembur api** (bulat, `DestroyerJarakDekat`) menyembur dari 40 px (incar 140 px), semburan kerucut digambar View; **penembak** (belah ketupat) menembak
  bola api dari 120 px, mengincar warrior dalam 220 px. Peluang penembak 20% +5%/wave, maks 30%; spesial maks 30% (semula 40% & 60%: totalnya 100% sehingga sejak wave 6
  penyembur biasa hilang). Penyembur biasa selalu ≥ 40%. Spesial selalu jarak dekat.
- **DIHAPUS 28 Nov** (diganti `enum Pangkat`, lihat CLAUDE.md §5) — catatan lama: **upgrade warrior per sesi** (kelas `UpgradeWarrior`), karena HP destroyer naik per wave sedangkan air
  warrior tetap 1. Tiap **150 achievement sesi ini** = 1 level (maks 10); mulai Lv 0 setiap Play (bukan dari database).
  Air +1 tiap 4 level, jeda tembak −3%/level, HP +1 tiap 2 level, jangkauan +5 px/level (semula +1 air tiap 3 level
  & −4%: level 10 terlalu kuat). Saat level naik, semua warrior di peta ikut di-upgrade lewat
  `EcoWarrior.terapkanUpgrade()`, yang menghitung ulang dari statistik dasar (bonus tidak menumpuk); HP yang berkurang
  hanya bertambah sebesar kenaikan HP maks. Warrior baru langsung memakai level saat itu.
- Tambahan (keseimbangan, 28 Nov): wave awal dibuat lebih sulit (destroyer 5→6, jeda spawn 3→2,5 s, spesial 0→10%,
  api menyebar 8→6 s, hangus 15→12 s, warrior 4→3; paket 8/2 s/5 s terlalu sulit di uji bot). HUD menampilkan "Hutan terbakar x% / 60%" (oranye setelah 40%).
- Tambahan: jeda serang destroyer (ke warrior & bunker) ikut wave: 1,0 s, −0,05 s per wave, minimal 0,8 s (semula 0,5 s).
  Ditetapkan saat destroyer lahir, seperti kecepatan & HP. Lama membakar pohon tetap 2 s.
- Tambahan (keseimbangan, 1 Des): destroyer menguat di tiga sumbu yang saling mengali (jumlah × HP × kecepatan serang),
  warrior hanya di jumlah dan berhenti di wave 8 → kesulitan melonjak di wave 9–11 (rasio ancaman/warrior 18 → 42).
  Perbaikan: jeda serang destroyer min 0,8 s; jumlah warrior maks 13; warrior lahir dengan **HP +1 tiap 3 wave (maks +3)**
  lewat `Wave.bonusHpWarrior()` → `JenisWarrior.buat(x, y, bonusHp)`. Ini satu sistem dengan wave (bukan upgrade sesi
  yang dihapus 28 Nov). Wave 11: Pemadam HP 6 vs destroyer HP 8 → Pemadam menang tipis (4,0 s vs 4,8 s).
- Tambahan: destroyer **tidak menempel** ke pohon. Ia berhenti saat pohon masuk jangkauan senjatanya (penyembur 40 px,
  penembak 120 px), mengarah 2 detik, lalu: penyembur → pohon langsung menyala; penembak → bola api, pohon menyala saat kena.

---

## 10. Opsi lebih kecil
Jika waktu mepet: cukup satu jenis warrior (Pemadam) tanpa `JenisWarrior` dan `Wave` → 26 file sudah memenuhi spesifikasi utama.
