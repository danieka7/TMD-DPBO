/*************************************************
 * Filename   : Pohon.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity untuk menampung data pohon
 *************************************************/

package model.entity;

/**
 * Objek diam yang diincar Destroyer; statusnya hanya berubah lewat method di bawah (enkapsulasi).
 * Pemulihan: pohon HANGUS tidak tumbuh sendiri. Pemain mengkliknya, warrior terdekat menyiramnya
 * sampai air terkumpul KEBUTUHAN_SIRAM → TUNAS, lalu tunas tumbuh sendiri selama LAMA_TUMBUH → SEHAT.
 */
public class Pohon extends ObjekGame {

    public static final double RADIUS = 14;

    // Pemadam (air 2) butuh 3 semprotan, Penjaga Hutan (air 1) butuh 6 tembakan.
    public static final int KEBUTUHAN_SIRAM = 6;
    public static final double LAMA_TUMBUH = 10.0; // detik dari TUNAS ke SEHAT

    // Bola api DestroyerPenembak yang harus kena sebelum pohon SEHAT menyala.
    public static final int KEBUTUHAN_BOLA_API = 3;

    private StatusPohon status;

    private int airTerkumpul;  // air yang sudah disiramkan selama HANGUS
    private int bolaApiDiterima; // bola api yang sudah kena selama SEHAT; bisa dari beberapa penembak
    private double timerTumbuh; // detik di status TUNAS

    /** Pohon baru selalu SEHAT; posisinya ditentukan Presenter (sebarPohon). */
    public Pohon(double x, double y) {
        super(x, y, RADIUS);
        this.status = StatusPohon.SEHAT;
    }

    /**
     * Air dari warrior yang menyiram (lewat Presenter). Hanya berpengaruh pada pohon HANGUS.
     *
     * @return true tepat saat pohon menjadi TUNAS (siraman cukup)
     */
    public boolean siram(int jumlahAir) {
        if (status != StatusPohon.HANGUS) {
            return false; // mis. dua tembakan air terbang bersamaan: yang kedua tiba setelah pohon jadi tunas
        }
        airTerkumpul += jumlahAir;
        if (airTerkumpul >= KEBUTUHAN_SIRAM) {
            status = StatusPohon.TUNAS;
            timerTumbuh = 0;
            return true;
        }
        return false;
    }

    /** Dipanggil Presenter tiap frame; hanya TUNAS yang berubah karena waktu. */
    public void perbarui(double dt) {
        if (status == StatusPohon.TUNAS) {
            timerTumbuh += dt;
            if (timerTumbuh >= LAMA_TUMBUH) {
                status = StatusPohon.SEHAT;
            }
        }
    }

    /**
     * TUNAS tidak bisa ditarget apa pun: kebal api, dan sudah tidak perlu disiram. Karena itu warrior yang menyiram
     * otomatis menganggap tugasnya selesai begitu pohon menjadi tunas (EcoWarrior memeriksa bisaDitarget()).
     * Status lain tetap bisa ditarget: SEHAT oleh bola api destroyer, HANGUS oleh air warrior.
     */
    @Override
    public boolean bisaDitarget() {
        return super.bisaDitarget() && status != StatusPohon.TUNAS;
    }

    /**
     * Bola api dari DestroyerPenembak (lewat Presenter), hanya untuk pohon SEHAT. Polanya sama dengan siram().
     *
     * @return true tepat saat bola api yang ke-KEBUTUHAN_BOLA_API kena; Presenter lalu menyalakan pohon
     */
    public boolean terimaBolaApi() {
        bolaApiDiterima++;
        return bolaApiDiterima >= KEBUTUHAN_BOLA_API;
    }

    /** Dipakai semua sumber api (bola api, semburan, api menyebar); hitungan bola api mulai dari 0 lagi. */
    public void bakar() {
        status = StatusPohon.TERBAKAR;
        bolaApiDiterima = 0;
    }

    /** Api di pohon ini dipadamkan sebelum hangus (dipanggil Api.terimaAir): pohon kembali SEHAT. */
    public void padamkan() {
        status = StatusPohon.SEHAT;
    }

    /** Dipanggil saat api dibiarkan terlalu lama. */
    public void hanguskan() {
        status = StatusPohon.HANGUS;
        airTerkumpul = 0;
    }

    public StatusPohon getStatus() {
        return status;
    }

    public int getAirTerkumpul() {
        return airTerkumpul;
    }
}
