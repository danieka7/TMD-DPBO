/*************************************************
 * Filename   : Bunker.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity untuk menampung data bunker
 *************************************************/

package model.entity;

/**
 * Dipakai untuk kedua bunker karena atribut dan perilakunya sama; perannya dibedakan posisi.
 * HP Bunker Eco Warrior habis = Game Over.
 */
public class Bunker extends ObjekGame {

    public static final double RADIUS = 50;
    // Lama (detik) bunker dianggap "sedang diserang" setelah tembakan terakhir: View menampilkan peringatan selama itu.
    public static final double LAMA_PERINGATAN = 2.0;
    // Repair: poin perbaikan per 1 HP. Penjaga Hutan memberi 1 poin tiap 0,7 s → 1 HP per 2,1 s,
    // lebih lambat dari satu destroyer spesial merusak (1 HP per ≤ 1 s), jadi repair tidak bisa menggantikan melumpuhkan.
    public static final int KEBUTUHAN_PERBAIKAN = 3;

    private int hp;
    private final int hpMaks;
    // Detik sejak kerusakan terakhir. Tak hingga = belum pernah diserang (tidak ada peringatan di awal permainan).
    private double waktuSejakDiserang = Double.POSITIVE_INFINITY;
    private int poinPerbaikan; // terkumpul menuju +1 HP; pola sama dengan Pohon.KEBUTUHAN_SIRAM

    /** Bunker baru dengan HP penuh. Hitbox radius RADIUS = badan bangunan pada sprite. */
    public Bunker(double x, double y, int hpMaks) {
        super(x, y, RADIUS);
        this.hpMaks = hpMaks;
        this.hp = hpMaks;
    }

    /** HP tidak turun di bawah 0. Penyebab kerusakan (keputusan §9 no. 1): destroyer yang menyerang bunker. */
    public void terimaKerusakan(int kerusakan) {
        hp = Math.max(0, hp - kerusakan);
        if (kerusakan > 0) {
            waktuSejakDiserang = 0; // memulai ulang peringatan; tiap tembakan baru memperpanjangnya
        }
    }

    /** Dipanggil game loop (Presenter) tiap frame: timer memakai dt yang sama dengan gerak unit, bukan jam dinding. */
    public void perbarui(double dt) {
        waktuSejakDiserang += dt;
    }

    /** True selama LAMA_PERINGATAN detik setelah kerusakan terakhir. */
    public boolean sedangDiserang() {
        return waktuSejakDiserang < LAMA_PERINGATAN;
    }

    /** Bunker rusak (HP belum penuh) dan belum hancur: boleh diklik untuk diperbaiki Penjaga Hutan. */
    public boolean perluPerbaikan() {
        return hp > 0 && hp < hpMaks;
    }

    /**
     * Tembakan perbaikan Penjaga Hutan mengenai bunker. Diabaikan selama bunker sedang diserang: penyerangnya
     * harus dilumpuhkan dulu, agar repair tidak bisa "mengejar" kerusakan tanpa melawan destroyer.
     * Poin yang sudah terkumpul tidak hilang saat diserang, hanya tidak bertambah.
     */
    public void perbaiki(int poin) {
        if (!perluPerbaikan() || sedangDiserang()) {
            return;
        }
        poinPerbaikan += poin;
        if (poinPerbaikan >= KEBUTUHAN_PERBAIKAN) {
            poinPerbaikan -= KEBUTUHAN_PERBAIKAN;
            hp++;
        }
        if (hp == hpMaks) {
            poinPerbaikan = 0; // sisa poin tidak disimpan untuk kerusakan berikutnya
        }
    }

    /** Poin yang masih dibutuhkan sampai HP penuh; dipakai Presenter untuk memilih Penjaga Hutan tercepat. */
    public int getSisaPerbaikan() {
        return (hpMaks - hp) * KEBUTUHAN_PERBAIKAN - poinPerbaikan;
    }

    /** Untuk efek yang memudar (kilatan, bingkai merah): 0 = baru saja kena. */
    public double getWaktuSejakDiserang() {
        return waktuSejakDiserang;
    }

    /** Syarat Game Over untuk Bunker Eco Warrior. */
    public boolean hancur() {
        return hp <= 0;
    }

    public int getHp() {
        return hp;
    }

    public int getHpMaks() {
        return hpMaks;
    }
}
