/*************************************************
 * Filename   : Pemadam.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, Eco Warrior cepat bersenjata selang, spesialis memadamkan api
 *************************************************/

package model.entity;

/**
 * Spesialis api: cepat, HP kecil, bersenjata selang air.
 * Memadamkan api dalam 2 detik (sama dengan lama penyembur membakar pohon) dan menyiram pohon hangus.
 * Tidak bisa menyerang destroyer; itu tugas PenjagaHutan.
 */
public class Pemadam extends EcoWarrior {

    private static final double RADIUS = 10;
    private static final double KECEPATAN = 90;   // piksel/detik
    private static final int HP = 3;
    private static final double JANGKAUAN = 80;    // piksel
    private static final double JEDA_TEMBAK = 0.5; // detik

    private static final double KECEPATAN_AIR = 280;

    // Tidak ada nilai air ke destroyer karena Pemadam menolak destroyer (lihat bisaMenangani).
    private static final int AIR_KE_API = 2;       // HP api 8 → 4 semprotan × 0,5 s = 2,0 s

    /** @param bonusHp dari Wave.bonusHpWarrior(): warrior di wave tinggi lahir lebih tahan */
    public Pemadam(double x, double y, int bonusHp) {
        super(x, y, RADIUS, KECEPATAN, HP + bonusHp, JANGKAUAN, JEDA_TEMBAK);
    }

    /**
     * Air selang langsung sampai: Tembakan dibuat tepat di posisi target, jadi kena pada frame yang sama.
     * Tetap lewat Tembakan agar pemberian air dan skor diurus Presenter di satu tempat.
     */
    @Override
    protected Tembakan tembak() {
        return new Tembakan(target.getX(), target.getY(), target, KECEPATAN_AIR, airKe(target), 0);
    }

    /** Sasaran Pemadam hanya api dan pohon hangus; keduanya menerima air yang sama. */
    @Override
    protected int airKe(ObjekGame sasaran) {
        return AIR_KE_API;
    }

    /** Pemadam tidak bisa menyerang destroyer; klik destroyer hanya ditangani Penjaga Hutan. */
    @Override
    public boolean bisaMenangani(ObjekGame sasaran) {
        return !(sasaran instanceof Destroyer);
    }

    /**
     * Sasaran favorit: api dan pohon hangus.
     * Pohon tidak pernah dicari sebagai sasaran lanjutan, jadi untuk pohon ini hanya berpengaruh ke kunci klik.
     */
    @Override
    public boolean lebihSuka(ObjekGame sasaran) {
        return sasaran instanceof Api || sasaran instanceof Pohon;
    }
}
