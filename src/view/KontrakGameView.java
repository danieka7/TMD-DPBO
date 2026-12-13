/*************************************************
 * Filename   : KontrakGameView.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, interface kontrak tampilan permainan (dipanggil presenter)
 *************************************************/

package view;

import java.util.List;

import model.entity.DataPermainan;
import model.entity.ObjekGame;

/**
 * Semua method dipanggil dari thread game, bukan EDT, jadi operasi Swing dibungkus SwingUtilities.invokeLater.
 * Pengecualian: repaint() aman dipanggil dari thread mana pun.
 */
public interface KontrakGameView {

    /**
     * Simpan keadaan terbaru lalu repaint.
     *
     * @param salinanObjek salinan, bukan list asli, agar paintComponent di EDT tidak
     *                     mengiterasi list yang sedang diubah thread game
     */
    void gambar(List<ObjekGame> salinanObjek, DataPermainan data);

    /**
     * Ringkasan akhir sesi (Space maupun Game Over). Dipanggil setelah loop berhenti, jadi data tidak lagi diubah
     * thread game dan aman dibaca EDT.
     *
     * @param alasan    alasan Game Over, atau null jika pemain menekan Space
     * @param tersimpan false jika akumulasi ke tachievement gagal (mis. MySQL mati)
     */
    void tampilkanRingkasan(String alasan, DataPermainan data, boolean tersimpan);

    /** Setelah Space atau Game Over. */
    void kembaliKeMenu();
}
