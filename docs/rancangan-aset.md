# Rancangan Aset Visual — Eco Warrior

Status: **rancangan, belum ada kode**. Dibuat 1 Des 2026. Bagian §8 berisi keputusan yang perlu dijawab Dani.

---

## 1. Prinsip

| Prinsip | Alasan teknis |
|---|---|
| Gambar **hanya dimuat dan dipakai di View** (`package view`) | MVP: Model cukup tahu posisi, radius, dan status; Presenter tidak tahu soal gambar. Mengganti aset tidak menyentuh logika game atau thread. |
| Dimuat **sekali** saat panel dibuat, bukan di `paintComponent` | `paintComponent` jalan ±60×/detik di EDT. Baca disk (`ImageIO.read`) di sana akan membuat frame tersendat. |
| **Fallback ke bentuk geometris** yang sekarang | Bila file hilang atau rusak, game tetap jalan (tidak `NullPointerException`). Kode bentuknya sudah ada di `PanelGame`. |
| Pixel art **16×16 digambar 2×** (32 px di peta 1280×720) | Skala bilangan bulat dan interpolasi *nearest neighbor* membuat piksel tetap tajam. Skala pecahan bikin piksel tidak rata. |
| Satu gaya untuk semua objek | Aset dari banyak sumber dengan ukuran piksel berbeda langsung terlihat tidak menyatu. |

---

## 2. Folder dan penamaan

```
assets/
├── images/
│   ├── latar_rumput.png        (1 petak, diulang)
│   ├── pohon_sehat.png
│   ├── pohon_terbakar.png
│   ├── pohon_hangus.png
│   ├── pohon_tunas.png
│   ├── api.png                 (strip horizontal, 6 frame)
│   ├── bunker_destroyer.png
│   ├── bunker_warrior.png
│   ├── pemadam.png             (strip, 2 frame jalan)
│   ├── penjaga_hutan.png       (strip, 2 frame jalan)
│   ├── destroyer_dekat.png     (strip, 2 frame)
│   ├── destroyer_penembak.png  (strip, 2 frame)
│   └── latar_menu.png          (opsional)
├── fonts/                      (sudah ada)
└── KREDIT.txt
```

**Sprite sheet = strip horizontal**: semua frame berjejer ke kanan dengan lebar sama.
Lebar satu frame = `lebarGambar / jumlahFrame`. Format ini tidak butuh file koordinat tambahan.

Path dibaca relatif terhadap folder kerja (`assets/images/...`), jadi `java -cp "bin;lib/*" Main` harus
dijalankan dari folder `TMD/`, sama seperti perintah kompilasi di CLAUDE.md.

---

## 3. Pemetaan objek → aset

| Objek / status | File | Frame | Ukuran gambar di peta | Radius hitbox (Model) | Catatan |
|---|---|---|---|---|---|
| Latar | `latar_rumput.png` | 1 | 32×32, diulang | – | Di-*pre-render* sekali ke satu `BufferedImage` 1280×720 |
| Pohon SEHAT | `pohon_sehat.png` | 1 | 32×40 | 14 | |
| Pohon TERBAKAR | `pohon_terbakar.png` | 1 | 32×40 | 14 | Daun oranye-cokelat. Api digambar di atasnya karena `Api` objek terpisah |
| Pohon HANGUS | `pohon_hangus.png` | 1 | 32×40 | 14 | Batang hitam tanpa daun. Bar siram biru tetap seperti sekarang |
| Pohon TUNAS | `pohon_tunas.png` | 1 | 16×16 | 14 | Kecil, hijau muda |
| Api | `api.png` | 6 | 28×28 | 12 | Satu-satunya animasi wajib, karena api statis terlihat mati |
| Bunker Destroyer | `bunker_destroyer.png` | 1 | 100×100 | 50 | Gelap/merah |
| Bunker Eco Warrior | `bunker_warrior.png` | 1 | 100×100 | 50 | Biru. Bar HP tetap |
| Pemadam | `pemadam.png` | 2 | 24×24 | 10 | Seragam oranye-kuning, membawa selang |
| Penjaga Hutan | `penjaga_hutan.png` | 2 | 28×28 | 12 | Seragam hijau tua, topi ranger |
| Destroyer penyembur | `destroyer_dekat.png` | 2 | 24×24 | 12 | Membawa obor |
| Destroyer penembak | `destroyer_penembak.png` | 2 | 24×24 | 12 | Membawa pelontar |
| Destroyer spesial | sprite penembak + tint ungu | – | 28×28 | 12 | Tidak perlu file baru, lihat §4.3 |
| Destroyer LUMPUH | sprite yang sama, abu-abu | – | – | – | `ColorConvertOp` grayscale, dibuat sekali saat memuat |

