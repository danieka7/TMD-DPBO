/*************************************************
 * Filename   : Destroyer.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.entity, pion pembakar hutan
 *************************************************/

package model.entity;

/**
 * Pion pembakar: cari pohon terdekat dari titik wilayahnya, jalan sampai pohon masuk jangkauan senjata, bakar dari jauh, ulangi;
 * lumpuh bila HP habis karena air. Presenter yang mencarikan pohon (butuh daftar semua pohon) dan membuat Api.
 * Pembagian peran: bawaan destroyer TIDAK menyerang, hanya membakar pohon (penyembur api).
 * Subkelas yang bisa menyerang warrior & bunker meng-override bisaMenyerang() dan serang() (DestroyerPenembak);
 * destroyer spesial (langsung menuju Bunker Eco Warrior, keputusan §9 no. 1) selalu penembak.
 * Cara membakar pohon (bakar) abstrak, diisi tiap subkelas, sama seperti tembak() di EcoWarrior.
 */
public abstract class Destroyer extends Unit {

    public static final double RADIUS = 12;

    public static final double LAMA_MEMBAKAR = 2.0; // detik menyembur / membidik sebelum pohon menyala
    public static final double LAMA_LUMPUH = 1.0;   // detik diam (abu-abu) sebelum hilang
    public static final int KERUSAKAN_BUNKER = 1;
    public static final int KERUSAKAN_WARRIOR = 1;

    // Warrior lebih jauh dari (jangkauanSerang + nilai ini) diabaikan / dilepas.
    public static final double JARAK_INCAR_TAMBAHAN = 100;

    // Jarak tepi ke tepi agar boleh menyerang warrior.
    protected final double jangkauanSerang;

    // Detik antar-serangan ke bunker / warrior. Atribut, bukan konstanta: makin pendek di wave tinggi (dari Wave).
    private final double jedaSerang;

    private StatusDestroyer status;
    private Pohon targetPohon;
    private Bunker targetBunker;   // tidak null = sedang menuju / menyerang bunker
    private EcoWarrior targetWarrior;
    private final boolean spesial; // spesial = sejak lahir mengincar bunker

    // Detik yang sudah berjalan di status MEMBAKAR, MENYERANG_BUNKER, dan LUMPUH.
    private double timerBakar;
    private double timerSerang;
    private double timerLumpuh;

    // Tembakan dari serang() yang belum diambil Presenter; perbarui() sudah memakai nilai kembali boolean.
    private Tembakan tembakanBaru;

    // Bunker atau warrior yang frame ini benar-benar diserang (sudah dalam jangkauan); null selain itu.
    // Dibaca View untuk menggambar semburan api.
    private ObjekGame sasaranAktif;

    // Sisa detik kebal (tidak bisa ditarget air/klik); diisi Presenter saat keluar dari bunker agar tidak langsung
    // dilumpuhkan warrior yang berjaga di dekat bunker (spawn kill).
    private double timerKebal;
    private double lamaKebal; // durasi awal kebal, pembagi getFraksiKebal (View: perisai menyusut & berkedip)

    // Titik pusat "wilayah" destroyer, diundi Presenter saat lahir. Pohon dicari terdekat dari titik ini,
    // bukan dari posisi destroyer: semua destroyer lahir di bunker kiri bawah, jadi pencarian dari posisinya sendiri
    // selalu menghabiskan hutan kiri dulu.
    private double xWilayah;
    private double yWilayah;

    /**
     * @param kecepatan  piksel/detik, sudah dikali pengali kecepatan wave
     * @param jedaSerang detik antar-serangan, dari Wave.jedaSerangDestroyer()
     */
    protected Destroyer(double x, double y, double kecepatan, int hpMaks, boolean spesial,
                        double jangkauanSerang, double jedaSerang) {
        super(x, y, RADIUS, kecepatan, hpMaks);
        this.spesial = spesial;
        this.jangkauanSerang = jangkauanSerang;
        this.jedaSerang = jedaSerang;
        this.status = StatusDestroyer.MENCARI_POHON;
    }

    /**
     * Bawaan false: destroyer hanya membakar pohon, tidak mengincar warrior dan tidak menuju bunker.
     * Di-override subkelas penyerang (polymorphism): Presenter & FSM cukup bertanya ke method ini, tanpa instanceof.
     */
    public boolean bisaMenyerang() {
        return false;
    }

