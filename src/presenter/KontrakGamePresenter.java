/*************************************************
 * Filename   : KontrakGamePresenter.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package presenter, interface kontrak logika permainan (dipanggil view)
 *************************************************/

package presenter;

/**
 * Dipanggil View dari EDT (event mouse/keyboard) saat thread game mengubah state yang sama,
 * jadi implementasinya harus melindungi state bersama, mis. dengan synchronized pada satu objek kunci.
 */
public interface KontrakGamePresenter {

    // Ukuran peta = ukuran layar (tanpa kamera geser), 16:9 seperti area tampil JendelaUtama.
    int LEBAR_PETA = 1280;
    int TINGGI_PETA = 720;

    // Sprite digambar View dengan jari-jari radius × SKALA_TAMPIL (bilangan bulat agar piksel tetap kotak).
    // Klik memakai jari-jari tampil yang sama, sedangkan tabrakan, tembakan, dan jangkauan memakai radius asli.
    int SKALA_TAMPIL = 2;

    // Game Over jika bagian pohon selain SEHAT mencapai nilai ini (1 = semua pohon).
    double BATAS_HUTAN_TERBAKAR = 1;

    // Pojok kiri atas HUD bawah, yang menutupi pojok kanan bawah peta. Dipakai bersama: View menata HUD dari
    // titik ini, Presenter tidak menumbuhkan pohon di baliknya.
    int HUD_BAWAH_X = 728;
    int HUD_BAWAH_Y = 608;

    /** Siapkan peta baru lalu jalankan thread game. */
    void mulai(String username);

    /** Klik kiri: objek di (x, y) menjadi target warrior; saat mode bidik bantuan udara, (x, y) = titik siram. */
    void mouseDiklik(int x, int y);

    /** Tombol Esc sebagai char (ASCII 27): jeda ⇄ lanjutkan permainan. */
    char TOMBOL_JEDA = 27;

    /**
     * Tombol keyboard sebagai char (bukan KeyEvent) agar Presenter bebas AWT.
     *   ' ' (Space)        = hentikan permainan (juga saat dijeda)
     *   TOMBOL_JEDA (Esc)  = jeda ⇄ lanjut
     *   'h' / 'p'          = pilih/batal kartu Helikopter / Pesawat (juga dikirim View saat kartu diklik)
     * Selama jeda hanya Space dan Esc yang berefek.
     */
    void tombolDitekan(char tombol);
}
