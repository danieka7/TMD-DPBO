/*************************************************
 * Filename   : StatusPohon.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum kondisi pohon
 *************************************************/

package model.entity;

/**
 * Siklus pohon:
 *   SEHAT → TERBAKAR (ada Api) → HANGUS (api dibiarkan terlalu lama)
 *         → TUNAS (setelah disiram warrior) → SEHAT (tumbuh sendiri setelah beberapa detik).
 * Destroyer hanya mengincar pohon SEHAT, jadi TUNAS aman dari api.
 * Semua status selain SEHAT dihitung "terbakar" untuk Game Over: hutan baru pulih setelah tunas tumbuh penuh.
 */
public enum StatusPohon {
    SEHAT,
    TERBAKAR,
    HANGUS,
    TUNAS
}
