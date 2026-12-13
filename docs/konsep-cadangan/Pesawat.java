/*************************************************
 * Filename   : Pesawat.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, Eco Warrior berjangkauan jauh
 *************************************************/

package model.entity;

/** Jangkauan sangat jauh dan kerusakan besar, tapi jeda tembak lama. Jenis 4, bobot undian 1, terbuka saat achievement >= 1500. */
public class Pesawat extends EcoWarrior {

    private static final double RADIUS = 18;
    private static final double KECEPATAN = 180;
    private static final int HP = 5;
    private static final double JANGKAUAN = 300;
    private static final double JEDA_TEMBAK = 2.5;

    private static final double KECEPATAN_AIR = 450;
    private static final int KERUSAKAN_AIR = 4;

    public Pesawat(double x, double y) {
        super(x, y, RADIUS, KECEPATAN, HP, JANGKAUAN, JEDA_TEMBAK);
    }

    @Override
    protected Tembakan tembak() {
        return new Tembakan(x, y, target, KECEPATAN_AIR, KERUSAKAN_AIR, 0);
    }
}
