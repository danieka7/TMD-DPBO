/*************************************************
 * Filename   : JenisBantuan.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-05
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum jenis bantuan udara beserta syarat pangkat dan tombolnya
 *************************************************/

package model.entity;

/**
 * Setiap jenis bantuan udara punya kartu sendiri di HUD. Jenis terbuka jika pangkat pemain ≥ syaratnya, dan karena
 * bonus pangkat bertumpuk, pangkat tinggi memegang semua jenis di bawahnya (Legenda hutan: Helikopter DAN Pesawat).
 *
 * buat() diisi badan tiap konstanta (pola yang sama dengan JenisWarrior.buat), sehingga Presenter cukup
 * memegang JenisBantuan/BantuanUdara tanpa if per jenis. Jenis baru = satu konstanta baru di sini.
 */
public enum JenisBantuan {

    HELIKOPTER(Pangkat.KOMANDAN_HUTAN, 'h') {
        @Override
        public BantuanUdara buat(double x, double y) {
            return new Helikopter(x, y);
        }
    },
    PESAWAT(Pangkat.LEGENDA_HUTAN, 'p') {
        @Override
        public BantuanUdara buat(double x, double y) {
            return new Pesawat(x, y);
        }
    };

    private final Pangkat syarat; // pangkat minimal untuk membuka kartu ini
    private final char tombol;    // tombol keyboard kartu ini (huruf kecil), juga dikirim View saat kartu diklik

    JenisBantuan(Pangkat syarat, char tombol) {
        this.syarat = syarat;
        this.tombol = tombol;
    }

    /** @param x,y pangkalan bantuan (Bunker Eco Warrior) */
    public abstract BantuanUdara buat(double x, double y);

    /** Urutan konstanta Pangkat = urutan syarat kecil → besar, jadi cukup bandingkan ordinal (compareTo). */
    public boolean terbukaUntuk(Pangkat pangkat) {
        return pangkat.compareTo(syarat) >= 0;
    }

    public Pangkat getSyarat() {
        return syarat;
    }

    public char getTombol() {
        return tombol;
    }
}
