/*************************************************
 * Filename   : Pangkat.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-28
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum pangkat pemain dari achievement total (manfaat permainan berikutnya)
 *************************************************/

package model.entity;

/**
 * Manfaat achievement untuk permainan berikutnya (soal): achievement total di tachievement menentukan pangkat,
 * dan setiap pangkat memberi keuntungan awal yang bertumpuk (pangkat tinggi juga punya bonus pangkat di bawahnya).
 *
 * | Pangkat        | Syarat | Bonus                                             |
 * |----------------|--------|---------------------------------------------------|
 * | Relawan        | 0      | -                                                 |
 * | Ranger senior  | 1500   | + 1 warrior tambahan di wave 1                    |
 * | Komandan hutan | 3000   | + HP Bunker Eco Warrior +20%, bantuan Helikopter  |
 * | Legenda hutan  | 5000   | bantuan Pesawat (Helikopter tetap tersedia)       |
 *
 * Bantuan udara terbuka lewat JenisBantuan.terbukaUntuk(pangkat): tiap jenis punya kartu & pendinginan sendiri.
 * Bonus sengaja kecil dan berbatas agar pemain lama tetap tertantang (sama seperti batas atas di Wave).
 * Urutan konstanta = urutan syarat dari kecil ke besar; dari() bergantung pada urutan ini.
 * Level Ranger (500, membuka Penjaga Hutan) dihapus 1 Des bersama sistem unlock warrior.
 */
public enum Pangkat {

    RELAWAN(0, 0, 0),
    RANGER_SENIOR(1500, 1, 0),
    KOMANDAN_HUTAN(3000, 1, 20),
    // Bonus warrior & HP bunker sama dengan Komandan (bertumpuk). Bantuan udara diatur JenisBantuan, bukan di sini.
    LEGENDA_HUTAN(5000, 1, 20);

    private final int syaratAchievement;
    private final int bonusWarriorAwal;   // warrior tambahan di jatah wave 1
    private final int bonusHpBunkerPersen; // persen tambahan HP maks Bunker Eco Warrior

    Pangkat(int syaratAchievement, int bonusWarriorAwal, int bonusHpBunkerPersen) {
        this.syaratAchievement = syaratAchievement;
        this.bonusWarriorAwal = bonusWarriorAwal;
        this.bonusHpBunkerPersen = bonusHpBunkerPersen;
    }

    /** Pangkat tertinggi yang syaratnya terpenuhi oleh achievement total. */
    public static Pangkat dari(int achievementTotal) {
        Pangkat hasil = RELAWAN;
        for (Pangkat p : values()) { // values() urut sesuai deklarasi: syarat kecil → besar
            if (achievementTotal >= p.syaratAchievement) {
                hasil = p;
            }
        }
        return hasil;
    }

    /** @return pangkat berikutnya, atau null jika sudah tertinggi */
    public Pangkat berikutnya() {
        return ordinal() + 1 < values().length ? values()[ordinal() + 1] : null;
    }

    public int getSyaratAchievement() {
        return syaratAchievement;
    }

    public int getBonusWarriorAwal() {
        return bonusWarriorAwal;
    }

    public int getBonusHpBunkerPersen() {
        return bonusHpBunkerPersen;
    }
}
