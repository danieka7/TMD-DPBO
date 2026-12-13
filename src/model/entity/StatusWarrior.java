/*************************************************
 * Filename   : StatusWarrior.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum status FSM Eco Warrior
 *************************************************/

package model.entity;

/**
 * Alur: PATROLI → BERGERAK (target di luar jangkauan) → MENYERANG (di dalam jangkauan);
 * target padam/lumpuh → target baru di dekatnya (BERGERAK), atau BERGERAK tanpa target
 * (menuju lokasi tugas terakhir bila masih jauh) → PATROLI di sekitar lokasi itu.
 * PATROLI = tanpa target, berjalan pelan di sekitar pos jaga (menggantikan DIAM yang hanya berdiri).
 * enum, bukan int/String: nilainya dicek compiler dan bisa langsung dipakai di switch.
 */
public enum StatusWarrior {
    PATROLI,
    BERGERAK,
    MENYERANG
}
