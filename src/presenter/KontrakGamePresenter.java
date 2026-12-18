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

    // Peta selebar jendela tanpa kamera geser (keputusan §9 no. 4); 16:9 sama dengan area tampil JendelaUtama.
    int LEBAR_PETA = 1280;
    int TINGGI_PETA = 720;

    // Pohon, api, warrior, dan destroyer digambar View dengan jari-jari radius × SKALA_TAMPIL (sprite diperbesar 2×,
    // bilangan bulat agar piksel sprite tetap kotak rata). Klik mouse memakai jari-jari tampil yang sama, agar yang
    // terlihat = yang bisa diklik. Tabrakan, tembakan, dan jangkauan tetap memakai radius asli: keseimbangan tidak berubah.
    int SKALA_TAMPIL = 2;

    // Game Over jika bagian pohon selain SEHAT (terbakar/hangus/tunas) mencapai ini (1 = semua pohon); juga ditampilkan View di HUD.
    double BATAS_HUTAN_TERBAKAR = 1;

    // HUD bawah (kartu bantuan udara + status hutan/bunker) menutupi pojok kanan bawah peta, dari titik ini sampai
    // tepi peta. Presenter tidak menumbuhkan pohon di sana (api di baliknya tak terlihat dan tak bisa diklik);
    // View menata HUD bawah mulai titik yang sama, jadi keduanya tidak bisa bergeser sendiri-sendiri.
    int HUD_BAWAH_X = 728;
    int HUD_BAWAH_Y = 608;

    /** Siapkan peta baru lalu jalankan thread game. */
    void mulai(String username);

    /** Klik kiri: api/destroyer di (x, y) menjadi target; saat mode bidik bantuan udara, (x, y) = titik siram. */
    void mouseDiklik(int x, int y);

    /** Tombol Esc sebagai char (ASCII 27): jeda ⇄ lanjutkan permainan. */
    char TOMBOL_JEDA = 27;

    /**
     * char, bukan KeyEvent, agar Presenter bebas AWT. ' ' (Space) = hentikan permainan (juga saat dijeda);
     * TOMBOL_JEDA (Esc) = jeda ⇄ lanjut; 'h' / 'p' = pilih/batal kartu Helikopter / Pesawat
     * (JenisBantuan.getTombol; juga dikirim View saat kartu diklik). Selama jeda hanya Space dan Esc yang berefek.
     */
    void tombolDitekan(char tombol);
}
