# Penjelasan 4 File Inti untuk Video

Versi ringkas dari `docs/penjelasan-kode.md`, khusus bagian "jelaskan alur framework & mekanisme animasi (thread)".
Urutan file mengikuti alur cerita: Presenter (otak + thread) → View (gambar + input) → Model (objek + OOP) → Database.
Tiap file berisi: **buka di baris mana**, **poin yang dijelaskan**, dan **pertanyaan yang mungkin muncul**.

Nomor baris sesuai kode per 18 Des 2026. Cek ulang jika kode diubah sebelum rekaman.

---

## Pembuka (tanpa membuka file, ±30 detik)

- Arsitektur **MVP**: View hanya menggambar dan menerima input, Presenter berisi logika dan game loop,
  Model berisi data objek dan akses database.
- View dan Presenter saling mengenal **lewat interface** (`KontrakGameView`, `KontrakGamePresenter`),
  bukan kelas konkret. Akibatnya Presenter tidak meng-import Swing, dan Model tidak tahu apa-apa soal tampilan.
- Ada **dua thread**: EDT milik Swing (gambar + event mouse/keyboard) dan thread `game-loop` milik Presenter.

---

## File 1 — `src/presenter/GamePresenterImpl.java`

Kelas ini `implements KontrakGamePresenter, Runnable`: kontrak untuk View, dan `Runnable` agar bisa dijalankan sebagai thread.

### Tunjukkan

| Baris | Bagian | Poin |
|---|---|---|
| 116–125 | `kunci`, `volatile berjalan`, `volatile dijeda` | state bersama dua thread |
| 154 | `mulai()` | siapkan peta, lalu `new Thread(this, "game-loop").start()` |
| 268 | `run()` | game loop |
| 310 | `salinObjek()` | View menerima salinan list |
| 326 | `perbarui(dt)` | urutan logika satu frame (cukup ditunjukkan nomor langkahnya) |
| 636 | `mouseDiklik()` | klik → cari target → warrior |
| 791 | `cariWarriorTercepat()` | "warrior terdekat" |
| 939 | `tombolDitekan()` | Space berhenti, Esc jeda |

### Poin yang dijelaskan

**Kenapa thread sendiri.** Kalau loop dijalankan di EDT, EDT sibuk terus sehingga layar tidak pernah
digambar ulang dan klik tidak diproses. Karena itu loop ada di thread `game-loop`.

**Isi `run()`:**
```
while (berjalan):
    dt = detik sejak frame lalu (maks 0,1 s)
    synchronized (kunci): perbarui(dt); salinan = salinObjek()
    view.gambar(salinan, data)
    Thread.sleep(16)              // ±60 FPS
simpan skor ke database → view.tampilkanRingkasan(...)
```
- **`dt`**: semua gerak dikali `dt` (kecepatan dalam piksel per detik). Komputer lambat atau cepat, unit tetap
  berpindah sejauh yang sama per detik. `dt` dibatasi 0,1 s agar unit tidak "melompat" jika thread sempat tertahan.
- **`synchronized (kunci)`**: thread game mengubah list objek, sedangkan EDT (klik mouse) juga membacanya.
  Tanpa kunci, keduanya bisa bentrok di tengah iterasi.
- **`volatile`**: `berjalan` diubah EDT saat Space ditekan. `volatile` menjamin thread game langsung melihat
  nilai baru, tidak membaca salinan lama dari cache CPU.
- **Salinan list**: `view.gambar` dipanggil di luar kunci dengan salinan, jadi `paintComponent` di EDT tidak
  pernah mengiterasi list yang sedang diubah.
- **Satu titik akhir**: kalah maupun Space sama-sama keluar dari `while`, lalu skor disimpan sekali.

**Urutan `perbarui(dt)`** (cukup sebutkan): spawn menurut wave → destroyer → warrior → dorong unit
bertumpuk → bantuan udara → tembakan kena → api menyebar/hangus → hapus objek nonaktif (`removeIf`) → cek Game Over.
Objek dihapus di akhir, bukan di tengah loop, untuk menghindari `ConcurrentModificationException`.

**Klik target (`mouseDiklik`):** cari objek yang diklik dengan prioritas api → destroyer → pohon hangus →
bunker rusak, lalu `cariWarriorTercepat` memilih warrior.
- **Asumsi yang wajib disebut:** "warrior terdekat" ditafsirkan sebagai warrior yang **paling cepat sampai dan
  menyelesaikan** target (waktu jalan + waktu menembak), bukan jarak lurus semata.
- Klik ulang target yang sama → warrior berikutnya ikut datang (bala bantuan).
- Pemadam tidak bisa menyerang destroyer; jika tak ada Penjaga Hutan yang tersedia, klik tidak berefek (bunyi "gagal").

