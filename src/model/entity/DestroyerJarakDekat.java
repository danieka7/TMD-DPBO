/*************************************************
 * Filename   : DestroyerJarakDekat.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-28
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, destroyer bersenjata penyembur api (flamethrower) jarak dekat
 *************************************************/

package model.entity;

/**
 * Penyembur api: perannya HANYA membakar pohon. Tidak menyerang warrior maupun bunker, karena memakai
 * bisaMenyerang() bawaan Destroyer (false); semburannya ke pohon digambar View dari getSasaranAktif().
 * Tidak pernah spesial: destroyer spesial menyerang bunker, dan itu tugas DestroyerPenembak.
 */
public class DestroyerJarakDekat extends Destroyer {

    private static final double JANGKAUAN = 40; // piksel, tepi ke tepi; jarak menyembur pohon

    /** spesial selalu false (lihat komentar kelas); jangkauan tetap JANGKAUAN. */
    public DestroyerJarakDekat(double x, double y, double kecepatan, int hpMaks, double jedaSerang) {
        super(x, y, kecepatan, hpMaks, false, JANGKAUAN, jedaSerang);
    }

    /** Pohon sudah disembur selama LAMA_MEMBAKAR, jadi langsung menyala (null). */
    @Override
    protected Tembakan bakar(Pohon pohon) {
        return null;
    }
}
