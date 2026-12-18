/*************************************************
 * Filename   : Wave.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity untuk mengatur gelombang dan tingkat kesulitan
 *************************************************/

package model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kesulitan naik linear per wave dengan batas: parameter naik pakai min(awal + (wave-1) × naik, batas),
 * parameter turun pakai max(awal - (wave-1) × turun, batas); dengan min, nilainya langsung jatuh ke batas.
 *
 * | Parameter            | Awal | Per wave        | Batas |
 * |----------------------|------|-----------------|-------|
 * | Jumlah destroyer     | 6    | +2              | 30    |
 * | Jeda spawn (detik)   | 2.5  | -0.2            | 0.8   |
 * | Pengali kecepatan    | 1.0  | +0.05           | 2.0   |
 * | HP destroyer         | 3    | +1 tiap 2 wave  | 8     |
 * | Peluang spesial      | 0.10 | +0.10           | 0.30  |
 * | Peluang penembak     | 0.20 | +0.05           | 0.30  |
 * | Jeda serang destroyer| 1.0  | -0.05           | 0.8   |
 * | Jeda api menyebar    | 8.0  | -0.5            | 3.0   |
 * | Jumlah warrior       | 6    | +2              | 30    |
 * | Jeda spawn warrior   | 2.5  | -0.1            | 1.0   |
 * | Bonus HP warrior     | 0    | +1 tiap 3 wave  | 3     |
 *
 * Nilai awal disetel lewat uji bot: paket 8 destroyer / jeda 2 s terlalu sulit, nilai lebih rendah terlalu mudah.
 * Target: akhir wave 1 ±20–30% terbakar.
 *
 * Batas disetel karena destroyer menguat di tiga sumbu yang saling mengali (jumlah × HP × kecepatan serang).
 * Agar kesulitan tidak melonjak, jeda serang dibatasi 0,8 s dan warrior ikut menguat lewat HP.
 * Hasil di wave 11: Pemadam (HP 6) vs destroyer HP 8 → Pemadam menang tipis (4,0 s vs 4,8 s).
 *
 * Jeda api menyebar awal 8 s, karena hanya Pemadam yang memadamkan api. Api menyebar tiap jeda sampai
 * hangus di Api.LAMA_HANGUS (12 s), jadi jeda ≥ 6 = 1 api anak, jeda < 6 = 2 api anak (api berlipat ganda).
 * Dengan awal 6, lipat ganda sudah mulai wave 2 (5,5 s); dengan awal 8 baru mulai wave 6.
 * Uji bot "peran" (Penjaga → destroyer, Pemadam → api): kalah wave 1 7,5%, median wave kalah 3.
 *
 * Jumlah warrior sama dengan jumlah destroyer (pilihan Dani "1:1"). Dengan rasio 2:1, mayoritas kalah di
 * wave 2–3 (destroyer 8 vs warrior 4).
 * Catatan: warrior yang selamat tetap di peta antar-wave (destroyer tidak), jadi di lapangan warrior bisa lebih banyak.
 */
public class Wave {

    public static final double JEDA_ANTAR_WAVE = 5.0; // detik istirahat

    private int nomor;
    private double timerJeda; // sisa detik istirahat (hitung mundur), 0 = wave berjalan

    // Komposisi: dua bunker, logika hitung mundur yang sama, parameter jumlah & jeda yang berbeda.
    private final JadwalSpawn jadwalDestroyer = new JadwalSpawn();
    private final JadwalSpawn jadwalWarrior = new JadwalSpawn();

    // Kantong acak jenis destroyer: komposisi wave tetap = kuota dari tabel, hanya urutannya yang diacak.
    // Tanpa kantong (tiap destroyer diundi bebas), wave yang sama bisa berisi 0 atau 3 penembak tergantung nasib.
    private KantongAcak<JenisDestroyer> kantongDestroyer;
    // Pecahan kuota yang belum menjadi destroyer utuh, dibawa ke wave berikutnya (mis. wave 1: 6 × 10% = 0,6 spesial
    // → 0 sekarang, 0,6 ikut dihitung di wave 2). Jumlah total spesial/penembak dalam jangka panjang tetap sesuai tabel.
    private double sisaSpesial;
    private double sisaPenembak;

