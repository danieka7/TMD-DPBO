/*************************************************
 * Filename   : DataAchievement.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity untuk menampung satu baris tabel tachievement
 *************************************************/

package model.entity;

/**
 * Satu baris tachievement (DTO) dari TabelAchievement untuk JTable di menu.
 * Atributnya final karena hanya dibaca; perubahan nilai lewat UPDATE di database.
 */
public class DataAchievement {

    private final String username;
    private final int destroyer;
    private final int fire;
    private final int achievement;

    /** Satu baris tabel tachievement apa adanya; semua field final karena hanya dibaca menu. */
    public DataAchievement(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    public String getUsername() {
        return username;
    }

    public int getDestroyer() {
        return destroyer;
    }

    public int getFire() {
        return fire;
    }

    public int getAchievement() {
        return achievement;
    }
}
