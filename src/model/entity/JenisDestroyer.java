/*************************************************
 * Filename   : JenisDestroyer.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-05
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum jenis destroyer yang bisa dihasilkan bunker destroyer
 *************************************************/

package model.entity;

/**
 * Isi kantong acak destroyer (lihat Wave) sekaligus factory lewat buat(), sama seperti JenisWarrior:
 * Presenter cukup memanggil jenis.buat(...) tanpa if/switch per jenis.
 */
public enum JenisDestroyer {

    /** Penembak spesial: langsung menembaki Bunker Eco Warrior. */
    SPESIAL {
        @Override
        public Destroyer buat(double x, double y, double kecepatan, int hp, double jedaSerang, Bunker bunkerWarrior) {
            Destroyer d = new DestroyerPenembak(x, y, kecepatan, hp, true, jedaSerang);
            d.setTargetBunker(bunkerWarrior);
            return d;
        }
    },
    /** Penembak biasa: membakar pohon + menembak warrior. */
    PENEMBAK {
        @Override
        public Destroyer buat(double x, double y, double kecepatan, int hp, double jedaSerang, Bunker bunkerWarrior) {
            return new DestroyerPenembak(x, y, kecepatan, hp, false, jedaSerang);
        }
    },
    /** Penyembur api: hanya membakar pohon. */
    PENYEMBUR {
        @Override
        public Destroyer buat(double x, double y, double kecepatan, int hp, double jedaSerang, Bunker bunkerWarrior) {
            return new DestroyerJarakDekat(x, y, kecepatan, hp, jedaSerang);
        }
    };

    /**
     * Diisi oleh badan tiap konstanta enum di atas.
     * @param bunkerWarrior sasaran destroyer SPESIAL; diabaikan jenis lain
     */
    public abstract Destroyer buat(double x, double y, double kecepatan, int hp, double jedaSerang, Bunker bunkerWarrior);
}
