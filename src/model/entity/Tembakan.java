/*************************************************
 * Filename   : Tembakan.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity untuk menampung data tembakan air
 *************************************************/

package model.entity;

/**
 * Proyektil air. Tanpa subkelas karena antar-jenis tembakan hanya beda angka, bukan perilaku.
 * Mengejar target (arah dihitung ulang tiap frame), bukan lurus: destroyer terus bergerak,
 * jadi tembakan lurus ke posisi lama bisa meleset dan terbang keluar layar.
 */
public class Tembakan extends ObjekGame {

    public static final double RADIUS = 4;

    private final ObjekGame target;

    private final double kecepatan;  // piksel/detik
    private final int kerusakan;     // air yang diberikan saat kena
    private final double radiusEfek; // 0 = hanya target; > 0 = semua objek dalam radius ini (bom air)

    // true = bola api DestroyerPenembak (melukai warrior); false = air Eco Warrior.
    // Cukup atribut, bukan subkelas: geraknya sama, hanya efek saat kena yang dibedakan Presenter.
    private final boolean dariDestroyer;

    /** Air milik Eco Warrior; overload agar subkelas warrior tidak perlu menulis argumen dariDestroyer = false. */
    public Tembakan(double x, double y, ObjekGame target,
                    double kecepatan, int kerusakan, double radiusEfek) {
        this(x, y, target, kecepatan, kerusakan, radiusEfek, false);
    }

    /** Konstruktor lengkap; dariDestroyer = true untuk bola api destroyer. */
    public Tembakan(double x, double y, ObjekGame target,
                    double kecepatan, int kerusakan, double radiusEfek, boolean dariDestroyer) {
        super(x, y, RADIUS);
        this.target = target;
        this.kecepatan = kecepatan;
        this.kerusakan = kerusakan;
        this.radiusEfek = radiusEfek;
        this.dariDestroyer = dariDestroyer;
    }

    /**
     * Bergerak menuju target. Jika target sudah tidak bisa ditarget (api padam / destroyer lumpuh),
     * tembakan hilang tanpa efek.
     *
     * @return true tepat saat kena target; Presenter lalu memberi air ke target (atau area sekitar)
     */
    public boolean perbarui(double dt) {
        if (!target.bisaDitarget()) {
            nonaktifkan();
            return false;
        }

        double langkah = kecepatan * dt;
        double jarak = jarakKe(target);

        // Kena = tepi tembakan menyentuh lingkaran target.
        if (jarak <= langkah + target.getRadius()) {
            x = target.getX();
            y = target.getY();
            nonaktifkan(); // sekali kena langsung habis
            return true;
        }

        x += (target.getX() - x) / jarak * langkah;
        y += (target.getY() - y) / jarak * langkah;
        return false;
    }

    public ObjekGame getTarget() {
        return target;
    }

    public int getKerusakan() {
        return kerusakan;
    }

    public double getRadiusEfek() {
        return radiusEfek;
    }

    public boolean isDariDestroyer() {
        return dariDestroyer;
    }
}
