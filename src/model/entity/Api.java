/*************************************************
 * Filename   : Api.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity untuk menampung data titik api
 *************************************************/

package model.entity;

/**
 * Titik api di atas pohon: bisa diklik sebagai target, padam oleh air, dan menambah skor fire.
 * Penyebaran ke pohon tetangga diurus Presenter karena butuh daftar semua pohon.
 */
public class Api extends ObjekGame {

    public static final double RADIUS = 12;

    // Keputusan §9 no. 3: api yang dibiarkan selama ini menghanguskan pohon (pohon tak bisa diselamatkan lagi).
    public static final double LAMA_HANGUS = 12.0; // detik; cukup singkat agar api terasa mendesak

    private final Pohon pohon;

    // Jumlah air yang dibutuhkan sampai padam.
    private int hp;

    // Detik menuju menyebar dan menuju pohon hangus.
    private double timerSebar;
    private double timerHangus;

    /**
     * Api menempel di pohon yang terbakar: posisinya disalin dari pohon itu, dan kedua timer mulai dari 0.
     *
     * @param hp jumlah air yang dibutuhkan sampai padam (Presenter memakai HP_API = 8)
     */
    public Api(Pohon pohon, int hp) {
        super(pohon.getX(), pohon.getY(), RADIUS);
        this.pohon = pohon;
        this.hp = hp;
        this.timerSebar = 0;
        this.timerHangus = 0;
    }

    /** @return true jika api padam karena air ini (Presenter lalu menambah skor fire) */
    public boolean terimaAir(int jumlahAir) {
        // Bom air (radiusEfek > 0) bisa mengenai api yang sama dua kali dalam satu frame; yang kedua diabaikan
        // agar skor fire tidak terhitung ganda.
        if (!aktif) {
            return false;
        }
        hp -= jumlahAir;
        if (hp <= 0) {
            pohon.padamkan();
            nonaktifkan();
            return true;
        }
        return false;
    }

    /**
     * @param jedaSebar detik sampai menyebar, dari Wave
     * @return true jika saatnya menyebar ke pohon tetangga (timer diulang dari 0)
     */
    public boolean perbarui(double dt, double jedaSebar) {
        timerHangus += dt;
        if (timerHangus >= LAMA_HANGUS) {
            // Api habis bersama pohonnya; pohon HANGUS tetap dihitung ke "hutan terbakar".
            pohon.hanguskan();
            nonaktifkan();
            return false;
        }

        timerSebar += dt;
        if (timerSebar >= jedaSebar) {
            timerSebar = 0;
            return true;
        }
        return false;
    }

    public Pohon getPohon() {
        return pohon;
    }

    public int getHp() {
        return hp;
    }
}
