/*************************************************
 * Filename   : JadwalSpawn.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-28
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, hitung mundur kemunculan satu jenis unit dalam satu wave
 *************************************************/

package model.entity;

/**
 * Berapa unit lagi yang harus keluar pada wave ini, dan kapan yang berikutnya keluar.
 * Wave memakai dua objek kelas ini (destroyer dan warrior), jadi logika hitung mundurnya cukup ditulis sekali.
 */
public class JadwalSpawn {

    private int sisa;     // unit yang belum keluar pada wave ini
    private double timer; // detik sejak unit terakhir keluar

    /** Dipanggil di awal setiap wave. */
    public void isi(int jumlah) {
        sisa = jumlah;
        timer = 0;
    }

    /**
     * @param jeda detik antar-kemunculan, dari Wave (makin pendek di wave tinggi)
     * @return true jika pada frame ini harus muncul satu unit baru
     */
    public boolean perbarui(double dt, double jeda) {
        if (sisa == 0) {
            return false;
        }
        timer += dt;
        if (timer >= jeda) {
            timer = 0;
            sisa--;
            return true;
        }
        return false;
    }

    public int getSisa() {
        return sisa;
    }
}
