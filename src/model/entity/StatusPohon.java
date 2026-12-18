/*************************************************
 * Filename   : StatusPohon.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum kondisi pohon
 *************************************************/

package model.entity;

/**
 * Siklus: SEHAT → TERBAKAR (ada Api) → HANGUS (api dibiarkan terlalu lama) → TUNAS (setelah disiram warrior,
 * tidak otomatis) → SEHAT (tumbuh sendiri setelah beberapa detik).
 * TUNAS tidak bisa dibakar/diincar destroyer karena semua pencarian pohon hanya memilih SEHAT.
 * Persentase selain SEHAT (TERBAKAR + HANGUS + TUNAS) menentukan Game Over "seluruh hutan terbakar",
 * jadi hutan baru dianggap pulih setelah tunas tumbuh penuh.
 */
public enum StatusPohon {
    SEHAT,
    TERBAKAR,
    HANGUS,
    TUNAS
}
