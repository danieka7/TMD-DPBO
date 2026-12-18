/*************************************************
 * Filename   : GamePresenterImpl.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package presenter, game loop (Runnable), aturan permainan, dan input
 *************************************************/

package presenter;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import view.JenisSuara;
import view.KontrakGameView;
import model.database.TabelAchievement;
import model.entity.Api;
import model.entity.BantuanUdara;
import model.entity.JenisBantuan;
import model.entity.KartuBantuan;
import model.entity.Bunker;
import model.entity.DataPermainan;
import model.entity.Destroyer;
import model.entity.EcoWarrior;
import model.entity.JenisWarrior;
import model.entity.KantongAcak;
import model.entity.ObjekGame;
import model.entity.Pangkat;
import model.entity.Pemadam;
import model.entity.Pohon;
import model.entity.StatusDestroyer;
import model.entity.StatusPohon;
import model.entity.Tembakan;
import model.entity.Unit;
import model.entity.Wave;

/**
 * Game loop, aturan permainan, dan penerjemah input.
 * run() berjalan di thread sendiri, bukan di EDT; di EDT loop akan membekukan gambar dan input Swing.
 */
public class GamePresenterImpl implements KontrakGamePresenter, Runnable {

    private static final long JEDA_FRAME_MS = 16; // ≈ 60 FPS

    // dt dibatasi: jika thread sempat tertahan (mis. jendela diseret), unit tidak "melompat" jauh.
    private static final double DT_MAKS = 0.1;

    // Peta & keseimbangan (asumsi sendiri, boleh diubah).
    private static final int JUMLAH_POHON = 40;
    private static final double JARAK_MIN_POHON = 45;   // antar-pohon
    // Grid sebar pohon: 12 × 6 = 72 sel (±97 × 82 px). Sel di zona aman bunker, HUD bawah, atau tanah dibuang;
    // sisanya (±45 sel) cukup untuk 40 pohon.
    private static final int KOLOM_GRID = 12;
    private static final int BARIS_GRID = 6;
    // Peta tile tanah dari latar_peta.png (40 × 23 tile, 1 tile = 32 px peta): '#' = tanah, '+' = tepi
    // rumput/tanah (dihitung tanah), '.' = rumput. Disalin sebagai data, bukan dibaca dari PNG, agar Presenter
    // tidak bergantung pada aset View. Jika jalan di latar_peta.png diubah, data ini harus disalin ulang.
    private static final String[] PETA_TANAH = {
        ".................................#######",
        ".................................#######",
        ".................................#######",
        "................................+#######",
        "...............................+########",
        ".............................+##########",
        "...........................+############",
        ".........................+####..........",
        ".......................+####+...........",
        ".....................+#######...........",
        "...................+#########...........",
        "................+######...##............",
        "...........+#########...................",
        ".......+##########......................",
        "....+#########..........................",
        "..+######...............................",
        "######+.................................",
        "#######.................................",
        "#######.................................",
        "#######.................................",
        "#######.................................",
        "#######.................................",
        "#######................................+",
    };
    private static final int UKURAN_TILE = 16 * SKALA_TAMPIL;
    private static final double JARAK_AMAN_BUNKER = 140; // pohon tidak tumbuh menempel bunker
    private static final int HP_BUNKER = 20;
    // 8 = Pemadam (air 2, jeda 0,5 s) butuh 4 semprotan = 2,0 s, sama dengan Destroyer.LAMA_MEMBAKAR.
    private static final int HP_API = 8;
    private static final double RADIUS_SEBAR_API = 90;   // api hanya menyebar ke pohon dalam radius ini
    private static final double KECEPATAN_DESTROYER = 50; // piksel/detik pada wave 1
    private static final int MAKS_WARRIOR = 12;          // warrior di peta sekaligus
    private static final double JARAK_MIN_POS_JAGA = 60;  // antar-pos jaga warrior
    // Sasaran sejauh jangkauan + nilai ini dianggap "dekat" untuk dilanjutkan otomatis.
    private static final double JARAK_LANJUT_TUGAS = 100;
    // Anti spawn kill: warrior tidak boleh berjaga/berpatroli dalam zona ini di sekitar bunker destroyer,
    // dan destroyer baru kebal sebentar saat keluar dari bunker.
    private static final double ZONA_LARANGAN_BUNKER = 250;
    private static final double LAMA_KEBAL_SPAWN = 2.0; // detik
    // Pembagian area hutan untuk wilayah sasaran destroyer: 4 × 2 = 8 sektor (±290 × 245 px).
    private static final int SEKTOR_KOLOM = 4;
    private static final int SEKTOR_BARIS = 2;
    // Minimal satu Penjaga Hutan di sekian warrior pertama (lihat mulai), agar ada yang melawan destroyer sejak awal.
    private static final int JUMLAH_JAMINAN_PENJAGA = 3;

    private final KontrakGameView view;
    private final TabelAchievement tabel;
    private final Random acak = new Random();

    // Thread game (run) dan EDT (mouseDiklik, tombolDitekan) menyentuh list yang sama,
    // jadi setiap akses dibungkus synchronized pada objek ini.
    private final Object kunci = new Object();

    private Thread thread;

    // volatile: nilai false dari EDT (Space) langsung terlihat thread game, tidak tertahan di cache CPU.
    private volatile boolean berjalan;

    // Menu jeda (Esc). Ditulis EDT, dibaca thread game → volatile. Saat true, loop tetap menggambar
    // (agar menu jeda tampil) tetapi perbarui() dilewati, jadi semua state game membeku.
    private volatile boolean dijeda;

    // Diisi perbarui() saat kalah; null = berhenti karena Space.
    private String alasanGameOver;

