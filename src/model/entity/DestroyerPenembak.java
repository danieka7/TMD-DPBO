/*************************************************
 * Filename   : DestroyerPenembak.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-28
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, destroyer yang menembakkan bola api ke warrior dan bunker
 *************************************************/

package model.entity;

/**
 * Destroyer penyerang: membakar pohon dan menembakkan bola api ke warrior dan Bunker Eco Warrior.
 * Jangkauannya melebihi Pemadam (80) dan Penjaga Hutan (90), jadi warrior harus mendekat sambil ditembaki.
 */
public class DestroyerPenembak extends Destroyer {

    private static final double JANGKAUAN = 120;    // piksel, tepi ke tepi
    private static final double KECEPATAN_API = 220; // lebih lambat dari air, masih bisa dilihat datangnya

    /** @param spesial true = sejak lahir menuju dan menembaki Bunker Eco Warrior */
    public DestroyerPenembak(double x, double y, double kecepatan, int hpMaks, boolean spesial, double jedaSerang) {
        super(x, y, kecepatan, hpMaks, spesial, JANGKAUAN, jedaSerang);
    }

    /** Override polymorphic: penembak boleh mengincar warrior dan menyerang bunker (penyembur tidak). */
    @Override
    public boolean bisaMenyerang() {
        return true;
    }

    /** Bola api ke warrior atau bunker; efeknya diberikan Presenter saat kena. */
    @Override
    protected Tembakan serang(ObjekGame target, int kerusakan) {
        return new Tembakan(x, y, target, KECEPATAN_API, kerusakan, 0, true);
    }

    /**
     * Bola api ke pohon; pohon baru menyala pada bola api ke-3 (Pohon.KEBUTUHAN_BOLA_API).
     * Setelah menembak, FSM kembali ke MENCARI_POHON dan biasanya mendapat pohon yang sama lagi.
     */
    @Override
    protected Tembakan bakar(Pohon pohon) {
        return new Tembakan(x, y, pohon, KECEPATAN_API, 0, 0, true);
    }
}
