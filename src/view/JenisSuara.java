/*************************************************
 * Filename   : JenisSuara.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-17
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, enum daftar suara (musik & efek) beserta file WAV-nya
 *************************************************/

package view;

/**
 * Satu konstanta = satu event yang bersuara. Presenter cukup menyebut event-nya
 * (mis. JenisSuara.API_PADAM); file mana yang diputar adalah urusan View, sehingga
 * mengganti suara tidak perlu menyentuh logika permainan.
 *
 * Semua file WAV PCM 16-bit: javax.sound.sampled tidak bisa membaca MP3
 * (MP3 asli sudah dikonversi ke WAV, lihat assets/KREDIT.md).
 */
public enum JenisSuara {

    // ---- Musik: volume ikut slider musik ----
    MUSIK_MENU("music/freesound_community-8bit-music-for-game-68698.wav", 1, true),
    MUSIK_GAME("music/noahbroah-alien-ambush-blasting-bugs-474600.wav", 1, true),
    GAME_OVER("music/8-bit-game-over-1.wav", 1, true),

    // ---- Efek: volume ikut slider efek ----
    // Jumlah salinan > 1 untuk event yang bisa terjadi beruntun dalam waktu singkat:
    // satu Clip tidak bisa diputar tumpang-tindih dengan dirinya sendiri, jadi disiapkan
    // beberapa Clip berisi file yang sama dan dipakai bergiliran.
    API_PADAM("sfx/Arcade_Sound_FX/water_1.wav", 4, false),
    DESTROYER_LUMPUH("sfx/Arcade_Sound_FX/soft_destruction.wav", 3, false),
    // Suara gugur dibedakan per jenis warrior agar pemain tahu jenis mana yang berkurang tanpa melihat HUD.
    PEMADAM_MATI("sfx/Arcade_Sound_FX/hurt_2.wav", 3, false),
    PENJAGA_HUTAN_MATI("sfx/Arcade_Sound_FX/lose_2.wav", 3, false),
    POHON_TERBAKAR("sfx/Arcade_Sound_FX/fire_1.wav", 3, false),
    POHON_TUNAS("sfx/Arcade_Sound_FX/collect_1.wav", 2, false),
    BUNKER_DISERANG("sfx/Arcade_Sound_FX/siren.wav", 1, false),
    WAVE_BARU("sfx/Arcade_Sound_FX/chime.wav", 1, false),
    KLIK_TARGET("sfx/Arcade_Sound_FX/select_1.wav", 2, false),
    KLIK_GAGAL("sfx/Arcade_Sound_FX/blocked.wav", 2, false),
    HELIKOPTER("sfx/Arcade_Sound_FX/engine.wav", 1, false),
    PESAWAT("sfx/Arcade_Sound_FX/boost.wav", 1, false),
    NAIK_PANGKAT("sfx/universfield-game-bonus-02-294436.wav", 1, false),
    TOMBOL("sfx/Arcade_Sound_FX/confirm_1.wav", 1, false);

    /** Path relatif terhadap assets/sounds/. */
    private final String file;
    /** Banyaknya Clip yang disiapkan untuk suara ini (polifoni). */
    private final int jumlahSalinan;
    /** true = dikendalikan volume musik, false = volume efek. */
    private final boolean musik;

    JenisSuara(String file, int jumlahSalinan, boolean musik) {
        this.file = file;
        this.jumlahSalinan = jumlahSalinan;
        this.musik = musik;
    }

    public String getFile() {
        return file;
    }

    public int getJumlahSalinan() {
        return jumlahSalinan;
    }

    public boolean isMusik() {
        return musik;
    }
}