### Pertanyaan yang mungkin muncul
- *Kenapa thread dibuat baru tiap `mulai()`?* Objek `Thread` hanya bisa di-`start()` sekali.
- *Kenapa `sleep(16)`?* 1000 ms / 60 ≈ 16 ms, target ±60 FPS.
- *Kenapa skor disimpan di akhir `run()`, bukan saat Space ditekan?* Space dijalankan di EDT; penyimpanan
  dibiarkan di thread game agar hanya ada satu jalur keluar, dan EDT tidak tertahan oleh query database.

---

## File 2 — `src/view/PanelGame.java`

Kelas ini `extends JPanel implements KontrakGameView`: tampilan game. Tidak ada aturan permainan di sini.

### Tunjukkan

| Baris | Bagian | Poin |
|---|---|---|
| 288 | konstruktor | `new GamePresenterImpl(this)` — View membuat Presenter dan menyerahkan dirinya sebagai kontrak |
| 297 | `mousePressed` | klik diteruskan ke `presenter.mouseDiklik(x, y)` |
| 360 | `ikatTombol` | Space / Esc / H / P lewat Key Bindings |
| 1419 | `gambar()` | dipanggil thread game → simpan salinan → `repaint()` |
| 503 | `paintComponent` | urutan menggambar |
| 488 | `gambarUnit` | animasi jalan |
| 472 | `gambarSprite` | sprite diperbesar 2× dan dicerminkan |

### Poin yang dijelaskan

**Alur input → Presenter.** `mousePressed` mengubah koordinat layar ke koordinat peta (dibagi skala, karena
jendela bisa diperbesar), lalu memanggil `presenter.mouseDiklik`. Keyboard memakai **Key Bindings**
(`WHEN_IN_FOCUSED_WINDOW`), bukan `KeyListener`, agar tetap berfungsi walau fokus tidak di panel.
Tombol dikirim sebagai `char`, jadi Presenter tidak perlu mengenal `KeyEvent` (AWT).

**Mekanisme animasi (inti "thread & animasi"):**
1. Thread game memanggil `gambar(salinan, data)` tiap frame.
2. `gambar()` hanya menyimpan referensi lalu `repaint()`. `repaint()` aman dipanggil dari thread mana pun: ia
   hanya **menjadwalkan** `paintComponent` untuk dijalankan EDT.
3. `paintComponent` (di EDT) menggambar latar, lalu semua objek sesuai urutan list (belakang → depan),
   lalu penanda target, HUD, dan menu jeda.

**Animasi sprite:**
- **Unit berjalan** (`gambarUnit`): frame dipilih dari `jarakTempuh` unit — ganti frame tiap 8 px ditempuh,
  urutan `{diam, kaki1, diam, kaki2}`. Unit yang diam tidak melangkah karena jarak tempuhnya tidak bertambah.
- **Arah hadap**: sprite asli menghadap kanan. Jika unit bergerak/menyerang ke kiri, `gambarSprite` memakai
  `drawImage` versi 10 argumen dengan kotak tujuan ditulis kanan → kiri, sehingga gambar terbalik horizontal.
- **Api, bunker, helikopter**: frame dipilih dari jam (`System.currentTimeMillis() / ms_per_frame % jumlah_frame`).
- Sprite dibaca dari disk **sekali** (field `static final`), bukan tiap frame.

**Kenapa jenis objek dibedakan dengan `instanceof` di View** (`gambarObjek`, baris 723), bukan method
`gambar()` di tiap entity: kalau entity punya method gambar, Model harus meng-import Swing, dan itu melanggar MVP.

### Pertanyaan yang mungkin muncul
- *Siapa yang menggerakkan animasi, thread atau Swing?* Posisi dihitung thread game; Swing (EDT) hanya
  menggambar posisi terbaru saat `repaint()` dijadwalkan.
- *Kenapa `mousePressed`, bukan `mouseClicked`?* `mouseClicked` tidak terpicu jika kursor bergeser sedikit.

---

## File 3 — `src/model/entity/EcoWarrior.java` + `Pemadam.java`

`EcoWarrior` = kelas **abstrak** induk semua warrior. Hierarki: `ObjekGame` → `Unit` → `EcoWarrior` → `Pemadam` / `PenjagaHutan`.

### Tunjukkan

| File : baris | Bagian | Poin |
|---|---|---|
| EcoWarrior : 64 | `setTarget()` | dipanggil Presenter saat klik |
| EcoWarrior : 120 | `perbarui(dt)` | FSM `switch (status)` |
| EcoWarrior : 186 | `tembak()` abstract | polymorphism |
| EcoWarrior : 198 | `perkiraanWaktuSelesai()` | dasar "warrior tercepat" |
| EcoWarrior : 225 | `bisaMenangani()` | bawaan `true`, di-override |
| Pemadam : 39 | `@Override tembak()` | isi milik subkelas |
| Pemadam : 51 | `@Override bisaMenangani()` | menolak destroyer |

### Poin yang dijelaskan