**Tetap digambar dengan bentuk geometris (tidak diganti):** tembakan air dan bola api, semburan, selang,
bar HP, cincin target, riak klik, lingkaran kebal. Semuanya sudah jelas dan berbasis warna, dan mengganti
semuanya dengan sprite memakan waktu tanpa menambah nilai.

**Ukuran gambar ≈ 2–2,5 × radius hitbox.** Klik target dihitung dari radius Model, bukan dari gambar.
Jika gambar jauh lebih besar dari hitbox, pemain mengklik tepi gambar dan kliknya "tidak kena". Ini kasus
yang perlu disebut di video.

---

## 4. Rancangan kelas (package `view`)

### 4.1 `enum Sprite` — daftar aset (1 file)

```java
// Rancangan, bukan kode final
public enum Sprite {
    POHON_SEHAT("pohon_sehat.png", 1),
    API("api.png", 6),
    PEMADAM("pemadam.png", 2),
    // ... satu konstanta per baris tabel §3
    ;
    private final String namaFile;
    private final int jumlahFrame;
}
```
Kenapa `enum`: daftar aset tetap dan diketahui saat kompilasi. Salah ketik nama aset jadi error kompilasi,
bukan `null` saat game berjalan (beda dengan kunci `String` di `Map`). `Sprite.values()` dipakai untuk
memuat semuanya dalam satu loop.

### 4.2 `PustakaGambar` — pemuat dan penggambar (1 file)

| Anggota | Tugas |
|---|---|
| `EnumMap<Sprite, BufferedImage[]> frame` | Frame tiap sprite, sudah dipotong dari strip |
| `PustakaGambar()` | Loop `Sprite.values()`: `ImageIO.read`, potong per frame dengan `getSubimage`. Jika gagal, catat ke `System.err` dan biarkan kosong |
| `boolean gambar(Graphics2D g2, Sprite s, double x, double y, int lebar, int tinggi, boolean cermin)` | Menggambar frame aktif dengan **dasar-tengah gambar di titik (x, y + radius)** (kaki di dasar hitbox). `cermin = true` membalik horizontal (`drawImage` dengan lebar negatif). Mengembalikan `false` jika sprite tidak termuat, lalu `PanelGame` memakai bentuk lama |
| `BufferedImage latar()` | Latar rumput 1280×720 yang sudah di-*pre-render* |

**Frame aktif** = `(System.nanoTime() / NANO_PER_FRAME) % jumlahFrame`. Ini pola yang sama dengan
`gambarRiakKlik` (waktu dibaca di View). Animasi sprite murni kosmetik View; gerak objek tetap dihitung
thread game di Presenter. Dua hal itu perlu dibedakan saat menjelaskan mekanisme animasi di video.

Pemakaian di `PanelGame.gambarObjek` (pola untuk setiap cabang):
```java
if (!pustaka.gambar(g2, Sprite.POHON_SEHAT, x, y, 32, 40, false)) {
    // kode bentuk geometris yang sekarang, tidak dihapus
}
```

### 4.3 Varian warna tanpa file baru
Saat memuat, `PustakaGambar` membuat dua turunan dari sprite destroyer:
- **LUMPUH**: grayscale (`ColorConvertOp` ke `ColorSpace.CS_GRAY`)
- **SPESIAL**: tint ungu (`RescaleOp`, kanal merah dan biru dinaikkan, hijau diturunkan)

Keduanya dibuat sekali, sehingga tidak ada operasi filter per frame.

---

## 5. Perubahan pada kelas yang sudah ada

