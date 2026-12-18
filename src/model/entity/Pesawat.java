/*************************************************
 * Filename   : Pesawat.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-02
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, bantuan udara yang melintas lurus dan menyiram sepanjang jalur
 *************************************************/

package model.entity;

/**
 * Bantuan pangkat Legenda hutan. Berbeda dari Helikopter yang melayang di satu titik, pesawat tidak pernah berhenti:
 * terbang lurus dari pangkalan, melewati titik klik, sampai JARAK_LEWAT sesudahnya, lalu nonaktif.
 * Air dijatuhkan sepanjang lintasan, jadi yang padam berupa satu jalur panjang (cocok untuk api yang berderet).
 * Air 8 per siraman ≥ HP api 8, jadi api yang terkena sekali langsung padam.
 */
public class Pesawat extends BantuanUdara {

    private static final double RADIUS = 16;           // piksel, hanya ukuran gambar
    private static final double KECEPATAN = 450;       // piksel/detik
    private static final double RADIUS_SIRAM = 60;     // jalur selebar 2 × 60 = 120 px
    private static final int AIR_PER_SIRAM = 8;
    private static final double JEDA_SIRAM = 0.1;      // detik
    private static final double LAMA_PENDINGINAN = 60; // detik; lebih lama dari Helikopter karena lebih kuat

    public static final double JARAK_LEWAT = 300;      // piksel terbang melewati titik klik; public untuk bidikan View

    // Arah terbang (vektor satuan) dan titik akhir lintasan.
    // Dihitung sekali di perbarui pertama, karena tujuan baru diketahui setelah arahkanKe.
    private double arahX;
    private double arahY;
    private double akhirX;
    private double akhirY;
    private double jarakKeTujuan; // jarak pangkalan → titik klik
    private boolean lintasanSiap;

    // Mulai = JEDA_SIRAM agar siraman pertama jatuh tepat saat lepas landas.
    private double timerSiram = JEDA_SIRAM;

    /** Lahir di pangkalan (x, y) = Bunker Eco Warrior; lintasan dihitung di perbarui pertama setelah tujuan diisi. */
    public Pesawat(double x, double y) {
        super(x, y, RADIUS, KECEPATAN, RADIUS_SIRAM, AIR_PER_SIRAM, LAMA_PENDINGINAN);
    }

    @Override
    public boolean perbarui(double dt) {
        if (!lintasanSiap) {
            hitungLintasan();
        }
        if (bergerakMenuju(akhirX, akhirY, dt)) {
            nonaktifkan(); // ujung lintasan = ujung jalur siram
            return false;
        }
        timerSiram += dt;
        if (timerSiram < JEDA_SIRAM) {
            return false;
        }
        timerSiram -= JEDA_SIRAM;
        return true;
    }

    /**
     * Arah = garis pangkalan → titik klik. Klik tepat di pangkalan (jarak 0) tidak punya arah, jadi pesawat
     * terbang ke kiri (ke arah hutan, karena pangkalan di kanan atas).
     */
    private void hitungLintasan() {
        jarakKeTujuan = Math.hypot(tujuanX - asalX, tujuanY - asalY);
        if (jarakKeTujuan > 0) {
            arahX = (tujuanX - asalX) / jarakKeTujuan;
            arahY = (tujuanY - asalY) / jarakKeTujuan;
        } else {
            arahX = -1;
            arahY = 0;
        }
        double jarakTotal = jarakKeTujuan + JARAK_LEWAT;
        akhirX = asalX + arahX * jarakTotal;
        akhirY = asalY + arahY * jarakTotal;
        lintasanSiap = true;
    }

    /** Seluruh lintasan adalah jalur siram: menyiram selama masih terbang (perbarui menonaktifkan di ujungnya). */
    @Override
    public boolean sedangMenyiram() {
        return lintasanSiap;
    }

    /** Untuk View: badan pesawat diputar searah terbang. */
    public double getArahX() {
        return arahX;
    }

    public double getArahY() {
        return arahY;
    }
}
