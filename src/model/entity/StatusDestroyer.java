/*************************************************
 * Filename   : StatusDestroyer.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, enum status FSM Destroyer
 *************************************************/

package model.entity;

/**
 * Alur pohon : MENCARI_POHON → BERJALAN → MEMBAKAR → MENCARI_POHON.
 * Dua alur di bawah hanya untuk destroyer penyerang (bisaMenyerang() = penembak); penyembur api hanya alur pohon.
 * Alur bunker: BERJALAN (ke bunker) → MENYERANG_BUNKER (penembak spesial, atau saat tak ada pohon sehat).
 * Alur warrior: (penembak biasa) warrior masuk radius incar → MENYERANG_WARRIOR → warrior mati/menjauh → MENCARI_POHON.
 * Dari status mana pun → LUMPUH saat HP habis; diam sebentar lalu hilang (keputusan §9 no. 2).
 */
public enum StatusDestroyer {
    MENCARI_POHON,
    BERJALAN,
    MEMBAKAR,
    MENYERANG_BUNKER,
    MENYERANG_WARRIOR,
    LUMPUH
}
