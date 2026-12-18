/*************************************************
 * Filename   : Helikopter.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-02
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, bantuan udara yang melayang di satu titik dan menjatuhkan bom air
 *************************************************/

package model.entity;

/**
 * Bantuan pangkat Komandan hutan. Alurnya tiga tahap, dibedakan cukup dari sisaSiram dan posisi:
 *   1. sisaSiram > 0, belum sampai → terbang ke titik tujuan
 *   2. sisaSiram > 0, sudah sampai → melayang, menjatuhkan air tiap JEDA_SIRAM
 *   3. sisaSiram = 0              → terbang kembali ke pangkalan, lalu nonaktif (dihapus Presenter)
 *
 * Angka (asumsi, belum diuji bot): air 4 × 3 = 12 ≥ HP api 8, jadi api dalam radius padam pada siraman kedua
 * (±2 s setelah tiba, setara satu Pemadam), dan siraman ketiga menghabisi destroyer ber-HP ≤ 12 yang masih di area.
 */
public class Helikopter extends BantuanUdara {

    private static final double RADIUS = 14;          // piksel (hitbox tidak dipakai, hanya ukuran gambar)
    private static final double KECEPATAN = 500;      // piksel/detik, lebih cepat dari unit darat mana pun
    private static final double RADIUS_SIRAM = 150;
    private static final int AIR_PER_SIRAM = 4;
    private static final int JUMLAH_SIRAM = 5;
    private static final double JEDA_SIRAM = 1.0;     // detik
    // Dihitung sejak helikopter pulang; satu misi (terbang + 4 siraman + pulang) ±7–12 s, jadi satu siklus ±1 menit.
    private static final double LAMA_PENDINGINAN = 45; // detik

    private int sisaSiram = JUMLAH_SIRAM;
    private boolean sampai;     // sudah tiba di titik tujuan
    private double timerSiram;  // detik sejak tiba / siraman terakhir

    /** Lahir di pangkalan (x, y) = Bunker Eco Warrior; tujuan diisi saat kartu diberangkatkan. */
    public Helikopter(double x, double y) {
        super(x, y, RADIUS, KECEPATAN, RADIUS_SIRAM, AIR_PER_SIRAM, LAMA_PENDINGINAN);
    }

    @Override
    public boolean perbarui(double dt) {
        if (sisaSiram == 0) {
            if (bergerakMenuju(asalX, asalY, dt)) {
                nonaktifkan(); // sudah kembali ke pangkalan
            }
            return false;
        }

        if (!sampai) {
            sampai = bergerakMenuju(tujuanX, tujuanY, dt);
            return false; // timer baru jalan setelah tiba: siraman pertama menunggu satu jeda, seperti warrior
        }

        timerSiram += dt;
        if (timerSiram < JEDA_SIRAM) {
            return false;
        }
        timerSiram -= JEDA_SIRAM;
        sisaSiram--;
        return true;
    }

    @Override
    public boolean sedangMenyiram() {
        return sampai && sisaSiram > 0;
    }
}