    /**
     * Hanya terpanggil di MENYERANG_WARRIOR / MENYERANG_BUNKER, yang hanya dimasuki jika bisaMenyerang().
     * Bawaan tidak berbuat apa-apa; subkelas penyerang meng-override.
     *
     * @return tembakan baru untuk dimasukkan ke peta, atau null
     */
    protected Tembakan serang(ObjekGame target, int kerusakan) {
        return null;
    }

    /**
     * Dipanggil setelah LAMA_MEMBAKAR detik mengarah ke pohon.
     *
     * @return bola api (pohon menyala pada bola api ke-3, lihat Pohon.terimaBolaApi), atau null jika pohon
     *         langsung menyala (semburan api)
     */
    protected abstract Tembakan bakar(Pohon pohon);

    /** Diambil Presenter tiap frame setelah perbarui(); sekali diambil langsung dikosongkan. */
    public Tembakan ambilTembakan() {
        Tembakan t = tembakanBaru;
        tembakanBaru = null;
        return t;
    }

    public double getJangkauanSerang() {
        return jangkauanSerang;
    }

    /**
     * Anti spawn kill: kebal selama detik ini (bisaDitarget false). lamaKebal disimpan agar View bisa menggambar
     * busur sisa waktu perisai (getFraksiKebal).
     */
    public void beriKebal(double detik) {
        timerKebal = detik;
        lamaKebal = detik;
    }

    public boolean isKebal() {
        return timerKebal > 0;
    }

    /** Sisa kebal 1 (baru keluar bunker) → 0 (habis). 0 jika tidak pernah diberi kebal. */
    public double getFraksiKebal() {
        return lamaKebal > 0 ? Math.max(0, timerKebal / lamaKebal) : 0;
    }

    /**
     * Titik wilayah acak yang diundi Presenter saat lahir. "Pohon terdekat" dihitung dari titik ini, bukan dari
     * posisi destroyer, agar destroyer yang lahir di kiri bawah tidak semuanya membakar hutan sebelah kiri.
     */
    public void setWilayah(double x, double y) {
        xWilayah = x;
        yWilayah = y;
    }

    public double getXWilayah() {
        return xWilayah;
    }

    public double getYWilayah() {
        return yWilayah;
    }

    public ObjekGame getSasaranAktif() {
        return sasaranAktif;
    }

    /** Jarak tepi ke tepi, jadi jangkauan tidak bergantung ukuran sasaran (pohon 14 px, warrior 10–12 px). */
    private boolean dalamJangkauan(ObjekGame sasaran) {
        return jarakKe(sasaran) - radius - sasaran.getRadius() <= jangkauanSerang;
    }

    /** Warrior sejauh ini (pusat ke pusat) mulai dikejar. */
    public double radiusIncar() {
        return jangkauanSerang + JARAK_INCAR_TAMBAHAN;
    }

    /** Diisi Presenter dengan pohon sehat terdekat dari titik wilayah; status menjadi BERJALAN. */
    public void setTargetPohon(Pohon pohon) {
        targetPohon = pohon;
        status = StatusDestroyer.BERJALAN;
    }

    /** Diisi Presenter untuk destroyer spesial, atau saat tidak ada pohon sehat tersisa. */
    public void setTargetBunker(Bunker bunker) {
        targetBunker = bunker;
        targetPohon = null;
        status = StatusDestroyer.BERJALAN;
    }

    /** Diisi Presenter dengan warrior terdekat dalam radiusIncar(). */
    public void setTargetWarrior(EcoWarrior warrior) {
        targetWarrior = warrior;
        status = StatusDestroyer.MENYERANG_WARRIOR;
        timerSerang = 0;
    }

    /**
     * Hanya destroyer penyerang non-spesial yang sedang mengurus pohon yang teralihkan oleh warrior.
     * Penyembur api tidak pernah; destroyer spesial dan yang sudah menuju bunker tetap fokus ke bunker.
     */
    public boolean bisaMengincarWarrior() {
        return bisaMenyerang() && !spesial && targetBunker == null
                && (status == StatusDestroyer.MENCARI_POHON
                    || status == StatusDestroyer.BERJALAN
                    || status == StatusDestroyer.MEMBAKAR);
    }

