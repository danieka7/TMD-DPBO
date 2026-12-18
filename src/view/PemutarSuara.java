/*************************************************
 * Filename   : PemutarSuara.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-17
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, pemuat & pemutar musik dan efek suara (javax.sound.sampled.Clip)
 *              beserta pengaturan volume musik dan efek
 *************************************************/

package view;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Suara adalah keluaran ke pengguna, jadi kelas ini berada di View (MVP).
 * Satu objek dibuat oleh JendelaUtama lalu dipakai bersama PanelMenu dan PanelGame,
 * agar setiap file hanya dimuat sekali dan pengaturan volume berlaku di kedua layar.
 *
 * Semua Clip dimuat ke memori sekali saat konstruksi (preload): memutar dari memori
 * tidak menunda game loop, sedangkan membaca file saat event terjadi bisa membuat patah-patah.
 *
 * Method dipanggil dari dua thread: thread game (efek dari Presenter) dan EDT (slider volume,
 * tombol menu). Karena itu method yang menyentuh Clip dibuat synchronized.
 *
 * Jika file hilang atau komputer tidak punya perangkat audio, suara tersebut dilewati diam-diam
 * (sama seperti sprite yang gagal dibaca): permainan tetap berjalan tanpa suara.
 */
public class PemutarSuara {

    /** Folder suara, relatif terhadap folder tempat perintah `java` dijalankan (folder TMD). */
    private static final String FOLDER = "assets/sounds/";

    /** Semua Clip per jenis suara; null jika gagal dimuat. */
    private final Map<JenisSuara, Clip[]> daftarClip = new EnumMap<>(JenisSuara.class);
    /** Indeks salinan yang dipakai berikutnya per jenis (round-robin). */
    private final Map<JenisSuara, Integer> giliran = new EnumMap<>(JenisSuara.class);

    /** Musik yang sedang diputar (null = tidak ada). Hanya satu musik dalam satu waktu. */
    private JenisSuara musikAktif;

    /** Volume linear 0..1 (nilai slider dibagi 100). */
    private float volumeMusik = 0.6f;
    private float volumeEfek = 0.8f;

    /** Memuat semua file suara sekali di awal (preload); file yang gagal dimuat disimpan null dan dilewati saat diputar. */
    public PemutarSuara() {
        for (JenisSuara jenis : JenisSuara.values()) {
            daftarClip.put(jenis, muatClip(jenis));
            giliran.put(jenis, 0);
        }
    }

    /**
     * Membuat jumlahSalinan Clip berisi file yang sama.
     * Setiap Clip butuh AudioInputStream sendiri karena stream habis setelah dibaca open().
     */
    private Clip[] muatClip(JenisSuara jenis) {
        File file = new File(FOLDER + jenis.getFile());
        Clip[] salinan = new Clip[jenis.getJumlahSalinan()];
        try {
            for (int i = 0; i < salinan.length; i++) {
                try (AudioInputStream stream = AudioSystem.getAudioInputStream(file)) {
                    salinan[i] = AudioSystem.getClip();
                    salinan[i].open(stream);
                    aturGain(salinan[i], jenis.isMusik() ? volumeMusik : volumeEfek);
                }
            }
            return salinan;
        } catch (Exception e) {
            // Exception umum: file tidak ada / format tak didukung / tidak ada perangkat audio.
            System.err.println("Suara gagal dimuat: " + file.getPath() + " (" + e.getMessage() + ")");
            return null;
        }
    }

    /** Memutar efek sekali. Bila semua salinan sedang berbunyi, salinan tertua diulang dari awal. */
    public synchronized void mainkan(JenisSuara jenis) {
        Clip[] salinan = daftarClip.get(jenis);
        if (salinan == null) {
            return;
        }
        int i = giliran.get(jenis);
        giliran.put(jenis, (i + 1) % salinan.length);

        Clip clip = salinan[i];
        clip.stop();               // hentikan jika masih berbunyi dari giliran sebelumnya
        clip.setFramePosition(0);  // Clip tidak otomatis kembali ke awal setelah selesai
        clip.start();              // start() tidak memblokir: suara diputar thread audio milik Java
    }

    /**
     * Mengganti musik latar. ulang = true untuk musik yang berulang terus (menu, permainan),
     * false untuk jingle sekali putar (Game Over).
     * Jika musik yang sama sedang berbunyi, dibiarkan agar tidak terdengar mulai dari awal lagi.
     */
    public synchronized void putarMusik(JenisSuara jenis, boolean ulang) {
        Clip[] salinan = daftarClip.get(jenis);
        if (jenis == musikAktif && salinan != null && salinan[0].isRunning()) {
            return;
        }
        hentikanMusik();
        if (salinan == null) {
            return;
        }
        musikAktif = jenis;
        Clip clip = salinan[0];
        clip.setFramePosition(0);
        if (ulang) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.start();
        }
    }

    /** Menghentikan musik yang sedang diputar (jika ada). */
    public synchronized void hentikanMusik() {
        if (musikAktif != null) {
            Clip[] salinan = daftarClip.get(musikAktif);
            if (salinan != null) {
                salinan[0].stop();
            }
            musikAktif = null;
        }
    }

    /** @param volume 0..1; langsung berlaku pada musik yang sedang berbunyi. */
    public synchronized void setVolumeMusik(float volume) {
        volumeMusik = batasi(volume);
        terapkanVolume(true, volumeMusik);
    }

    /** @param volume 0..1; berlaku untuk semua efek berikutnya. */
    public synchronized void setVolumeEfek(float volume) {
        volumeEfek = batasi(volume);
        terapkanVolume(false, volumeEfek);
    }

    public synchronized float getVolumeMusik() {
        return volumeMusik;
    }

    public synchronized float getVolumeEfek() {
        return volumeEfek;
    }

    /** Melepas semua Clip (perangkat audio) sebelum aplikasi ditutup. */
    public synchronized void tutup() {
        for (Clip[] salinan : daftarClip.values()) {
            if (salinan != null) {
                for (Clip clip : salinan) {
                    clip.close();
                }
            }
        }
        musikAktif = null;
    }

    /** Volume baru dipasang ke semua Clip satu kategori (musik atau efek). */
    private void terapkanVolume(boolean musik, float volume) {
        for (Map.Entry<JenisSuara, Clip[]> entri : daftarClip.entrySet()) {
            if (entri.getKey().isMusik() == musik && entri.getValue() != null) {
                for (Clip clip : entri.getValue()) {
                    aturGain(clip, volume);
                }
            }
        }
    }

    /**
     * MASTER_GAIN memakai desibel, bukan skala linear. Telinga mendengar kekerasan secara
     * logaritmik, jadi volume linear v diubah ke dB = 20 * log10(v): v = 0,5 → −6 dB.
     * v = 0 (log tak terdefinisi) → gain minimum, praktis bisu.
     */
    private static void aturGain(Clip clip, float volume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float db = volume <= 0f ? gain.getMinimum() : (float) (20.0 * Math.log10(volume));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
    }

    /** Volume dijaga di rentang 0..1, walau pemanggil memberi nilai di luar itu. */
    private static float batasi(float volume) {
        return Math.max(0f, Math.min(1f, volume));
    }
}
