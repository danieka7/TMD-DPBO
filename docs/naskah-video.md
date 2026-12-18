# Naskah Video TMD DPBO — Eco Warrior

Target durasi ±10 menit (jangan lebih dari ±11). Naskah ini kerangka: ucapkan dengan kalimat sendiri,
jangan dibaca kata per kata, agar penjelasan benar-benar pemahaman sendiri.
Format: **[Layar]** = yang ditampilkan, **Ucapan** = yang dikatakan.

---

## Persiapan sebelum merekam

1. XAMPP → MySQL menyala, `database/dbecowarrior.sql` sudah diimpor.
2. Siapkan isi tabel (lewat phpMyAdmin) agar tabel menu cukup panjang untuk di-scroll (≥ 15 baris),
   termasuk satu akun ≥ 3000 achievement (Helikopter) dan satu ≥ 5000 (Pesawat). Sebutkan di video
   bahwa data ini disiapkan untuk demo.
3. Hapus folder `bin` agar kompilasi benar-benar dari nol.
4. Buka di editor: `Main.java`, `JendelaUtama.java`, `PanelMenu.java`, `MenuPresenterImpl.java`,
   `TabelAchievement.java`, `PanelGame.java`, `GamePresenterImpl.java`, `EcoWarrior.java`.
5. Volume perekaman: suara game terdengar tetapi tidak menutupi suara bicara.

---

## Bagian 1 — Pembukaan & janji (0:00–0:40)

**[Layar]** Wajah (kamera).

**Ucapan:**
> Assalamualaikum. Saya Dani Eka Saputra, NIM 2501158. Ini presentasi Tugas Masa Depan mata kuliah
> Desain dan Pemrograman Berorientasi Objek, game Eco Warrior. Sebelum mulai, saya bacakan janji.
>
> "Saya Dani Eka Saputra dengan NIM 2501158 sebagai manusia yang berTuhan, saya mengerjakan evaluasi
> Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek untuk keberkahanNya
> maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin."

**[Layar]** Pindah ke layar komputer, tunjukkan komentar janji di `src/Main.java`.

> Janji ini juga saya tulis sebagai komentar di `Main.java`.

---

## Bagian 2 — Kompilasi ulang (0:40–1:40)

**[Layar]** Terminal di folder `TMD`, tunjukkan folder `bin` sudah tidak ada.

**Ucapan:**
> Program ditulis dengan Java Swing dan MySQL lewat MySQL Connector/J yang ada di folder `lib`.
> Saya kompilasi manual. Folder `bin` sudah saya hapus supaya semua kelas dikompilasi ulang.

**[Layar]** Ketik dan jalankan:
```
javac -d bin -cp "lib/*" src/Main.java src/model/database/*.java src/model/entity/*.java src/presenter/*.java src/view/*.java
```
> Opsi `-d bin` menaruh file `.class` di folder `bin`, `-cp "lib/*"` memasukkan driver MySQL ke classpath.
> Struktur paketnya model, presenter, dan view, sesuai arsitektur MVP.

**[Layar]** Tunjukkan XAMPP (MySQL running), lalu jalankan:
```
java -cp "bin;lib/*" Main
```
> MySQL lewat XAMPP sudah menyala. Di Windows pemisah classpath memakai titik koma.

---

## Bagian 3 — Menu awal (1:40–3:00)

**[Layar]** Menu awal muncul, musik menu berbunyi.

**Ucapan:**
> Tampilan awal menampilkan semua isi tabel `tachievement`: username, achievement, destroyer, dan fire.
> Datanya banyak, jadi tabel bisa di-scroll.

**[Layar]** Scroll tabel sampai bawah.

**Kasus tidak standar 1 — username kosong:**
**[Layar]** Klik Play dengan field kosong (atau hanya spasi) → pesan "Username tidak boleh kosong."
> Asumsi saya: username kosong ditolak, dan spasi di awal/akhir dibuang. Panjang maksimal 50 karakter
> sesuai kolom di database.

**Kasus tidak standar 2 — Quit tidak menyimpan:**
**[Layar]** Ketik username baru, misal `uji_quit`, lalu klik Quit. Jalankan ulang program, tunjukkan
`uji_quit` tidak ada di tabel. (Alternatif hemat waktu: tunjukkan saja di phpMyAdmin.)
> Sesuai soal, username hanya disimpan kalau Play diklik.

**Kasus 3 — username baru:**
**[Layar]** Ketik username baru, misal `dani_demo`, klik Play.
> Username baru langsung didaftarkan dengan nilai 0 saat Play diklik. Kalau sudah ada, tidak ditambah
> baris baru, nanti nilainya hanya diakumulasi.

---

## Bagian 4 — Permainan (3:00–6:00)

**[Layar]** Layar game muncul, musik game berganti.

**Ucapan — tampilan:**
> Bunker Destroyer di kiri bawah dan Bunker Eco Warrior di kanan atas. Soal hanya memberi gambar
> contoh, jadi asumsi saya posisi bunker bebas; saya hubungkan keduanya dengan jalan tanah.
> HUD kiri atas menampilkan wave, jumlah destroyer yang dilumpuhkan, dan api yang dipadamkan.
> Achievement saya taruh di tengah atas bersama pangkat, karena keduanya satu informasi: total
> achievement menentukan pangkat. Kanan bawah: kartu bantuan udara, kondisi hutan dan bunker.

