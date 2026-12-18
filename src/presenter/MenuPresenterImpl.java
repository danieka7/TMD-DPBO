/*************************************************
 * Filename   : MenuPresenterImpl.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package presenter, penengah antara view menu dan tabel tachievement
 *************************************************/

package presenter;

import java.sql.SQLException;

import model.database.TabelAchievement;
import view.KontrakMenuView;

/** Berjalan di EDT karena dipanggil event tombol; query-nya kecil, jadi tidak perlu thread terpisah. */
public class MenuPresenterImpl implements KontrakMenuPresenter {

    // Sama dengan kolom username di database, VARCHAR(50).
    private static final int PANJANG_MAKS_USERNAME = 50;

    private final KontrakMenuView view;
    private final TabelAchievement tabel;

    /** View disimpan lewat interface kontrak; akses tabel tachievement lewat TabelAchievement (Model). */
    public MenuPresenterImpl(KontrakMenuView view) {
        this.view = view;
        this.tabel = new TabelAchievement();
    }

    @Override
    public void muatData() {
        try {
            view.tampilkanData(tabel.ambilSemua());
        } catch (SQLException e) {
            // DB mati atau belum diimpor: cukup beri tahu pengguna, program tetap berjalan.
            view.tampilkanPesan("Gagal memuat data achievement.\n"
                    + "Pastikan MySQL di XAMPP menyala dan database sudah diimpor.\n\n" + e.getMessage());
        }
    }

    @Override
    public void playDiklik(String username) {
        // Username diketik bebas oleh pengguna, jadi divalidasi di sini.
        String nama = username.trim();

        if (nama.isEmpty()) {
            view.tampilkanPeringatan("Username tidak boleh kosong.");
            return;
        }
        if (nama.length() > PANJANG_MAKS_USERNAME) {
            view.tampilkanPeringatan("Username maksimal " + PANJANG_MAKS_USERNAME + " karakter.");
            return;
        }
        view.tampilkanPeringatan(""); // username sah: hapus peringatan lama agar tidak tersisa saat kembali ke menu

        // Sesuai soal: username disimpan hanya saat Play diklik.
        try {
            tabel.daftarkanJikaBelum(nama);
        } catch (SQLException e) {
            view.tampilkanPesan("Gagal menyimpan username.\n\n" + e.getMessage());
            return; // tanpa username di DB, hasil permainan nanti tidak bisa disimpan
        }

        view.bukaLayarGame(nama);
    }

    @Override
    public void quitDiklik() {
        // Musik tidak perlu dihentikan manual: System.exit mematikan JVM beserta thread audio Java Sound.
        System.exit(0);
    }
}
