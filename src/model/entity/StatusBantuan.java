/*************************************************
 * Filename   : StatusBantuan.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-02
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, status kartu bantuan udara (finite state machine)
 *************************************************/

package model.entity;

/**
 * Status satu kartu bantuan udara di HUD; tiap KartuBantuan (Helikopter, Pesawat) punya status sendiri.
 * Transisi (dikerjakan KartuBantuan, dipicu GamePresenterImpl):
 *   TERKUNCI (pangkat belum cukup, tetap selama sesi)
 *   SIAP ──tombol kartu (H/P) / klik kartu──▶ MEMBIDIK ──klik peta──▶ BERTUGAS ──pulang/pergi──▶ PENDINGINAN
 *        ──waktu habis──▶ SIAP
 *   MEMBIDIK ──tombol kartu / klik kartu, atau kartu lain mulai membidik──▶ SIAP (batal)
 */
public enum StatusBantuan {
    TERKUNCI,
    SIAP,
    MEMBIDIK,
    BERTUGAS,
    PENDINGINAN
}
