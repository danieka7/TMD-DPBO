/*************************************************
 * Filename   : Pesawat.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-02
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, bantuan udara yang melintas lurus dan menyiram sepanjang jalur
 *************************************************/

package model.entity;

/**
 * Bantuan pangkat Legenda hutan (Helikopter tetap tersedia lewat kartunya sendiri). Berbeda dari Helikopter yang melayang di satu titik,
 * pesawat tidak pernah berhenti: lepas landas dari pangkalan, terbang lurus melewati titik klik, lalu terus menjauh
 * dan nonaktif. Air dijatuhkan selama ia berada di jalur siram, yaitu PANJANG_JALUR piksel yang berpusat di
 * titik klik, sehingga yang padam berupa satu jalur memanjang (cocok untuk api yang menyebar berderet).
 *
 * Posisi di lintasan dibaca dari jarakTempuh warisan Unit, jadi Pesawat tidak perlu tahu ukuran peta.
 * Angka (asumsi, belum diuji bot): jatuh tiap 450 × 0,1 = 45 px dengan radius 60, jadi titik di tengah jalur
 * terkena ±2 kali; air 8 per siraman ≥ HP api 8 → api yang terkena satu kali pun langsung padam.
 */
public class Pesawat extends BantuanUdara {

    private static final double RADIUS = 16;           // piksel, hanya ukuran gambar
    private static final double KECEPATAN = 450;       // piksel/detik
    private static final double RADIUS_SIRAM = 60;     // jalur selebar 2 × 60 = 120 px
    private static final int AIR_PER_SIRAM = 8;
    private static final double JEDA_SIRAM = 0.1;      // detik
    private static final double LAMA_PENDINGINAN = 60; // detik; lebih lama dari Helikopter karena lebih kuat

    public static final double PANJANG_JALUR = 600;    // piksel; public agar View bisa menggambar bidikan jalur
    private static final double JARAK_PERGI = 400;     // piksel terbang setelah jalur siram sebelum nonaktif

    // Arah terbang (vektor satuan) dan titik akhir lintasan, dihitung sekali saat pertama diperbarui
    // (setelah Presenter memanggil arahkanKe).
    private double arahX;
    private double arahY;
    private double akhirX;
    private double akhirY;
    private double jarakKeTujuan; // jarak pangkalan → titik klik
    private boolean lintasanSiap;

    // Mulai = JEDA_SIRAM agar siraman pertama jatuh tepat saat memasuki jalur.
    private double timerSiram = JEDA_SIRAM;

    public Pesawat(double x, double y) {
        super(x, y, RADIUS, KECEPATAN, RADIUS_SIRAM, AIR_PER_SIRAM, LAMA_PENDINGINAN);
    }

    @Override
    public boolean perbarui(double dt) {
        if (!lintasanSiap) {
            hitungLintasan();
        }
        if (bergerakMenuju(akhirX, akhirY, dt)) {
            nonaktifkan(); // sudah jauh meninggalkan jalur siram
            return false;
        }
        if (!sedangMenyiram()) {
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
        double jarakTotal = jarakKeTujuan + PANJANG_JALUR / 2 + JARAK_PERGI;
        akhirX = asalX + arahX * jarakTotal;
        akhirY = asalY + arahY * jarakTotal;
        lintasanSiap = true;
    }

    /** Di dalam jalur siram: jarak tempuh berada dalam ±PANJANG_JALUR/2 dari titik klik. */
    @Override
    public boolean sedangMenyiram() {
        return lintasanSiap && Math.abs(getJarakTempuh() - jarakKeTujuan) <= PANJANG_JALUR / 2;
    }

    /** Untuk View: badan pesawat diputar searah terbang. */
    public double getArahX() {
        return arahX;
    }

    public double getArahY() {
        return arahY;
    }
}
