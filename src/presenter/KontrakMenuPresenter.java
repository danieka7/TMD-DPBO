/*************************************************
 * Filename   : KontrakMenuPresenter.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package presenter, interface kontrak logika menu awal (dipanggil view)
 *************************************************/

package presenter;

/** View meneruskan aksi pengguna ke sini apa adanya. */
public interface KontrakMenuPresenter {

    /** Dipanggil setiap menu tampil. */
    void muatData();

    /** Validasi username, simpan jika baru, lalu mulai permainan. */
    void playDiklik(String username);

    /** Menutup program. */
    void quitDiklik();
}
