/*************************************************
 * Filename   : Unit.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, kelas induk abstrak objek yang bergerak dan ber-HP
 *************************************************/

package model.entity;

/**
 * Induk abstrak objek yang bergerak dan ber-HP (Destroyer dan Eco Warrior).
 * Dipisah dari ObjekGame karena pohon, api, dan bunker tidak bergerak.
 */
public abstract class Unit extends ObjekGame {

    // Piksel per detik, bukan per frame, agar kecepatan tidak bergantung FPS.
    protected double kecepatan;

    protected int hp;
    protected int hpMaks;

    // Untuk animasi jalan di View. Disimpan di Model karena keduanya keadaan unit (berapa jauh ia sudah berjalan,
    // ke mana terakhir ia bergerak), bukan keadaan tampilan; View cukup membacanya.
    private double jarakTempuh;    // total piksel yang sudah ditempuh lewat bergerakMenuju
    private boolean menghadapKiri; // arah horizontal gerak terakhir

    /** Unit baru dengan HP penuh; kecepatan dalam piksel per detik. */
    public Unit(double x, double y, double radius, double kecepatan, int hpMaks) {
        super(x, y, radius);
        this.kecepatan = kecepatan;
        this.hpMaks = hpMaks;
        this.hp = hpMaks;
    }

    /** @return true jika sudah sampai di titik tujuan */
    public boolean bergerakMenuju(double tx, double ty, double dt) {
        double langkah = kecepatan * dt; // jarak yang boleh ditempuh frame ini
        double jarak = jarakKe(tx, ty);

        // Gerak lurus vertikal (tx == x) tidak mengubah arah hadap, agar sprite tidak berbalik tanpa alasan.
        if (tx != x) {
            menghadapKiri = tx < x;
        }
        jarakTempuh += Math.min(jarak, langkah);

        // Sisa jarak lebih pendek dari langkah: pindah tepat ke tujuan,
        // supaya unit tidak melewati tujuan lalu bolak-balik.
        if (jarak <= langkah) {
            x = tx;
            y = ty;
            return true;
        }

        // (tx - x) / jarak = komponen vektor arah satuan (panjang 1), lalu dikali langkah.
        x += (tx - x) / jarak * langkah;
        y += (ty - y) / jarak * langkah;
        return false;
    }

    /** Dipakai Presenter untuk mendorong unit yang bertumpuk; batas peta sudah dihitung Presenter. */
    public void pindahKe(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** HP tidak turun di bawah 0. */
    public void terimaKerusakan(int kerusakan) {
        hp = Math.max(0, hp - kerusakan);
    }

    public int getHp() {
        return hp;
    }

    public int getHpMaks() {
        return hpMaks;
    }

    public double getJarakTempuh() {
        return jarakTempuh;
    }

    public boolean isMenghadapKiri() {
        return menghadapKiri;
    }
}