    /** @param bonusWarriorAwal warrior tambahan khusus wave 1, dari Pangkat (manfaat achievement total) */
    public Wave(int bonusWarriorAwal) {
        this.nomor = 1;
        jadwalDestroyer.isi(jumlahDestroyer());
        isiKantongDestroyer();
        jadwalWarrior.isi(jumlahWarrior() + bonusWarriorAwal);
        // Wave 1 TANPA istirahat dan destroyer keluar lebih dulu (pilihan Dani "opsi A"): destroyer pertama
        // di 2,5 s, warrior baru mulai dijadwalkan setelahnya (lihat waktunyaWarrior) → warrior 5,0 s, 7,5 s, 10,0 s.
        timerJeda = 0;
    }

    /** Dipanggil sekali per frame, sebelum waktunyaDestroyer / waktunyaWarrior. */
    public void perbarui(double dt) {
        if (timerJeda > 0) {
            timerJeda -= dt;
        }
    }

    /** @return true jika pada frame ini harus muncul satu destroyer baru */
    public boolean waktunyaDestroyer(double dt) {
        return timerJeda <= 0 && jadwalDestroyer.perbarui(dt, jedaSpawn());
    }

    /**
     * Berbeda dengan destroyer, jadwal warrior TIDAK ditahan jeda istirahat: Bunker Eco Warrior bersiap
     * selama istirahat, jadi warrior sudah berjaga saat destroyer wave berikutnya datang.
     * Pengecualian wave 1: jadwal warrior ditahan sampai destroyer pertama keluar (permainan dibuka oleh serangan).
     *
     * @param petaKosong tidak ada warrior di peta. Jika jatah wave sudah habis, bunker tetap mengirim satu
     *                   warrior cadangan (dengan jeda biasa); tanpa ini permainan buntu: destroyer tidak bisa
     *                   dilumpuhkan, wave tidak pernah berganti, dan jatah warrior baru tidak pernah datang.
     * @return true jika pada frame ini harus muncul satu warrior baru
     */
    public boolean waktunyaWarrior(double dt, boolean petaKosong) {
        if (nomor == 1 && jadwalDestroyer.getSisa() == jumlahDestroyer()) {
            return false; // wave 1: belum ada destroyer yang keluar
        }
        if (petaKosong && jadwalWarrior.getSisa() == 0) {
            jadwalWarrior.isi(1);
        }
        return jadwalWarrior.perbarui(dt, jedaSpawnWarrior());
    }

    /** Wave selesai saat ini 0 dan semua destroyer sudah habis (dicek Presenter). */
    public int getSisaDestroyer() {
        return jadwalDestroyer.getSisa();
    }

    /** Nomor bertambah, kedua jadwal diisi ulang, lalu mulai jeda istirahat. Sisa warrior wave lama hangus. */
    public void mulaiWaveBerikutnya() {
        nomor++;
        jadwalDestroyer.isi(jumlahDestroyer()); // sudah memakai nomor yang baru
        isiKantongDestroyer();
        jadwalWarrior.isi(jumlahWarrior());
        timerJeda = JEDA_ANTAR_WAVE;
    }

    /** @return jenis destroyer berikutnya dari kantong wave ini (dipanggil Presenter tiap spawn) */
    public JenisDestroyer ambilJenisDestroyer() {
        return kantongDestroyer.ambil();
    }

