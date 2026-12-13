/*************************************************
 * Filename   : KartuBantuan.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-05
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, satu kartu bantuan udara di HUD beserta FSM ketersediaannya
 *************************************************/

package model.entity;

/**
 * Satu kartu = satu jenis bantuan dengan status & pendinginan sendiri, jadi Helikopter dan Pesawat bisa dipakai
 * bergantian/bersamaan tanpa saling menunggu. Transisi status (lihat StatusBantuan) dikerjakan di kelas ini;
 * Presenter hanya memanggilnya dari input dan game loop (di dalam synchronized), View hanya membaca.
 */
public class KartuBantuan {

    private final JenisBantuan jenis;
    private final double pangkalanX; // Bunker Eco Warrior: tempat bantuan baru disiapkan
    private final double pangkalanY;

    private StatusBantuan status;
    // Bantuan yang siap di hangar (SIAP/MEMBIDIK), sedang terbang (BERTUGAS), atau terakhir terbang (PENDINGINAN).
    // null hanya jika TERKUNCI.
    private BantuanUdara bantuan;
    private double lamaPendinginan; // detik, total; untuk panjang bar
    private double sisaPendinginan; // detik sampai SIAP lagi

    /** @param terbuka pangkat pemain memenuhi syarat jenis ini; tidak berubah selama sesi */
    public KartuBantuan(JenisBantuan jenis, boolean terbuka, double pangkalanX, double pangkalanY) {
        this.jenis = jenis;
        this.pangkalanX = pangkalanX;
        this.pangkalanY = pangkalanY;
        if (terbuka) {
            siapkan();
        } else {
            status = StatusBantuan.TERKUNCI;
        }
    }

    /** Objek baru tiap misi, jadi state misi (sisa siraman, lintasan) selalu mulai dari awal tanpa method reset. */
    private void siapkan() {
        bantuan = jenis.buat(pangkalanX, pangkalanY);
        status = StatusBantuan.SIAP;
    }

    /** Tombol/klik kartu: SIAP ⇄ MEMBIDIK. Status lain diabaikan. */
    public void pilih() {
        if (status == StatusBantuan.SIAP) {
            status = StatusBantuan.MEMBIDIK;
        } else if (status == StatusBantuan.MEMBIDIK) {
            status = StatusBantuan.SIAP;
        }
    }

    /** Dipanggil saat kartu lain mulai membidik: hanya satu kartu boleh membidik sekaligus. */
    public void batalBidik() {
        if (status == StatusBantuan.MEMBIDIK) {
            status = StatusBantuan.SIAP;
        }
    }

    /** true jika kartu bisa dipilih sekarang (bukan terkunci, bertugas, atau pendinginan). */
    public boolean bisaDipilih() {
        return status == StatusBantuan.SIAP || status == StatusBantuan.MEMBIDIK;
    }

    /**
     * Klik peta saat MEMBIDIK: bantuan diberangkatkan ke (x, y).
     * @return bantuan yang terbang, untuk dimasukkan Presenter ke daftar objek yang diperbarui & digambar
     */
    public BantuanUdara berangkatkan(double x, double y) {
        bantuan.arahkanKe(x, y);
        status = StatusBantuan.BERTUGAS;
        return bantuan;
    }

    /** Tiap frame, setelah bantuan diperbarui: misi selesai → PENDINGINAN; pendinginan habis → SIAP lagi. */
    public void perbarui(double dt) {
        if (status == StatusBantuan.BERTUGAS && !bantuan.isAktif()) {
            status = StatusBantuan.PENDINGINAN;
            lamaPendinginan = bantuan.getLamaPendinginan();
            sisaPendinginan = lamaPendinginan;
        } else if (status == StatusBantuan.PENDINGINAN) {
            sisaPendinginan -= dt;
            if (sisaPendinginan <= 0) {
                siapkan();
            }
        }
    }

    public JenisBantuan getJenis() {
        return jenis;
    }

    public StatusBantuan getStatus() {
        return status;
    }

    public BantuanUdara getBantuan() {
        return bantuan;
    }

    public double getLamaPendinginan() {
        return lamaPendinginan;
    }

    public double getSisaPendinginan() {
        return sisaPendinginan;
    }
}
