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
     * Layar Game Over (Space maupun kalah) di atas peta terakhir; View sendiri yang kembali ke menu saat pemain
     * memilih tombolnya. Dipanggil setelah loop berhenti, jadi data tidak lagi diubah thread game dan aman dibaca EDT.
     *
     * @param alasan    alasan Game Over, atau null jika pemain menekan Space
     * @param tersimpan false jika akumulasi ke tachievement gagal (mis. MySQL mati)
     */
    void tampilkanRingkasan(String alasan, DataPermainan data, boolean tersimpan);

    /**
     * Tampilkan (true) atau tutup (false) menu jeda. Dipanggil dari EDT (tombolDitekan) maupun dari mulai(),
     * jadi implementasinya cukup menyimpan flag volatile lalu repaint.
     */
    void tampilkanJeda(boolean dijeda);

    /**
     * Bunyikan efek suara untuk event permainan. Presenter hanya menyebut event-nya; file dan volume urusan View.
     * Dipanggil dari thread game; pemutar tidak memakai komponen Swing, jadi tidak perlu invokeLater.
     */
    void mainkanEfek(JenisSuara jenis);
}
