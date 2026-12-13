# Konsep cadangan (usang): Helikopter & Pesawat sebagai warrior

Disimpan 28 Nov 2026, saat Helikopter & Pesawat masih dirancang sebagai **jenis Eco Warrior** (turunan `EcoWarrior`).
File `.java` di folder ini berada di luar `src/`, jadi tidak ikut dikompilasi.

**2 Des 2026:** keduanya diputuskan menjadi *bantuan udara* (manfaat Pangkat, di-deploy pemain lewat kartu [H]),
bukan jenis warrior. Versi barunya ada di `src/model/entity/` sebagai turunan `BantuanUdara`:

| Kelas | Pangkat | Perilaku |
|---|---|---|
| `Helikopter` | Komandan hutan (3000) | Terbang ke titik klik, melayang dan menyiram beberapa kali (area lingkaran), lalu pulang |
| `Pesawat` | Legenda hutan (5000), menggantikan Helikopter | Terbang lurus dari pangkalan melewati titik klik, menyiram sepanjang jalur 600 px, lalu pergi |

Kedua file di folder ini (`Helikopter.java`, `Pesawat.java`) sudah tidak dipakai dan boleh dihapus.