**Finite state machine** dengan `enum StatusWarrior`:
- `PATROLI`: tanpa target, berjalan pelan ke titik acak di sekitar pos jaga.
- `BERGERAK`: punya target di luar jangkauan → berjalan ke target.
- `MENYERANG`: target dalam jangkauan → menembak tiap `jedaTembak`. Target keluar jangkauan → kembali `BERGERAK`.
- Target padam/lumpuh → lokasi itu jadi pos jaga baru → `PATROLI`.

Kenapa `enum`: nilainya dicek compiler dan bisa langsung dipakai di `switch`, beda dengan `int`/`String`.

**Polymorphism / dynamic binding:**
- `tembak()` dan `airKe()` **abstract** di `EcoWarrior`. Di `perbarui()` cukup ditulis `return tembak();`.
  Saat program jalan, Java memanggil versi milik objek sebenarnya: Pemadam membuat semprotan selang
  (air 2 ke api), Penjaga Hutan membuat butiran air yang terbang (air 2 ke destroyer).
- `bisaMenangani()` bawaan `true`; Pemadam meng-override untuk menolak `Destroyer`. Presenter cukup bertanya
  `w.bisaMenangani(target)` tanpa `instanceof Pemadam`.
- Akibatnya Presenter hanya memegang tipe `EcoWarrior`; menambah jenis warrior baru tidak mengubah Presenter.

**Pewarisan:** posisi, radius, jarak (`ObjekGame`) dan gerak + HP (`Unit.bergerakMenuju`, `terimaKerusakan`)
ditulis sekali di induk, dipakai semua warrior dan destroyer.

**`perkiraanWaktuSelesai`** = waktu jalan sampai jangkauan + jumlah tembakan × jeda tembak. Inilah ukuran
"terdekat" yang dipakai `cariWarriorTercepat` di Presenter.

### Pertanyaan yang mungkin muncul
- *Kenapa `EcoWarrior` abstract?* Tidak ada warrior "umum"; cara menembak hanya diketahui subkelas.
- *Kenapa warrior tidak menyerang otomatis?* Soal menjadikan klik target sebagai inti; warrior hanya melanjutkan
  ke sasaran favorit terdekat setelah tugas klik selesai, maksimal 3 kali berturut-turut.

---

## File 4 — `src/model/database/TabelAchievement.java`

Kelas Model yang berisi semua query ke tabel `tachievement`. Koneksi dibuka lewat `KoneksiDB.getKoneksi()`.

### Tunjukkan

| Baris | Method | Query | Kapan |
|---|---|---|---|
| 27 | `ambilSemua()` | `SELECT ... ORDER BY achievement DESC` | menu tampil |
| 49 | `daftarkanJikaBelum()` | `INSERT IGNORE INTO tachievement (username) VALUES (?)` | Play diklik |
| 61 | `ambilAchievement()` | `SELECT achievement WHERE username = ?` | game mulai (menentukan pangkat) |
| 74 | `akumulasi()` | `UPDATE ... SET destroyer = destroyer + ?, fire = fire + ?, achievement = achievement + ?` | game selesai |

### Poin yang dijelaskan
- **Sesuai soal:** username disimpan hanya saat Play diklik. `INSERT IGNORE` melewati username yang sudah
  ada (PRIMARY KEY), jadi tidak perlu `SELECT` dulu untuk mengecek.
- **Akumulasi:** nilai ditambahkan oleh MySQL dalam satu `UPDATE` (`kolom = kolom + ?`), bukan menimpa.
- **`PreparedStatement`**: username diketik pengguna; parameter `?` mencegah SQL injection.
- **try-with-resources**: `Connection`, `PreparedStatement`, `ResultSet` tertutup otomatis walau terjadi error.
- `SQLException` dilempar ke Presenter, yang memutuskan pesan untuk pengguna (DB mati → game tetap jalan,
  layar Game Over menampilkan "GAGAL DISIMPAN").
- Siapa yang memanggil: `MenuPresenterImpl` (`ambilSemua`, `daftarkanJikaBelum`) dan `GamePresenterImpl`
  (`ambilAchievement` di `mulai`, `akumulasi` di akhir `run`).

### Pertanyaan yang mungkin muncul
- *Kenapa query di Model, bukan Presenter?* Struktur soal: akses database adalah Model; Presenter hanya
  memanggil method-nya tanpa tahu SQL.
- *Rumus achievement?* `destroyer × 10 + fire × 5` (`DataPermainan.hitungAchievement`).

---

## Urutan Demo yang Disarankan (±4–5 menit untuk bagian kode)

1. Pembuka MVP + dua thread (30 s).
2. `GamePresenterImpl`: `mulai` → `run` → `synchronized`/`volatile` → `mouseDiklik` + asumsi "tercepat" (1,5 menit).
3. `PanelGame`: konstruktor → `mousePressed` → `gambar`/`repaint` → `paintComponent` → `gambarUnit` (1,5 menit).
4. `EcoWarrior` + `Pemadam`: FSM `perbarui` → `tembak()` abstract vs override (1 menit).
5. `TabelAchievement`: `INSERT IGNORE` dan `UPDATE ... + ?` (30 s).
