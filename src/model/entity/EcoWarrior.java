/*************************************************
 * Filename   : EcoWarrior.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, kelas induk abstrak pion pemadam
 *************************************************/

package model.entity;

/**
 * Induk abstrak warrior. tembak(), airKe(), dan lebihSuka() diisi subkelas (dynamic binding),
 * jadi Presenter cukup memegang tipe EcoWarrior dan jenis baru tidak mengubah Presenter.
 * Tanpa target warrior berpatroli. Warrior tidak menyerang otomatis: target datang dari klik pemain,
 * atau dari Presenter sebagai sasaran lanjutan dekat setelah tugas klik selesai.
 */
public abstract class EcoWarrior extends Unit {

    protected StatusWarrior status;

    // Sasaran yang sedang ditangani (api, destroyer, pohon hangus, atau bunker); null = bebas.
    protected ObjekGame target;

    // Pusat patroli: awalnya titik kemunculan, lalu pos dari Presenter (jagaDi), lalu lokasi tugas terakhir.
    protected double posJagaX;
    protected double posJagaY;

    // Patroli: berjalan ke titik acak dalam RADIUS_PATROLI dari pos jaga, setengah kecepatan, berhenti sebentar.
    public static final double RADIUS_PATROLI = 70;      // piksel dari pos jaga
    private static final double PENGALI_LAJU_PATROLI = 0.5;
    private static final double JEDA_PATROLI = 1.0;      // detik berhenti di tiap titik
    private double titikPatroliX;
    private double titikPatroliY;
    private double timerJedaPatroli;

    protected double jangkauan;  // piksel
    protected double jedaTembak; // detik
    // Detik sejak tembakan terakhir. Terus bertambah apa pun statusnya, agar keluar-masuk jangkauan
    // tidak bisa melewati jeda tembak.
    protected double timerTembak;

    // false = belum pernah sampai di jangkauan target ini. Saat pertama sampai, timerTembak diulang dari 0,
    // jadi tembakan pertama menunggu satu jeda (tidak instan). Keluar-masuk jangkauan berikutnya tidak mengulang.
    private boolean sudahSampaiTarget;

    // Batas sasaran lanjutan otomatis berturut-turut. Tanpa batas, warrior bisa terjebak di rantai sasaran
    // lanjutan tanpa akhir. Setelah batas tercapai warrior bebas dan menunggu klik pemain.
    private static final int MAKS_LANJUT = 3;
    private int jumlahLanjut; // diulang dari 0 setiap klik pemain (setTarget)

    /** Warrior baru langsung siap menembak dan berpatroli di sekitar titik lahirnya. */
    public EcoWarrior(double x, double y, double radius, double kecepatan, int hpMaks,
                      double jangkauan, double jedaTembak) {
        super(x, y, radius, kecepatan, hpMaks);
        this.jangkauan = jangkauan;
        this.jedaTembak = jedaTembak;
        this.timerTembak = jedaTembak; // warrior baru langsung siap menembak
        this.posJagaX = x;
        this.posJagaY = y;
        mulaiPatroli();
    }

    /** Target dari klik pemain; status menjadi BERGERAK dan hitungan sasaran lanjutan diulang. */
    public void setTarget(ObjekGame target) {
        if (target != this.target) {
            sudahSampaiTarget = false; // klik ulang target yang sama tidak mengulang hitungan semprotan
        }
        this.target = target;
        status = StatusWarrior.BERGERAK;
        jumlahLanjut = 0;
    }

    /** @return true jika warrior masih boleh mengambil sasaran lanjutan otomatis */
    public boolean bisaLanjut() {
        return jumlahLanjut < MAKS_LANJUT;
    }

    /** Sasaran lanjutan pilihan Presenter (bukan klik pemain), jadi ikut dihitung terhadap MAKS_LANJUT. */
    public void lanjutKe(ObjekGame sasaran) {
        int sudah = jumlahLanjut;
        setTarget(sasaran); // setTarget mengulang hitungan ke 0, jadi nilainya dipulihkan lalu ditambah
        jumlahLanjut = sudah + 1;
    }

    /**
     * Pos jaga baru. Sudah dekat (≤ RADIUS_PATROLI) → langsung berpatroli di sekitarnya; masih jauh → berjalan ke
     * sana dulu dengan kecepatan penuh (BERGERAK tanpa target), lalu berpatroli begitu sampai.
     * Target null membuat warrior dianggap bebas, jadi pemain bisa langsung memberinya target baru.
     */
    public void jagaDi(double x, double y) {
        posJagaX = x;
        posJagaY = y;
        target = null;
        if (jarakKe(x, y) <= RADIUS_PATROLI) {
            mulaiPatroli();
        } else {
            status = StatusWarrior.BERGERAK;
        }
    }

    /** Sampai di pos jaga: mulai berpatroli dari titik acak pertama. */
    private void mulaiPatroli() {
        status = StatusWarrior.PATROLI;
        pilihTitikPatroli();
        timerJedaPatroli = 0;
    }

    /**
     * Titik acak merata di dalam lingkaran berjari-jari RADIUS_PATROLI di sekitar pos jaga.
     * Akar dari angka acak membuat titik tersebar rata, tidak menumpuk di tengah lingkaran.
     */
    private void pilihTitikPatroli() {
        double sudut = Math.random() * 2 * Math.PI;
        double jarak = Math.sqrt(Math.random()) * RADIUS_PATROLI;
        titikPatroliX = posJagaX + Math.cos(sudut) * jarak;
        titikPatroliY = posJagaY + Math.sin(sudut) * jarak;
    }

