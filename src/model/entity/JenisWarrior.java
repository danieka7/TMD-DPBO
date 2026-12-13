/*************************************************
 * Filename   : JenisWarrior.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum data jenis Eco Warrior yang bisa dihasilkan bunker
 *************************************************/

package model.entity;

/**
 * Data tiap jenis warrior (bobot undian) sekaligus factory lewat buat().
 * Presenter cukup memanggil jenis.buat(x, y, bonusHp) tanpa switch; jenis baru cukup ditambah di file ini.
 * Semua jenis tersedia sejak awal (1 Des): Penjaga Hutan adalah counter DestroyerPenembak yang sudah muncul
 * di wave 1, jadi menguncinya di balik achievement membuat permainan pertama tidak adil.
 */
public enum JenisWarrior {

    PEMADAM(4) {
        @Override
        public EcoWarrior buat(double x, double y, int bonusHp) {
            return new Pemadam(x, y, bonusHp);
        }
    },
    PENJAGA_HUTAN(3) {
        @Override
        public EcoWarrior buat(double x, double y, int bonusHp) {
            return new PenjagaHutan(x, y, bonusHp);
        }
    };
    // Warrior hanya manusia. Helikopter (& rencana Pesawat) adalah BantuanUdara dari Pangkat, bukan jenis warrior.

    // Bobot = banyak salinan jenis ini di kantong acak warrior (5 Des; semula bobot undian bebas).
    // Porsi = bobot / jumlah bobot semua jenis. Jenis kuat dibuat lebih jarang, seperti destroyer spesial & penembak.
    private final int bobot;

    JenisWarrior(int bobot) {
        this.bobot = bobot;
    }

    /**
     * Diisi oleh badan tiap konstanta enum di atas.
     * @param bonusHp tambahan HP dari Wave.bonusHpWarrior(), ditetapkan saat lahir seperti HP destroyer
     */
    public abstract EcoWarrior buat(double x, double y, int bonusHp);

    public int getBobot() {
        return bobot;
    }
}
