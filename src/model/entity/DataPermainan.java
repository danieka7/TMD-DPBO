/*************************************************
 * Filename   : DataPermainan.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity untuk menampung skor satu sesi
 *************************************************/

package model.entity;

import java.util.ArrayList;
import java.util.List;

/** Skor satu sesi: tampil di HUD, lalu diakumulasi ke tachievement saat permainan selesai. */
public class DataPermainan {

    // achievement = destroyer×10 + fire×5. Soal: achievement berasal dari destroyer yang dilumpuhkan dan api yang
    // dipadamkan, jadi hanya dua komponen itu. Destroyer bernilai 2× api karena punya HP dan bisa melawan.
    public static final int POIN_DESTROYER = 10;
    public static final int POIN_FIRE = 5;

    private int jumlahDestroyer; // dilumpuhkan sesi ini
    private int jumlahFire;      // dipadamkan sesi ini
    private int nomorWave;
    private double hutanTerbakar; // 0..1, bagian pohon selain SEHAT; diisi Presenter tiap frame untuk HUD

    // Achievement akumulasi di tachievement saat game dimulai: menentukan Pangkat (bonus sesi ini) dan bar RANK di HUD.
    private final int achievementTotal;

    // Jenis warrior yang keluar berikutnya dari bunker, diambil dari kantong acak sebelum warrior itu lahir.
    // Hanya dipakai Presenter, tidak ditampilkan di HUD.
    private JenisWarrior jenisBerikutnya;

    // Satu kartu per JenisBantuan (urutan = urutan enum = urutan tampil di HUD), diisi Presenter saat mulai.
    // Isi kartu diubah Presenter, dibaca View untuk kartu di HUD dan bidikan.
    private final List<KartuBantuan> kartuBantuan = new ArrayList<>();

    /** Sesi baru: skor 0, wave 1. achievementTotal = nilai di database saat Play diklik (0 jika DB gagal dibaca). */
    public DataPermainan(int achievementTotal) {
        this.achievementTotal = achievementTotal;
        this.nomorWave = 1;
    }

    /** Satu destroyer dilumpuhkan air (dipanggil Presenter lewat beriAir). */
    public void tambahDestroyer() {
        jumlahDestroyer++;
    }

    /** Satu api dipadamkan (dipanggil Presenter lewat beriAir). */
    public void tambahFire() {
        jumlahFire++;
    }

    /** Diisi Presenter tiap wave baru, untuk HUD dan layar Game Over. */
    public void setNomorWave(int nomorWave) {
        this.nomorWave = nomorWave;
    }

    /** Achievement sesi ini; nilai yang sama tampil di HUD dan diakumulasi ke tachievement. */
    public int hitungAchievement() {
        return jumlahDestroyer * POIN_DESTROYER + jumlahFire * POIN_FIRE;
    }

    public JenisWarrior getJenisBerikutnya() {
        return jenisBerikutnya;
    }

    /** Diisi Presenter dengan hasil kantong acak warrior setiap kali satu warrior lahir. */
    public void setJenisBerikutnya(JenisWarrior jenisBerikutnya) {
        this.jenisBerikutnya = jenisBerikutnya;
    }

    public int getJumlahDestroyer() {
        return jumlahDestroyer;
    }

    public int getJumlahFire() {
        return jumlahFire;
    }

    /** 0..1 = bagian pohon yang tidak SEHAT; dihitung Presenter tiap frame (cekGameOver) untuk HUD & syarat kalah. */
    public void setHutanTerbakar(double hutanTerbakar) {
        this.hutanTerbakar = hutanTerbakar;
    }

    public double getHutanTerbakar() {
        return hutanTerbakar;
    }

    public int getNomorWave() {
        return nomorWave;
    }

    public int getAchievementTotal() {
        return achievementTotal;
    }

    public List<KartuBantuan> getKartuBantuan() {
        return kartuBantuan;
    }

    /** Kartu yang sedang membidik (paling banyak satu), atau null. */
    public KartuBantuan getKartuMembidik() {
        for (KartuBantuan k : kartuBantuan) {
            if (k.getStatus() == StatusBantuan.MEMBIDIK) {
                return k;
            }
        }
        return null;
    }

    /** Pangkat saat permainan ini dimulai (dari total database, tidak berubah selama sesi). */
    public Pangkat getPangkat() {
        return Pangkat.dari(achievementTotal);
    }
}