    // State permainan, diisi ulang setiap mulai().
    private String username;
    private DataPermainan data;
    private Wave wave;
    // Kantong acak: komposisi tetap, urutan acak. Kantong jenis destroyer ada di Wave karena kuotanya per wave.
    private KantongAcak<JenisWarrior> kantongWarrior;
    private KantongAcak<Integer> kantongSektor;
    private Bunker bunkerDestroyer; // kiri bawah
    private Bunker bunkerWarrior;   // kanan atas
    private final List<Pohon> daftarPohon = new ArrayList<>();
    private final List<Api> daftarApi = new ArrayList<>();
    private final List<Destroyer> daftarDestroyer = new ArrayList<>();
    private final List<EcoWarrior> daftarWarrior = new ArrayList<>();
    private final List<Tembakan> daftarTembakan = new ArrayList<>();
    // Bantuan udara yang sedang terbang (paling banyak satu per kartu). Status & pendinginan ada di KartuBantuan.
    private final List<BantuanUdara> daftarBantuan = new ArrayList<>();

    /** View disimpan lewat interface kontrak (bukan PanelGame), jadi Presenter tidak bergantung pada kelas Swing. */
    public GamePresenterImpl(KontrakGameView view) {
        this.view = view;
        this.tabel = new TabelAchievement();
    }

    /** Mengosongkan state lama, menyiapkan peta, wave, dan bonus pangkat, lalu menjalankan thread game baru. */
    @Override
    public void mulai(String username) {
        this.username = username;

        // Achievement total untuk menentukan Pangkat. DB gagal → 0: game tetap jalan sebagai Relawan (tanpa bonus).
        int achievementTotal = 0;
        try {
            achievementTotal = tabel.ambilAchievement(username);
        } catch (SQLException e) {
            System.err.println("Gagal membaca achievement: " + e.getMessage());
        }

        // Tidak perlu synchronized: thread lama sudah berhenti dan thread baru belum dibuat.
        daftarPohon.clear();
        daftarApi.clear();
        daftarDestroyer.clear();
        daftarWarrior.clear();
        daftarTembakan.clear();
        daftarBantuan.clear();
        alasanGameOver = null;

        // Kantong warrior: tiap jenis masuk sebanyak bobotnya (4 Pemadam + 3 Penjaga Hutan),
        // jadi tiap 7 warrior berturut-turut komposisinya pasti 4 : 3.
        List<JenisWarrior> cetakanWarrior = new ArrayList<>();
        for (JenisWarrior jenis : JenisWarrior.values()) {
            cetakanWarrior.addAll(Collections.nCopies(jenis.getBobot(), jenis));
        }
        kantongWarrior = new KantongAcak<>(cetakanWarrior);
        // Pemadam tidak bisa menyerang destroyer, jadi 3 warrior pertama dijamin memuat minimal satu Penjaga Hutan.
        kantongWarrior.jaminDiAwal(JenisWarrior.PENJAGA_HUTAN, JUMLAH_JAMINAN_PENJAGA);
        List<Integer> cetakanSektor = new ArrayList<>();
        for (int i = 0; i < SEKTOR_KOLOM * SEKTOR_BARIS; i++) {
            cetakanSektor.add(i);
        }
        kantongSektor = new KantongAcak<>(cetakanSektor);

        data = new DataPermainan(achievementTotal);
        data.setJenisBerikutnya(kantongWarrior.ambil());
        // Bonus pangkat (manfaat achievement total untuk permainan berikutnya) diterapkan sekali di awal.
        Pangkat pangkat = data.getPangkat();
        wave = new Wave(pangkat.getBonusWarriorAwal());
        bunkerDestroyer = new Bunker(80, TINGGI_PETA - 80, HP_BUNKER);
        // Kanan atas. y = 90 agar sprite 128 px (tepi atas y 26) masih di dalam peta.
        bunkerWarrior = new Bunker(LEBAR_PETA - 80, 90,
                HP_BUNKER * (100 + pangkat.getBonusHpBunkerPersen()) / 100); // 20 → 24 untuk +20%
        // Satu kartu per jenis bantuan, terbuka jika pangkat ≥ syaratnya. Dibuat setelah bunkerWarrior
        // karena bantuan udara berpangkalan di sana.
        for (JenisBantuan jenis : JenisBantuan.values()) {
            data.getKartuBantuan().add(new KartuBantuan(jenis, jenis.terbukaUntuk(pangkat),
                    bunkerWarrior.getX(), bunkerWarrior.getY()));
        }
        sebarPohon();

        dijeda = false;
        view.tampilkanJeda(false); // sisa jeda permainan sebelumnya (keluar lewat Space saat dijeda)
        berjalan = true;
        // Thread baru tiap mulai, karena objek Thread tidak bisa di-start dua kali.
        thread = new Thread(this, "game-loop");
        thread.start();
    }

