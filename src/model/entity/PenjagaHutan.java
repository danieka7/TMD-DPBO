/*************************************************
 * Filename   : PenjagaHutan.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, Eco Warrior tahan lama bersenjata butiran air, spesialis melumpuhkan destroyer
 *************************************************/

package model.entity;

/**
 * Spesialis destroyer: menembakkan butiran air (proyektil yang terbang ke target) dengan kerusakan 2 ke destroyer.
 * Revisi 5 Des: hanya menangani destroyer dan memperbaiki bunker; tidak bisa memadamkan api maupun menyiram pohon
 * hangus (itu tugas Pemadam). HP besar tapi lambat, cocok menghadapi DestroyerPenembak yang balas menembak.
 * Jenis 2, bobot undian 3.
 */
public class PenjagaHutan extends EcoWarrior {

    private static final double RADIUS = 12;
    private static final double KECEPATAN = 80;
    private static final int HP = 8;
    private static final double JANGKAUAN = 90;
    private static final double JEDA_TEMBAK = 0.7;

    private static final double KECEPATAN_AIR = 300;

    // Spesialisasi: kuat ke destroyer. Revisi 5 Des: air ke api (dulu 1) dihapus karena api bukan tugasnya lagi.
    private static final int AIR_KE_DESTROYER = 2;
    private static final int AIR_KE_BUNKER = 1;    // 1 poin perbaikan per tembakan

    /** @param bonusHp dari Wave.bonusHpWarrior(): warrior di wave tinggi lahir lebih tahan */
    public PenjagaHutan(double x, double y, int bonusHp) {
        super(x, y, RADIUS, KECEPATAN, HP + bonusHp, JANGKAUAN, JEDA_TEMBAK);
    }

    /** Butiran air berangkat dari posisi warrior; radiusEfek 0: hanya mengenai target. */
    @Override
    protected Tembakan tembak() {
        return new Tembakan(x, y, target, KECEPATAN_AIR, airKe(target), 0);
    }

    @Override
    protected int airKe(ObjekGame sasaran) {
        // Sasaran Penjaga Hutan hanya destroyer & bunker (lihat bisaMenangani).
        return sasaran instanceof Destroyer ? AIR_KE_DESTROYER : AIR_KE_BUNKER;
    }

    /** Revisi 5 Des: hanya destroyer dan bunker; api & pohon hangus ditolak (polymorphism, tanpa instanceof di Presenter). */
    @Override
    public boolean bisaMenangani(ObjekGame sasaran) {
        return sasaran instanceof Destroyer || sasaran instanceof Bunker;
    }

    /** Sasaran lanjutan Penjaga Hutan: destroyer. */
    @Override
    public boolean lebihSuka(ObjekGame sasaran) {
        return sasaran instanceof Destroyer;
    }

    /** Peran kedua (5 Des): memperbaiki bunker. Tembakannya ke bunker = 1 poin perbaikan (AIR_KE_BUNKER). */
    @Override
    public boolean bisaMemperbaiki() {
        return true;
    }
}
