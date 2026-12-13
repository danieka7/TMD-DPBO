/*************************************************
 * Filename   : Pemadam.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, Eco Warrior cepat bersenjata selang, spesialis memadamkan api
 *************************************************/

package model.entity;

/**
 * Spesialis api: selang air (pancarannya digambar View selama MENYERANG) memadamkan api dalam 2 detik (sama dengan penyembur membakar pohon),
 * tetapi tidak bisa menyerang destroyer (revisi 5 Des). Cepat, HP kecil. Jenis 1, bobot undian 4.
 */
public class Pemadam extends EcoWarrior {

    private static final double RADIUS = 10;
    private static final double KECEPATAN = 90;   // piksel/detik
    private static final int HP = 3;
    private static final double JANGKAUAN = 80;    // piksel
    private static final double JEDA_TEMBAK = 0.5; // detik

    private static final double KECEPATAN_AIR = 280;

    // Spesialisasi: kuat ke api. Revisi 5 Des: tidak bisa menyerang destroyer sama sekali (lihat bisaMenangani),
    // jadi air ke destroyer (dulu 1) dihapus; destroyer sepenuhnya tugas PenjagaHutan.
    private static final int AIR_KE_API = 2;       // HP api 8 → 4 semprotan × 0,5 s = 2,0 s

    /** @param bonusHp dari Wave.bonusHpWarrior(): warrior di wave tinggi lahir lebih tahan */
    public Pemadam(double x, double y, int bonusHp) {
        super(x, y, RADIUS, KECEPATAN, HP + bonusHp, JANGKAUAN, JEDA_TEMBAK);
    }

    /**
     * Air selang langsung sampai: Tembakan dibuat tepat di posisi target, jadi kena pada frame yang sama
     * dan dihapus sebelum digambar. Tetap lewat Tembakan agar Presenter yang memberi air & menghitung skor.
     */
    @Override
    protected Tembakan tembak() {
        return new Tembakan(target.getX(), target.getY(), target, KECEPATAN_AIR, airKe(target), 0);
    }

    @Override
    protected int airKe(ObjekGame sasaran) {
        // Sasaran Pemadam hanya api & pohon hangus (destroyer ditolak bisaMenangani); pohon hangus diperlakukan seperti api.
        return AIR_KE_API;
    }

    /** Revisi 5 Des: Pemadam tidak bisa menyerang destroyer; klik destroyer hanya ditangani Penjaga Hutan. */
    @Override
    public boolean bisaMenangani(ObjekGame sasaran) {
        return !(sasaran instanceof Destroyer);
    }

    /**
     * Pemadam mendahulukan api karena air ke api 2 (ke destroyer hanya 1). Pohon hangus ikut (5 Des), karena airKe juga 2;
     * pohon tidak pernah jadi sasaran lanjutan (Presenter hanya mencari api & destroyer), jadi ini hanya memengaruhi kunci klik.
     */
    @Override
    public boolean lebihSuka(ObjekGame sasaran) {
        return sasaran instanceof Api || sasaran instanceof Pohon;
    }
}