    /**
     * Kuota = jumlah destroyer × peluang, dibulatkan ke bawah; sisanya penyembur api.
     * Contoh wave 1: 6 × 0,10 = 0,6 → 0 spesial; 6 × 0,20 = 1,2 → 1 penembak; 5 penyembur.
     */
    private void isiKantongDestroyer() {
        int jumlah = jumlahDestroyer();
        sisaSpesial += jumlah * peluangSpesial();
        sisaPenembak += jumlah * peluangPenembak();
        // + 1e-9: hasil kali double bisa 2,9999999 padahal seharusnya 3, jangan sampai terbulat ke 2.
        int spesial = (int) (sisaSpesial + 1e-9);
        int penembak = (int) (sisaPenembak + 1e-9);
        sisaSpesial -= spesial;
        sisaPenembak -= penembak;

        List<JenisDestroyer> komposisi = new ArrayList<>();
        komposisi.addAll(Collections.nCopies(spesial, JenisDestroyer.SPESIAL));
        komposisi.addAll(Collections.nCopies(penembak, JenisDestroyer.PENEMBAK));
        // Peluang spesial + penembak ≤ 0,60, jadi penyembur selalu ≥ 40% dan nilai ini tidak pernah negatif.
        komposisi.addAll(Collections.nCopies(jumlah - spesial - penembak, JenisDestroyer.PENYEMBUR));
        kantongDestroyer = new KantongAcak<>(komposisi);
    }

    // Parameter kesulitan wave saat ini, mengikuti tabel di atas.
    // Dipakai (nomor - 1) agar wave 1 memakai nilai awal persis.

    public int jumlahDestroyer() {
        return Math.min(6 + (nomor - 1) * 2, 30);
    }

    /** Detik antar-destroyer keluar dari bunker: 2,5 s, −0,2 s per wave, paling cepat 0,8 s. */
    public double jedaSpawn() {
        return Math.max(2.5 - (nomor - 1) * 0.2, 0.8);
    }

    /** Pengali kecepatan destroyer (dikali KECEPATAN_DESTROYER di Presenter): 1,0×, +5% per wave, batas 2,0×. */
    public double pengaliKecepatan() {
        return Math.min(1.0 + (nomor - 1) * 0.05, 2.0);
    }

    /** HP destroyer yang lahir di wave ini: 3, +1 tiap 2 wave, batas 8. */
    public int hpDestroyer() {
        // Pembagian int membulatkan ke bawah: wave 1–2 → 3, wave 3–4 → 4, dst.
        return Math.min(3 + (nomor - 1) / 2, 8);
    }

    /**
     * Porsi destroyer spesial (penembak yang langsung menyerang Bunker Eco Warrior). Dipakai sebagai
     * kuota per wave (isiKantongDestroyer), bukan peluang undian per destroyer; nama method dipertahankan.
     */
    public double peluangSpesial() {
        return Math.min(0.10 + (nomor - 1) * 0.10, 0.30);
    }

    /**
     * Peluang DestroyerPenembak. Batas spesial (0,30) + batas penembak (0,30) = 0,60, jadi penyembur api biasa
     * selalu minimal 40%.
     */
    public double peluangPenembak() {
        return Math.min(0.20 + (nomor - 1) * 0.05, 0.30);
    }

    /** Detik antar-serangan destroyer ke warrior / bunker; mencapai batas 0,8 s di wave 5. */
    public double jedaSerangDestroyer() {
        return Math.max(1.0 - (nomor - 1) * 0.05, 0.8);
    }

    /**
     * Detik sampai api menyebar ke pohon sehat terdekat: 8 s, −0,5 s per wave, batas 3 s. Api hangus setelah 12 s,
     * jadi jeda ≥ 6 s = paling banyak 1 anak api, < 6 s = 2 anak (penyebaran berlipat ganda mulai wave 6).
     */
    public double jedaSebarApi() {
        return Math.max(8.0 - (nomor - 1) * 0.5, 3.0);
    }

    /** Sama dengan jumlahDestroyer (rasio spawn 1:1): 6, 8, 10, ... batas 30. */
    public int jumlahWarrior() {
        return jumlahDestroyer();
    }

    /** Tambahan HP warrior yang lahir di wave ini: wave 1–3 → 0, 4–6 → 1, 7–9 → 2, 10+ → 3. */
    public int bonusHpWarrior() {
        return Math.min((nomor - 1) / 3, 3);
    }

    /** Detik antar-warrior keluar dari Bunker Eco Warrior: 2,5 s, −0,1 s per wave, paling cepat 1,0 s. */
    public double jedaSpawnWarrior() {
        return Math.max(2.5 - (nomor - 1) * 0.1, 1.0);
    }

    public int getNomor() {
        return nomor;
    }
}
