/*************************************************
 * Filename   : BantuanUdara.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-02
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, kelas induk abstrak bantuan udara (manfaat Pangkat)
 *************************************************/

package model.entity;

/**
 * Bantuan udara di-deploy pemain lewat kartu di HUD (lihat StatusBantuan): terbang ke titik yang diklik, menyiram
 * area, lalu pulang; setelah itu kartu menunggu masa pendinginan. Objeknya dibuat lewat JenisBantuan.buat.
 * Sengaja BUKAN turunan EcoWarrior: tidak masuk daftar warrior, jadi tidak ikut dipilih klik target
 * ("klik → Eco Warrior terdekat" tetap harfiah) dan tidak dicari destroyer sebagai sasaran.
 * extends Unit agar gerak (bergerakMenuju) dan arah hadap untuk sprite dipakai ulang.
 *
 * Cara terbang & kapan menyiram diisi subkelas lewat perbarui() (dynamic binding); efek siramannya
 * (api padam, destroyer lumpuh, skor) tetap dihitung Presenter, sama seperti air dari warrior.
 */
public abstract class BantuanUdara extends Unit {

    // Pangkalan: titik kemunculan sekaligus tempat kembali.
    protected final double asalX;
    protected final double asalY;

    // Titik yang disiram, diisi Presenter lewat arahkanKe() dari klik pemain.
    protected double tujuanX;
    protected double tujuanY;

    private final double radiusSiram;     // semua api & destroyer dalam radius ini ikut kena
    private final int airPerSiram;
    private final double lamaPendinginan; // detik kartu menunggu setelah bantuan pulang

    /** Lahir di pangkalan (x, y); tujuan awal = pangkalan sampai arahkanKe dipanggil. */
    public BantuanUdara(double x, double y, double radius, double kecepatan,
                        double radiusSiram, int airPerSiram, double lamaPendinginan) {
        super(x, y, radius, kecepatan, 1); // HP tidak dipakai: bantuan udara tidak bisa diserang
        this.asalX = x;
        this.asalY = y;
        this.tujuanX = x;
        this.tujuanY = y;
        this.radiusSiram = radiusSiram;
        this.airPerSiram = airPerSiram;
        this.lamaPendinginan = lamaPendinginan;
    }

    /**
     * Tujuan diisi terpisah dari konstruktor: objek sudah dibuat saat kartu SIAP (radiusnya dipakai View untuk
     * lingkaran bidik), sedangkan tujuannya baru diketahui saat pemain mengklik peta.
     */
    public void arahkanKe(double x, double y) {
        this.tujuanX = x;
        this.tujuanY = y;
    }

    /**
     * Dipanggil tiap frame oleh game loop.
     * @return true jika frame ini menjatuhkan air di posisi bantuan saat ini
     */
    public abstract boolean perbarui(double dt);

    /** Untuk View: true selama bantuan berada di area siramnya (lingkaran area digambar). */
    public abstract boolean sedangMenyiram();

    /** Tidak pernah jadi target klik maupun tembakan. */
    @Override
    public boolean bisaDitarget() {
        return false;
    }

    public double getRadiusSiram() {
        return radiusSiram;
    }

    public int getAirPerSiram() {
        return airPerSiram;
    }

    /** Untuk View: bidikan Pesawat digambar searah garis pangkalan → kursor. */
    public double getAsalX() {
        return asalX;
    }

    public double getAsalY() {
        return asalY;
    }

    public double getLamaPendinginan() {
        return lamaPendinginan;
    }
}