    /** @return tembakan baru jika frame ini menembak, null jika tidak */
    public Tembakan perbarui(double dt) {
        timerTembak += dt;

        // Target sudah tidak bisa ditarget = tugas selesai. Lokasi target menjadi pos jaga baru
        // (Presenter lebih dulu memberi sasaran lanjutan jika ada di dekatnya).
        if (target != null && !target.bisaDitarget()) {
            jagaDi(target.getX(), target.getY());
        }

        switch (status) {
            case PATROLI:
                if (timerJedaPatroli > 0) {
                    timerJedaPatroli -= dt;
                    return null;
                }
                // dt dikali pengali = berjalan setengah kecepatan tanpa mengubah atribut kecepatan.
                // Cukup "dekat" (≤ radius), karena unit lain di titik itu bisa mendorongnya menjauh.
                if (jarakKe(titikPatroliX, titikPatroliY) <= radius
                        || bergerakMenuju(titikPatroliX, titikPatroliY, dt * PENGALI_LAJU_PATROLI)) {
                    pilihTitikPatroli();
                    timerJedaPatroli = JEDA_PATROLI;
                }
                return null;

            case BERGERAK:
                if (target == null) {
                    // Menuju pos jaga baru. Cukup "dekat" (≤ 2 × radius), alasannya sama dengan patroli.
                    if (jarakKe(posJagaX, posJagaY) <= radius * 2 || bergerakMenuju(posJagaX, posJagaY, dt)) {
                        mulaiPatroli();
                    }
                } else if (jarakKe(target) <= jangkauan) {
                    status = StatusWarrior.MENYERANG;
                    if (!sudahSampaiTarget) {
                        sudahSampaiTarget = true;
                        timerTembak = 0; // tembakan pertama ke target ini keluar setelah satu jedaTembak
                    }
                } else {
                    bergerakMenuju(target.getX(), target.getY(), dt);
                }
                return null;

            case MENYERANG:
                // Destroyer terus berjalan; jika keluar jangkauan, kejar lagi.
                if (jarakKe(target) > jangkauan) {
                    status = StatusWarrior.BERGERAK;
                    return null;
                }
                if (timerTembak >= jedaTembak) {
                    timerTembak = 0;
                    return tembak(); // dynamic binding: isi tembak() milik subkelas yang sebenarnya
                }
                return null;
        }
        return null;
    }

    /** Diserang destroyer. Override: warrior langsung hilang saat HP 0 (destroyer punya fase LUMPUH, warrior tidak). */
    @Override
    public void terimaKerusakan(int kerusakan) {
        super.terimaKerusakan(kerusakan);
        if (hp == 0) {
            nonaktifkan(); // dihapus Presenter di akhir frame
        }
    }

    /** Membuat tembakan ke target; cara menembak berbeda per subkelas. */
    protected abstract Tembakan tembak();

    /** Air per tembakan ke sasaran ini; dipakai tembak() dan perkiraanWaktuSelesai(). */
    protected abstract int airKe(ObjekGame sasaran);

    /**
     * Perkiraan detik sampai sasaran selesai ditangani warrior ini ("terdekat" ditafsirkan sebagai "tercepat"):
     * waktu jalan sampai jangkauan + jumlah tembakan × jedaTembak.
     * Tugas yang sedang dikerjakan dan gerak destroyer diabaikan; cukup sebagai pembanding antar-warrior.
     * @param sisaAir air yang masih dibutuhkan sasaran (HP api/destroyer, atau sisa siraman pohon hangus)
     */
    public double perkiraanWaktuSelesai(ObjekGame sasaran, int sisaAir) {
        double waktuJalan = Math.max(0, jarakKe(sasaran) - jangkauan) / kecepatan;
        int jumlahTembakan = (int) Math.ceil((double) sisaAir / airKe(sasaran));
        return waktuJalan + jumlahTembakan * jedaTembak;
    }

    /**
     * Sasaran favorit sesuai spesialisasi. Dipakai Presenter untuk memilih sasaran lanjutan, dan untuk mengunci
     * warrior yang sedang memegang sasaran favoritnya agar tidak dialihkan klik lain.
     */
    public abstract boolean lebihSuka(ObjekGame sasaran);

    /**
     * Boleh memperbaiki Bunker Eco Warrior. Bawaan false; hanya PenjagaHutan yang meng-override.
     * Sengaja terpisah dari lebihSuka: Penjaga yang sedang memperbaiki tidak dikunci, jadi tetap bisa
     * dialihkan ke destroyer yang menyerang bunker itu.
     */
    public boolean bisaMemperbaiki() {
        return false;
    }

    /**
     * Boleh menangani (menembak/menyiram) sasaran ini. Bawaan true; Pemadam menolak destroyer,
     * PenjagaHutan hanya menerima destroyer & bunker. Dipakai Presenter saat memilih warrior untuk klik pemain.
     */
    public boolean bisaMenangani(ObjekGame sasaran) {
        return true;
    }

    public StatusWarrior getStatus() {
        return status;
    }

    public double getJangkauan() {
        return jangkauan;
    }

    public ObjekGame getTarget() {
        return target;
    }

    public double getPosJagaX() {
        return posJagaX;
    }

    public double getPosJagaY() {
        return posJagaY;
    }
}
