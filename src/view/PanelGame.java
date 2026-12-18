/*************************************************
 * Filename   : PanelGame.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, tampilan permainan (menggambar objek, meneruskan input)
 *************************************************/

package view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import presenter.KontrakGamePresenter;
import model.entity.Api;
import model.entity.BantuanUdara;
import model.entity.JenisBantuan;
import model.entity.KartuBantuan;
import model.entity.Bunker;
import model.entity.DataPermainan;
import model.entity.Destroyer;
import model.entity.DestroyerJarakDekat;
import model.entity.DestroyerPenembak;
import model.entity.EcoWarrior;
import model.entity.ObjekGame;
import model.entity.Pangkat;
import model.entity.PenjagaHutan;
import model.entity.Pesawat;
import model.entity.Pohon;
import model.entity.StatusBantuan;
import model.entity.StatusDestroyer;
import model.entity.StatusPohon;
import model.entity.StatusWarrior;
import model.entity.Tembakan;
import model.entity.Unit;
import presenter.GamePresenterImpl;

/**
 * Hanya menggambar keadaan dari Presenter dan meneruskan input mouse/keyboard.
 * Jenis objek dibedakan dengan instanceof di sini; method gambar(Graphics) di tiap entity akan menarik Swing ke Model.
 */
public class PanelGame extends JPanel implements KontrakGameView {

    // Warna tiap jenis objek dibuat jelas berbeda (syarat soal).
    private static final Color WARNA_TANAH = new Color(120, 170, 90);
    private static final Color WARNA_API = new Color(255, 120, 0);
    private static final Color WARNA_AIR = new Color(120, 200, 255);
    // Peringatan Bunker Eco Warrior diserang: merah, beda dari oranye api agar tidak dikira api.
    private static final Color WARNA_BAHAYA = new Color(230, 30, 30);
    private static final Color WARNA_PERBAIKAN = new Color(80, 230, 80); // tembakan perbaikan bunker (Penjaga Hutan)

    // Sprite pixel art (lihat assets/KREDIT.md). static: dibaca dari disk sekali saat kelas dimuat,
    // bukan tiap frame, karena paintComponent dipanggil ±60 kali per detik.
    // Latar 640×368: peta tile 16×16 (rumput di atas tanah, lahan kosong di sekitar kedua bunker).
    // Digambar SKALA× = 1280×736; 16 px terbawah keluar layar (tinggi 23 tile, 720 tidak habis dibagi 32).
    private static final BufferedImage LATAR = muatGambar("latar_peta");
    private static final BufferedImage POHON_SEHAT = muatGambar("pohon_sehat");
    private static final BufferedImage POHON_TERBAKAR = muatGambar("pohon_terbakar");
    private static final BufferedImage POHON_HANGUS = muatGambar("pohon_hangus");
    private static final BufferedImage POHON_TUNAS = muatGambar("pohon_tunas");
    // Bunker beranimasi 4 frame: kincir angin berputar 30° per frame (bunker beton beratap taman) dan
    // asap cerobong bergeser & membesar (pabrik besi berkarat). Frame dipilih dari jam, seperti animasi api.
    private static final BufferedImage[] BUNKER_WARRIOR = muatFrame("bunker_warrior_", 4);
    private static final BufferedImage[] BUNKER_DESTROYER = muatFrame("bunker_destroyer_", 4);
    private static final int MS_PER_FRAME_BUNKER = 150;
    // Siluet merah tiap frame bunker warrior untuk kilatan saat kena tembak (dibuat sekali, bukan tiap frame).
    private static final BufferedImage[] BUNKER_WARRIOR_KILAT = siluetMerah(BUNKER_WARRIOR);
    private static final double LAMA_KILAT = 0.3;       // detik kilatan memudar setelah satu tembakan
    private static final int MS_KEDIP_PERINGATAN = 250; // teks HUD berganti merah/putih tiap 250 ms
    // Unit yang berjalan: array {diam, kaki kiri terangkat, kaki kanan terangkat} (lihat muatAnimasiJalan).
    private static final BufferedImage[] PEMADAM = muatAnimasiJalan("pemadam");
    private static final BufferedImage[] PENJAGA_HUTAN = muatAnimasiJalan("penjaga_hutan");
    private static final BufferedImage[] PENYEMBUR = muatAnimasiJalan("destroyer_penyembur");
    private static final BufferedImage[] PENEMBAK = muatAnimasiJalan("destroyer_penembak");
    private static final BufferedImage[] SPESIAL = muatAnimasiJalan("destroyer_spesial");
    private static final BufferedImage PENYEMBUR_LUMPUH = muatGambar("destroyer_penyembur_lumpuh");
    private static final BufferedImage PENEMBAK_LUMPUH = muatGambar("destroyer_penembak_lumpuh");
    private static final BufferedImage SPESIAL_LUMPUH = muatGambar("destroyer_spesial_lumpuh");
    // Bantuan udara, tampak atas menghadap kanan. Helikopter: rotor 2 bilah berputar 45° per frame (4 frame = 180° =
    // satu siklus karena bilahnya simetris). Pesawat: 2 frame baling-baling mesin. Frame dipilih dari jam, seperti api.
    private static final BufferedImage[] HELIKOPTER = muatFrame("helikopter_", 4);
    private static final BufferedImage[] PESAWAT = muatFrame("pesawat_", 2);
    private static final int MS_PER_FRAME_BALING = 60;

    // Sprite digambar SKALA kali ukuran aslinya; jari-jari tampil objek = radius × SKALA (lihat KontrakGamePresenter).
    private static final int SKALA = KontrakGamePresenter.SKALA_TAMPIL;

    // Siklus jalan 4 langkah memakai indeks array animasi: diam, kaki kiri, diam, kaki kanan.
    static final int[] URUTAN_LANGKAH = {0, 1, 0, 2}; // package-private: dipakai juga PanelMenu
    // Ganti langkah tiap 8 px ditempuh: frame mengikuti jarak, bukan waktu, jadi unit cepat melangkah lebih cepat
    // dan unit yang berhenti otomatis berhenti melangkah.
    static final double PIKSEL_PER_LANGKAH = 8;

    // Animasi api: 6 frame bergiliran, tiap frame tampil MS_PER_FRAME_API milidetik.
    private static final int MS_PER_FRAME_API = 100;
    private static final BufferedImage[] API = muatFrame("api_", 6);

    // Partikel 8×8 untuk efek: indeks 0 kecil → 2 besar. Semburan & pancaran memakai ketiganya (membesar menjauhi
    // moncong); bola api & butiran air (Tembakan) memakai yang terbesar.
    private static final BufferedImage[] PARTIKEL_API = muatFrame("partikel_api_", 3);
    private static final BufferedImage[] PARTIKEL_AIR = muatFrame("partikel_air_", 3);
    // Font semua teks di layar game = Coolvetica, sama dengan menu (pemuat & cadangan SansSerif di PanelMenu.muatFont).
    // Dimuat sekali; tiap pemakai hanya deriveFont(ukuran). Dialog ringkasan tetap monospace agar kolom angka rata.
    private static final Font FONT_HUD = PanelMenu.muatFont();

    // HUD (desain Dani). Panel memakai sprite papan kayu (PAPAN_* di bawah); warna HUD_* di sini dipakai
    // gambarPanel sebagai cadangan bila sprite hilang, dan untuk bar. Teks HUD memakai font piksel Upheaval TT (lihat assets/KREDIT.md) agar segaya dengan sprite.
    private static final Font FONT_PIKSEL = PanelMenu.muatFont("assets/fonts/upheaval-tt-brk.upheaval-tt-brk.ttf");
    private static final Color HUD_ISI = new Color(0x562D09);           // isi panel coklat tua
    private static final Color HUD_BINGKAI = new Color(0xB58255);       // bingkai kayu terang 3 px
    private static final Color HUD_BINGKAI_DALAM = new Color(0x916139); // garis kayu 1 px di dalam bingkai
    private static final Color HUD_BAR_KOSONG = new Color(0x7D5726);    // bagian bar yang belum terisi
    private static final Color HUD_KUNING = new Color(0xFFFF00);        // label destroyer & api
    private static final Color WARNA_HP = new Color(60, 220, 60);       // bar hutan/bunker, sama dengan bar HP unit
    // Tata letak HUD atas (koordinat peta). Bawah 168 px: pohon mulai y ±170, jadi HUD atas tidak menutup pohon.
    private static final Rectangle PANEL_WAVE = new Rectangle(19, 16, 344, 56);
    private static final Rectangle PANEL_STAT = new Rectangle(19, 88, 344, 80);
    private static final Rectangle PANEL_RANK = new Rectangle(379, 16, 640, 56);
    // Papan kayu berpaku gaya hud_papan (Pixelwright), satu sprite per ukuran panel (sprite × 2 = ukuran panel),
    // agar bingkai dan pakunya tidak ikut melar. File hilang → gambarPapan memakai gambarPanel polos.
    private static final BufferedImage PAPAN_WAVE = muatGambar("papan_wave");
    private static final BufferedImage PAPAN_STAT = muatGambar("papan_stat");
    private static final BufferedImage PAPAN_RANK = muatGambar("papan_rank");
    private static final BufferedImage PAPAN_STATUS = muatGambar("papan_status");
    private static final BufferedImage PAPAN_KARTU = muatGambar("papan_kartu");

    // Strip 9 ikon 10×10 (Pixelwright) berjajar ke kanan, indeks IKON_*. File hilang → null, ikon dilewati.
    private static final BufferedImage HUD_IKON = muatGambar("hud_ikon");
    private static final int UKURAN_IKON = 10;
    private static final int IKON_ACHIEVEMENT = 0;
    private static final int IKON_DESTROYER = 1;
    private static final int IKON_FIRE = 2;
    private static final int IKON_WAVE = 3;
    private static final int IKON_PANGKAT = 4;
    private static final int IKON_HUTAN = 5;
    private static final int IKON_BUNKER = 6;
    private static final int IKON_HELIKOPTER = 7;
    private static final int IKON_PESAWAT = 8;

    // Strip simbol pangkat 16×16 (Pixelwright), satu sel per Pangkat sesuai ordinal(). File hilang → medali IKON_PANGKAT.
    private static final BufferedImage SIMBOL_PANGKAT = muatGambar("pangkat");
    private static final int UKURAN_SIMBOL_PANGKAT = 16;

