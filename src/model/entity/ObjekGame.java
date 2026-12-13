/*************************************************
 * Filename   : ObjekGame.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, kelas induk abstrak semua objek di peta
 *************************************************/

package model.entity;

/**
 * Induk abstrak semua objek di peta; posisi, ukuran, dan jarak ditulis sekali di sini.
 * Seluruh model/entity tidak boleh meng-import java.awt atau javax.swing (aturan MVP).
 */
public abstract class ObjekGame {

    // Pusat objek dalam piksel, sumbu y ke bawah seperti Swing.
    // double karena gerak per frame berupa pecahan; dengan int, unit lambat tidak bergerak.
    protected double x;
    protected double y;

    // Untuk hit test klik mouse dan tabrakan.
    protected double radius;

    // false = dihapus Presenter setelah iterasi list selesai;
    // menghapus di tengah loop memicu ConcurrentModificationException.
    protected boolean aktif;

    public ObjekGame(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.aktif = true;
    }

    /** Jarak Euclidean; dipakai mencari Eco Warrior terdekat dan pohon terdekat. */
    public double jarakKe(double tx, double ty) {
        // hypot(dx, dy) = akar(dx² + dy²), tanpa risiko overflow saat dikuadratkan.
        return Math.hypot(tx - x, ty - y);
    }

    public double jarakKe(ObjekGame lain) {
        return jarakKe(lain.x, lain.y);
    }

    /** Titik di dalam lingkaran objek; dipakai untuk klik mouse dan cek tembakan kena. */
    public boolean mengenai(double px, double py) {
        return jarakKe(px, py) <= radius;
    }

    /**
     * Boleh dijadikan target klik / tembakan. Bawaan: selama masih aktif.
     * Di-override Destroyer (destroyer LUMPUH tidak perlu ditembak lagi) → polymorphism,
     * sehingga EcoWarrior & Presenter cukup memanggil method ini tanpa instanceof.
     */
    public boolean bisaDitarget() {
        return aktif;
    }

    public void nonaktifkan() {
        aktif = false;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getRadius() {
        return radius;
    }

    public boolean isAktif() {
        return aktif;
    }
}