    /**
     * Grid bergeser (jittered grid): area hutan dibagi KOLOM_GRID × BARIS_GRID sel, tiap sel satu calon pohon
     * yang digeser acak di dalam selnya. Kepadatan jadi rata (tidak ada gumpalan tempat api menyebar berantai),
     * tetapi letak pohon tetap berbeda tiap permainan.
     * Area: x 60..LEBAR_PETA-60, y 180..TINGGI_PETA-50 (180 px atas untuk HUD), sama dengan area wilayah destroyer.
     */
    private void sebarPohon() {
        double kiri = 60, atas = 180;
        double lebarSel = (LEBAR_PETA - 120) / (double) KOLOM_GRID;
        double tinggiSel = (TINGGI_PETA - 230) / (double) BARIS_GRID;

        List<Pohon> calon = new ArrayList<>();
        for (int baris = 0; baris < BARIS_GRID; baris++) {
            for (int kolom = 0; kolom < KOLOM_GRID; kolom++) {
                // Geseran dibatasi (ukuran sel − JARAK_MIN_POHON) dan diberi tepi JARAK_MIN_POHON/2 di kedua sisi,
                // sehingga dua pohon di sel bertetangga dijamin berjarak ≥ JARAK_MIN_POHON tanpa perlu dicek.
                double x = kiri + kolom * lebarSel + JARAK_MIN_POHON / 2
                        + acak.nextDouble() * (lebarSel - JARAK_MIN_POHON);
                double y = atas + baris * tinggiSel + JARAK_MIN_POHON / 2
                        + acak.nextDouble() * (tinggiSel - JARAK_MIN_POHON);
                Pohon p = new Pohon(x, y);
                // Sel dibuang jika dekat bunker, jika sprite pohonnya (radius × SKALA_TAMPIL) menyentuh HUD bawah,
                // atau jika titik tengah / salah satu pojok hitbox pohon jatuh di tile tanah.
                double rTampil = Pohon.RADIUS * SKALA_TAMPIL;
                boolean diBawahHud = x + rTampil > HUD_BAWAH_X && y + rTampil > HUD_BAWAH_Y;
                double r = Pohon.RADIUS;
                boolean diTanah = diAtasTanah(x, y) || diAtasTanah(x - r, y - r) || diAtasTanah(x + r, y - r)
                        || diAtasTanah(x - r, y + r) || diAtasTanah(x + r, y + r);
                if (!diBawahHud && !diTanah
                        && p.jarakKe(bunkerDestroyer) > JARAK_AMAN_BUNKER && p.jarakKe(bunkerWarrior) > JARAK_AMAN_BUNKER) {
                    calon.add(p);
                }
            }
        }
        // Sel layak lebih banyak dari JUMLAH_POHON: kelebihannya dibuang acak, jadi jumlah pohon selalu tetap
        // (persentase hutan terbakar sebanding antarpermainan) dan celah kecilnya berbeda tiap main.
        Collections.shuffle(calon, acak);
        daftarPohon.addAll(calon.subList(0, Math.min(JUMLAH_POHON, calon.size())));
    }

    /** true jika titik peta (x, y) jatuh di tile tanah PETA_TANAH; di luar mask dianggap rumput. */
    private static boolean diAtasTanah(double x, double y) {
        int kolom = (int) Math.floor(x / UKURAN_TILE);
        int baris = (int) Math.floor(y / UKURAN_TILE);
        if (baris < 0 || baris >= PETA_TANAH.length || kolom < 0 || kolom >= PETA_TANAH[baris].length()) {
            return false;
        }
        return PETA_TANAH[baris].charAt(kolom) != '.';
    }