**Ucapan — alur game:**
> Destroyer dan Eco Warrior di-generate otomatis per wave. Destroyer mencari pohon lalu membakarnya,
> api bisa menyebar ke pohon lain. Ada dua jenis destroyer: penyembur api yang hanya membakar pohon,
> dan penembak yang juga menembak warrior dan bunker. Warnanya berbeda supaya mudah dibedakan.
> Eco Warrior juga dua jenis: Pemadam bertugas memadamkan api, Penjaga Hutan bertugas melumpuhkan
> destroyer.

**[Layar]** Klik satu api → Pemadam datang menyemprot. Klik satu destroyer → Penjaga Hutan datang.

> Target ditentukan dengan klik mouse. Asumsi saya tentang "Eco Warrior terdekat": yang dipilih adalah
> warrior yang paling cepat sampai dan menyelesaikan tugas, dihitung dari jarak, kecepatan, dan jumlah
> tembakan yang dibutuhkan. Warrior juga hanya dipilih kalau jenisnya bisa menangani target itu.
> Api dipadamkan menambah fire, destroyer lumpuh menambah destroyer.

**Kasus tidak standar 4 — klik ulang target:**
**[Layar]** Klik destroyer yang sama dua kali.
> Kalau target yang sama diklik lagi, warrior terdekat berikutnya ikut datang sebagai bala bantuan.

**Kasus tidak standar 5 — tidak ada warrior yang bisa:**
**[Layar]** Klik api saat semua Pemadam sedang memadamkan api lain → suara klik gagal.
> Pemadam yang sedang memadamkan api tidak bisa dialihkan, supaya tugasnya tidak terputus.
> Kalau tidak ada warrior yang bisa, klik ditolak dengan suara gagal.

**Kasus 6 — pohon hangus & bunker:**
**[Layar]** Klik pohon hangus → Pemadam menyiram → tunas → pohon sehat.
> Pohon hangus tidak tumbuh sendiri; harus disiram Pemadam sampai jadi tunas, lalu tumbuh kembali.

**[Layar]** Biarkan destroyer penembak menembak bunker → peringatan "BUNKER DISERANG!" dan bingkai merah.
Lumpuhkan penyerang, lalu klik bunker → Penjaga Hutan memperbaikinya.
> Bunker yang rusak bisa diperbaiki Penjaga Hutan, tetapi hanya setelah tidak diserang lagi.

**Ucapan — kesulitan:**
> Tiap wave, jumlah, kecepatan, dan HP destroyer naik secara linear sampai batas tertentu.

**Kasus 7 — jeda:**
**[Layar]** Tekan Esc → menu jeda, objek berhenti. Tekan Esc lagi → lanjut.
> Esc tambahan dari saya untuk menjeda permainan.

---

## Bagian 5 — Akhir permainan & manfaat achievement (6:00–7:30)

**[Layar]** Tekan Space di tengah permainan.

**Ucapan:**
> Sesuai soal, Space menghentikan permainan. Hasil langsung disimpan dan diakumulasi ke database,
> lalu muncul layar hasil: wave, destroyer, api, achievement sesi ini, dan total di database.
> Rumus achievement: destroyer kali 10 ditambah fire kali 5.

**[Layar]** Klik tombol Menu Utama → tunjukkan baris `dani_demo` di tabel sudah bertambah.
Main lagi sebentar dengan `dani_demo`, Space, tunjukkan nilainya terakumulasi (bukan baris baru).

**Ucapan — Game Over:**
> Game Over saya definisikan dua: HP Bunker Eco Warrior habis, atau seluruh hutan terbakar.

**[Layar]** (Rekaman yang sudah disiapkan / dipercepat) satu game sampai Game Over.

**Ucapan — manfaat achievement:**
> Total achievement di database menentukan pangkat. Ranger senior dari 1500 mendapat tambahan
> warrior di wave 1. Komandan hutan dari 3000 mendapat HP bunker lebih besar dan kartu Helikopter.
> Legenda hutan dari 5000 mendapat kartu Pesawat. Bonus berlaku di permainan berikutnya.

**[Layar]** Login dengan akun ≥ 5000. Tekan H, klik peta → helikopter menyiram. Tekan P, klik peta →
pesawat menyiram sepanjang lintasan. Tunjukkan pendinginan kartu.

**Kasus tidak standar 8 — database mati saat bermain (opsional bila waktu cukup):**
**[Layar]** Matikan MySQL saat permainan berjalan, tekan Space → layar hasil menulis "GAGAL DISIMPAN".
> Kalau database mati saat menyimpan, program tidak crash dan memberi tahu pemain.

---

## Bagian 6 — Bonus suara (7:30–8:15)

**[Layar]** Menu → Option → geser slider Musik dan Efek.

