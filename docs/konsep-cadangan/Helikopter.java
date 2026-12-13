/*************************************************
 * Filename   : Helikopter.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, Eco Warrior dengan bom air efek area
 *************************************************/

package model.entity;

/** Bom air efek area: semua api/destroyer dalam RADIUS_EFEK ikut kena. Jenis 3, bobot undian 2, terbuka saat achievement >= 500. */
public class Helikopter extends EcoWarrior {

    private static final double RADIUS = 16;
    private static final double KECEPATAN = 150;
    private static final int HP = 4;
    private static final double JANGKAUAN = 60;
    private static final double JEDA_TEMBAK = 1.5;

    private static final double KECEPATAN_AIR = 200;
    private static final int KERUSAKAN_AIR = 2;
    private static final double RADIUS_EFEK = 50; // piksel

    public Helikopter(double x, double y) {
        super(x, y, RADIUS, KECEPATAN, HP, JANGKAUAN, JEDA_TEMBAK);
    }

    @Override
    protected Tembakan tembak() {
        return new Tembakan(x, y, target, KECEPATAN_AIR, KERUSAKAN_AIR, RADIUS_EFEK);
    }
}