| Kelas | Perubahan | Alasan |
|---|---|---|
| `Unit` (model) | Field `boolean menghadapKiri`, diisi di `bergerakMenuju` (`tx < x`) + getter | Arah hadap adalah state objek (dari vektor gerak), bukan urusan gambar. Tidak mengimpor Swing, jadi Model tetap bersih. Saat menyerang, arah terakhir sudah menghadap target |
| `GamePresenterImpl.salinObjek` | Urutkan salinan berdasarkan `getY()` (sort stabil), tembakan ditambahkan **setelah** pengurutan | *Depth sorting*: objek yang lebih bawah digambar belakangan, sehingga warrior di belakang pohon tertutup dengan benar. Api punya `y` sama dengan pohonnya dan ditambahkan setelah pohon, jadi sort stabil (`List.sort` = merge sort) menjaga api tetap di atas pohon |
| `PanelGame` | Buat `PustakaGambar` di konstruktor. Gambar latar ganti `fillRect`. Hint `KEY_INTERPOLATION = NEAREST_NEIGHBOR`. Lingkaran warna tim di bawah kaki unit | Lihat §6 |
| `PanelGame.gambarHud` / `PanelMenu` | Font `Upheaval` via `Font.createFont`, didaftarkan sekali | Satu gaya dengan pixel art |

---

## 6. Syarat soal "warna objek harus bisa dibedakan"

Sprite asli bisa punya warna mirip, misalnya seragam hijau Penjaga Hutan di atas rumput hijau. Solusi
konvensi RTS: **elips warna tim di bawah kaki** setiap unit, digambar sebelum sprite.
- Biru semi-transparan = Eco Warrior
- Merah semi-transparan = Destroyer (abu-abu saat LUMPUH)

Ditambah 4 sprite pohon yang beda warna dan api yang oranye, syarat ini tetap terpenuhi apa pun paket
aset yang dipilih.

---

## 7. Sumber aset (semua lisensi **wajib dicek ulang** di halaman aslinya sebelum diunduh)

| Kebutuhan | Kandidat | Lisensi (menurut halaman OpenGameArt) |
|---|---|---|
| Rumput, pohon | [Kenney Roguelike/RPG pack](https://opengameart.org/content/roguelikerpg-pack-1700-tiles) (16×16, ada pohon) atau [Kenney RPG base set](https://opengameart.org/content/rpg-pack-base-set) (32×32) | CC0 |
| Bunker | Bangunan dari paket Kenney yang sama | CC0 |
| Api | [Simple Animate Fire](https://opengameart.org/content/simple-animate-fire), [Animated fires](https://opengameart.org/content/animated-fires), [Fire smoke animations](https://opengameart.org/content/fire-smoke-animations) | CC0 |
| Karakter | Tidak ditemukan sprite pemadam kebakaran top-down siap pakai. Lihat keputusan §8.1 | – |

CC0 tidak wajib menyertakan kredit, tetapi soal meminta aset luar dicantumkan, jadi semuanya tetap ditulis
di `assets/KREDIT.txt`:
```
<nama aset> — <pembuat> — <URL> — <lisensi> — dipakai untuk: <objek>
```

---

## 8. Keputusan untuk Dani

1. **Karakter (4 sprite unit)**: (a) menggambar sendiri di Piskel (gratis, berbasis web), 16×16 dengan 2 frame,
   ±1–2 jam; atau (b) mengambil karakter manusia generik dari paket Kenney lalu dibedakan lewat warna.
   Saran: **(a)**. Karakter jadi cocok tema, dan jelas ada karya sendiri, yang relevan dengan aturan "tidak murni AI".
2. **Ukuran piksel dasar**: 16×16 (digambar 2×) atau 32×32 (digambar 1×)? Ikuti paket pohon yang dipilih.
3. **Latar menu** (`latar_menu.png`): mau dipakai, atau menu tetap polos? Ini opsional.
4. **Depth sorting** (§5, `salinObjek`): setuju diubah? Kalau tidak, urutan per jenis yang sekarang tetap jalan,
   hanya tumpang-tindihnya kadang terlihat janggal.

---

## 9. Urutan kerja (target ±1,5 hari, maksimal 3 Des agar Tahap 7 suara tidak tergeser)

1. Pilih dan unduh aset, isi `KREDIT.txt`, gambar karakter jika memilih §8.1(a)
2. `Sprite` + `PustakaGambar` + latar rumput + nearest neighbor (uji dengan pohon dulu)
3. Ganti cabang `gambarObjek` satu per satu, dengan fallback tetap ada
4. `Unit.menghadapKiri` + depth sorting
5. Elips warna tim, font HUD
6. Uji: hapus satu file gambar, lalu pastikan game tetap jalan dengan bentuk lama