**Ucapan:**
> Untuk bonus, ada musik menu, musik saat bermain, dan jingle Game Over. Volume musik dan efek bisa
> diatur terpisah di menu Option. Efek suara ada saat wave baru, api menyala, api padam, destroyer
> lumpuh, warrior terkena, bunker diserang, dan klik gagal. Semua suara memakai lisensi gratis,
> kreditnya ada di `assets/KREDIT.md`.

**[Layar]** Tunjukkan `assets/KREDIT.md` sebentar.

---

## Bagian 7 — Penjelasan kode (8:15–10:30)

**[Layar]** Struktur folder `src`.

**Ucapan — arsitektur:**
> Saya memakai MVP. Model berisi koneksi database dan objek game; Presenter berisi logika dan game
> loop; View hanya menampilkan dan meneruskan input. View dan Presenter saling mengenal lewat
> interface kontrak, misalnya `KontrakGameView` dan `KontrakGamePresenter`, jadi tidak bergantung
> ke kelas konkret. Saya pilih MVP karena Swing tidak punya data binding seperti yang dibutuhkan MVVM.

**[Layar]** `Main.java` → `JendelaUtama.java`.
> `Main` hanya membuat `JendelaUtama` di Event Dispatch Thread lewat `SwingUtilities.invokeLater`.
> `JendelaUtama` adalah JFrame dengan CardLayout berisi panel menu dan panel game.

**[Layar]** `PanelMenu` (baris `presenter.playDiklik`) → `MenuPresenterImpl.playDiklik` → `TabelAchievement`.
> Saat Play diklik, View hanya memanggil `playDiklik` di Presenter. Presenter memvalidasi username,
> memanggil `daftarkanJikaBelum` di model yang memakai `INSERT IGNORE`, lalu menyuruh View membuka
> layar game. Akumulasi nilai memakai satu perintah `UPDATE ... SET destroyer = destroyer + ?`.

**[Layar]** `GamePresenterImpl`: deklarasi `implements KontrakGamePresenter, Runnable`, method `mulai`
(baris `new Thread(this, "game-loop")`), lalu method `run`.

**Ucapan — animasi dengan thread:**
> Animasi memakai Thread. `GamePresenterImpl` mengimplementasikan `Runnable`, dan setiap permainan
> dimulai, dibuat Thread baru. Di `run`, loop berjalan selama `berjalan` bernilai true. Tiap putaran
> dihitung `dt`, yaitu selisih waktu sejak frame sebelumnya, supaya kecepatan gerak tidak bergantung
> FPS. Lalu `perbarui(dt)` menggerakkan semua objek, memeriksa tabrakan, wave, dan Game Over.
> Objek disalin di dalam blok `synchronized`, karena klik mouse dari EDT juga mengakses daftar yang
> sama. Salinannya dikirim ke `view.gambar`, lalu thread tidur 16 milidetik, sekitar 60 FPS.

**[Layar]** `PanelGame.gambar` → `paintComponent`.
> Di View, `gambar` hanya menyimpan salinan dan memanggil `repaint`, yang menjadwalkan
> `paintComponent` di EDT. Jadi logika di thread game, menggambar di EDT, dan antarmuka tidak macet.
> Saat Space ditekan, `berjalan` jadi false, loop selesai, hasil disimpan ke database, lalu View
> menampilkan layar hasil.

**[Layar]** `EcoWarrior.java` (abstract method `tembak`, `lebihSuka`).
**Ucapan — OOP:**
> Objek game turunan dari kelas abstrak `ObjekGame` dan `Unit`. `EcoWarrior` dan `Destroyer` juga
> abstrak; `Pemadam` dan `PenjagaHutan` meng-override `tembak` dan `bisaMenangani`, jadi Presenter
> cukup memanggil method yang sama dan perilakunya berbeda sesuai jenis. Itu polymorphism.
> Status unit memakai enum sebagai finite state machine.

> Animasi latar di menu memakai `javax.swing.Timer`, karena hanya memicu gambar ulang tanpa logika game.

---

## Bagian 8 — Penutup (10:30–10:45)

**Ucapan:**
> Sekian presentasi game Eco Warrior. Terima kasih. Wassalamualaikum.

---

## Daftar asumsi (pastikan semua terucap)

- [ ] "Terdekat" = tercepat sampai & menyelesaikan tugas, hanya warrior yang jenisnya bisa menangani target.
- [ ] Pemadam: api & pohon hangus. Penjaga Hutan: destroyer & perbaikan bunker.
- [ ] Pemadam yang memegang api/pohon hangus tidak bisa dialihkan klik.
- [ ] Klik ulang target = bala bantuan.
- [ ] Posisi bunker bebas (Destroyer kiri bawah, Eco Warrior kanan atas).
- [ ] Achievement di tengah atas bersama pangkat.
- [ ] `achievement = destroyer × 10 + fire × 5`.
- [ ] Game Over = HP bunker habis atau seluruh hutan terbakar.
- [ ] Manfaat achievement = pangkat, berlaku di permainan berikutnya.
- [ ] Username kosong ditolak, maksimal 50 karakter.
- [ ] Esc = jeda (tambahan), Space = berhenti & simpan (sesuai soal).
