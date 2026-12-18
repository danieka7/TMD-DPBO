/*************************************************
 * Filename   : KontrakMenuView.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, interface kontrak tampilan menu awal (dipanggil presenter)
 *************************************************/

package view;

import java.util.List;

import model.entity.DataAchievement;

/**
 * MenuPresenterImpl hanya mengenal interface ini, bukan PanelMenu, sehingga Presenter bebas Swing
 * dan tampilan bisa diganti tanpa mengubah Presenter (Dependency Inversion).
 */
public interface KontrakMenuView {

    /** Ditampilkan di JTable yang bisa di-scroll. */
    void tampilkanData(List<DataAchievement> daftar);

    /** Pesan penting berbentuk jendela, mis. database gagal diakses. */
    void tampilkanPesan(String pesan);

    /** Peringatan validasi username, tampil sebagai teks di menu (bukan jendela); "" = hapus peringatan. */
    void tampilkanPeringatan(String pesan);

    /** Username sah dan tersimpan: pindah ke layar permainan. */
    void bukaLayarGame(String username);
}
