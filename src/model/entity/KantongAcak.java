/*************************************************
 * Filename   : KantongAcak.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-05
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, kantong acak (shuffle bag) untuk spawn yang adil
 *************************************************/

package model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Shuffle bag: isi kantong = salinan cetakan yang diacak urutannya; ambil() mengeluarkan satu per satu,
 * dan kantong yang habis diisi ulang dari cetakan.
 *
 * Berbeda dengan undian bebas (Math.random tiap spawn), komposisi tiap satu putaran kantong selalu sama
 * dengan cetakan: tidak mungkin "sial" mendapat jenis yang sama berturut-turut melebihi jatahnya.
 * Yang tetap acak hanya urutannya, sehingga pemain tidak bisa menghafal pola.
 *
 * Generic (T) karena dipakai untuk tiga hal berbeda: JenisDestroyer, JenisWarrior, dan nomor sektor wilayah.
 */
public class KantongAcak<T> {

    private final List<T> cetakan;
    private final List<T> isi = new ArrayList<>();
    private final Random acak = new Random();

    /** @param cetakan isi satu putaran kantong; tidak boleh kosong */
    public KantongAcak(List<T> cetakan) {
        this.cetakan = new ArrayList<>(cetakan); // disalin agar perubahan list pemanggil tidak ikut masuk
    }

    /** @return satu isi kantong; kantong kosong diisi ulang dari cetakan lalu diacak lebih dulu */
    public T ambil() {
        if (isi.isEmpty()) {
            isi.addAll(cetakan);
            Collections.shuffle(isi, acak);
        }
        return isi.remove(isi.size() - 1); // dari ujung list: O(1), tanpa menggeser elemen lain
    }

    /**
     * Menjamin minimal satu `nilai` di antara `n` ambil() berikutnya (5 Des, untuk 3 warrior pertama wave 1).
     * Jika belum ada, satu posisi acak di n terdepan ditukar dengan salah satu `nilai` di sisa kantong:
     * komposisi putaran tetap sama dengan cetakan, urutan tetap acak, hanya kasus "n terdepan tanpa nilai" yang hilang.
     * Tidak berefek jika kantong putaran ini tidak memuat `nilai` sama sekali.
     */
    public void jaminDiAwal(T nilai, int n) {
        if (isi.isEmpty()) {
            isi.addAll(cetakan);
            Collections.shuffle(isi, acak);
        }
        int awal = Math.max(0, isi.size() - n); // ambil() mengambil dari ujung, jadi n terdepan = n indeks terakhir
        List<Integer> posisiNilaiDiSisa = new ArrayList<>();
        for (int i = 0; i < isi.size(); i++) {
            if (isi.get(i).equals(nilai)) {
                if (i >= awal) {
                    return; // sudah ada di n terdepan
                }
                posisiNilaiDiSisa.add(i);
            }
        }
        if (posisiNilaiDiSisa.isEmpty()) {
            return;
        }
        int dari = posisiNilaiDiSisa.get(acak.nextInt(posisiNilaiDiSisa.size()));
        int ke = awal + acak.nextInt(isi.size() - awal);
        Collections.swap(isi, dari, ke);
    }
}
