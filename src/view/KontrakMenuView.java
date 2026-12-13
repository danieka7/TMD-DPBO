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

    /** Mis. username kosong atau database gagal diakses. */
    void tampilkanPesan(String pesan);

    void bukaLayarGame(String username);
}
