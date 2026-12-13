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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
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
import model.entity.JenisWarrior;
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
    private static final Color WARNA_BUNKER_WARRIOR = new Color(30, 70, 160);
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

    // Sprite digambar SKALA kali ukuran aslinya; jari-jari tampil objek = radius × SKALA (lihat KontrakGamePresenter).
    private static final int SKALA = KontrakGamePresenter.SKALA_TAMPIL;

    // Siklus jalan 4 langkah memakai indeks array animasi: diam, kaki kiri, diam, kaki kanan.
    private static final int[] URUTAN_LANGKAH = {0, 1, 0, 2};
    // Ganti langkah tiap 8 px ditempuh: frame mengikuti jarak, bukan waktu, jadi unit cepat melangkah lebih cepat
    // dan unit yang berhenti otomatis berhenti melangkah.
    private static final double PIKSEL_PER_LANGKAH = 8;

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

    // Hiasan HUD (Pixelwright), digambar 2×: papan kayu HUD 215×76, papan kartu bantuan 160×26, dan strip 9 ikon
    // 10×10 berjajar ke kanan (indeks IKON_*). File hilang → null, HUD kembali ke kotak hitam transparan.
    private static final BufferedImage HUD_PAPAN = muatGambar("hud_papan");
    private static final BufferedImage HUD_KARTU = muatGambar("hud_kartu");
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

    private static final double JARAK_PARTIKEL = 8; // px antar partikel; sprite tampil 16 px, jadi saling tumpang = aliran rapat
    private static final int MS_ALIR = 100;         // waktu partikel maju sejauh JARAK_PARTIKEL (= 80 px/detik)

    private final JendelaUtama jendela;
    private final KontrakGamePresenter presenter;

    // Ditulis thread game, dibaca EDT; volatile agar referensi baru langsung terlihat.
    private volatile List<ObjekGame> salinanObjek = new ArrayList<>();
    private volatile DataPermainan data;

    // Riak di titik klik (koordinat peta). Ditulis mousePressed dan dibaca paintComponent, keduanya di EDT,
    // jadi tidak perlu volatile. Ini murni state tampilan, bukan state game, maka disimpan di View.
    private static final double DURASI_RIAK = 0.4; // detik
    private int klikX;
    private int klikY;
    private long waktuKlikNano = -1; // -1 = belum pernah klik

    private static final Color WARNA_PENANDA = new Color(255, 235, 60);

    // Kartu bantuan udara berjajar di pita atas, kanan HUD (x 450–1100, kiri Bunker Eco Warrior di x ≥ 1136): area itu
    // bebas pohon (pohon mulai y = 180), jadi klik kartu tidak pernah menutupi objek yang bisa diklik. Koordinat peta.
    private static final int KARTU_X = 450;
    private static final int KARTU_LEBAR = 320;
    private static final int KARTU_JARAK = 330; // lebar + celah 10 px

    /** Kotak kartu ke-i (urutan DataPermainan.getKartuBantuan = urutan JenisBantuan). */
    private static Rectangle kotakKartu(int i) {
        return new Rectangle(KARTU_X + i * KARTU_JARAK, 10, KARTU_LEBAR, 52);
    }

    // Posisi mouse (koordinat peta) untuk lingkaran bidik. Ditulis mouseMoved, dibaca paintComponent, keduanya EDT.
    private int mouseX;
    private int mouseY;

    public PanelGame(JendelaUtama jendela) {
        this.jendela = jendela;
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
            }
        });

        // Key Bindings WHEN_IN_FOCUSED_WINDOW: tetap jalan walau fokus keyboard tidak di panel ini
        // (KeyListener hanya menerima event saat panel memegang fokus).
        ikatTombol("SPACE", ' ');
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
                presenter.tombolDitekan(karakter);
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
    private static BufferedImage[] muatFrame(String awalan, int jumlah) {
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
    private static BufferedImage[] muatAnimasiJalan(String nama) {
        return new BufferedImage[] {muatGambar(nama), muatGambar(nama + "_jalan1"), muatGambar(nama + "_jalan2")};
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

        // Warna polos tetap dipakai sebagai cadangan bila latar_peta.png gagal dibaca (LATAR null).
        g2.setColor(WARNA_TANAH);
        g2.fillRect(0, 0, KontrakGamePresenter.LEBAR_PETA, KontrakGamePresenter.TINGGI_PETA);
        if (LATAR != null) {
            g2.drawImage(LATAR, 0, 0, LATAR.getWidth() * SKALA, LATAR.getHeight() * SKALA, null);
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
            gambarHud(g2, d, bunkerWarrior);
            List<KartuBantuan> kartu = d.getKartuBantuan();
            for (int i = 0; i < kartu.size(); i++) {
                gambarKartuBantuan(g2, kartu.get(i), kotakKartu(i));
            }
        }
        g2.dispose();
    }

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
            int setengahTinggi = gambar != null ? gambar.getHeight() * SKALA / 2 : r; // tepi atas/bawah sprite

            // Label di bawah sprite, rata tengah; bayangan hitam 1 px agar tetap terbaca di atas rumput.
            String label = milikWarrior ? "ECO WARRIOR" : "DESTROYER";
            g2.setFont(FONT_HUD.deriveFont(12f));
            int lx = x - g2.getFontMetrics().stringWidth(label) / 2;
            int ly = Math.min(y + setengahTinggi + 8, KontrakGamePresenter.TINGGI_PETA - 4); // jangan keluar peta
            g2.setColor(Color.BLACK);
            g2.drawString(label, lx + 1, ly + 1);
            g2.setColor(Color.WHITE);
            g2.drawString(label, lx, ly);
            if (milikWarrior) {
                // Di atas puncak turbin, agar bar tidak menutupi atap.
                gambarBarHp(g2, x - r, y - setengahTinggi - 8, r * 2, b.getHp(), b.getHpMaks());
            }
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
                // Lingkaran putih tipis = baru keluar bunker, belum bisa disemprot.
                g2.setColor(new Color(255, 255, 255, 200));
                g2.drawOval(x - rt - 5, y - rt - 5, (rt + 5) * 2, (rt + 5) * 2);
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

    /**
     * Bantuan udara, sementara bentuk geometris (sprite menyusul): bayangan di tanah = sedang terbang,
     * lingkaran biru transparan = area siram selama menyiram, baling-baling berputar mengikuti jam.
     * Putih bergaris biru = pihak Eco Warrior (biru bunker), beda jelas dari api dan destroyer.
     */
    private void gambarBantuan(Graphics2D g2, BantuanUdara b, int x, int y, int rt) {
        if (b.sedangMenyiram()) {
            int rs = (int) b.getRadiusSiram();
            g2.setColor(new Color(WARNA_AIR.getRed(), WARNA_AIR.getGreen(), WARNA_AIR.getBlue(), 70));
            g2.fillOval(x - rs, y - rs, rs * 2, rs * 2);
        }
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillOval(x - rt + 12, y + rt / 2 + 14, rt * 2, rt / 2);

        if (b instanceof Pesawat p) {
            gambarPesawat(g2, p, x, y, rt);
            return;
        }
        // Helikopter. Ekor di sisi belakang (berlawanan arah hadap), lalu badan di atasnya.
        int arahEkor = b.isMenghadapKiri() ? 1 : -1;
        g2.setStroke(new BasicStroke(5));
        g2.setColor(WARNA_BUNKER_WARRIOR);
        g2.drawLine(x, y, x + arahEkor * rt * 2, y - 6);
        g2.setColor(Color.WHITE);
        g2.fillOval(x - rt, y - rt * 2 / 3, rt * 2, rt * 4 / 3);
        g2.setStroke(new BasicStroke(3));
        g2.setColor(WARNA_BUNKER_WARRIOR);
        g2.drawOval(x - rt, y - rt * 2 / 3, rt * 2, rt * 4 / 3);

        // Baling-baling: dua bilah bersilangan, satu putaran per 500 ms.
        double sudut = System.currentTimeMillis() % 500 / 500.0 * Math.PI * 2;
        int dx = (int) (Math.cos(sudut) * rt * 1.5);
        int dy = (int) (Math.sin(sudut) * rt * 1.5);
        g2.setColor(Color.DARK_GRAY);
        g2.drawLine(x - dx, y - dy, x + dx, y + dy);
        g2.drawLine(x + dy, y - dx, x - dy, y + dx);
        g2.setStroke(new BasicStroke(1));
    }

    /**
     * Pesawat digambar menghadap kanan lalu diputar searah terbang: g2.rotate memutar sistem koordinat di sekitar
     * (x, y), jadi bentuknya cukup ditulis untuk satu arah. Transform disimpan dan dipulihkan agar objek berikutnya
     * tidak ikut terputar.
     */
    private void gambarPesawat(Graphics2D g2, Pesawat p, int x, int y, int rt) {
        AffineTransform awal = g2.getTransform();
        g2.rotate(Math.atan2(p.getArahY(), p.getArahX()), x, y);
        g2.setColor(WARNA_BUNKER_WARRIOR);
        g2.fillRect(x - rt / 4, y - rt * 3 / 2, rt / 2, rt * 3); // sayap utama melintang
        g2.fillRect(x - rt, y - rt / 2, rt / 4, rt);             // sayap ekor
        g2.setColor(Color.WHITE);
        g2.fillOval(x - rt, y - rt / 4, rt * 2, rt / 2);         // badan memanjang searah terbang
        g2.setStroke(new BasicStroke(2));
        g2.setColor(WARNA_BUNKER_WARRIOR);
        g2.drawOval(x - rt, y - rt / 4, rt * 2, rt / 2);
        g2.setStroke(new BasicStroke(1));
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
            g2.setColor(new Color(255, 255, 255, 120));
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
                g2.setStroke(new BasicStroke(2));
                g2.setColor(new Color(255, 255, 255, 70));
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
        g2.setStroke(new BasicStroke(1));
    }

    // Warna crosshair per jenis: Pemadam biru air (kontras dengan api oranye yang biasa ia pegang),
    // Penjaga Hutan kuning (kontras dengan destroyer & rumput).
    private static final Color[] WARNA_CROSSHAIR = {WARNA_AIR, WARNA_PENANDA};
    private static final Color WARNA_GARIS_BAYANG = new Color(0, 0, 0, 150);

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
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(WARNA_GARIS_BAYANG);
        g2.draw(bentuk);
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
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
        g2.setFont(FONT_HUD.deriveFont(12f));
        int lebar = 18 + g2.getFontMetrics().stringWidth(teks);
        int tinggi = 16;
        int kiri = x - 2;
        int atas = y - tinggi + 2;

        g2.setStroke(new BasicStroke(1));
        g2.setColor(new Color(0, 0, 0, 170));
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
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(klikX - r, klikY - r, r * 2, r * 2);
        g2.setStroke(new BasicStroke(1));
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
        g2.setStroke(new BasicStroke(4));
        for (int i = 0; i < 6; i++) {
            int alpha = (int) (160 * sisa * (1 - i / 6.0));
            g2.setColor(new Color(WARNA_BAHAYA.getRed(), WARNA_BAHAYA.getGreen(), WARNA_BAHAYA.getBlue(), alpha));
            int tepi = 2 + i * 4; // garis ke-i digeser 4 px ke dalam (setebal stroke) agar tidak bertumpuk
            g2.drawRect(tepi, tepi, lebar - 2 * tepi, tinggi - 2 * tepi);
        }
        g2.setStroke(new BasicStroke(1));
    }

    private void gambarBarHp(Graphics2D g2, int x, int y, int lebar, int hp, int hpMaks) {
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(x, y, lebar, 6);
        g2.setColor(new Color(60, 220, 60));
        g2.fillRect(x, y, lebar * hp / hpMaks, 6);
    }

    /**
     * HUD kiri atas (syarat soal: achievement, destroyer, fire) + wave, HP Bunker Eco Warrior dan legenda jenis warrior.
     * bunkerWarrior null = belum ada objek dari Presenter (frame pertama); baris bunker dilewati.
     */
    private void gambarHud(Graphics2D g2, DataPermainan d, Bunker bunkerWarrior) {
        if (HUD_PAPAN != null) {
            g2.drawImage(HUD_PAPAN, 10, 10, HUD_PAPAN.getWidth() * 2, HUD_PAPAN.getHeight() * 2, null);
        } else {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRoundRect(10, 10, 430, 152, 12, 12);
        }

        // Dua kolom: ikon 20 px lalu teks. Ikon menggantikan label panjang ("Wave", "Pangkat:", "Bunker") agar kolom
        // kanan muat di papan; tiga nilai wajib soal tetap berlabel lengkap.
        g2.setColor(Color.WHITE);
        g2.setFont(FONT_HUD.deriveFont(16f));
        gambarBarisHud(g2, IKON_ACHIEVEMENT, "Achievement: " + d.hitungAchievement(), 22, 34);
        gambarBarisHud(g2, IKON_DESTROYER, "Destroyer: " + d.getJumlahDestroyer(), 22, 56);
        gambarBarisHud(g2, IKON_FIRE, "Fire: " + d.getJumlahFire(), 22, 78);
        gambarBarisHud(g2, IKON_WAVE, "Wave " + d.getNomorWave(), 226, 34);
        gambarBarisHud(g2, IKON_PANGKAT, namaEnum(d.getPangkat()), 226, 56);

        // Jarak ke Game Over "hutan terbakar". Oranye setelah melewati 2/3 batas sebagai peringatan.
        int persen = (int) Math.round(d.getHutanTerbakar() * 100);
        int persenBatas = (int) Math.round(KontrakGamePresenter.BATAS_HUTAN_TERBAKAR * 100);
        boolean bahaya = d.getHutanTerbakar() >= KontrakGamePresenter.BATAS_HUTAN_TERBAKAR * 2 / 3;
        g2.setColor(bahaya ? WARNA_API : Color.WHITE);
        gambarBarisHud(g2, IKON_HUTAN, "Terbakar " + persen + "% / " + persenBatas + "%", 226, 78);
        g2.setColor(Color.WHITE);

        // Jarak ke Game Over kedua: HP Bunker Eco Warrior (bar di atas bunker jauh di kanan atas, mudah terlewat).
        // Saat diserang: tambahan "DISERANG!" berkedip merah/putih; kedipan dipilih dari jam seperti animasi bunker.
        if (bunkerWarrior != null) {
            String teks = bunkerWarrior.getHp() + " / " + bunkerWarrior.getHpMaks();
            if (bunkerWarrior.sedangDiserang()) {
                boolean nyala = System.currentTimeMillis() / MS_KEDIP_PERINGATAN % 2 == 0;
                g2.setColor(nyala ? WARNA_BAHAYA : Color.WHITE);
                teks += "  DISERANG!";
            } else if (bunkerWarrior.getHp() * 3 <= bunkerWarrior.getHpMaks()) {
                g2.setColor(WARNA_API); // sisa ≤ 1/3: oranye, sama dengan peringatan hutan terbakar
            }
            gambarBarisHud(g2, IKON_BUNKER, teks, 226, 104);
            g2.setColor(Color.WHITE);
        }

        // Legenda jenis warrior. Biru = keluar berikutnya.
        g2.drawString("Warrior berikutnya:", 24, 104);
        g2.setFont(FONT_HUD.deriveFont(13f));
        for (JenisWarrior jenis : JenisWarrior.values()) {
            g2.setColor(jenis == d.getJenisBerikutnya() ? WARNA_AIR : Color.WHITE);
            String teks = namaEnum(jenis) + " (" + spesialisasi(jenis) + ")";
            g2.drawString(teks, 24 + (jenis.ordinal() % 2) * 210, 128 + (jenis.ordinal() / 2) * 18);
        }

        g2.setColor(new Color(220, 220, 220));
        g2.setFont(FONT_HUD.deriveFont(12f));
        g2.drawString("Klik api/destroyer/pohon hangus/bunker rusak = target | Space = berhenti", 24, 148);
    }

    /** Satu baris HUD: ikon 20 px di x, teks (warna & font yang sedang aktif) di kanannya, baseline di y. */
    private void gambarBarisHud(Graphics2D g2, int ikon, String teks, int x, int y) {
        gambarIkon(g2, ikon, x, y - 16); // tengah ikon ±tengah huruf kapital font 16
        g2.drawString(teks, x + 22, y);
    }

    /** Ikon ke-i dari strip hud_ikon, digambar 2× (20×20) dengan pojok kiri atas di (x, y). File hilang → dilewati. */
    private void gambarIkon(Graphics2D g2, int i, int x, int y) {
        if (HUD_IKON == null) {
            return;
        }
        int sx = i * UKURAN_IKON;
        // drawImage 10 argumen: potong kotak sumber (sx..sx+10) dari strip, gambar di kotak tujuan 2× lebih besar.
        g2.drawImage(HUD_IKON, x, y, x + UKURAN_IKON * 2, y + UKURAN_IKON * 2,
                sx, 0, sx + UKURAN_IKON, UKURAN_IKON, null);
    }

    /** Bidikan mengikuti kursor (lingkaran Helikopter / jalur Pesawat): pemain melihat api mana yang akan kena sebelum mengklik. */
    private void gambarBidikan(Graphics2D g2, BantuanUdara b) {
        int rs = (int) b.getRadiusSiram();
        Color isi = new Color(WARNA_AIR.getRed(), WARNA_AIR.getGreen(), WARNA_AIR.getBlue(), 60);

        if (b instanceof Pesawat) {
            // Jalur siram Pesawat: PANJANG_JALUR berpusat di kursor, searah garis pangkalan → kursor (sama dengan
            // Pesawat.hitungLintasan). Garis tebal 2 × radius berujung bulat = gabungan semua lingkaran siramannya.
            double dx = mouseX - b.getAsalX();
            double dy = mouseY - b.getAsalY();
            double jarak = Math.hypot(dx, dy);
            if (jarak == 0) {
                dx = -1;
                dy = 0;
                jarak = 1;
            }
            double setengah = Pesawat.PANJANG_JALUR / 2;
            int x1 = (int) (mouseX - dx / jarak * setengah);
            int y1 = (int) (mouseY - dy / jarak * setengah);
            int x2 = (int) (mouseX + dx / jarak * setengah);
            int y2 = (int) (mouseY + dy / jarak * setengah);
            g2.setColor(isi);
            g2.setStroke(new BasicStroke(rs * 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x1, y1, x2, y2);
            // Garis putus-putus = lintasan pesawat dari pangkalan.
            g2.setColor(WARNA_PENANDA);
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {8, 6}, 0));
            g2.drawLine((int) b.getAsalX(), (int) b.getAsalY(), x2, y2);
        } else {
            g2.setColor(isi);
            g2.fillOval(mouseX - rs, mouseY - rs, rs * 2, rs * 2);
            g2.setColor(WARNA_PENANDA);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(mouseX - rs, mouseY - rs, rs * 2, rs * 2);
        }
        g2.setStroke(new BasicStroke(1));
    }

    /**
     * Indikator ketersediaan bantuan udara. Warna tepi: hijau = siap, kuning = sedang membidik, abu-abu = tidak bisa
     * dipakai. Saat pendinginan, bar biru di bawah kartu terisi sampai bantuan siap lagi.
     */
    private void gambarKartuBantuan(Graphics2D g2, KartuBantuan kartu, Rectangle k) {
        StatusBantuan s = kartu.getStatus();
        Color warnaStatus = switch (s) {
            case SIAP -> new Color(60, 220, 60);
            case MEMBIDIK -> WARNA_PENANDA;
            default -> Color.GRAY;
        };
        g2.setStroke(new BasicStroke(2));
        if (HUD_KARTU != null) {
            // Papan kayu 2×; warna status = garis di tepi dalam panel gelap (bingkai kayu tampil 6 px).
            g2.drawImage(HUD_KARTU, k.x, k.y, k.width, k.height, null);
            g2.setColor(warnaStatus);
            g2.drawRect(k.x + 7, k.y + 7, k.width - 14, k.height - 14);
        } else {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRoundRect(k.x, k.y, k.width, k.height, 12, 12);
            g2.setColor(warnaStatus);
            g2.drawRoundRect(k.x, k.y, k.width, k.height, 12, 12);
        }
        g2.setStroke(new BasicStroke(1));

        g2.setFont(FONT_HUD.deriveFont(15f));
        JenisBantuan jenis = kartu.getJenis();
        String tombol = String.valueOf(Character.toUpperCase(jenis.getTombol()));
        gambarIkon(g2, jenis == JenisBantuan.PESAWAT ? IKON_PESAWAT : IKON_HELIKOPTER, k.x + 12, k.y + 7);
        g2.drawString(namaEnum(jenis) + " [" + tombol + "]", k.x + 36, k.y + 23);
        g2.setColor(s == StatusBantuan.TERKUNCI ? Color.LIGHT_GRAY : Color.WHITE);
        g2.setFont(FONT_HUD.deriveFont(13f));
        Pangkat syarat = jenis.getSyarat();
        g2.drawString(switch (s) {
            case TERKUNCI -> "Terkunci: butuh pangkat " + namaEnum(syarat) + " (" + syarat.getSyaratAchievement() + ")";
            case SIAP -> "SIAP: tekan " + tombol + " atau klik kartu ini";
            case MEMBIDIK -> "Klik peta = titik siram (" + tombol + " = batal)";
            case BERTUGAS -> "Sedang bertugas...";
            case PENDINGINAN -> "Siap lagi dalam " + (int) Math.ceil(kartu.getSisaPendinginan()) + " detik";
        }, k.x + 12, k.y + 41);

        if (s == StatusBantuan.PENDINGINAN) {
            int lebar = k.width - 24;
            double terisi = 1 - kartu.getSisaPendinginan() / kartu.getLamaPendinginan();
            // Bar menempel di kayu bawah kartu (y + 46..49), di luar panel teks.
            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(k.x + 12, k.y + k.height - 6, lebar, 4);
            g2.setColor(WARNA_AIR);
            g2.fillRect(k.x + 12, k.y + k.height - 6, (int) (lebar * terisi), 4);
        }
    }

    /** Nama konstanta enum apa pun untuk tampilan: PENJAGA_HUTAN → "Penjaga hutan", RANGER_SENIOR → "Ranger senior". */
    private String namaEnum(Enum<?> konstanta) {
        String nama = konstanta.name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(nama.charAt(0)) + nama.substring(1);
    }

    /**
     * Teks legenda HUD: sasaran yang paling efektif ditangani jenis ini (lihat AIR_KE_API / AIR_KE_DESTROYER).
     * Dibuat pendek karena kolom kanan legenda hanya ±200 px.
     */
    private String spesialisasi(JenisWarrior jenis) {
        return switch (jenis) {
            case PEMADAM -> "api";
            case PENJAGA_HUTAN -> "destroyer";
        };
    }

    /** Baris pangkat di ringkasan: naik pangkat (dengan bonus barunya) atau sisa poin ke pangkat berikutnya. */
    private String teksPangkat(Pangkat lama, int totalBaru) {
        Pangkat baru = Pangkat.dari(totalBaru);
        if (baru != lama) {
            return "PANGKAT NAIK: " + namaEnum(lama) + " → " + namaEnum(baru)
                    + " (" + bonusPangkat(baru) + ", berlaku permainan berikutnya)";
        }
        Pangkat berikut = baru.berikutnya();
        return berikut == null
                ? "Pangkat: " + namaEnum(baru) + " (tertinggi)"
                : "Pangkat: " + namaEnum(baru) + " (" + (berikut.getSyaratAchievement() - totalBaru)
                        + " lagi menuju " + namaEnum(berikut) + ")";
    }

    /** Bonus yang DITAMBAHKAN oleh pangkat ini (bonus pangkat di bawahnya tetap berlaku). */
    private String bonusPangkat(Pangkat p) {
        return switch (p) {
            case RELAWAN -> "belum ada bonus";
            case RANGER_SENIOR -> "+" + p.getBonusWarriorAwal() + " warrior di wave 1";
            case KOMANDAN_HUTAN -> "HP bunker +" + p.getBonusHpBunkerPersen() + "%, bantuan Helikopter";
            case LEGENDA_HUTAN -> "bantuan Pesawat, Helikopter tetap ada";
        };
    }

    @Override
    public void gambar(List<ObjekGame> salinanObjek, DataPermainan data) {
        this.salinanObjek = salinanObjek;
        this.data = data;
        repaint(); // aman dari thread mana pun: hanya menjadwalkan paintComponent di EDT
    }

    @Override
    public void tampilkanRingkasan(String alasan, DataPermainan d, boolean tersimpan) {
        int sesi = d.hitungAchievement();
        // Rincian ditulis per komponen agar rumus achievement terlihat jelas.
        String teks = (alasan != null ? alasan : "Permainan dihentikan (Space).") + "\n\n"
                + "Wave dicapai      : " + d.getNomorWave() + "\n"
                + "Hutan terbakar    : " + Math.round(d.getHutanTerbakar() * 100) + "%\n\n"
                + "Destroyer " + d.getJumlahDestroyer() + " × " + DataPermainan.POIN_DESTROYER
                + " = " + d.getJumlahDestroyer() * DataPermainan.POIN_DESTROYER + "\n"
                + "Fire      " + d.getJumlahFire() + " × " + DataPermainan.POIN_FIRE
                + " = " + d.getJumlahFire() * DataPermainan.POIN_FIRE + "\n"
                + "Achievement sesi  : " + sesi + "\n\n"
                + (tersimpan
                        ? "Tersimpan. Total achievement: " + d.getAchievementTotal() + " → " + (d.getAchievementTotal() + sesi)
                                + "\n" + teksPangkat(d.getPangkat(), d.getAchievementTotal() + sesi)
                        : "GAGAL menyimpan ke database (cek MySQL). Nilai sesi ini tidak tercatat.");

        // Font monospace agar kolom angka rata; JTextArea non-editable sebagai isi dialog.
        JTextArea isi = new JTextArea(teks);
        isi.setEditable(false);
        isi.setOpaque(false);
        isi.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        // Dipanggil dari thread game: dialog Swing harus dibuat di EDT. Induknya jendela, karena panel ini
        // sudah disembunyikan CardLayout saat dialog muncul (kembaliKeMenu diantrekan lebih dulu).
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(jendela, isi,
                alasan != null ? "Game Over" : "Permainan Selesai",
                tersimpan ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE));
    }

    @Override
    public void kembaliKeMenu() {
        SwingUtilities.invokeLater(jendela::tampilkanMenu);
    }
}
