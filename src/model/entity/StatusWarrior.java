/*************************************************
 * Filename   : StatusWarrior.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum status FSM Eco Warrior
 *************************************************/

package model.entity;

/**
 * Status FSM Eco Warrior:
 *   PATROLI   : tanpa target, berjalan pelan di sekitar pos jaga.
 *   BERGERAK  : menuju target (di luar jangkauan), atau menuju pos jaga baru tanpa target.
 *   MENYERANG : target dalam jangkauan, menembak tiap jeda.
 * Target selesai → sasaran dekat berikutnya (BERGERAK), atau PATROLI di lokasi tugas terakhir.
 * enum, bukan int/String: nilainya dicek compiler dan bisa langsung dipakai di switch.
 */
public enum StatusWarrior {
    PATROLI,
    BERGERAK,
    MENYERANG
}