    // Font, garis, dan warna yang dipakai tiap frame dibuat sekali di sini, bukan di paintComponent: deriveFont,
    // new BasicStroke, dan new Color di sana membuat puluhan objek baru per frame (±60 frame
    // per detik) yang langsung jadi sampah dan harus dibersihkan garbage collector.
    private static final Font FONT_PIKSEL_15 = FONT_PIKSEL.deriveFont(15f);
    private static final Font FONT_PIKSEL_18 = FONT_PIKSEL.deriveFont(18f);
    private static final Font FONT_PIKSEL_20 = FONT_PIKSEL.deriveFont(20f);
    private static final Font FONT_PIKSEL_22 = FONT_PIKSEL.deriveFont(22f);
    private static final Font FONT_PIKSEL_30 = FONT_PIKSEL.deriveFont(30f);
    private static final Font FONT_PIKSEL_40 = FONT_PIKSEL.deriveFont(40f);
    private static final Font FONT_PIKSEL_44 = FONT_PIKSEL.deriveFont(44f);
    private static final Font FONT_HUD_12 = FONT_HUD.deriveFont(12f);
    private static final Font FONT_HUD_14 = FONT_HUD.deriveFont(14f);
    private static final Font FONT_HUD_20 = FONT_HUD.deriveFont(20f);
    private static final Font FONT_HUD_40 = FONT_HUD.deriveFont(40f);
    // Garis (stroke) per ketebalan. BULAT = ujung & sambungan bulat (crosshair, busur perisai).
    private static final BasicStroke GARIS_1 = new BasicStroke(1);
    private static final BasicStroke GARIS_2 = new BasicStroke(2);
    private static final BasicStroke GARIS_4 = new BasicStroke(4);
    private static final BasicStroke GARIS_BULAT_2 = new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final BasicStroke GARIS_BULAT_3 = new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final BasicStroke GARIS_BULAT_4 = new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    // Putus-putus 8 px garis, 6 px celah: lintasan Pesawat saat membidik.
    private static final BasicStroke GARIS_PUTUS = new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
            10, new float[] {8, 6}, 0);
    // Warna semi-transparan (argumen ke-4 = alpha 0..255).
    private static final Color WARNA_GELAP_LAYAR = new Color(0, 0, 0, 150);      // menggelapkan peta: jeda & Game Over
    private static final Color WARNA_GARIS_TARGET = new Color(255, 255, 255, 120); // garis warrior → target
    private static final Color WARNA_JANGKAUAN = new Color(255, 255, 255, 70);    // lingkaran jangkauan warrior
    private static final Color WARNA_BAYANGAN = new Color(0, 0, 0, 70);           // bayangan bantuan udara
    private static final Color WARNA_LATAR_LENCANA = new Color(0, 0, 0, 170);     // latar lencana bebas/total
    private static final Color WARNA_KILAU = new Color(255, 255, 255, 220);       // kilau perisai kebal
    private static final Color WARNA_AREA_SIRAM = new Color(120, 200, 255, 70);   // = WARNA_AIR, area siram bantuan
    private static final Color WARNA_BIDIKAN = new Color(120, 200, 255, 60);      // = WARNA_AIR, isi bidikan kartu

    private static final double JARAK_PARTIKEL = 8; // px antar partikel; sprite tampil 16 px, jadi saling tumpang = aliran rapat
    private static final int MS_ALIR = 100;         // waktu partikel maju sejauh JARAK_PARTIKEL (= 80 px/detik)

    private final JendelaUtama jendela;
    private final PemutarSuara pemutar; // milik JendelaUtama, dipakai bersama PanelMenu
    private final KontrakGamePresenter presenter;

    // Ditulis thread game, dibaca EDT; volatile agar referensi baru langsung terlihat.
    private volatile List<ObjekGame> salinanObjek = new ArrayList<>();
    private volatile DataPermainan data;

    // Cache latar peta yang sudah diperbesar ke ukuran piksel layar (lihat gambarLatarTerskala).
    // Hanya dibaca & ditulis paintComponent di EDT, jadi tidak perlu volatile.
    private BufferedImage latarTerskala;

    // Riak di titik klik (koordinat peta). Ditulis mousePressed dan dibaca paintComponent, keduanya di EDT,
    // jadi tidak perlu volatile. Ini murni state tampilan, bukan state game, maka disimpan di View.
    private static final double DURASI_RIAK = 0.4; // detik
    private int klikX;
    private int klikY;
    private long waktuKlikNano = -1; // -1 = belum pernah klik

    private static final Color WARNA_PENANDA = new Color(255, 235, 60);

    // HUD bawah mulai dari pojok (HUD_BAWAH_X, HUD_BAWAH_Y): kartu bantuan udara berjajar, lalu panel status
    // hutan/bunker. Presenter tidak menumbuhkan pohon di pojok itu, jadi kartu tidak menutupi objek yang bisa diklik.
    private static final int HUD_BAWAH_ATAS = KontrakGamePresenter.HUD_BAWAH_Y + 4;
    private static final int KARTU_X = KontrakGamePresenter.HUD_BAWAH_X + 3;
    private static final int KARTU_LEBAR = 70; // genap: 2 × sprite papan_kartu (35 × 43)
    private static final int KARTU_JARAK = 90; // lebar + celah 20 px
    private static final int HUD_BAWAH_TINGGI = 86;
    private static final Rectangle PANEL_STATUS = new Rectangle(
            KARTU_X + JenisBantuan.values().length * KARTU_JARAK, HUD_BAWAH_ATAS, 344, HUD_BAWAH_TINGGI);

    /** Kotak kartu ke-i (urutan DataPermainan.getKartuBantuan = urutan JenisBantuan). */
    private static Rectangle kotakKartu(int i) {
        return new Rectangle(KARTU_X + i * KARTU_JARAK, HUD_BAWAH_ATAS, KARTU_LEBAR, HUD_BAWAH_TINGGI);
    }

    // Posisi mouse (koordinat peta) untuk lingkaran bidik. Ditulis mouseMoved, dibaca paintComponent, keduanya EDT.
    private int mouseX;
    private int mouseY;

    // Menu jeda (Esc). Ditulis tampilkanJeda (EDT maupun thread game saat mulai), dibaca EDT → volatile.
    // Menu digambar sendiri di paintComponent (bukan JButton), sama seperti kartu bantuan: satu panel, satu skala.
    private volatile boolean dijeda;
    private static final Rectangle KOTAK_JEDA = new Rectangle(460, 220, 360, 252); // 2 × sprite papan_jeda (180 × 126)
    private static final BufferedImage PAPAN_JEDA = muatGambar("papan_jeda");
    private static final Rectangle TOMBOL_LANJUT = new Rectangle(500, 300, 280, 46);
    private static final Rectangle TOMBOL_KELUAR = new Rectangle(500, 362, 280, 46);
    // Warna kayu sama dengan bingkai tabel menu (PanelMenu), agar menu jeda segaya dengan menu awal.
    private static final Color WARNA_KAYU = new Color(0x7d6045);
    private static final Color WARNA_KAYU_TERANG = new Color(0xa08158);
    private static final Color WARNA_KAYU_GELAP = new Color(0x3e2a22);
    private static final Color WARNA_EMAS = new Color(0xf3d27a);

    // Layar Game Over (desain Dani): menggantikan dialog ringkasan + langsung ke menu. Digambar sendiri di
    // atas peta terakhir. Ditulis tampilkanRingkasan (thread game) dan dibaca EDT → volatile; selesai ditulis
    // PALING AKHIR, sehingga saat EDT melihat selesai = true, alasan & tersimpan yang ditulis sebelumnya ikut terlihat.
    private volatile String alasanAkhir;
    private volatile boolean tersimpanAkhir;
    private volatile boolean selesai;
    private volatile long waktuSelesaiNano;
    // Input diabaikan sebentar setelah layar muncul: pemain yang sedang rajin mengklik target (atau menahan Space)
    // tidak langsung terlempar ke menu sebelum sempat membaca hasilnya.
    private static final long JEDA_INPUT_SELESAI_NANO = 700_000_000L;
    // Tata letak mengikuti desain 1920×1080 Dani dibagi 1,5 (koordinat peta). Lebar 908 = tombol 454 px × 2.
    // Ukuran tiap panel = ukuran sprite papannya × 2, jadi dibulatkan ke bilangan genap.
    private static final Rectangle PANEL_JUDUL = new Rectangle(186, 95, 908, 112);
    private static final Rectangle PANEL_HASIL = new Rectangle(186, 227, 664, 300);
    private static final Rectangle PANEL_PANGKAT = new Rectangle(868, 227, 226, 300);
    // Papan kayu berpaku gaya hud_papan (Pixelwright), satu sprite per ukuran panel agar bingkai tidak ikut melar.
    private static final BufferedImage PAPAN_JUDUL = muatGambar("papan_judul");
    private static final BufferedImage PAPAN_HASIL = muatGambar("papan_hasil");
    private static final BufferedImage PAPAN_PANGKAT = muatGambar("papan_pangkat");
    private static final BufferedImage TOMBOL_MENU = muatGambar("tombol_menu_utama");
    private static final BufferedImage TOMBOL_MENU_HOVER = muatGambar("tombol_menu_utama_hover");
    private static final Rectangle TOMBOL_MENU_UTAMA = new Rectangle(186, 548, 908, 68);

    /**
     * Membuat Presenter game (View yang membuat Presenter, seperti contoh MVP dosen), lalu memasang input:
     * klik kiri & gerak mouse (koordinat layar diubah ke koordinat peta) serta tombol Space, Esc, dan tombol kartu.
     */
    public PanelGame(JendelaUtama jendela, PemutarSuara pemutar) {
        this.jendela = jendela;
        this.pemutar = pemutar;
        this.presenter = new GamePresenterImpl(this);
        setPreferredSize(new Dimension(KontrakGamePresenter.LEBAR_PETA, KontrakGamePresenter.TINGGI_PETA));

        // mousePressed, bukan mouseClicked: mouseClicked tidak terpicu jika kursor bergeser sedikit saat diklik.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    // Panel bisa lebih besar/kecil dari peta; ubah koordinat layar ke koordinat peta.
                    double skala = skala();
                    int x = (int) (e.getX() / skala);
                    int y = (int) (e.getY() / skala);
                    if (selesai) {
                        // Permainan sudah berhenti: hanya tombol "kembali ke menu" yang berefek.
                        if (TOMBOL_MENU_UTAMA.contains(x, y)) {
                            kembaliKeMenu();
                        }
                        return;
                    }
                    if (dijeda) {
                        // Saat jeda hanya tombol menu jeda yang bisa diklik; klik = tombol keyboard yang sama.
                        if (TOMBOL_LANJUT.contains(x, y)) {
                            presenter.tombolDitekan(KontrakGamePresenter.TOMBOL_JEDA);
                        } else if (TOMBOL_KELUAR.contains(x, y)) {
                            presenter.tombolDitekan(' ');
                        }
                        return;
                    }
                    DataPermainan d = data;
                    if (d != null) {
                        List<KartuBantuan> kartu = d.getKartuBantuan();
                        for (int i = 0; i < kartu.size(); i++) {
                            if (kotakKartu(i).contains(x, y)) {
                                presenter.tombolDitekan(kartu.get(i).getJenis().getTombol()); // klik kartu = tombolnya
                                return;
                            }
                        }
                    }
                    klikX = x;
                    klikY = y;
                    waktuKlikNano = System.nanoTime();
                    presenter.mouseDiklik(klikX, klikY);
                }
            }
        });
        // MouseAdapter juga MouseMotionListener; hanya mouseMoved yang dipakai (lingkaran bidik mengikuti kursor).
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                double skala = skala();
                mouseX = (int) (e.getX() / skala);
                mouseY = (int) (e.getY() / skala);
                if (selesai) {
                    repaint(); // loop game sudah berhenti, jadi sorotan tombol perlu repaint sendiri
                }
            }
        });

        // Key Bindings WHEN_IN_FOCUSED_WINDOW: tetap jalan walau fokus keyboard tidak di panel ini
        // (KeyListener hanya menerima event saat panel memegang fokus).
        ikatTombol("SPACE", ' ');
        ikatTombol("ESCAPE", KontrakGamePresenter.TOMBOL_JEDA);
        for (JenisBantuan jenis : JenisBantuan.values()) {
            // KeyStroke memakai nama tombol huruf kapital ("H", "P"); presenter menerima huruf kecil.
            ikatTombol(String.valueOf(Character.toUpperCase(jenis.getTombol())), jenis.getTombol());
        }
    }

    /** Tombol keyboard → presenter.tombolDitekan(karakter). */
    private void ikatTombol(String namaTombol, char karakter) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(namaTombol), namaTombol);
        getActionMap().put(namaTombol, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!selesai) {
                    presenter.tombolDitekan(karakter);
                } else if (karakter == ' ') {
                    kembaliKeMenu(); // di layar Game Over, Space = tombol "kembali ke menu"; tombol lain diabaikan
                }
            }
        });
    }

    /** Panel selalu 16:9 (diatur JendelaUtama), jadi satu skala berlaku untuk x dan y. */
    private double skala() {
        return (double) getWidth() / KontrakGamePresenter.LEBAR_PETA;
    }

    /**
     * Membaca assets/images/<nama>.png. Path relatif terhadap folder tempat perintah `java` dijalankan (folder TMD).
     * File hilang → pesan di konsol dan null; gambarSprite melewati null, jadi game tetap jalan tanpa sprite itu.
     * Package-private (tanpa private) agar PanelMenu memakai pemuat yang sama, tidak menulis ulang.
     */
    static BufferedImage muatGambar(String nama) {
        File file = new File("assets/images/" + nama + ".png");
        try {
            return ImageIO.read(file);
        } catch (IOException e) {
            System.err.println("Sprite gagal dibaca: " + file.getPath() + " (" + e.getMessage() + ")");
            return null;
        }
    }

    /** <awalan>0.png … <awalan>(jumlah-1).png, mis. api_0 … api_5. */
    static BufferedImage[] muatFrame(String awalan, int jumlah) {
        BufferedImage[] frame = new BufferedImage[jumlah];
        for (int i = 0; i < jumlah; i++) {
            frame[i] = muatGambar(awalan + i);
        }
        return frame;
    }

    /**
     * Salinan tiap frame yang semua piksel tak transparannya diganti merah. AlphaComposite.SrcAtop mengisi warna
     * hanya di atas piksel yang sudah ada, jadi bentuk (alpha) sprite tetap dan latar transparan tetap transparan.
     */
    private static BufferedImage[] siluetMerah(BufferedImage[] frame) {
        BufferedImage[] hasil = new BufferedImage[frame.length];
        for (int i = 0; i < frame.length; i++) {
            if (frame[i] == null) {
                continue; // sprite gagal dibaca → tanpa kilatan, sama seperti gambarSprite melewati null
            }
            hasil[i] = new BufferedImage(frame[i].getWidth(), frame[i].getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = hasil[i].createGraphics();
            g.drawImage(frame[i], 0, 0, null);
            g.setComposite(AlphaComposite.SrcAtop);
            g.setColor(WARNA_BAHAYA);
            g.fillRect(0, 0, frame[i].getWidth(), frame[i].getHeight());
            g.dispose();
        }
        return hasil;
    }

    /** <nama>.png (diam) + <nama>_jalan1.png + <nama>_jalan2.png. */
    static BufferedImage[] muatAnimasiJalan(String nama) {
        return new BufferedImage[] {muatGambar(nama), muatGambar(nama + "_jalan1"), muatGambar(nama + "_jalan2")};
    }

    /**
     * Menggambar gambar latar opaque ke kotak (x, y, lebar, tinggi) dalam koordinat g2 saat ini, lewat cache yang
     * sudah diperbesar ke ukuran piksel layar. Optimasi: memperbesar latar 640×368 ke layar penuh tiap frame
     * memakan ±70% waktu paintComponent (uji render offscreen 1920×1080: 3,6 dari 5,1 ms). Dengan cache, pembesaran
     * hanya terjadi sekali tiap ukuran panel berubah; tiap frame cukup menyalin piksel 1:1 (tanpa skala).
     * Skala layar Windows (mis. 125%) ikut dihitung dari transform g2, jadi cache tepat seukuran piksel layar.
     * Package-private: dipakai juga PanelMenu.
     *
     * @param cache cache dari pemanggilan sebelumnya (boleh null)
     * @return cache yang dipakai: sama jika ukurannya masih cocok, baru jika ukuran berubah; simpan untuk frame berikutnya
     */
    static BufferedImage gambarLatarTerskala(Graphics2D g2, BufferedImage img, BufferedImage cache,
            int x, int y, int lebar, int tinggi) {
        AffineTransform awal = g2.getTransform();
        // Ukuran kotak tujuan dalam piksel layar = ukuran di koordinat g2 × skala transform-nya.
        int lebarPiksel = (int) Math.ceil(lebar * awal.getScaleX());
        int tinggiPiksel = (int) Math.ceil(tinggi * awal.getScaleY());
        if (lebarPiksel <= 0 || tinggiPiksel <= 0) {
            return cache; // panel belum punya ukuran (belum tampil): tidak ada yang perlu digambar
        }
        if (cache == null || cache.getWidth() != lebarPiksel || cache.getHeight() != tinggiPiksel) {
            // TYPE_INT_RGB (tanpa alpha): kedua latar opaque, dan menyalin gambar opaque adalah jalur tercepat Java2D.
            cache = new BufferedImage(lebarPiksel, tinggiPiksel, BufferedImage.TYPE_INT_RGB);
            Graphics2D gc = cache.createGraphics();
            // Nearest neighbor: piksel pixel art diperbesar jadi kotak tajam, tidak dihaluskan jadi buram.
            gc.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            gc.drawImage(img, 0, 0, lebarPiksel, tinggiPiksel, null);
            gc.dispose();
        }
        // Titik (x, y) diubah ke piksel layar, lalu transform diganti translasi murni agar cache disalin tanpa skala.
        double kiri = awal.getTranslateX() + x * awal.getScaleX();
        double atas = awal.getTranslateY() + y * awal.getScaleY();
        g2.setTransform(AffineTransform.getTranslateInstance(Math.round(kiri), Math.round(atas)));
        g2.drawImage(cache, 0, 0, null);
        g2.setTransform(awal); // dipulihkan: gambar berikutnya kembali memakai skala semula
        return cache;
    }

    /**
     * Sprite diperbesar SKALA kali, titik tengah gambar tepat di (x, y). drawImage versi 10 argumen menyalin kotak
     * sumber (0,0)-(lebar asli) ke kotak tujuan yang SKALA kali lebih besar. cermin = dibalik horizontal: kotak tujuan
     * ditulis kanan → kiri (x + w/2 lalu x − w/2), jadi Java2D membalik gambarnya.
     */
    private void gambarSprite(Graphics2D g2, BufferedImage img, int x, int y, boolean cermin) {
        if (img == null) {
            return;
        }
        int w = img.getWidth() * SKALA;
        int h = img.getHeight() * SKALA;
        int kiri = x - w / 2;
        int kanan = x + w / 2;
        g2.drawImage(img, cermin ? kanan : kiri, y - h / 2, cermin ? kiri : kanan, y + h / 2,
                0, 0, img.getWidth(), img.getHeight(), null);
    }

    /**
     * Unit yang bisa berjalan: frame langkah dipilih dari jarak tempuhnya. Arah hadap: ke sasaran jika ada
     * (agar selang/pelontar mengarah ke yang diserang), selain itu ke arah gerak terakhir. Sprite aslinya menghadap kanan.
     */
    private void gambarUnit(Graphics2D g2, Unit u, BufferedImage[] animasi, ObjekGame sasaran, int x, int y) {
        int langkah = (int) (u.getJarakTempuh() / PIKSEL_PER_LANGKAH) % URUTAN_LANGKAH.length;
        boolean hadapKiri = sasaran != null ? sasaran.getX() < u.getX() : u.isMenghadapKiri();
        gambarSprite(g2, animasi[URUTAN_LANGKAH[langkah]], x, y, hadapKiri);
    }

    /** Dipanggil JendelaUtama saat kartu game ditampilkan. */
    public void mulai(String username) {
        salinanObjek = new ArrayList<>(); // jangan sempat menggambar sisa permainan sebelumnya
        data = null;
        selesai = false;
        presenter.mulai(username);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Salinan Graphics agar scale tidak terbawa ke komponen lain yang memakai g yang sama.
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Saat panel diskalakan, piksel sprite diperbesar apa adanya (kotak tajam), tidak dihaluskan jadi buram.
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double skala = skala();
        g2.scale(skala, skala); // sejak sini semua koordinat memakai ukuran peta 1280 × 720

        if (LATAR != null) {
            // Lewat cache yang sudah diperbesar (lihat gambarLatarTerskala). Latar menutup seluruh panel, jadi
            // fillRect warna polos tidak perlu lagi: menghemat satu isian layar penuh tiap frame.
            latarTerskala = gambarLatarTerskala(g2, LATAR, latarTerskala, 0, 0,
                    LATAR.getWidth() * SKALA, LATAR.getHeight() * SKALA);
        } else {
            // Warna polos sebagai cadangan bila latar_peta.png gagal dibaca (LATAR null).
            g2.setColor(WARNA_TANAH);
            g2.fillRect(0, 0, KontrakGamePresenter.LEBAR_PETA, KontrakGamePresenter.TINGGI_PETA);
        }

        // Dibaca sekali ke variabel lokal: thread game bisa mengganti referensinya kapan saja.
        List<ObjekGame> objek = salinanObjek;
        DataPermainan d = data;

        // Urutan list dari Presenter sudah urutan gambar (belakang → depan).
        Bunker bunkerWarrior = null; // diingat untuk peringatan serangan (bingkai merah & HUD)
        for (ObjekGame o : objek) {
            gambarObjek(g2, o);
            if (o instanceof Bunker b && milikWarrior(b)) {
                bunkerWarrior = b;
            }
        }
        if (selesai && d != null) {
            // Peta terakhir tetap tampil di belakang; HUD, penanda, dan menu jeda tidak digambar lagi.
            gambarLayarSelesai(g2, d);
            g2.dispose();
            return;
        }
        // Di atas semua objek agar penanda tidak tertutup pohon/unit, tapi di bawah HUD.
        gambarPenandaTarget(g2, objek);
        gambarRiakKlik(g2);
        if (bunkerWarrior != null && bunkerWarrior.sedangDiserang()) {
            gambarBingkaiBahaya(g2, bunkerWarrior);
        }
        if (d != null) {
            KartuBantuan membidik = d.getKartuMembidik();
            if (membidik != null) {
                gambarBidikan(g2, membidik.getBantuan());
            }
            gambarHud(g2, d, bunkerWarrior, objek);
            List<KartuBantuan> kartu = d.getKartuBantuan();
            for (int i = 0; i < kartu.size(); i++) {
                gambarKartuBantuan(g2, kartu.get(i), kotakKartu(i));
            }
        }
        if (dijeda) {
            gambarMenuJeda(g2); // paling akhir: menutupi peta, HUD, dan kartu
        }
        g2.dispose();
    }

    /**
     * Layar Game Over: judul + alasan berhenti, rincian hasil sesi (kiri), pangkat sesudah sesi (kanan), dan tombol
     * kembali ke menu. Panel memakai gambarPanel & font piksel yang sama dengan HUD agar segaya.
     */
    private void gambarLayarSelesai(Graphics2D g2, DataPermainan d) {
        // Peta terakhir digelapkan (hitam semi-transparan, sama dengan menu jeda) agar perhatian ke panel hasil.
        g2.setColor(WARNA_GELAP_LAYAR);
        g2.fillRect(0, 0, KontrakGamePresenter.LEBAR_PETA, KontrakGamePresenter.TINGGI_PETA);

        // Judul: bendera di kedua sisi (kiri dicerminkan) seperti panel WAVE di HUD.
        Rectangle j = PANEL_JUDUL;
        gambarPapan(g2, PAPAN_JUDUL, j);
        int tengah = j.x + j.width / 2;
        gambarIkon(g2, IKON_WAVE, tengah - 300, j.y + 15, -3);
        gambarIkon(g2, IKON_WAVE, tengah + 270, j.y + 15, 3);
        g2.setFont(FONT_PIKSEL_44);
        g2.setColor(HUD_KUNING);
        gambarTeksTengah(g2, "GAME OVER", tengah, j.y + 45);
        g2.setFont(FONT_PIKSEL_22);
        g2.setColor(Color.WHITE);
        String alasan = alasanAkhir;
        gambarTeksTengah(g2, alasan != null ? alasan.toUpperCase() : "PERMAINAN DIHENTIKAN", tengah, j.y + 84);

        // Rincian hasil: label putih di kiri, ikon, angka rata kanan. Total = achievement di database sesudah sesi ini.
        Rectangle h = PANEL_HASIL;
        gambarPapan(g2, PAPAN_HASIL, h);
        g2.setFont(FONT_PIKSEL_30);
        int sesi = d.hitungAchievement();
        gambarBarisHasil(g2, h, IKON_WAVE, "WAVE DICAPAI", String.valueOf(d.getNomorWave()), h.y + 43, Color.WHITE);
        gambarBarisHasil(g2, h, IKON_DESTROYER, "DESTROYER MUSNAH", String.valueOf(d.getJumlahDestroyer()),
                h.y + 85, Color.WHITE);
        gambarBarisHasil(g2, h, IKON_FIRE, "API DIPADAMKAN", String.valueOf(d.getJumlahFire()), h.y + 127, Color.WHITE);
        gambarBarisHasil(g2, h, IKON_ACHIEVEMENT, "ACHIEVEMENT SESI", String.valueOf(sesi), h.y + 169, Color.WHITE);
        // DB gagal → nilai sesi tidak tercatat: total & pangkat tetap nilai lama, pemain diberi tahu dengan teks merah.
        boolean tersimpan = tersimpanAkhir;
        int total = d.getAchievementTotal() + (tersimpan ? sesi : 0);
        gambarBarisHasil(g2, h, -1, "TOTAL ACHIEVEMENT", tersimpan ? String.valueOf(total) : "GAGAL DISIMPAN",
                h.y + 262, tersimpan ? Color.WHITE : WARNA_BAHAYA);

        // Pangkat sesudah sesi. Judul berganti jika pangkat naik (bonusnya berlaku di permainan berikutnya).
        Rectangle p = PANEL_PANGKAT;
        gambarPapan(g2, PAPAN_PANGKAT, p);
        int tp = p.x + p.width / 2;
        Pangkat sekarang = Pangkat.dari(total);
        g2.setColor(HUD_KUNING);
        String judul = sekarang != d.getPangkat() ? "NAIK PANGKAT!" : "PANGKAT";
        g2.setFont(fontMuat(g2, judul, 30f, p.width - 36));
        gambarTeksTengah(g2, judul, tp, p.y + 40);
        // Cahaya jingga di belakang simbol: gradasi radial dari jingga semi-transparan ke transparan.
        int cy = p.y + 126;
        g2.setPaint(new RadialGradientPaint(tp, cy, 80, new float[] {0f, 1f},
                new Color[] {new Color(243, 154, 58, 120), new Color(243, 154, 58, 0)}));
        g2.fillOval(tp - 80, cy - 80, 160, 160);
        int ukuran = UKURAN_SIMBOL_PANGKAT * 7; // 112 px
        if (SIMBOL_PANGKAT != null) {
            int sx = sekarang.ordinal() * UKURAN_SIMBOL_PANGKAT;
            g2.drawImage(SIMBOL_PANGKAT, tp - ukuran / 2, cy - ukuran / 2, tp + ukuran / 2, cy + ukuran / 2,
                    sx, 0, sx + UKURAN_SIMBOL_PANGKAT, UKURAN_SIMBOL_PANGKAT, null);
        } else {
            gambarIkon(g2, IKON_PANGKAT, tp - 50, cy - 50, 10);
        }
        String nama = namaEnum(sekarang).toUpperCase();
        g2.setColor(Color.WHITE);
        g2.setFont(fontMuat(g2, nama, 30f, p.width - 36));
        gambarTeksTengah(g2, nama, tp, p.y + 232);
        Pangkat berikut = sekarang.berikutnya();
        String progres = berikut == null ? "MAKS" : total + "/" + berikut.getSyaratAchievement();
        double isi = berikut == null ? 1 : total / (double) berikut.getSyaratAchievement();
        gambarBarHud(g2, p.x + 20, p.y + 244, p.width - 40, isi, WARNA_EMAS);
        g2.setColor(WARNA_EMAS);
        g2.setFont(FONT_PIKSEL_18);
        gambarTeksTengah(g2, progres, tp, p.y + 274);

        // Tombol sprite 454×34 digambar 2×; versi hover saat kursor di atasnya. File hilang → panel polos + teks.
        Rectangle t = TOMBOL_MENU_UTAMA;
        BufferedImage tombol = t.contains(mouseX, mouseY) ? TOMBOL_MENU_HOVER : TOMBOL_MENU;
        if (tombol != null) {
            g2.drawImage(tombol, t.x, t.y, t.width, t.height, null);
        } else {
            gambarPanel(g2, t, HUD_BINGKAI);
            g2.setColor(Color.WHITE);
            g2.setFont(FONT_PIKSEL_30);
            gambarTeksTengah(g2, "KEMBALI KE MENU", tp, t.y + 45);
        }
    }

    /** Sprite papan diregangkan ke kotak k (ukurannya tepat 2× sprite). File hilang → panel HUD polos. */
    private void gambarPapan(Graphics2D g2, BufferedImage papan, Rectangle k) {
        if (papan != null) {
            g2.drawImage(papan, k.x, k.y, k.width, k.height, null);
        } else {
            gambarPanel(g2, k, HUD_BINGKAI);
        }
    }

    /** Satu baris panel hasil; ikon < 0 = tanpa ikon. y = garis dasar teks. */
    private void gambarBarisHasil(Graphics2D g2, Rectangle panel, int ikon, String label, String nilai, int y,
            Color warnaNilai) {
        g2.setColor(Color.WHITE);
        g2.drawString(label, panel.x + 32, y);
        if (ikon >= 0) {
            gambarIkon(g2, ikon, panel.x + 491, y - 26, 3);
        }
        g2.setColor(warnaNilai);
        g2.drawString(nilai, panel.x + panel.width - 26 - g2.getFontMetrics().stringWidth(nilai), y);
    }

    /** Font piksel sebesar ukuran, diperkecil 2 pt sekali sampai teks muat di lebarMaks (nama pangkat panjang). */
    private static Font fontMuat(Graphics2D g2, String teks, float ukuran, int lebarMaks) {
        Font f = FONT_PIKSEL.deriveFont(ukuran);
        while (ukuran > 10 && g2.getFontMetrics(f).stringWidth(teks) > lebarMaks) {
            ukuran -= 2;
            f = FONT_PIKSEL.deriveFont(ukuran);
        }
        return f;
    }

    /** Layar digelapkan + papan kayu berisi judul dan dua tombol; tombol di bawah kursor disorot. */
    private void gambarMenuJeda(Graphics2D g2) {
        g2.setColor(WARNA_GELAP_LAYAR);
        g2.fillRect(0, 0, KontrakGamePresenter.LEBAR_PETA, KontrakGamePresenter.TINGGI_PETA);

        Rectangle k = KOTAK_JEDA;
        gambarPapan(g2, PAPAN_JEDA, k);

        g2.setFont(FONT_HUD_40);
        g2.setColor(WARNA_EMAS);
        gambarTeksTengah(g2, "JEDA", k.x + k.width / 2, k.y + 55);

        gambarTombolJeda(g2, TOMBOL_LANJUT, "Lanjutkan  (Esc)");
        gambarTombolJeda(g2, TOMBOL_KELUAR, "Kembali ke menu  (Space)");

        g2.setFont(FONT_HUD_14);
        g2.setColor(WARNA_KAYU_TERANG); // isi papan gelap: teks kayu terang agar terbaca
        gambarTeksTengah(g2, "Hasil sesi tetap disimpan ke database", k.x + k.width / 2, k.y + k.height - 18);
    }

    /** Satu tombol menu jeda: kotak kayu berbingkai gelap; lebih terang dan teks putih saat kursor di atasnya. */
    private void gambarTombolJeda(Graphics2D g2, Rectangle t, String teks) {
        boolean disorot = t.contains(mouseX, mouseY);
        g2.setColor(WARNA_KAYU_GELAP);
        g2.fillRect(t.x, t.y, t.width, t.height);
        g2.setColor(disorot ? WARNA_KAYU_TERANG : WARNA_KAYU);
        g2.fillRect(t.x + 3, t.y + 3, t.width - 6, t.height - 6);
        g2.setFont(FONT_HUD_20);
        g2.setColor(disorot ? Color.WHITE : WARNA_EMAS);
        gambarTeksTengah(g2, teks, t.x + t.width / 2, t.y + t.height / 2 + 7);
    }

    /** Teks rata tengah horizontal di x; y = garis dasar (baseline). */
    private static void gambarTeksTengah(Graphics2D g2, String teks, int x, int y) {
        g2.drawString(teks, x - g2.getFontMetrics().stringWidth(teks) / 2, y);
    }

    /**
     * Satu objek peta. Jenisnya dibedakan dengan instanceof + pattern matching di sini (bukan method gambar di entity),
     * agar Model tetap bebas dari Swing. Urutan cabang tidak penting karena kelas-kelasnya tidak saling mewarisi.
     */
    private void gambarObjek(Graphics2D g2, ObjekGame o) {
        int x = (int) o.getX();
        int y = (int) o.getY();
        int r = (int) o.getRadius();   // radius asli: patokan bunker (badan bangunan di sprite seukuran hitbox)
        int rt = r * SKALA;            // jari-jari tampil objek bersprite: patokan bar HP dan lingkaran penanda

        if (o instanceof Bunker b) {
            boolean milikWarrior = milikWarrior(b);
            // Sprite 64×64 digambar SKALA (2)× = 128 px. Badan bangunan (±100 px) mengisi hitbox radius 50;
            // sisanya cerobong/turbin di atas dan bayangan di bawah, hanya hiasan.
            BufferedImage[] animasi = milikWarrior ? BUNKER_WARRIOR : BUNKER_DESTROYER;
            int nomorFrame = (int) (System.currentTimeMillis() / MS_PER_FRAME_BUNKER % animasi.length);
            BufferedImage gambar = animasi[nomorFrame];
            gambarSprite(g2, gambar, x, y, false);
            // Hit flash: siluet merah di atas sprite, memudar dari 70% ke 0 dalam LAMA_KILAT detik setelah tiap tembakan.
            if (milikWarrior && b.getWaktuSejakDiserang() < LAMA_KILAT) {
                float alpha = (float) (0.7 * (1 - b.getWaktuSejakDiserang() / LAMA_KILAT));
                Graphics2D gk = (Graphics2D) g2.create(); // salinan: composite tidak terbawa ke objek berikutnya
                gk.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                gambarSprite(gk, BUNKER_WARRIOR_KILAT[nomorFrame], x, y, false);
                gk.dispose();
            }
            // Label nama & bar HP di atas sprite dihapus: HP bunker sudah tampil di panel BUNKER HUD bawah.
        } else if (o instanceof Pohon p) {
            BufferedImage gambar = switch (p.getStatus()) {
                case SEHAT -> POHON_SEHAT;
                case TERBAKAR -> POHON_TERBAKAR;
                case HANGUS -> POHON_HANGUS;
                case TUNAS -> POHON_TUNAS;
            };
            // +5: tengah tajuk ada ±5 piksel sprite di atas tengah gambar 32×32 (bawahnya batang),
            // jadi tajuk tepat di titik pohon.
            gambarSprite(g2, gambar, x, y + 5 * SKALA, false);
            if (p.getStatus() == StatusPohon.HANGUS && p.getAirTerkumpul() > 0) {
                // Bar biru = progres siram; baru muncul setelah siraman pertama agar peta tidak ramai bar kosong.
                g2.setColor(Color.DARK_GRAY);
                g2.fillRect(x - rt, y - rt - 7, rt * 2, 6);
                g2.setColor(WARNA_AIR);
                g2.fillRect(x - rt, y - rt - 7, rt * 2 * p.getAirTerkumpul() / Pohon.KEBUTUHAN_SIRAM, 6);
            }
        } else if (o instanceof Api) {
            // Frame dipilih dari jam: tiap 100 ms maju satu. (x + y) menggeser fase tiap api
            // agar api-api di peta tidak berkedip serempak.
            long langkah = System.currentTimeMillis() / MS_PER_FRAME_API + x + y;
            // −6 piksel sprite: nyala sedikit di atas tajuk pohon.
            gambarSprite(g2, API[(int) (langkah % API.length)], x, y - 6 * SKALA, false);
        } else if (o instanceof Destroyer d) {
            // Spesial selalu penembak, jadi dicek lebih dulu.
            BufferedImage[] animasi = d.isSpesial() ? SPESIAL : d instanceof DestroyerPenembak ? PENEMBAK : PENYEMBUR;
            ObjekGame sasaran = d.getSasaranAktif(); // dibaca sekali: thread game bisa mengubahnya di tengah frame
            if (d instanceof DestroyerJarakDekat && sasaran != null) {
                gambarSemburan(g2, d, sasaran); // digambar dulu agar badan destroyer tetap di atasnya
            }
            if (d.getStatus() == StatusDestroyer.LUMPUH) {
                // Lumpuh = diam, satu gambar versi pudar & basah; tetap menghadap arah terakhirnya.
                BufferedImage lumpuh = animasi == SPESIAL ? SPESIAL_LUMPUH
                        : animasi == PENEMBAK ? PENEMBAK_LUMPUH : PENYEMBUR_LUMPUH;
                gambarSprite(g2, lumpuh, x, y, d.isMenghadapKiri());
            } else {
                gambarUnit(g2, d, animasi, sasaran, x, y);
            }
            if (d.isKebal()) {
                gambarPerisaiKebal(g2, d, x, y, rt); // baru keluar bunker, belum bisa disemprot/diklik
            }
            if (d.getStatus() != StatusDestroyer.LUMPUH) {
                gambarBarHp(g2, x - rt, y - rt - 7, rt * 2, d.getHp(), d.getHpMaks());
            }
        } else if (o instanceof EcoWarrior w) {
            gambarWarrior(g2, w, x, y, rt);
        } else if (o instanceof Tembakan t) {
            if (!t.isDariDestroyer() && t.getTarget() instanceof Bunker) {
                // Perbaikan Penjaga Hutan: tanda "+" hijau, beda dari air agar tidak dikira menyiram bunker.
                // shortcut: geometris, ganti sprite Pixelwright bila sempat.
                g2.setColor(WARNA_PERBAIKAN);
                g2.fillRect(x - 6, y - 2, 12, 4);
                g2.fillRect(x - 2, y - 6, 4, 12);
                return;
            }
            // Bola api (destroyer) / butiran air (Penjaga Hutan): partikel terbesar, warna jelas beda pihak.
            BufferedImage[] partikel = t.isDariDestroyer() ? PARTIKEL_API : PARTIKEL_AIR;
            gambarSprite(g2, partikel[partikel.length - 1], x, y, false);
        } else if (o instanceof BantuanUdara b) {
            gambarBantuan(g2, b, x, y, rt);
        }
    }

    // Emas pucat: bukan biru (pihak warrior / crosshair Pemadam) dan bukan merah (peringatan bahaya).
    private static final Color WARNA_KEBAL = new Color(255, 225, 140);
    // Lapisan perisai = WARNA_KEBAL dengan alpha berbeda. Dibuat sekali di sini, bukan tiap frame per destroyer kebal.
    private static final int RGB_KEBAL = WARNA_KEBAL.getRGB() & 0xFFFFFF; // RGB tanpa alpha
    private static final Color[] WARNA_GRADASI_KEBAL = {             // isi: bening di tengah → alpha 0x60 di tepi
        new Color(RGB_KEBAL, true), new Color(0x60 << 24 | RGB_KEBAL, true)};
    private static final Color WARNA_SEGI_ENAM_KEBAL = new Color(0x70 << 24 | RGB_KEBAL, true);
    private static final Color WARNA_TEPI_KEBAL = new Color(0xD0 << 24 | RGB_KEBAL, true);

    /**
     * Perisai kebal spawn: gelembung energi di atas sprite destroyer selama Destroyer.isKebal().
     * Lapisan (belakang → depan): isi gradasi radial (bening di tengah agar sprite tetap terlihat, pekat di tepi),
     * segi enam tipis berputar pelan (kesan medan energi), tepi gelembung, kilau putih yang mengitari tepi,
     * dan busur sisa waktu di luar gelembung yang menyusut searah jarum jam dari atas.
     * Animasi dari fraksi sisa kebal (Model) dan jam: muncul membesar 60% → 100% di ±7% awal,
     * berkedip di 25% akhir sebagai tanda destroyer segera bisa diklik.
     */
    private void gambarPerisaiKebal(Graphics2D g2, Destroyer d, int x, int y, int rt) {
        double f = d.getFraksiKebal(); // 1 = baru keluar → 0 = habis
        long ms = System.currentTimeMillis();
        if (f < 0.25 && ms / 90 % 2 == 0) {
            return; // fase "mati" kedipan, tiap 90 ms
        }
        double skalaMuncul = f > 0.93 ? 0.6 + 0.4 * (1 - f) / 0.07 : 1;
        int r = (int) ((rt + 6) * skalaMuncul);

        Graphics2D gp = (Graphics2D) g2.create(); // salinan: paint & stroke tidak terbawa ke objek berikutnya
        gp.setPaint(new RadialGradientPaint(x, y, r, new float[] {0.55f, 1f},
                WARNA_GRADASI_KEBAL));
        gp.fillOval(x - r, y - r, r * 2, r * 2);

        Path2D segiEnam = new Path2D.Double();
        double putar = Math.toRadians(ms / 20 % 360);
        for (int i = 0; i < 6; i++) {
            double sudut = putar + i * Math.PI / 3;
            double px = x + (r - 2) * Math.cos(sudut);
            double py = y + (r - 2) * Math.sin(sudut);
            if (i == 0) {
                segiEnam.moveTo(px, py);
            } else {
                segiEnam.lineTo(px, py);
            }
        }
        segiEnam.closePath();
        gp.setStroke(GARIS_1);
        gp.setColor(WARNA_SEGI_ENAM_KEBAL);
        gp.draw(segiEnam);

        gp.setStroke(GARIS_2);
        gp.setColor(WARNA_TEPI_KEBAL);
        gp.drawOval(x - r, y - r, r * 2, r * 2);

        gp.setStroke(GARIS_BULAT_3);
        gp.setColor(WARNA_KILAU);
        gp.draw(new Arc2D.Double(x - r + 3, y - r + 3, (r - 3) * 2, (r - 3) * 2, ms / 4 % 360, 40, Arc2D.OPEN));

        int rw = r + 4;
        gp.setStroke(GARIS_BULAT_2);
        gp.setColor(WARNA_KEBAL);
        gp.draw(new Arc2D.Double(x - rw, y - rw, rw * 2, rw * 2, 90, -360 * f, Arc2D.OPEN)); // negatif = searah jarum jam
        gp.dispose();
    }

    /**
     * Bantuan udara: bayangan di tanah = sedang terbang, lingkaran biru transparan = area siram selama menyiram,
     * lalu sprite (putih bergaris biru = pihak Eco Warrior, beda jelas dari api dan destroyer).
     */
    private void gambarBantuan(Graphics2D g2, BantuanUdara b, int x, int y, int rt) {
        if (b.sedangMenyiram()) {
            int rs = (int) b.getRadiusSiram();
            g2.setColor(WARNA_AREA_SIRAM);
            g2.fillOval(x - rs, y - rs, rs * 2, rs * 2);
        }
        g2.setColor(WARNA_BAYANGAN);
        g2.fillOval(x - rt + 12, y + rt / 2 + 14, rt * 2, rt / 2);

        long langkah = System.currentTimeMillis() / MS_PER_FRAME_BALING;
        if (b instanceof Pesawat p) {
            gambarPesawat(g2, p, PESAWAT[(int) (langkah % PESAWAT.length)], x, y);
            return;
        }
        // Helikopter hanya menghadap kiri/kanan (melayang di titik siram), jadi cukup dicerminkan seperti unit darat.
        gambarSprite(g2, HELIKOPTER[(int) (langkah % HELIKOPTER.length)], x, y, b.isMenghadapKiri());
    }

    /**
     * Sprite pesawat menghadap kanan lalu diputar searah terbang: g2.rotate memutar sistem koordinat di sekitar
     * (x, y), jadi gambarnya cukup satu arah. Transform disimpan dan dipulihkan agar objek berikutnya
     * tidak ikut terputar.
     */
    private void gambarPesawat(Graphics2D g2, Pesawat p, BufferedImage img, int x, int y) {
        AffineTransform awal = g2.getTransform();
        g2.rotate(Math.atan2(p.getArahY(), p.getArahX()), x, y);
        gambarSprite(g2, img, x, y, false);
        g2.setTransform(awal);
    }

    /**
     * Semburan api penyembur: aliran partikel api dari tepi badan yang tampak ke arah sasaran,
     * tidak lebih jauh dari jangkauan dan berhenti di tengah sasaran (mis. bunker yang besar).
     */
    private void gambarSemburan(Graphics2D g2, Destroyer d, ObjekGame sasaran) {
        double jarak = d.jarakKe(sasaran);
        double jangkauanPenuh = d.getRadius() + d.getJangkauanSerang() + sasaran.getRadius();
        gambarPancaran(g2, d, sasaran, Math.min(jarak, jangkauanPenuh), PARTIKEL_API);
    }

    /** Pancaran selang Pemadam: aliran partikel air sampai ke tengah sasaran. */
    private void gambarSelang(Graphics2D g2, EcoWarrior w, ObjekGame sasaran) {
        gambarPancaran(g2, w, sasaran, w.jarakKe(sasaran), PARTIKEL_AIR);
    }

    /**
     * Aliran partikel pixel dari tepi badan unit (radius × SKALA, tepi sprite) menuju sasaran sejauh `akhir` px dari
     * pusat unit. Partikel diletakkan tiap JARAK_PARTIKEL px; makin jauh dari moncong makin besar (indeks partikel naik),
     * seperti semprotan yang melebar. Titik mulai digeser 0 → JARAK_PARTIKEL mengikuti jam, jadi tiap frame partikel
     * tampak maju ke sasaran (animasi tanpa menyimpan posisi partikel: cukup dihitung dari waktu).
     */
    private void gambarPancaran(Graphics2D g2, Unit u, ObjekGame sasaran, double akhir, BufferedImage[] partikel) {
        double jarak = u.jarakKe(sasaran);
        double awal = u.getRadius() * SKALA;
        if (jarak == 0 || akhir <= awal) {
            return; // sasaran menempel di badan: tidak ada ruang untuk aliran
        }
        double ux = (sasaran.getX() - u.getX()) / jarak; // vektor arah satuan
        double uy = (sasaran.getY() - u.getY()) / jarak;
        double geser = (System.currentTimeMillis() % MS_ALIR) / (double) MS_ALIR * JARAK_PARTIKEL;

        for (double s = awal + geser; s <= akhir; s += JARAK_PARTIKEL) {
            // (s − awal) / (akhir − awal) = posisi relatif 0..1 sepanjang aliran → indeks ukuran partikel.
            int i = (int) ((s - awal) / (akhir - awal) * partikel.length);
            gambarSprite(g2, partikel[Math.min(i, partikel.length - 1)],
                    (int) (u.getX() + ux * s), (int) (u.getY() + uy * s), false);
        }
    }

    /** Tiap jenis warrior punya sprite sendiri (Pemadam: helm kuning, Penjaga Hutan: topi ranger), pihak warrior bernuansa biru. */
    private void gambarWarrior(Graphics2D g2, EcoWarrior w, int x, int y, int r) {
        // Garis tipis ke target: memperlihatkan hasil klik (warrior mana yang mengurus target mana).
        ObjekGame target = w.getTarget();
        if (target != null) {
            g2.setColor(WARNA_GARIS_TARGET);
            g2.drawLine(x, y, (int) target.getX(), (int) target.getY());
            // Pemadam memakai selang; butiran air Penjaga Hutan sudah tergambar sebagai Tembakan.
            if (!(w instanceof PenjagaHutan) && w.getStatus() == StatusWarrior.MENYERANG) {
                gambarSelang(g2, w, target);
            }
        }

        gambarUnit(g2, w, w instanceof PenjagaHutan ? PENJAGA_HUTAN : PEMADAM, target, x, y);
        gambarBarHp(g2, x - r, y - r - 7, r * 2, w.getHp(), w.getHpMaks());
    }

    /**
     * Feedback klik target (lock):
     * - crosshair di sekeliling setiap objek yang sedang menjadi target warrior, bentuk & warna sesuai jenis warrior
     *   yang memegangnya (gambarCrosshair), sehingga pemain tahu target mana dipegang Pemadam dan mana Penjaga Hutan;
     * - lencana "bebas/total" di pojok kanan atas crosshair: jumlah warrior jenis itu yang belum memegang target
     *   (masih bisa di-lock lewat klik) dari seluruh warrior jenis itu di peta, mis. 5 Penjaga Hutan, 1 di-lock → 4/5;
     * - lingkaran jangkauan tipis di sekitar warrior yang masih BERGERAK ke target, sehingga terlihat kapan
     *   target masuk jangkauan (EcoWarrior berpindah ke MENYERANG saat jarak pusat ke pusat ≤ jangkauan).
     * Semua dibaca dari getTarget()/getJangkauan(), jadi Presenter tidak perlu mengirim data tambahan.
     */
    private void gambarPenandaTarget(Graphics2D g2, List<ObjekGame> objek) {
        // Lintasan 1: hitung per jenis. Indeks 0 = Pemadam, 1 = Penjaga Hutan (sama dengan jenisKe).
        int[] total = new int[2];
        int[] bebas = new int[2];
        for (ObjekGame o : objek) {
            if (o instanceof EcoWarrior w) {
                total[jenisKe(w)]++;
                if (!memegangTarget(w)) {
                    bebas[jenisKe(w)]++;
                }
            }
        }

        // Lintasan 2: gambar. Bala bantuan (beberapa warrior sejenis pada satu target) cukup satu crosshair:
        // menggambar ulang di titik yang sama hanya menebalkan garis dan lencana.
        List<List<ObjekGame>> sudahDigambar = List.of(new ArrayList<>(), new ArrayList<>()); // per jenis
        for (ObjekGame o : objek) {
            if (!(o instanceof EcoWarrior w) || !memegangTarget(w)) {
                continue;
            }
            ObjekGame target = w.getTarget(); // bisa sudah null lagi (thread game), maka dicek ulang
            if (target == null) {
                continue;
            }

            if (w.getStatus() == StatusWarrior.BERGERAK) {
                int j = (int) w.getJangkauan();
                g2.setStroke(GARIS_2);
                g2.setColor(WARNA_JANGKAUAN);
                g2.drawOval((int) w.getX() - j, (int) w.getY() - j, j * 2, j * 2);
            }

            int jenis = jenisKe(w);
            if (sudahDigambar.get(jenis).contains(target)) {
                continue;
            }
            sudahDigambar.get(jenis).add(target);

            int tx = (int) target.getX();
            int ty = (int) target.getY();
            // Sedikit di luar badan target yang tampak. Bunker tidak diskalakan: badan bangunannya = radius asli.
            int rc = (int) target.getRadius() * (target instanceof Bunker ? 1 : SKALA) + 6;
            gambarCrosshair(g2, jenis, tx, ty, rc);
            gambarLencanaSisa(g2, jenis, tx + rc, ty - rc, bebas[jenis], total[jenis]);
        }
        g2.setStroke(GARIS_1);
    }

    // Warna crosshair per jenis: Pemadam biru air (kontras dengan api oranye yang biasa ia pegang),
    // Penjaga Hutan kuning (kontras dengan destroyer & rumput).
    private static final Color[] WARNA_CROSSHAIR = {WARNA_AIR, WARNA_PENANDA};
    private static final Color WARNA_GARIS_BAYANG = WARNA_GELAP_LAYAR;

    /** 0 = Pemadam, 1 = Penjaga Hutan: indeks untuk WARNA_CROSSHAIR dan hitungan lencana. */
    private static int jenisKe(EcoWarrior w) {
        return w instanceof PenjagaHutan ? 1 : 0;
    }

    /** Sama dengan syarat crosshair lama: target ada dan masih bisa ditarget (belum padam/lumpuh/selesai). */
    private static boolean memegangTarget(EcoWarrior w) {
        ObjekGame t = w.getTarget();
        return t != null && t.bisaDitarget();
    }

    /**
     * Pemadam: lingkaran terputus 4 busur yang berputar (±100°/detik) + 4 garis bidik menunjuk ke dalam.
     * Penjaga Hutan: 4 siku kotak (bracket) yang berdenyut keluar-masuk 3 px. Bentuk berbeda, bukan hanya warna,
     * agar tetap terbedakan walau warna sulit dilihat. Animasi dipilih dari jam seperti api & bunker.
     * Tiap bentuk digambar dua kali: garis gelap tebal dulu (bayangan), lalu garis berwarna, agar terbaca di atas
     * rumput terang maupun hutan gelap.
     */
    private void gambarCrosshair(Graphics2D g2, int jenis, int tx, int ty, int rc) {
        long ms = System.currentTimeMillis();
        Path2D bentuk = new Path2D.Double();
        if (jenis == 0) {
            double putar = ms / 10 % 360; // derajat
            for (int i = 0; i < 4; i++) {
                bentuk.append(new Arc2D.Double(tx - rc, ty - rc, rc * 2, rc * 2, putar + i * 90, 55, Arc2D.OPEN), false);
            }
            bentuk.append(new Line2D.Double(tx - rc - 6, ty, tx - rc + 5, ty), false); // kiri, kanan, atas, bawah
            bentuk.append(new Line2D.Double(tx + rc - 5, ty, tx + rc + 6, ty), false);
            bentuk.append(new Line2D.Double(tx, ty - rc - 6, tx, ty - rc + 5), false);
            bentuk.append(new Line2D.Double(tx, ty + rc - 5, tx, ty + rc + 6), false);
        } else {
            double s = rc + 3 * Math.sin(ms / 1000.0 * 2 * Math.PI * 1.5); // setengah sisi kotak, 1,5 denyut/detik
            double p = Math.max(6, s * 0.45);                                 // panjang kaki siku
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    double kx = tx + sx * s;
                    double ky = ty + sy * s;
                    bentuk.moveTo(kx - sx * p, ky); // kaki mendatar → sudut → kaki tegak
                    bentuk.lineTo(kx, ky);
                    bentuk.lineTo(kx, ky - sy * p);
                }
            }
        }
        g2.setStroke(GARIS_BULAT_4);
        g2.setColor(WARNA_GARIS_BAYANG);
        g2.draw(bentuk);
        g2.setStroke(GARIS_BULAT_2);
        g2.setColor(WARNA_CROSSHAIR[jenis]);
        g2.draw(bentuk);
    }

    /**
     * Lencana "bebas/total" yang sudut kiri bawahnya di (x, y) = pojok kanan atas crosshair. Ikon kecil di kiri teks
     * memakai bentuk crosshair jenisnya (lingkaran = Pemadam, kotak = Penjaga Hutan). Angka bebas merah saat 0:
     * klik target baru untuk jenis itu tidak akan berefek.
     */
    private void gambarLencanaSisa(Graphics2D g2, int jenis, int x, int y, int bebas, int total) {
        String teks = bebas + "/" + total;
        g2.setFont(FONT_HUD_12);
        int lebar = 18 + g2.getFontMetrics().stringWidth(teks);
        int tinggi = 16;
        int kiri = x - 2;
        int atas = y - tinggi + 2;

        g2.setStroke(GARIS_1);
        g2.setColor(WARNA_LATAR_LENCANA);
        g2.fillRoundRect(kiri, atas, lebar, tinggi, 8, 8);
        g2.setColor(WARNA_CROSSHAIR[jenis]);
        g2.drawRoundRect(kiri, atas, lebar, tinggi, 8, 8);
        if (jenis == 0) {
            g2.fillOval(kiri + 4, atas + 4, 8, 8);
        } else {
            g2.fillRect(kiri + 4, atas + 4, 8, 8);
        }
        g2.setColor(bebas == 0 ? WARNA_BAHAYA : Color.WHITE);
        g2.drawString(teks, kiri + 15, atas + 12);
    }

    /**
     * Riak putih yang membesar lalu memudar di titik klik, tampil untuk setiap klik. Jika klik mengenai api/destroyer,
     * crosshair gambarPenandaTarget ikut muncul; jika klik di area kosong (diabaikan Presenter) hanya riak ini,
     * jadi pemain bisa membedakan klik yang berhasil dan yang tidak.
     */
    private void gambarRiakKlik(Graphics2D g2) {
        if (waktuKlikNano < 0) {
            return;
        }
        double umur = (System.nanoTime() - waktuKlikNano) / 1e9; // detik sejak klik
        if (umur > DURASI_RIAK) {
            return;
        }
        double t = umur / DURASI_RIAK;     // 0 → 1 selama riak hidup
        int r = (int) (5 + t * 20);        // jari-jari 5 → 25 px
        int alpha = (int) (220 * (1 - t)); // makin pudar
        g2.setColor(new Color(255, 255, 255, alpha));
        g2.setStroke(GARIS_2);
        g2.drawOval(klikX - r, klikY - r, r * 2, r * 2);
        g2.setStroke(GARIS_1);
    }

    /** Peran bunker dibedakan dari posisinya: kiri = Destroyer, kanan = Eco Warrior. */
    private static boolean milikWarrior(Bunker b) {
        return b.getX() > KontrakGamePresenter.LEBAR_PETA / 2.0;
    }

    /**
     * Bingkai merah di tepi layar selama bunker diserang (damage vignette): tepi layar tertangkap penglihatan tepi
     * dari mana pun pemain sedang melihat. 6 garis bertumpuk, makin ke dalam makin transparan = gradasi murah.
     * Seluruh bingkai memudar menuju akhir LAMA_PERINGATAN, dan kembali penuh tiap ada tembakan baru.
     */
    private void gambarBingkaiBahaya(Graphics2D g2, Bunker b) {
        double sisa = 1 - b.getWaktuSejakDiserang() / Bunker.LAMA_PERINGATAN; // 1 = baru kena → 0 = habis
        int lebar = KontrakGamePresenter.LEBAR_PETA;
        int tinggi = KontrakGamePresenter.TINGGI_PETA;
        g2.setStroke(GARIS_4);
        for (int i = 0; i < 6; i++) {
            int alpha = (int) (160 * sisa * (1 - i / 6.0));
            g2.setColor(new Color(WARNA_BAHAYA.getRed(), WARNA_BAHAYA.getGreen(), WARNA_BAHAYA.getBlue(), alpha));
            int tepi = 2 + i * 4; // garis ke-i digeser 4 px ke dalam (setebal stroke) agar tidak bertumpuk
            g2.drawRect(tepi, tepi, lebar - 2 * tepi, tinggi - 2 * tepi);
        }
        g2.setStroke(GARIS_1);
    }

    /** Bar HP unit setinggi 6 px di atas sprite: abu-abu gelap = kosong, hijau = sisa HP sebanding hp / hpMaks. */
    private void gambarBarHp(Graphics2D g2, int x, int y, int lebar, int hp, int hpMaks) {
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(x, y, lebar, 6);
        g2.setColor(WARNA_HP);
        g2.fillRect(x, y, lebar * hp / hpMaks, 6);
    }

    /**
     * HUD (desain Dani). Kiri atas: wave, lalu destroyer & fire (syarat soal). Tengah atas: achievement sesi
     * dan pangkat + bar menuju pangkat berikutnya. Kanan bawah (setelah kartu bantuan): hutan, bunker, jumlah warrior.
     * bunkerWarrior null = belum ada objek dari Presenter (frame pertama); baris bunker dilewati.
     */
    private void gambarHud(Graphics2D g2, DataPermainan d, Bunker bunkerWarrior, List<ObjekGame> objek) {
        // Panel wave: bendera di kedua sisi (kiri dicerminkan agar menghadap ke luar), teks di tengah.
        Rectangle w = PANEL_WAVE;
        gambarPapan(g2, PAPAN_WAVE, w);
        gambarIkon(g2, IKON_WAVE, w.x + 16, w.y + 13, -3);
        gambarIkon(g2, IKON_WAVE, w.x + w.width - 46, w.y + 13, 3);
        g2.setColor(Color.WHITE);
        g2.setFont(FONT_PIKSEL_40);
        gambarTeksTengah(g2, "WAVE " + d.getNomorWave(), w.x + w.width / 2, w.y + 41);

        // Panel destroyer & fire: label kuning di kiri, angka putih rata kanan.
        Rectangle s = PANEL_STAT;
        gambarPapan(g2, PAPAN_STAT, s);
        g2.setFont(FONT_PIKSEL_20);
        gambarBarisStat(g2, IKON_DESTROYER, "DESTROYER MUSNAH", d.getJumlahDestroyer(), s, s.y + 30);
        gambarBarisStat(g2, IKON_FIRE, "API DIPADAMKAN", d.getJumlahFire(), s, s.y + 66);

        gambarPanelRank(g2, d);
        gambarPanelStatus(g2, d, bunkerWarrior, objek);
    }

    /** Achievement sesi (kiri) dan pangkat + bar progres menuju pangkat berikutnya (kanan). */
    private void gambarPanelRank(Graphics2D g2, DataPermainan d) {
        Rectangle k = PANEL_RANK;
        gambarPapan(g2, PAPAN_RANK, k);
        gambarIkon(g2, IKON_ACHIEVEMENT, k.x + 12, k.y + 13, 3);
        g2.setFont(FONT_PIKSEL_20);
        g2.setColor(WARNA_EMAS);
        g2.drawString("ACHIEVEMENT", k.x + 50, k.y + 25);
        g2.setColor(Color.WHITE);
        g2.drawString(String.valueOf(d.hitungAchievement()), k.x + 50, k.y + 45);

        // Progres = total database + achievement sesi ini (nilai yang tersimpan saat sesi berakhir). Nama & simbol
        // pangkat ikut naik di tengah sesi, tetapi bonusnya tetap dari d.getPangkat() (pangkat saat mulai, dipakai
        // Presenter di mulai()) → bonus pangkat baru baru berlaku di permainan berikutnya.
        int total = d.getAchievementTotal() + d.hitungAchievement();
        Pangkat sekarang = Pangkat.dari(total);
        Pangkat berikut = sekarang.berikutnya();
        String progres = berikut == null ? "MAKS" : total + "/" + berikut.getSyaratAchievement();
        double isi = berikut == null ? 1 : Math.min(1, total / (double) berikut.getSyaratAchievement());

        int xBar = k.x + 224;
        int lebarBar = k.x + k.width - 12 - xBar;
        if (SIMBOL_PANGKAT != null) {
            // Sel ke-ordinal dari strip, diperbesar 2× (32 px) di kotak yang sama dengan medali lama (30 px).
            int sx = sekarang.ordinal() * UKURAN_SIMBOL_PANGKAT;
            int ukuran = UKURAN_SIMBOL_PANGKAT * 2;
            g2.drawImage(SIMBOL_PANGKAT, xBar - 36, k.y + 12, xBar - 36 + ukuran, k.y + 12 + ukuran,
                    sx, 0, sx + UKURAN_SIMBOL_PANGKAT, UKURAN_SIMBOL_PANGKAT, null);
        } else {
            gambarIkon(g2, IKON_PANGKAT, xBar - 34, k.y + 13, 3);
        }
        g2.setColor(WARNA_EMAS);
        g2.drawString("RANK: " + namaEnum(sekarang).toUpperCase(), xBar, k.y + 25);
        g2.drawString(progres, xBar + lebarBar - g2.getFontMetrics().stringWidth(progres), k.y + 25);
        gambarBarHud(g2, xBar, k.y + 32, lebarBar, isi, WARNA_EMAS);
    }

    /** Panel kanan bawah: bar hutan & bunker, lalu jumlah tiap jenis warrior yang ada di peta. */
    private void gambarPanelStatus(Graphics2D g2, DataPermainan d, Bunker bunkerWarrior, List<ObjekGame> objek) {
        Rectangle k = PANEL_STATUS;
        gambarPapan(g2, PAPAN_STATUS, k);
        int xBar = k.x + 43;
        int lebarBar = 200;
        g2.setFont(FONT_PIKSEL_15);

        // Hutan = bagian pohon yang masih SEHAT. Game Over saat terbakar ≥ BATAS (kini seluruh hutan, jadi
        // tanpa garis penanda batas). Oranye setelah melewati 2/3 batas sebagai peringatan.
        double batas = KontrakGamePresenter.BATAS_HUTAN_TERBAKAR;
        double sehat = 1 - d.getHutanTerbakar();
        boolean hutanBahaya = d.getHutanTerbakar() >= batas * 2 / 3;
        gambarIkon(g2, IKON_HUTAN, k.x + 12, k.y + 12, 2);
        g2.setColor(Color.WHITE);
        g2.drawString("HUTAN", xBar, k.y + 22);
        String teksHutan = Math.round(sehat * 100) + "/100";
        g2.drawString(teksHutan, xBar + lebarBar - g2.getFontMetrics().stringWidth(teksHutan), k.y + 22);
        gambarBarHud(g2, xBar, k.y + 27, lebarBar, sehat, hutanBahaya ? WARNA_API : WARNA_HP);

        // Bunker Eco Warrior: sisa ≤ 1/3 → bar oranye; sedang diserang → label "DISERANG!" berkedip merah/putih
        // (kedipan dipilih dari jam seperti animasi bunker).
        if (bunkerWarrior != null) {
            int hp = bunkerWarrior.getHp();
            int hpMaks = bunkerWarrior.getHpMaks();
            String label = "BUNKER";
            g2.setColor(Color.WHITE);
            if (bunkerWarrior.sedangDiserang()) {
                boolean nyala = System.currentTimeMillis() / MS_KEDIP_PERINGATAN % 2 == 0;
                g2.setColor(nyala ? WARNA_BAHAYA : Color.WHITE);
                label = "BUNKER DISERANG!";
            }
            gambarIkon(g2, IKON_BUNKER, k.x + 12, k.y + 50, 2);
            g2.drawString(label, xBar, k.y + 60);
            g2.setColor(Color.WHITE);
            String teksBunker = hp + "/" + hpMaks;
            g2.drawString(teksBunker, xBar + lebarBar - g2.getFontMetrics().stringWidth(teksBunker), k.y + 60);
            gambarBarHud(g2, xBar, k.y + 65, lebarBar, hp / (double) hpMaks, hp * 3 <= hpMaks ? WARNA_API : WARNA_HP);
        }

        // Jumlah warrior per jenis yang sedang ada di peta (Presenter membuang warrior yang gugur dari daftar).
        int pemadam = 0;
        int penjaga = 0;
        for (ObjekGame o : objek) {
            if (o instanceof PenjagaHutan) {
                penjaga++;
            } else if (o instanceof EcoWarrior) {
                pemadam++;
            }
        }
        g2.setFont(FONT_PIKSEL_18);
        gambarJumlahWarrior(g2, PEMADAM[0], pemadam, k.x + 258, k.y + 8);
        gambarJumlahWarrior(g2, PENJAGA_HUTAN[0], penjaga, k.x + 258, k.y + 46);
    }

    /** Sprite warrior ukuran asli (24×24) dengan pojok kiri atas (x, y), lalu "× jumlah" di kanannya. */
    private void gambarJumlahWarrior(Graphics2D g2, BufferedImage sprite, int jumlah, int x, int y) {
        if (sprite != null) {
            g2.drawImage(sprite, x, y, null);
        }
        g2.setColor(Color.WHITE);
        g2.drawString("× " + jumlah, x + 32, y + 20);
    }

    /** Satu baris panel stat: ikon 2×, label kuning, angka putih rata kanan; y = garis dasar teks. */
    private void gambarBarisStat(Graphics2D g2, int ikon, String label, int nilai, Rectangle panel, int y) {
        gambarIkon(g2, ikon, panel.x + 12, y - 16, 2);
        g2.setColor(HUD_KUNING);
        g2.drawString(label, panel.x + 42, y);
        String teks = String.valueOf(nilai);
        g2.setColor(Color.WHITE);
        g2.drawString(teks, panel.x + panel.width - 14 - g2.getFontMetrics().stringWidth(teks), y);
    }

    /** Panel HUD: bingkai kayu terang 3 px (warnanya bisa diganti, mis. kuning saat kartu membidik), garis 1 px, isi. */
    private void gambarPanel(Graphics2D g2, Rectangle k, Color bingkai) {
        g2.setColor(bingkai);
        g2.fillRect(k.x, k.y, k.width, k.height);
        g2.setColor(HUD_BINGKAI_DALAM);
        g2.fillRect(k.x + 3, k.y + 3, k.width - 6, k.height - 6);
        g2.setColor(HUD_ISI);
        g2.fillRect(k.x + 4, k.y + 4, k.width - 8, k.height - 8);
    }

    /** Bar HUD setinggi 10 px berbingkai kayu; isi = bagian terisi 0..1 (dibatasi agar tidak keluar bar). */
    private void gambarBarHud(Graphics2D g2, int x, int y, int lebar, double isi, Color warna) {
        g2.setColor(HUD_BINGKAI);
        g2.fillRect(x, y, lebar, 10);
        g2.setColor(HUD_BAR_KOSONG);
        g2.fillRect(x + 1, y + 1, lebar - 2, 8);
        g2.setColor(warna);
        g2.fillRect(x + 1, y + 1, (int) ((lebar - 2) * Math.max(0, Math.min(1, isi))), 8);
    }

    /**
     * Ikon ke-i dari strip hud_ikon, diperbesar |skala|× dengan pojok kiri atas di (x, y). Skala negatif = dicerminkan
     * horizontal (kotak tujuan ditulis kanan → kiri, seperti gambarSprite). File hilang → dilewati.
     */
    private void gambarIkon(Graphics2D g2, int i, int x, int y, int skala) {
        if (HUD_IKON == null) {
            return;
        }
        int sx = i * UKURAN_IKON;
        int ukuran = UKURAN_IKON * Math.abs(skala);
        int x1 = skala < 0 ? x + ukuran : x;
        int x2 = skala < 0 ? x : x + ukuran;
        // drawImage 10 argumen: potong kotak sumber (sx..sx+10) dari strip, gambar di kotak tujuan yang lebih besar.
        g2.drawImage(HUD_IKON, x1, y, x2, y + ukuran, sx, 0, sx + UKURAN_IKON, UKURAN_IKON, null);
    }

    /** Bidikan mengikuti kursor (lingkaran Helikopter / jalur Pesawat): pemain melihat api mana yang akan kena sebelum mengklik. */
    private void gambarBidikan(Graphics2D g2, BantuanUdara b) {
        int rs = (int) b.getRadiusSiram();
        Color isi = WARNA_BIDIKAN;

        if (b instanceof Pesawat) {
            // Jalur siram Pesawat = seluruh lintasan: pangkalan → kursor → JARAK_LEWAT sesudahnya (sama dengan
            // Pesawat.hitungLintasan). Garis tebal 2 × radius berujung bulat = gabungan semua lingkaran siramannya.
            double dx = mouseX - b.getAsalX();
            double dy = mouseY - b.getAsalY();
            double jarak = Math.hypot(dx, dy);
            if (jarak == 0) {
                dx = -1;
                dy = 0;
                jarak = 1;
            }
            int x1 = (int) b.getAsalX();
            int y1 = (int) b.getAsalY();
            int x2 = (int) (mouseX + dx / jarak * Pesawat.JARAK_LEWAT);
            int y2 = (int) (mouseY + dy / jarak * Pesawat.JARAK_LEWAT);
            g2.setColor(isi);
            g2.setStroke(new BasicStroke(rs * 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x1, y1, x2, y2);
            // Garis putus-putus = lintasan pesawat dari pangkalan.
            g2.setColor(WARNA_PENANDA);
            g2.setStroke(GARIS_PUTUS);
            g2.drawLine((int) b.getAsalX(), (int) b.getAsalY(), x2, y2);
        } else {
            g2.setColor(isi);
            g2.fillOval(mouseX - rs, mouseY - rs, rs * 2, rs * 2);
            g2.setColor(WARNA_PENANDA);
            g2.setStroke(GARIS_2);
            g2.drawOval(mouseX - rs, mouseY - rs, rs * 2, rs * 2);
        }
        g2.setStroke(GARIS_1);
    }

    /**
     * Kartu bantuan udara (desain Dani): ikon besar + satu baris teks. Hanya SIAP dan MEMBIDIK yang ikonnya terang;
     * MEMBIDIK juga berbingkai kuning. Teks: tombol "[ H ]" (siap/membidik/bertugas), syarat achievement (terkunci),
     * atau sisa detik + bar biru yang terisi (pendinginan).
     */
    private void gambarKartuBantuan(Graphics2D g2, KartuBantuan kartu, Rectangle k) {
        StatusBantuan s = kartu.getStatus();
        boolean aktif = s == StatusBantuan.SIAP || s == StatusBantuan.MEMBIDIK;
        gambarPapan(g2, PAPAN_KARTU, k);
        if (s == StatusBantuan.MEMBIDIK) {
            // Bingkai kuning 3 px di atas kayu papan: tanda kartu sedang membidik.
            g2.setColor(WARNA_PENANDA);
            for (int i = 0; i < 3; i++) {
                g2.drawRect(k.x + i, k.y + i, k.width - 1 - 2 * i, k.height - 1 - 2 * i);
            }
        }

        // Ikon redup (alpha 35%) saat kartu tidak bisa dipakai; composite dikembalikan agar gambar lain tidak ikut redup.
        JenisBantuan jenis = kartu.getJenis();
        java.awt.Composite lama = g2.getComposite();
        if (!aktif) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        }
        gambarIkon(g2, jenis == JenisBantuan.PESAWAT ? IKON_PESAWAT : IKON_HELIKOPTER, k.x + (k.width - 40) / 2, k.y + 10, 4);
        g2.setComposite(lama);

        String teks = switch (s) {
            case TERKUNCI -> String.valueOf(jenis.getSyarat().getSyaratAchievement());
            case PENDINGINAN -> String.valueOf((int) Math.ceil(kartu.getSisaPendinginan())); // detik; "s" Upheaval mirip angka 5
            default -> "[ " + Character.toUpperCase(jenis.getTombol()) + " ]";
        };
        g2.setColor(switch (s) {
            case SIAP -> Color.WHITE;
            case MEMBIDIK -> WARNA_PENANDA;
            default -> Color.GRAY;
        });
        g2.setFont(FONT_PIKSEL_18);
        gambarTeksTengah(g2, teks, k.x + k.width / 2, k.y + 71);

        if (s == StatusBantuan.PENDINGINAN) {
            double terisi = 1 - kartu.getSisaPendinginan() / kartu.getLamaPendinginan();
            gambarBarHud(g2, k.x + 8, k.y + k.height - 12, k.width - 16, terisi, WARNA_AIR);
        }
    }

    /** Nama konstanta enum apa pun untuk tampilan: PENJAGA_HUTAN → "Penjaga hutan", RANGER_SENIOR → "Ranger senior". */
    private String namaEnum(Enum<?> konstanta) {
        String nama = konstanta.name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(nama.charAt(0)) + nama.substring(1);
    }

    @Override
    public void gambar(List<ObjekGame> salinanObjek, DataPermainan data) {
        this.salinanObjek = salinanObjek;
        this.data = data;
        repaint(); // aman dari thread mana pun: hanya menjadwalkan paintComponent di EDT
    }

    @Override
    public void tampilkanJeda(boolean dijeda) {
        this.dijeda = dijeda;
        repaint();
    }

    @Override
    public void mainkanEfek(JenisSuara jenis) {
        pemutar.mainkan(jenis);
    }

    @Override
    public void tampilkanRingkasan(String alasan, DataPermainan d, boolean tersimpan) {
        // Jingle Game Over menggantikan musik gameplay setiap permainan berakhir: kalah maupun dihentikan Space (alasan null).
        pemutar.putarMusik(JenisSuara.GAME_OVER, false);
        // Syarat sama dengan judul "NAIK PANGKAT!" di layar Game Over: total baru hanya jika tersimpan.
        if (tersimpan && Pangkat.dari(d.getAchievementTotal() + d.hitungAchievement()) != d.getPangkat()) {
            pemutar.mainkan(JenisSuara.NAIK_PANGKAT);
        }
        this.data = d;
        alasanAkhir = alasan;
        tersimpanAkhir = tersimpan;
        waktuSelesaiNano = System.nanoTime();
        selesai = true; // paling akhir (lihat komentar field)
        repaint(); // aman dari thread mana pun
    }

    /** Tombol "kembali ke menu" atau Space di layar Game Over. Hanya dipanggil dari EDT (event mouse/keyboard). */
    private void kembaliKeMenu() {
        if (System.nanoTime() - waktuSelesaiNano < JEDA_INPUT_SELESAI_NANO) {
            return; // klik/Space sisa permainan, bukan pilihan pemain
        }
        pemutar.mainkan(JenisSuara.TOMBOL); // setelah pengecekan di atas: input yang diabaikan tidak berbunyi
        selesai = false;
        jendela.tampilkanMenu(); // menu memuat ulang tabel, jadi nilai yang baru diakumulasi langsung terlihat
    }
}