    /** @return true tepat pada frame pembakaran selesai; Presenter lalu membuat Api di targetPohon */
    public boolean perbarui(double dt) {
        sasaranAktif = null; // diisi ulang di bawah hanya jika frame ini benar-benar menyerang
        if (timerKebal > 0) {
            timerKebal -= dt;
        }

        switch (status) {
            case MENCARI_POHON:
                // Diam; Presenter memberi target pada frame yang sama sebelum perbarui dipanggil.
                return false;

            case BERJALAN:
                if (targetBunker != null) {
                    // Berhenti begitu bunker masuk jangkauan senjata (penembak menembak dari jauh).
                    if (dalamJangkauan(targetBunker)) {
                        status = StatusDestroyer.MENYERANG_BUNKER;
                        timerSerang = 0;
                    } else {
                        bergerakMenuju(targetBunker.getX(), targetBunker.getY(), dt);
                    }
                    return false;
                }
                // Pohon sudah dibakar destroyer lain / hangus duluan → cari pohon lain.
                if (targetPohon.getStatus() != StatusPohon.SEHAT) {
                    status = StatusDestroyer.MENCARI_POHON;
                    return false;
                }
                // Tidak menempel: berhenti begitu pohon masuk jangkauan senjata.
                if (dalamJangkauan(targetPohon)) {
                    status = StatusDestroyer.MEMBAKAR;
                    timerBakar = 0;
                } else {
                    bergerakMenuju(targetPohon.getX(), targetPohon.getY(), dt);
                }
                return false;

            case MEMBAKAR:
                // Destroyer lain bisa selesai membakar pohon yang sama lebih dulu.
                if (targetPohon.getStatus() != StatusPohon.SEHAT) {
                    status = StatusDestroyer.MENCARI_POHON;
                    return false;
                }
                sasaranAktif = targetPohon; // View menggambar semburan ke pohon selama membakar
                timerBakar += dt;
                if (timerBakar >= LAMA_MEMBAKAR) {
                    status = StatusDestroyer.MENCARI_POHON;
                    tembakanBaru = bakar(targetPohon); // dynamic binding: semburan atau bola api
                    // Semburan (null) = pohon menyala sekarang; bola api menyalakannya nanti saat kena (Presenter).
                    return tembakanBaru == null; // targetPohon masih terisi, dibaca Presenter untuk membuat Api
                }
                return false;

            case MENYERANG_BUNKER:
                sasaranAktif = targetBunker;
                timerSerang += dt;
                if (timerSerang >= jedaSerang) {
                    timerSerang = 0;
                    // Bola api ke bunker; Presenter mengurangi HP bunker saat bola api kena.
                    tembakanBaru = serang(targetBunker, KERUSAKAN_BUNKER);
                }
                return false;

            case MENYERANG_WARRIOR:
                // Warrior mati atau lolos dari radius incar → kembali mengurus pohon.
                if (!targetWarrior.isAktif() || jarakKe(targetWarrior) > radiusIncar()) {
                    targetWarrior = null;
                    status = StatusDestroyer.MENCARI_POHON;
                    return false;
                }
                if (!dalamJangkauan(targetWarrior)) {
                    bergerakMenuju(targetWarrior.getX(), targetWarrior.getY(), dt);
                    return false;
                }
                sasaranAktif = targetWarrior;
                timerSerang += dt;
                if (timerSerang >= jedaSerang) {
                    timerSerang = 0;
                    tembakanBaru = serang(targetWarrior, KERUSAKAN_WARRIOR); // dynamic binding: isi milik subkelas
                }
                return false;

            case LUMPUH:
                timerLumpuh += dt;
                if (timerLumpuh >= LAMA_LUMPUH) {
                    nonaktifkan(); // dihapus Presenter di akhir frame
                }
                return false;
        }
        return false;
    }

    /**
     * Air dari Eco Warrior.
     *
     * @return true tepat saat destroyer menjadi lumpuh (Presenter lalu menambah skor destroyer, sekali saja)
     */
    public boolean terimaAir(int jumlahAir) {
        if (!bisaDitarget()) {
            return false;
        }
        terimaKerusakan(jumlahAir);
        if (hp <= 0) {
            lumpuhkan();
            return true;
        }
        return false;
    }

    /** HP habis: diam di tempat (sprite lumpuh) selama LAMA_LUMPUH, lalu nonaktif dan dihapus Presenter. */
    private void lumpuhkan() {
        status = StatusDestroyer.LUMPUH;
        timerLumpuh = 0;
    }

    /** Destroyer lumpuh masih tampil (aktif) tapi tidak perlu ditembak lagi. */
    @Override
    public boolean bisaDitarget() {
        // Kebal ikut di sini, jadi klik, tembakan yang sedang terbang, dan bom air otomatis mengabaikannya.
        return aktif && status != StatusDestroyer.LUMPUH && timerKebal <= 0;
    }

    public StatusDestroyer getStatus() {
        return status;
    }

    public Pohon getTargetPohon() {
        return targetPohon;
    }

    public boolean isSpesial() {
        return spesial;
    }
}
