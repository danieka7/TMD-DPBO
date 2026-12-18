/*************************************************
 * Filename   : JenisWarrior.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum data jenis Eco Warrior yang bisa dihasilkan bunker
 *************************************************/

package model.entity;

/**
 * Data tiap jenis warrior (bobot di kantong acak) sekaligus factory lewat buat().
 * Presenter cukup memanggil jenis.buat(x, y, bonusHp) tanpa switch; jenis baru cukup ditambah di file ini.
 * Semua jenis tersedia sejak awal karena Penjaga Hutan dibutuhkan melawan DestroyerPenembak sejak wave 1.
 * Warrior hanya manusia; Helikopter dan Pesawat adalah BantuanUdara, bukan jenis warrior.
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

    // Banyak salinan jenis ini di kantong acak warrior; porsi = bobot / jumlah bobot semua jenis.
    // Jenis yang lebih kuat diberi bobot lebih kecil.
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
