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
| `menu_judul.png` | logo judul "ECO WARRIOR" (ECO hijau daun, WARRIOR biru air), font piksel 5×7 Pixelwright skala 3 + bayangan | 216×40 |
| `tombol_play.png`, `tombol_play_hover.png`, `tombol_quit.png`, `tombol_quit_hover.png` | tombol papan kayu menu; versi hover papan lebih terang, tulisan hijau (Play) / merah (Quit) | 96×30 |
| `hud_papan.png`, `hud_kartu.png` | papan kayu HUD (bingkai kayu berpaku, panel dalam gelap untuk teks) dan papan kartu bantuan udara, gaya sama dengan tombol menu | 215×76, 160×26 (digambar 2×) |
| `hud_ikon.png` | strip 9 ikon HUD 10×10: bintang (achievement), tengkorak (destroyer), api (fire), bendera (wave), medali (pangkat), pohon (hutan terbakar), perisai (bunker), helikopter, pesawat | 90×10 (digambar 2×) |
| `latar_peta.png` | latar peta: tileset 16×16 "latar" (tanah + rumput autotile blob47 dengan variasi rumpun/bunga), peta 40×23 tile; lahan tanah di sekitar kedua bunker dan jalan tanah di bawah | 640×368 (digambar 2×) |