    /** Dijalankan thread game; jangan dipanggil langsung. */
    @Override
    public void run() {
        long waktuLalu = System.nanoTime();

        while (berjalan) {
            // dt = detik sejak frame lalu; semua gerak dikali dt sehingga tidak bergantung FPS.
            // waktuLalu tetap dimajukan saat jeda, jadi frame pertama setelah lanjut tidak membawa dt sepanjang jeda.
            long sekarang = System.nanoTime();
            double dt = Math.min((sekarang - waktuLalu) / 1_000_000_000.0, DT_MAKS);
            waktuLalu = sekarang;

            List<ObjekGame> salinan;
            synchronized (kunci) {
                if (!dijeda) {
                    perbarui(dt);
                }
                salinan = salinObjek();
            }
            // Di luar synchronized: View tidak perlu menahan kunci, EDT bebas memproses input.
            view.gambar(salinan, data);

            try {
                Thread.sleep(JEDA_FRAME_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                berjalan = false;
            }
        }

        // Satu-satunya titik akhir permainan (Space maupun Game Over): simpan, lalu tampilkan layar Game Over.
        boolean tersimpan = true;
        try {
            tabel.akumulasi(username, data.getJumlahDestroyer(), data.getJumlahFire(), data.hitungAchievement());
        } catch (SQLException e) {
            tersimpan = false; // diberitahukan ke pemain lewat ringkasan, bukan hanya di konsol
            System.err.println("Gagal menyimpan hasil permainan: " + e.getMessage());
        }
        // View menampilkan layar Game Over di atas peta terakhir; kembali ke menu adalah urusan View.
        view.tampilkanRingkasan(alasanGameOver, data, tersimpan);
    }

    /**
     * Salinan semua objek untuk digambar View, agar View tidak membaca list yang sedang diubah thread game.
     * Urutan list = urutan gambar: yang ditambahkan belakangan tampil di atas.
     */
    private List<ObjekGame> salinObjek() {
        // Kapasitas awal = jumlah objek, jadi ArrayList tidak perlu membesarkan array-nya di tengah jalan.
        List<ObjekGame> salinan = new ArrayList<>(2 + daftarPohon.size() + daftarApi.size() + daftarDestroyer.size()
                + daftarWarrior.size() + daftarTembakan.size() + daftarBantuan.size());
        salinan.add(bunkerDestroyer);
        salinan.add(bunkerWarrior);
        salinan.addAll(daftarPohon);
        salinan.addAll(daftarApi);
        salinan.addAll(daftarDestroyer);
        salinan.addAll(daftarWarrior);
        salinan.addAll(daftarTembakan);
        salinan.addAll(daftarBantuan); // paling akhir: terbang di atas semua objek darat
        return salinan;
    }

    /** Satu langkah simulasi (spawn, unit, tembakan, api, Game Over). Hanya dipanggil dari run() di dalam synchronized. */
    private void perbarui(double dt) {
        // 1–2. Kedua bunker mengeluarkan unit menurut jadwal wave.
        //      Wave selesai jika semua destroyer sudah keluar dan sudah habis dilumpuhkan.
        wave.perbarui(dt);
        if (wave.waktunyaDestroyer(dt)) {
            spawnDestroyer();
        } else if (wave.getSisaDestroyer() == 0 && daftarDestroyer.isEmpty()) {
            wave.mulaiWaveBerikutnya();
            data.setNomorWave(wave.getNomor());
            view.mainkanEfek(JenisSuara.WAVE_BARU);
        }
        // Dicek dulu agar jadwal warrior tertahan (tidak hangus) selama peta penuh.
        if (daftarWarrior.size() < MAKS_WARRIOR && wave.waktunyaWarrior(dt, daftarWarrior.isEmpty())) {
            spawnWarrior();
        }

        // 3. Destroyer: warrior yang terlalu dekat diserang dulu; selain itu beri pohon bagi yang MENCARI_POHON.
        for (Destroyer d : daftarDestroyer) {
            if (d.bisaMengincarWarrior()) {
                EcoWarrior w = cariWarriorTerdekat(d);
                if (w != null && d.jarakKe(w) <= d.radiusIncar()) {
                    d.setTargetWarrior(w);
                }
            }
            if (d.getStatus() == StatusDestroyer.MENCARI_POHON) {
                Pohon p = cariPohonSehatTerdekat(d.getXWilayah(), d.getYWilayah(), Double.MAX_VALUE);
                if (p != null) {
                    d.setTargetPohon(p);
                } else if (d.bisaMenyerang()) {
                    d.setTargetBunker(bunkerWarrior); // tidak ada pohon sehat → penembak menyerang bunker
                }
                // Penyembur tanpa pohon sehat tetap MENCARI_POHON (diam) sampai ada tunas yang tumbuh jadi pohon.
            }
            if (d.perbarui(dt)) {
                nyalakanApi(d.getTargetPohon());
            }
            Tembakan bolaApi = d.ambilTembakan(); // hanya DestroyerPenembak yang menghasilkan
            if (bolaApi != null) {
                daftarTembakan.add(bolaApi);
            }
        }

        // 4. Warrior: tembakan yang dihasilkan masuk daftar.
        for (EcoWarrior w : daftarWarrior) {
            // Tugas selesai → lanjut ke sasaran favorit di dekatnya jika ada (dibatasi EcoWarrior.MAKS_LANJUT);
            // jika tidak, EcoWarrior sendiri yang beralih ke patroli di lokasi tugas itu.
            if (w.getTarget() != null && !w.getTarget().bisaDitarget() && w.bisaLanjut()) {
                ObjekGame lanjut = cariSasaranTerdekat(w, w.getJangkauan() + JARAK_LANJUT_TUGAS);
                if (lanjut != null) {
                    w.lanjutKe(lanjut);
                }
            }
            // Bunker penuh (atau hancur) = tugas perbaikan selesai. Dicek di sini, bukan lewat bisaDitarget, karena
            // bunker harus tetap bisa ditarget bola api walau HP-nya penuh.
            if (w.getTarget() == bunkerWarrior && !bunkerWarrior.perluPerbaikan()) {
                w.jagaDi(w.getX(), w.getY());
            }
            if (w.getTarget() == null) {
                jauhkanDariBunkerDestroyer(w);
            }
            Tembakan t = w.perbarui(dt);
            if (t != null) {
                daftarTembakan.add(t);
            }
        }

        // 4b. Unit yang bertumpuk didorong menjauh, setelah semua unit selesai bergerak frame ini.
        pisahkanUnit();

        // 4c. Bantuan udara yang sedang terbang, lalu kartunya (misi selesai → pendinginan → siap lagi).
        for (BantuanUdara b : daftarBantuan) {
            if (b.perbarui(dt)) {
                siramArea(b, b.getRadiusSiram(), b.getAirPerSiram());
            }
        }
        for (KartuBantuan k : data.getKartuBantuan()) {
            k.perbarui(dt);
        }

        // 5. Tembakan: gerakkan; saat kena, bola api melukai warrior / menyalakan pohon, air memadamkan.
        //    Timer peringatan bunker dimajukan dulu agar tembakan yang kena frame ini memulainya dari 0.
        bunkerWarrior.perbarui(dt);
        for (Tembakan t : daftarTembakan) {
            if (t.perbarui(dt)) {
                if (t.isDariDestroyer()) {
                    if (t.getTarget() instanceof EcoWarrior w) {
                        // Dicek aktif sebelum & sesudah agar suara gugur berbunyi sekali,
                        // walau dua bola api kena warrior yang sama di frame yang sama.
                        boolean hidupSebelum = w.isAktif();
                        w.terimaKerusakan(t.getKerusakan());
                        if (hidupSebelum && !w.isAktif()) {
                            view.mainkanEfek(w instanceof Pemadam ? JenisSuara.PEMADAM_MATI
                                                                  : JenisSuara.PENJAGA_HUTAN_MATI);
                        }
                    } else if (t.getTarget() instanceof Bunker b) {
                        // Alarm hanya di awal serangan, bukan tiap bola api, agar tidak berbunyi tanpa henti.
                        if (!b.sedangDiserang()) {
                            view.mainkanEfek(JenisSuara.BUNKER_DISERANG);
                        }
                        b.terimaKerusakan(t.getKerusakan()); // hanya Bunker Eco Warrior yang ditembak
                    } else if (t.getTarget() instanceof Pohon p && p.getStatus() == StatusPohon.SEHAT
                               && p.terimaBolaApi()) {
                        // Dicek SEHAT dulu: destroyer lain bisa lebih dulu membakarnya selama bola api terbang.
                        // Baru menyala pada bola api ke-3 (Pohon.KEBUTUHAN_BOLA_API).
                        nyalakanApi(p);
                    }
                } else {
                    kenakanAir(t);
                }
            }
        }

        // 6. Api: hanguskan pohon / menyebar. Api baru dikumpulkan dulu, lalu ditambahkan setelah loop,
        //    karena menambah ke daftarApi di tengah for-each memicu ConcurrentModificationException.
        List<Pohon> akanTerbakar = new ArrayList<>();
        for (Api a : daftarApi) {
            if (a.isAktif() && a.perbarui(dt, wave.jedaSebarApi())) {
                Pohon p = cariPohonSehatTerdekat(a.getX(), a.getY(), RADIUS_SEBAR_API);
                if (p != null && !akanTerbakar.contains(p)) {
                    akanTerbakar.add(p);
                }
            }
        }
        for (Pohon p : akanTerbakar) {
            nyalakanApi(p);
        }

        // 6b. Tunas tumbuh menjadi pohon sehat. Pohon hangus tidak berubah di sini: hanya pulih jika disiram (beriAir).
        for (Pohon p : daftarPohon) {
            p.perbarui(dt);
        }

        // 7. Hapus objek yang tidak aktif, setelah semua loop selesai.
        daftarApi.removeIf(o -> !o.isAktif());
        daftarDestroyer.removeIf(o -> !o.isAktif());
        daftarWarrior.removeIf(o -> !o.isAktif());
        daftarTembakan.removeIf(o -> !o.isAktif());
        daftarBantuan.removeIf(o -> !o.isAktif());

        // 8. Game Over.
        String alasan = cekGameOver();
        if (alasan != null) {
            alasanGameOver = alasan;
            berjalan = false; // loop di run() keluar setelah frame ini
        }
    }

    /**
     * Setiap pasangan unit (warrior & destroyer) yang lingkarannya bertumpuk didorong menjauh di sepanjang
     * garis antar-pusat, masing-masing setengah tumpang-tindih, sampai tepat bersentuhan.
     * shortcut: satu putaran per frame, jadi kerumunan padat butuh beberapa frame untuk rapi; cukup untuk ≤ 42 unit.
     */
    private void pisahkanUnit() {
        List<Unit> semua = new ArrayList<>(daftarWarrior);
        semua.addAll(daftarDestroyer);

        for (int i = 0; i < semua.size(); i++) {
            for (int j = i + 1; j < semua.size(); j++) {
                Unit a = semua.get(i);
                Unit b = semua.get(j);
                double jarakMinimal = a.getRadius() + b.getRadius();
                double jarak = a.jarakKe(b);
                if (jarak >= jarakMinimal) {
                    continue;
                }

                // Arah dorong = vektor satuan dari a ke b. Dua unit di titik yang persis sama
                // (mis. destroyer yang baru keluar dari bunker) tidak punya arah, jadi diundi.
                double ux;
                double uy;
                if (jarak == 0) {
                    double sudut = acak.nextDouble() * 2 * Math.PI;
                    ux = Math.cos(sudut);
                    uy = Math.sin(sudut);
                } else {
                    ux = (b.getX() - a.getX()) / jarak;
                    uy = (b.getY() - a.getY()) / jarak;
                }

                double dorong = (jarakMinimal - jarak) / 2;
                geserDalamPeta(a, -ux * dorong, -uy * dorong);
                geserDalamPeta(b, ux * dorong, uy * dorong);
            }
        }
    }

    /** Dorongan tidak boleh membuat unit keluar dari peta. */
    private void geserDalamPeta(Unit u, double dx, double dy) {
        double r = u.getRadius();
        double x = Math.max(r, Math.min(LEBAR_PETA - r, u.getX() + dx));
        double y = Math.max(r, Math.min(TINGGI_PETA - r, u.getY() + dy));
        u.pindahKe(x, y);
    }

    /** Satu destroyer keluar dari bunker destroyer dengan kecepatan, HP, dan jeda serang menurut wave saat ini. */
    private void spawnDestroyer() {
        double kecepatan = KECEPATAN_DESTROYER * wave.pengaliKecepatan();
        double x = bunkerDestroyer.getX();
        double y = bunkerDestroyer.getY();
        int hp = wave.hpDestroyer();
        double jeda = wave.jedaSerangDestroyer(); // seperti kecepatan & HP: ditetapkan saat lahir menurut wave

        // Jenis diambil dari kantong acak wave (komposisi tetap per wave), lalu dibuat lewat factory enum.
        Destroyer d = wave.ambilJenisDestroyer().buat(x, y, kecepatan, hp, jeda, bunkerWarrior);
        d.beriKebal(LAMA_KEBAL_SPAWN); // sempat berpencar sebelum bisa disemprot warrior yang berjaga di dekat bunker

        // Area hutan yang sama dengan sebarPohon() dibagi SEKTOR_KOLOM × SEKTOR_BARIS sektor. Sektor diambil dari
        // kantong acak (stratified sampling): tiap 8 destroyer berturut-turut pasti menyebar ke 8 sektor berbeda,
        // tidak bisa menggumpal di satu sisi hutan. Titik di dalam sektor tetap acak.
        int sektor = kantongSektor.ambil();
        double lebarSektor = (LEBAR_PETA - 120) / (double) SEKTOR_KOLOM;
        double tinggiSektor = (TINGGI_PETA - 230) / (double) SEKTOR_BARIS;
        d.setWilayah(60 + (sektor % SEKTOR_KOLOM + acak.nextDouble()) * lebarSektor,
                     180 + (sektor / SEKTOR_KOLOM + acak.nextDouble()) * tinggiSektor);
        daftarDestroyer.add(d);
    }

    /** @return pohon SEHAT terdekat dari titik (x, y) dalam batasJarak, atau null jika tidak ada */
    private Pohon cariPohonSehatTerdekat(double x, double y, double batasJarak) {
        Pohon terdekat = null;
        double jarakTerdekat = batasJarak;
        for (Pohon p : daftarPohon) {
            double jarak = p.jarakKe(x, y);
            if (p.getStatus() == StatusPohon.SEHAT && jarak <= jarakTerdekat) {
                terdekat = p;
                jarakTerdekat = jarak;
            }
        }
        return terdekat;
    }

    /** Pohon jadi TERBAKAR dan satu objek Api baru menempel di atasnya. */
    private void nyalakanApi(Pohon pohon) {
        pohon.bakar();
        daftarApi.add(new Api(pohon, HP_API));
        view.mainkanEfek(JenisSuara.POHON_TERBAKAR); // satu titik untuk semua sebab: penyembur, bola api, api menyebar
    }

    /** radiusEfek 0 → hanya target; > 0 (bom air) → semua api & destroyer di sekitar titik jatuh. */
    private void kenakanAir(Tembakan t) {
        if (t.getRadiusEfek() == 0) {
            beriAir(t.getTarget(), t.getKerusakan());
            return;
        }
        siramArea(t, t.getRadiusEfek(), t.getKerusakan());
    }

    /**
     * Semua api & destroyer dalam radius dari pusat menerima air. Dipakai bom air (Tembakan) maupun bantuan udara,
     * jadi skor & efeknya sama persis dengan air dari warrior (lewat beriAir).
     */
    private void siramArea(ObjekGame pusat, double radius, int air) {
        for (Api a : daftarApi) {
            if (pusat.jarakKe(a) <= radius) {
                beriAir(a, air);
            }
        }
        for (Destroyer d : daftarDestroyer) {
            if (pusat.jarakKe(d) <= radius) {
                beriAir(d, air);
            }
        }
    }

    /** Memberi air ke satu sasaran dan menambah skor jika api padam / destroyer lumpuh. */
    private void beriAir(ObjekGame sasaran, int jumlahAir) {
        if (sasaran instanceof Api api) {
            if (api.terimaAir(jumlahAir)) {
                data.tambahFire();
                view.mainkanEfek(JenisSuara.API_PADAM);
            }
        } else if (sasaran instanceof Destroyer destroyer) {
            if (destroyer.terimaAir(jumlahAir)) {
                data.tambahDestroyer();
                view.mainkanEfek(JenisSuara.DESTROYER_LUMPUH);
            }
        } else if (sasaran instanceof Pohon pohon) {
            // Menyiram pohon hangus tidak menambah skor (soal: achievement dari destroyer & fire).
            if (pohon.siram(jumlahAir)) {
                view.mainkanEfek(JenisSuara.POHON_TUNAS); // true tepat saat pohon menjadi TUNAS
            }
        } else if (sasaran instanceof Bunker bunker) {
            bunker.perbaiki(jumlahAir); // perbaikan Penjaga Hutan; juga tidak menambah skor
        }
    }

    /** @return alasan Game Over, atau null jika permainan berlanjut */
    private String cekGameOver() {
        if (bunkerWarrior.hancur()) {
            return "Bunker Eco Warrior hancur!";
        }
        // Semua pohon selain SEHAT dihitung "terbakar" (tunas belum pulih penuh).
        int rusak = 0;
        for (Pohon p : daftarPohon) {
            if (p.getStatus() != StatusPohon.SEHAT) {
                rusak++;
            }
        }
        data.setHutanTerbakar((double) rusak / daftarPohon.size()); // untuk HUD
        // >= (bukan >): batas 1 = semua pohon, dan rasio tidak pernah melebihi 1.
        if (data.getHutanTerbakar() >= BATAS_HUTAN_TERBAKAR) {
            return "Seluruh hutan terbakar!";
        }
        return null;
    }

    /**
     * Klik kiri dari EDT. Mode bidik kartu: memberangkatkan bantuan udara. Selain itu: cari objek yang diklik
     * (prioritas api → destroyer → pohon hangus → bunker rusak), lalu serahkan ke warrior tercepat.
     */
    @Override
    public void mouseDiklik(int x, int y) {
        synchronized (kunci) {
            if (!berjalan || dijeda) {
                return;
            }

            // Mode bidik kartu bantuan udara: klik ini = titik siram, bukan memilih target warrior.
            KartuBantuan membidik = data.getKartuMembidik();
            if (membidik != null) {
                view.mainkanEfek(membidik.getJenis() == JenisBantuan.HELIKOPTER
                        ? JenisSuara.HELIKOPTER : JenisSuara.PESAWAT);
                daftarBantuan.add(membidik.berangkatkan(x, y));
                return;
            }

            // Api diperiksa dulu karena api tidak bergerak dan menjadi inti permainan.
            ObjekGame target = null;
            for (Api a : daftarApi) {
                if (a.bisaDitarget() && kenaKlik(a, x, y)) {
                    target = a;
                    break;
                }
            }
            if (target == null) {
                for (Destroyer d : daftarDestroyer) {
                    if (d.bisaDitarget() && kenaKlik(d, x, y)) {
                        target = d;
                        break;
                    }
                }
            }
            if (target == null) {
                // Terakhir: pohon hangus untuk disiram. Dicek setelah api & destroyer karena prioritasnya paling rendah.
                for (Pohon p : daftarPohon) {
                    if (p.getStatus() == StatusPohon.HANGUS && kenaKlik(p, x, y)) {
                        target = p;
                        break;
                    }
                }
            }
            // Paling akhir: Bunker Eco Warrior yang rusak, untuk diperbaiki Penjaga Hutan. Memakai hitbox aslinya
            // (mengenai), bukan kenaKlik: sprite bunker tidak diskalakan seperti unit, badan bangunannya = radius 50.
            if (target == null && bunkerWarrior.perluPerbaikan() && bunkerWarrior.mengenai(x, y)) {
                target = bunkerWarrior;
            }
            if (target == null) {
                return; // klik di area kosong diabaikan
            }

            // "Warrior terdekat" diukur dengan waktu (jalan + menangani); lihat cariWarriorTercepat.
            // Klik ulang target yang sama memanggil bala bantuan dari warrior tercepat berikutnya.
            EcoWarrior terpilih = cariWarriorTercepat(target);
            if (terpilih != null) {
                terpilih.setTarget(target);
                view.mainkanEfek(JenisSuara.KLIK_TARGET);
            } else {
                // Target sah tetapi tak ada warrior yang bisa menanganinya: bunyi "tertolak" sebagai umpan balik.
                view.mainkanEfek(JenisSuara.KLIK_GAGAL);
            }
        }
    }

    /** Klik di dalam lingkaran tampil objek (radius × SKALA_TAMPIL), bukan hanya hitbox aslinya yang lebih kecil. */
    private boolean kenaKlik(ObjekGame o, int x, int y) {
        return o.jarakKe(x, y) <= o.getRadius() * SKALA_TAMPIL;
    }

    /**
     * Anti spawn kill: pos jaga di dalam zona larangan bunker destroyer dipindah ke luar, searah garis dari bunker
     * ke pos itu, ditambah RADIUS_PATROLI agar titik patrolinya pun di luar zona.
     * Hanya untuk warrior tanpa target: klik pemain tetap boleh membawa warrior masuk zona.
     */
    private void jauhkanDariBunkerDestroyer(EcoWarrior w) {
        double dx = w.getPosJagaX() - bunkerDestroyer.getX();
        double dy = w.getPosJagaY() - bunkerDestroyer.getY();
        double jarak = Math.hypot(dx, dy);
        if (jarak >= ZONA_LARANGAN_BUNKER) {
            return;
        }
        double jarakBaru = ZONA_LARANGAN_BUNKER + EcoWarrior.RADIUS_PATROLI;
        double x = jarak == 0 ? -1 : bunkerDestroyer.getX() + dx / jarak * jarakBaru;
        double y = jarak == 0 ? -1 : bunkerDestroyer.getY() + dy / jarak * jarakBaru;

        // Bunker di pojok kiri bawah: arah ke bawah/kiri (atau tanpa arah) keluar peta → arahkan ke tengah peta.
        double tepi = EcoWarrior.RADIUS_PATROLI;
        if (x < tepi || x > LEBAR_PETA - tepi || y < tepi || y > TINGGI_PETA - tepi) {
            double kx = LEBAR_PETA / 2.0 - bunkerDestroyer.getX();
            double ky = TINGGI_PETA / 2.0 - bunkerDestroyer.getY();
            double kj = Math.hypot(kx, ky);
            x = bunkerDestroyer.getX() + kx / kj * jarakBaru;
            y = bunkerDestroyer.getY() + ky / kj * jarakBaru;
        }
        w.jagaDi(x, y);
    }

    /**
     * Sasaran lanjutan: sasaran favorit (lebihSuka) terdekat dalam batasJarak yang masih bisa ditarget, atau null.
     * Pemadam → api, Penjaga Hutan → destroyer. Api yang sudah dipegang Pemadam lain dilewati (satu api satu Pemadam).
     */
    private ObjekGame cariSasaranTerdekat(EcoWarrior asal, double batasJarak) {
        List<ObjekGame> sasaran = new ArrayList<>(daftarApi);
        sasaran.addAll(daftarDestroyer);

        ObjekGame favoritTerdekat = null;
        double jarakFavorit = batasJarak;
        for (ObjekGame s : sasaran) {
            if (!s.bisaDitarget() || !asal.lebihSuka(s)) {
                continue;
            }
            if (s instanceof Api && dipegangSpesialis(s, asal)) {
                continue;
            }
            double jarak = asal.jarakKe(s);
            if (jarak <= jarakFavorit) {
                favoritTerdekat = s;
                jarakFavorit = jarak;
            }
        }
        return favoritTerdekat;
    }

    /**
     * true jika sasaran ini sedang dipegang warrior lain (selain kecuali) yang menjadikannya favorit (lebihSuka).
     * Memakai lebihSuka (polymorphism) agar tidak perlu instanceof Pemadam.
     */
    private boolean dipegangSpesialis(ObjekGame sasaran, EcoWarrior kecuali) {
        for (EcoWarrior w : daftarWarrior) {
            if (w != kecuali && w.getTarget() == sasaran && w.lebihSuka(sasaran)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Warrior untuk target klik: perkiraanWaktuSelesai terkecil, yaitu "terdekat" dalam ukuran waktu.
     * null jika tidak ada warrior yang memenuhi (klik tidak berefek).
     * Klik destroyer memakai dua lintasan: Penjaga Hutan yang sedang memburu destroyer lain baru dipilih
     * jika tidak ada Penjaga lain, agar destroyer yang hampir lumpuh tidak ditinggalkan.
     */
    private EcoWarrior cariWarriorTercepat(ObjekGame target) {
        if (target instanceof Destroyer) {
            EcoWarrior bebas = cariWarriorTercepat(target, true); // lintasan 1: lewati Penjaga yang sedang berburu
            if (bebas != null) {
                return bebas;
            }
        }
        return cariWarriorTercepat(target, false); // lintasan 2 (atau target selain destroyer): aturan biasa
    }

    /**
     * Satu lintasan pencarian warrior tercepat; setiap if di bawah menyaring warrior yang tidak boleh dipilih.
     * @param lewatiPemburu true = lewati warrior yang sedang memegang destroyer yang masih bisa ditarget
     */
    private EcoWarrior cariWarriorTercepat(ObjekGame target, boolean lewatiPemburu) {
        int sisaAir = sisaAir(target);
        EcoWarrior tercepat = null;
        double waktuTercepat = Double.MAX_VALUE;
        for (EcoWarrior w : daftarWarrior) {
            if (w.getTarget() == target) {
                continue; // sudah menangani target ini; klik ulang = bala bantuan dari warrior lain
            }
            if (target instanceof Bunker && !w.bisaMemperbaiki()) {
                continue; // bunker hanya diperbaiki Penjaga Hutan
            }
            if (!w.bisaMenangani(target)) {
                continue; // mis. Pemadam tidak bisa menyerang destroyer
            }
            // Satu api / pohon hangus satu Pemadam. Destroyer tidak termasuk: boleh dikeroyok beberapa Penjaga Hutan.
            if ((target instanceof Api || target instanceof Pohon) && w.lebihSuka(target)
                    && dipegangSpesialis(target, w)) {
                continue;
            }
            if (lewatiPemburu && w.getTarget() instanceof Destroyer && w.getTarget().bisaDitarget()) {
                continue;
            }
            if (terkunciPadaTugas(w, target)) {
                continue;
            }
            double waktu = w.perkiraanWaktuSelesai(target, sisaAir);
            if (waktu < waktuTercepat) {
                tercepat = w;
                waktuTercepat = waktu;
            }
        }
        return tercepat;
    }

    /**
     * true jika warrior tidak boleh dialihkan ke target klik, agar tugasnya tidak ditinggal setengah jalan.
     * Terkunci = sedang memegang sasaran favorit (lebihSuka) yang masih bisa ditarget:
     *   Pemadam dengan api / pohon hangus → terkunci terhadap semua klik.
     *   Penjaga Hutan dengan destroyer   → terkunci, kecuali klik destroyer lain (pemain boleh memilih buruan).
     * Penjaga Hutan yang memperbaiki bunker tidak terkunci, karena bunker bukan sasaran favoritnya.
     * @param klik target yang baru diklik pemain
     */
    private boolean terkunciPadaTugas(EcoWarrior w, ObjekGame klik) {
        ObjekGame t = w.getTarget();
        if (t == null || !t.bisaDitarget() || !w.lebihSuka(t)) {
            return false;
        }
        return !(t instanceof Destroyer && klik instanceof Destroyer);
    }

    /** Air yang masih dibutuhkan target klik: sisa siraman pohon hangus, sisa poin perbaikan bunker, atau HP api / destroyer. */
    private int sisaAir(ObjekGame target) {
        if (target instanceof Pohon p) {
            return Pohon.KEBUTUHAN_SIRAM - p.getAirTerkumpul();
        }
        if (target instanceof Bunker b) {
            return b.getSisaPerbaikan();
        }
        if (target instanceof Api a) {
            return a.getHp();
        }
        return ((Destroyer) target).getHp();
    }

    /** Warrior dengan jarak Euclidean terkecil ke target, atau null. Dipakai destroyer yang mengincar warrior. */
    private EcoWarrior cariWarriorTerdekat(ObjekGame target) {
        EcoWarrior terdekat = null;
        double jarakTerdekat = Double.MAX_VALUE;
        for (EcoWarrior w : daftarWarrior) {
            double jarak = w.jarakKe(target);
            if (jarak < jarakTerdekat) {
                terdekat = w;
                jarakTerdekat = jarak;
            }
        }
        return terdekat;
    }

    /** Soal: warrior di-generate otomatis. Jenisnya diambil dari kantong acak warrior, lalu dikirim ke pos jaga. */
    private void spawnWarrior() {
        // Titik acak di area 100 × 140 px sebelah kiri bunker, agar warrior tidak bertumpuk di satu titik.
        // Condong ke bawah (bunker di kanan atas) agar tidak lahir di luar peta.
        double x = bunkerWarrior.getX() - Bunker.RADIUS - 20 - acak.nextDouble() * 100;
        double y = bunkerWarrior.getY() - 40 + acak.nextDouble() * 140;
        // Factory dari enum: tanpa switch per jenis. Bonus HP ditetapkan saat lahir, sama seperti HP destroyer.
        EcoWarrior baru = data.getJenisBerikutnya().buat(x, y, wave.bonusHpWarrior());
        kirimKePosJaga(baru);
        daftarWarrior.add(baru);
        data.setJenisBerikutnya(kantongWarrior.ambil());
    }

    /**
     * Pos jaga = titik acak 30 px dari pohon sehat di 2/3 peta sebelah kanan, sejauh JARAK_MIN_POS_JAGA dari
     * pos jaga warrior lain. Warrior jadi tersebar, sehingga "warrior terdekat" dari klik benar-benar bergantung lokasi.
     * Sepertiga kiri dihindari karena di sana destroyer keluar dan langsung mengincar warrior.
     */
    private void kirimKePosJaga(EcoWarrior w) {
        List<Pohon> calon = new ArrayList<>();
        for (Pohon p : daftarPohon) {
            if (p.getStatus() == StatusPohon.SEHAT && p.getX() >= LEBAR_PETA / 3.0) {
                calon.add(p);
            }
        }

        double x = w.getX(); // tanpa pohon sehat di zona: tetap di dekat bunker
        double y = w.getY();
        // Jika 30 kali gagal (peta penuh), titik terakhir tetap dipakai walau berdekatan.
        for (int coba = 0; coba < 30 && !calon.isEmpty(); coba++) {
            Pohon p = calon.get(acak.nextInt(calon.size()));
            double sudut = acak.nextDouble() * 2 * Math.PI;
            x = p.getX() + Math.cos(sudut) * 30;
            y = p.getY() + Math.sin(sudut) * 30;
            if (jauhDariPosLain(x, y)) {
                break;
            }
        }
        w.jagaDi(x, y);
    }

    /** true jika titik (x, y) berjarak ≥ JARAK_MIN_POS_JAGA dari pos jaga semua warrior yang sudah ada. */
    private boolean jauhDariPosLain(double x, double y) {
        for (EcoWarrior lain : daftarWarrior) {
            if (Math.hypot(x - lain.getPosJagaX(), y - lain.getPosJagaY()) < JARAK_MIN_POS_JAGA) {
                return false;
            }
        }
        return true;
    }

    /** Tombol dari EDT: Space = berhenti, Esc = jeda ⇄ lanjut, huruf kartu = pilih/batal bidik bantuan udara. */
    @Override
    public void tombolDitekan(char tombol) {
        if (berjalan && tombol == ' ') {
            berjalan = false; // hasil disimpan di akhir run(), bukan di sini (EDT)
        } else if (berjalan && tombol == TOMBOL_JEDA) {
            dijeda = !dijeda; // hanya EDT yang menulis, jadi baca-lalu-tulis ini tidak berebut dengan thread game
            view.tampilkanJeda(dijeda);
        } else if (!dijeda) { // selama jeda tombol kartu diabaikan
            // Tombol kartu (H = Helikopter, P = Pesawat): SIAP ⇄ MEMBIDIK. Kartu yang tidak bisa dipilih
            // diabaikan tanpa membatalkan bidikan kartu lain.
            synchronized (kunci) { // status juga diubah thread game (pendinginan selesai)
                if (!berjalan) {
                    return;
                }
                for (KartuBantuan k : data.getKartuBantuan()) {
                    if (k.getJenis().getTombol() == tombol && k.bisaDipilih()) {
                        for (KartuBantuan lain : data.getKartuBantuan()) {
                            if (lain != k) {
                                lain.batalBidik(); // hanya satu kartu membidik sekaligus
                            }
                        }
                        k.pilih();
                    }
                }
            }
        }
    }
}
