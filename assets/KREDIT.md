# Kredit Aset

## Gambar (`assets/images/`)
Semua sprite di folder ini dibuat khusus untuk proyek ini di Pixelwright (https://pixelwright.app),
digambar dengan bantuan AI (Claude) atas arahan Dani Eka Saputra. Bukan aset pihak ketiga.
Proyek Pixelwright: "Eco Warrior". Animasi api memakai efek bawaan "flame" Pixelwright.

| File | Isi | Ukuran |
|---|---|---|
| `pohon_sehat.png`, `pohon_terbakar.png`, `pohon_hangus.png`, `pohon_tunas.png` | 4 status `StatusPohon` | 32×32 |
| `api_0.png` … `api_5.png` | animasi api berulang, 100 ms per frame | 24×24 |
| `pemadam.png`, `penjaga_hutan.png` | 2 jenis Eco Warrior | 24×24 |
| `destroyer_penyembur.png`, `destroyer_penembak.png`, `destroyer_spesial.png` | 3 jenis destroyer | 24×24 |
| `destroyer_*_lumpuh.png` | destroyer saat status LUMPUH (basah, warna pudar) | 24×24 |
| `bunker_warrior_0..3.png`, `bunker_destroyer_0..3.png` (4 frame: kincir berputar / asap mengepul) | bunker beton beratap taman (turbin angin, panel surya) / pabrik besi berkarat (cerobong berasap, batu bara); tata letak mengikuti gambar referensi dari Dani, piksel digambar ulang | 64×64 |
| `partikel_api_0..2.png`, `partikel_air_0..2.png` | partikel kecil→besar: semburan api, pancaran selang, bola api, butiran air | 8×8 |
| `*_jalan1.png`, `*_jalan2.png` | langkah kaki kiri / kanan untuk animasi jalan (warrior & destroyer) | 24×24 |
| `menu_latar.png` | latar menu awal: peta "Menu" 40×23 tile dari tileset "latar" yang sama dengan `latar_peta.png` (rumput polos tile 51 + variasi rumpun/bunga tile 3–5 acak), dihias salinan sprite game di tepi kiri/kanan: hutan, Penjaga Hutan, Pemadam memadamkan pohon terbakar, penyembur api, pohon hangus (sprite Pixelwright "menu_latar_rumput", layer "hias"); bagian tengah x 160–480 dibiarkan kosong untuk judul, tabel, tombol | 640×368 (diskalakan menutup panel) |
| `menu_latar_kosong.png` | latar menu yang dipakai: tile rumput dari `menu_latar.png` disusun ulang acak, ditambah salinan `pohon_sehat.png` (51), `pohon_terbakar.png` (4), `pohon_hangus.png` (1) yang disebar berjarak seperti pohon di game; api dan unit tidak ada karena digambar bergerak oleh `PanelMenu` | 640×368 |
| `menu_judul.png` | logo judul "ECO WARRIOR" (ECO hijau daun, WARRIOR biru air), font piksel 5×7 Pixelwright skala 3 + bayangan | 216×40 |
| `tombol_play.png`, `tombol_play_hover.png`, `tombol_quit.png`, `tombol_quit_hover.png` | tombol papan kayu menu; versi hover papan lebih terang, tulisan hijau (Play) / merah (Quit) | 96×30 |
| `tombol_option.png`, `tombol_option_hover.png`, `tombol_kredit.png`, `tombol_kredit_hover.png`, `tombol_back.png`, `tombol_back_hover.png` | tombol Option & Kredit (menu awal) dan Back (layar Option & Kredit), papan sama dengan `tombol_play`, tulisan font piksel 5×7 Pixelwright skala 2; hover tulisan hijau | 96×30 |
| `hud_papan.png`, `hud_kartu.png` | papan kayu HUD (bingkai kayu berpaku, panel dalam gelap untuk teks) dan papan kartu bantuan udara, gaya sama dengan tombol menu. **Tidak dipakai lagi sejak 17 Des** (panel HUD kini digambar kode mengikuti desain Dani) | 215×76, 160×26 (digambar 2×) |
| `papan_judul.png`, `papan_hasil.png`, `papan_pangkat.png` | papan layar Game Over (judul, hasil sesi, pangkat), gaya sama dengan `hud_papan`: satu sprite per ukuran panel agar bingkai tidak melar | 454×56, 332×150, 113×150 (digambar 2×) |
| `papan_wave.png`, `papan_stat.png`, `papan_rank.png`, `papan_status.png`, `papan_kartu.png`, `papan_jeda.png` | papan HUD gameplay (wave, destroyer/api, achievement/rank, status hutan/bunker, kartu bantuan udara) dan menu jeda, gaya sama dengan `hud_papan`, satu sprite per ukuran panel | 172×28, 172×40, 320×28, 172×43, 35×43, 180×126 (digambar 2×) |
| `hud_ikon.png` | strip 9 ikon HUD 10×10: bintang (achievement), tengkorak (destroyer), api (fire), bendera (wave), medali (pangkat), pohon (hutan terbakar), perisai (bunker), helikopter, pesawat | 90×10 (digambar 2×) |
| `pangkat.png` | strip 4 simbol `Pangkat` 16×16 sesuai urutan enum: Relawan = medali perunggu bertunas, Ranger senior = perisai perak berpohon pinus, Komandan hutan = perisai emas berpohon rindang, Legenda hutan = bintang emas dalam karangan daun berpita ungu; ikon di panel RANK HUD | 64×16 (digambar 2×) |
| `helikopter_0..3.png` | Helikopter bantuan udara tampak atas menghadap kanan, rotor 2 bilah berputar 45° per frame | 40×32 (digambar 2×) |
| `pesawat_0..1.png` | Pesawat bantuan udara tampak atas menghadap kanan (diputar searah terbang di kode), 2 frame baling-baling mesin | 36×36 (digambar 2×) |
| `latar_peta.png` | latar peta: tileset 16×16 "latar" (tanah + rumput autotile blob47 dengan variasi rumpun/bunga), peta 40×23 tile; lahan tanah di sekitar kedua bunker dan jalan tanah di bawah | 640×368 (digambar 2×) |

## Font (`assets/fonts/`)
| File | Font | Pembuat | Dipakai untuk |
|---|---|---|---|
| `upheaval-tt-brk.upheaval-tt-brk.ttf` | Upheaval TT (BRK) | Brian Kent (Ænigma Fonts), freeware | teks HUD game (font piksel) |
| `Coolvetica Rg.otf` | Coolvetica | Ray Larabie (Typodermic Fonts), gratis | menu, label bunker, menu jeda |

Lisensi kedua font perlu dicek ulang di halaman unduhannya sebelum pengumpulan.

## Suara (`assets/sounds/`)
Semua file dikonversi dari aslinya ke WAV agar bisa diputar Java Sound.

### Efek suara (`sfx/Arcade_Sound_FX/`)
| | |
|---|---|
| Paket | Arcade Sound Effects Pack (100 efek suara retro, `Arcade_Sound_FX.zip`) |
| Pembuat | Chequered Ink |
| Sumber | https://ci.itch.io/arcade-sound-effects-pack |
| Lisensi | Creative Commons CC0 1.0 / Public Domain (https://creativecommons.org/publicdomain/zero/1.0/), bebas dipakai termasuk komersial, kredit tidak diwajibkan |
| Dipakai | `water_1`, `soft_destruction`, `hurt_2`, `lose_2`, `fire_1`, `collect_1`, `siren`, `chime`, `select_1`, `blocked`, `engine`, `boost`, `confirm_1` (lihat `view/JenisSuara`) |

### Musik dan efek lain (Pixabay)
Semua diunduh dari Pixabay sebagai MP3 lalu dikonversi ke WAV.
Lisensi: Pixabay Content License (https://pixabay.com/service/license-summary/): gratis, boleh diubah,
kredit tidak diwajibkan; dilarang menjual/mendistribusikan file secara lepas (standalone) tanpa diolah.

| File | Dipakai untuk | Judul | Pembuat (Pixabay) | Sumber |
|---|---|---|---|---|
| `music/freesound_community-8bit-music-for-game-68698.wav` | musik menu | 8bit Music for Game | annoyedCactus (Freesound), diunggah freesound_community | https://pixabay.com/sound-effects/musical-8bit-music-for-game-68698/ |
| `music/noahbroah-alien-ambush-blasting-bugs-474600.wav` | musik saat bermain | Alien Ambush - Blasting Bugs | NoahBroah | https://pixabay.com/sound-effects/alien-ambush-blasting-bugs-474600/ |
| `music/8-bit-game-over-1.wav` | jingle Game Over | 8-Bit Game Over (bertanda "AI generated" di Pixabay) | Chisper | https://pixabay.com/sound-effects/musical-8-bit-game-over-634762/ |
| `sfx/universfield-game-bonus-02-294436.wav` | naik pangkat | Game Bonus 02 | Universfield | https://pixabay.com/sound-effects/film-special-effects-game-bonus-02-294436/ |
