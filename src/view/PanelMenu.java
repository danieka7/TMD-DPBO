/*************************************************
 * Filename   : PanelMenu.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, tampilan menu awal (username, tabel tachievement, Play, Quit)
 *************************************************/

package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import model.entity.DataAchievement;
import presenter.KontrakGamePresenter;
import presenter.KontrakMenuPresenter;
import presenter.MenuPresenterImpl;

/**
 * Pasif, tanpa logika: setiap aksi pengguna diteruskan ke Presenter,
 * dan Presenter memerintah balik lewat method KontrakMenuView.
 */
public class PanelMenu extends JPanel implements KontrakMenuView {

    // Relatif ke folder tempat perintah java dijalankan (folder TMD).
    private static final String PATH_FONT = "assets/fonts/Coolvetica Rg.otf";

    // Aset pixel art menu (lihat assets/KREDIT.md), dimuat sekali untuk semua objek PanelMenu.
    // Bisa null jika file hilang; setiap pemakai menyiapkan cadangan agar menu tetap tampil.
    // menu_latar_kosong = rumput (tile dari menu_latar.png) + pohon berjarak seperti sebaran pohon di game,
    // tanpa api dan unit: keduanya digambar bergerak di paintComponent.
    private static final BufferedImage LATAR = PanelGame.muatGambar("menu_latar_kosong");
    private static final BufferedImage JUDUL = PanelGame.muatGambar("menu_judul");
    private static final BufferedImage PLAY = PanelGame.muatGambar("tombol_play");
    private static final BufferedImage PLAY_HOVER = PanelGame.muatGambar("tombol_play_hover");
    private static final BufferedImage QUIT = PanelGame.muatGambar("tombol_quit");
    private static final BufferedImage QUIT_HOVER = PanelGame.muatGambar("tombol_quit_hover");
    private static final BufferedImage OPTION = PanelGame.muatGambar("tombol_option");
    private static final BufferedImage OPTION_HOVER = PanelGame.muatGambar("tombol_option_hover");
    // Papan di belakang peringatan username: pakai ulang sprite papan WAVE HUD game (172×28, papan kayu polos)
    // agar gayanya sama dengan papan lain dan tidak perlu sprite baru. Digambar 2× = 344×56.
    private static final BufferedImage PAPAN_PERINGATAN = PanelGame.muatGambar("papan_wave");
    private static final Dimension UKURAN_PAPAN_PERINGATAN = new Dimension(344, 56);

    // Nama kartu bagian tengah (tabel tachievement atau layar Option).
    private static final String KARTU_TABEL = "tabel";
    private static final String KARTU_OPSI = "opsi";

    // Animasi api di latar: 6 frame bergiliran tiap 100 ms, sama dengan api di PanelGame.
    private static final int MS_PER_FRAME_API = 100;
    private static final BufferedImage[] API = PanelGame.muatFrame("api_", 6);
    // Pojok kiri atas api (koordinat piksel gambar latar 640×368): 4 px kanan dan 4 px atas dari pojok
    // 4 pohon terbakar di menu_latar_kosong.png, semuanya di kanan tabel agar apinya terlihat.
    private static final int[][] POSISI_API = {{556, 272}, {535, 316}, {531, 227}, {596, 163}};

    // Unit yang berjalan bolak-balik di latar. Indeks baris ANIMASI_UNIT = nilai jenis di JALUR_UNIT.
    private static final int PEMADAM = 0;
    private static final int PENJAGA_HUTAN = 1;
    private static final int PENYEMBUR = 2;
    private static final BufferedImage[][] ANIMASI_UNIT = {
        PanelGame.muatAnimasiJalan("pemadam"),
        PanelGame.muatAnimasiJalan("penjaga_hutan"),
        PanelGame.muatAnimasiJalan("destroyer_penyembur")
    };
    // {jenis, x1, y1, x2, y2, kecepatan}: pojok kiri atas sprite di koordinat gambar latar, kecepatan dalam
    // piksel gambar per detik. Jalur di tepi kiri/kanan karena tengah (x 160–480) tertutup judul, tabel, dan tombol.
    private static final int[][] JALUR_UNIT = {
        {PENJAGA_HUTAN, 136, 100, 136, 220, 18},
        {PENJAGA_HUTAN, 70, 280, 140, 300, 14},
        {PEMADAM, 470, 200, 495, 250, 20},
        {PEMADAM, 470, 300, 500, 280, 16},
        {PENYEMBUR, 600, 240, 610, 300, 12},
        {PENYEMBUR, 430, 336, 470, 336, 15}
    };
    // Selisih fase antar-unit (piksel tempuh) agar tidak semua berbalik arah bersamaan.
    private static final int SELISIH_FASE = 37;
    // Ganti langkah tiap 8 px layar seperti di game. Satu piksel gambar latar ≈ SKALA_TAMPIL piksel layar
    // (latar dan sprite game sama-sama dibesarkan 2×), jadi di koordinat latar langkahnya 8 / 2 = 4 px.
    private static final double PIKSEL_PER_LANGKAH = PanelGame.PIKSEL_PER_LANGKAH / KontrakGamePresenter.SKALA_TAMPIL;

    // Jeda gambar ulang ±30 fps: animasi api 100 ms per frame cukup, tetapi unit berjalan terlihat patah-patah.
    private static final int MS_PER_GAMBAR = 33;

    // Pembesaran sprite: judul 216×40 → 648×120 (setara font judul lama 90 pt), tombol 96×30 → 192×60.
    private static final int SKALA_JUDUL = 1;
    private static final int SKALA_TOMBOL = 2;
    private static final int LEBAR_TABEL = 600;

    // Warna tabel diambil dari palet Pixelwright proyek (nama token di komentar) agar serasi dengan sprite.
    static final Color WARNA_GARIS = new Color(0x1d1922);       // outline
    static final Color WARNA_PAPAN = new Color(0x7d6045);       // tanah.1, kayu bingkai & header
    static final Color WARNA_PAPAN_TERANG = new Color(0xa08158); // tanah.2, pegangan scroll saat disorot
    static final Color WARNA_KAYU_GELAP = new Color(0x3e2a22);  // leather.0, celah papan
    static final Color WARNA_EMAS = new Color(0xf3d27a);        // gold.2, teks header
    static final Color WARNA_TEKS = new Color(0xf4f1e8);        // eye, teks isi
    private static final Color WARNA_BARIS_GENAP = new Color(0x2f5233); // leaf.0
    private static final Color WARNA_BARIS_GANJIL = new Color(0x3d5a34); // rumput.0
    private static final Color WARNA_PILIH = new Color(0x4f8a4b);       // leaf.1, baris terpilih

    private final JendelaUtama jendela;
    private final PemutarSuara pemutar;
    private final KontrakMenuPresenter presenter;

    private JTextField fieldUsername;
    private JLabel labelPeringatan;
    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JButton tombolPlay;
    private JButton tombolQuit;
    // Disembunyikan saat layar Option tampil: papan Option punya tombol Back sendiri.
    private JPanel barisUsername;
    private JPanel bawah;
    private CardLayout tataTengah;
    private JPanel wadahTengah;

    // Cache latar yang sudah diperbesar ke ukuran piksel layar (PanelGame.gambarLatarTerskala).
    // Hanya disentuh paintComponent di EDT, jadi tidak perlu volatile.
    private BufferedImage latarTerskala;

    /**
     * Menyusun seluruh isi menu: judul, isian username, tabel tachievement, kartu Option, dan tombol Play/Option/Quit,
     * lalu menyalakan Timer penggerak animasi latar. Presenter dibuat di sini; isi tabel dimuat terpisah (presenter.muatData).
     */
    public PanelMenu(JendelaUtama jendela, PemutarSuara pemutar) {
        this.jendela = jendela;
        this.pemutar = pemutar;
        this.presenter = new MenuPresenterImpl(this);

        // Bagian tengah BorderLayout mendapat sisa ruang, cocok untuk tabel yang tingginya bebas.
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 120, 20, 120)); // atas, kiri, bawah, kanan

        // Font dimuat sekali di sini; deriveFont hanya membuat salinan dengan ukuran lain.
        Font fontMenu = muatFont();
        Font fontIsi = fontMenu.deriveFont(18f);

        // Atas: judul dan input username.
        JLabel judul = new JLabel("ECO WARRIOR", SwingConstants.CENTER);
        judul.setFont(fontMenu.deriveFont(90f));
        ImageIcon ikonJudul = ikon(JUDUL, SKALA_JUDUL);
        if (ikonJudul != null) {
            judul.setText(null); // gambar logo menggantikan teks; teks hanya cadangan jika file hilang
            judul.setIcon(ikonJudul);
        }

        JLabel labelUsername = new JLabel("Username");
        labelUsername.setFont(fontIsi);
        labelUsername.setForeground(Color.WHITE); // latar menu gelap (langit malam), teks hitam bawaan tak terbaca
        fieldUsername = new JTextField(20);
        fieldUsername.setFont(fontIsi);
        JPanel barisIsian = new JPanel(); // FlowLayout bawaan: komponen berjajar di tengah
        barisIsian.setOpaque(false); // panel transparan agar latar dari paintComponent terlihat
        barisIsian.add(labelUsername);
        barisIsian.add(fieldUsername);

        // Peringatan validasi username tampil sebagai teks di atas papan kayu di bawah isian, bukan jendela pop-up.
        // Teks saja tak terbaca di atas rumput, jadi papan digambar di belakangnya — hanya saat ada pesan.
        // Diisi " " (bukan "") dan tinggi tetap → ruangnya sudah dipesan, tata letak tidak bergeser saat pesan muncul.
        labelPeringatan = new JLabel(" ", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                if (!getText().isBlank()) {
                    Dimension u = UKURAN_PAPAN_PERINGATAN;
                    int x = (getWidth() - u.width) / 2; // label selebar baris, papan di tengahnya
                    int y = (getHeight() - u.height) / 2;
                    if (PAPAN_PERINGATAN != null) {
                        g.drawImage(PAPAN_PERINGATAN, x, y, u.width, u.height, null);
                    } else {
                        g.setColor(WARNA_KAYU_GELAP); // cadangan jika file sprite hilang
                        g.fillRect(x, y, u.width, u.height);
                    }
                }
                super.paintComponent(g); // teks digambar di atas papan
            }
        };
        labelPeringatan.setPreferredSize(UKURAN_PAPAN_PERINGATAN);
        labelPeringatan.setFont(fontIsi.deriveFont(16f));
        labelPeringatan.setForeground(new Color(255, 90, 70)); // merah terang: kontras di atas rumput gelap

        // Satu wadah untuk isian + peringatan agar keduanya ikut disembunyikan saat layar Option tampil.
        barisUsername = new JPanel(new BorderLayout());
        barisUsername.setOpaque(false);
        barisUsername.add(barisIsian, BorderLayout.CENTER);
        barisUsername.add(labelPeringatan, BorderLayout.SOUTH);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.NORTH);
        atas.add(barisUsername, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        // Tengah: tabel tachievement, mulai tanpa baris.
        modelTabel = new DefaultTableModel(new String[] {"Username", "Achievement", "Destroyer", "Fire"}, 0);
        tabel = new JTable(modelTabel);
        tabel.setDefaultEditor(Object.class, null); // tanpa editor sel, tabel hanya bisa dibaca
        tabel.setFont(fontIsi);
        tabel.getTableHeader().setFont(fontIsi);
        tabel.setRowHeight(26); // tinggi baris bawaan terlalu sempit untuk font 18
        // Lebar tabel tetap 600 px di tengah agar tabel tidak melebar sepanjang layar dan latar tetap terlihat.
        // GridBagLayout: fill VERTICAL + weighty 1 → tinggi ikut sisa ruang, lebar memakai preferredSize.
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setPreferredSize(new Dimension(LEBAR_TABEL, 0));
        hiasTabel(gulir);
        GridBagConstraints aturan = new GridBagConstraints();
        aturan.fill = GridBagConstraints.VERTICAL;
        aturan.weighty = 1;
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        tengah.add(gulir, aturan);

        // Bagian tengah berganti kartu: tabel (bawaan) atau layar Option. CardLayout dipakai lagi (seperti
        // JendelaUtama) agar latar menu beranimasi tetap terlihat di belakang papan Option.
        tataTengah = new CardLayout();
        wadahTengah = new JPanel(tataTengah);
        wadahTengah.setOpaque(false);
        wadahTengah.add(tengah, KARTU_TABEL);
        wadahTengah.add(new PanelOpsi(pemutar, fontMenu, () -> tampilkanOpsi(false)), KARTU_OPSI);
        add(wadahTengah, BorderLayout.CENTER);

        // Bawah: tombol.
        tombolPlay = new JButton("Play");
        JButton tombolOption = new JButton("Option");
        tombolQuit = new JButton("Quit");
        tombolPlay.setFont(fontIsi);
        tombolOption.setFont(fontIsi);
        tombolQuit.setFont(fontIsi);
        pasangGambarTombol(tombolPlay, PLAY, PLAY_HOVER);
        pasangGambarTombol(tombolOption, OPTION, OPTION_HOVER);
        pasangGambarTombol(tombolQuit, QUIT, QUIT_HOVER);
        tombolPlay.addActionListener(e -> {
            pemutar.mainkan(JenisSuara.TOMBOL);
            presenter.playDiklik(fieldUsername.getText());
        });
        // Option hanya mengganti tampilan (tanpa data Model), jadi ditangani View sendiri, tidak lewat Presenter.
        tombolOption.addActionListener(e -> {
            pemutar.mainkan(JenisSuara.TOMBOL);
            tampilkanOpsi(true);
        });
        // Quit tanpa efek suara: aplikasi langsung tertutup sebelum suaranya sempat terdengar.
        tombolQuit.addActionListener(e -> presenter.quitDiklik());

        bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.add(tombolPlay);
        bawah.add(tombolOption);
        bawah.add(tombolQuit);
        add(bawah, BorderLayout.SOUTH);

        // Penggerak animasi latar. Swing Timer (bukan Thread game) karena hanya memicu gambar ulang tanpa logika,
        // dan aksinya berjalan di EDT sehingga aman memanggil repaint. isShowing: tidak menggambar saat layar game tampil.
        // Posisi unit dan frame api dihitung dari jam di paintComponent, jadi Timer tidak menyimpan state apa pun.
        new Timer(MS_PER_GAMBAR, e -> {
            if (isShowing()) {
                repaint();
            }
        }).start();
    }

    /**
     * Latar digambar sebelum komponen anak. Skala "cover": dibesarkan seragam sampai menutup panel
     * (rasio gambar tidak berubah), kelebihan di satu sisi terpotong rata di tengah.
     * Api dan unit memakai skala dan geseran yang sama, jadi tetap menempel di tempatnya pada latar.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // mengisi warna latar bawaan dulu, cadangan jika LATAR null
        if (LATAR == null) {
            return;
        }
        double skala = Math.max((double) getWidth() / LATAR.getWidth(), (double) getHeight() / LATAR.getHeight());
        int lebar = (int) Math.ceil(LATAR.getWidth() * skala);
        int tinggi = (int) Math.ceil(LATAR.getHeight() * skala);
        int kiri = (getWidth() - lebar) / 2;
        int atas = (getHeight() - tinggi) / 2;
        // Lewat cache yang sudah diperbesar (sama dengan PanelGame): menu digambar ulang tiap 33 ms, jadi latar tidak
        // diperbesar ulang tiap frame, hanya disalin. Cache dibuat ulang saat ukuran jendela berubah.
        latarTerskala = PanelGame.gambarLatarTerskala((Graphics2D) g, LATAR, latarTerskala, kiri, atas, lebar, tinggi);

        long ms = System.currentTimeMillis(); // dibaca sekali agar semua objek satu frame memakai waktu yang sama

        // Api: frame dipilih dari jam; (x + y) menggeser fase tiap api agar tidak berkedip serempak (seperti PanelGame).
        for (int[] pos : POSISI_API) {
            long langkah = ms / MS_PER_FRAME_API + pos[0] + pos[1];
            gambarSprite(g, API[(int) (langkah % API.length)], kiri, atas, skala, pos[0], pos[1], false);
        }

        // Unit: bolak-balik di jalurnya. tempuh = total jarak yang sudah dijalani sejak jam 0; sisa bagi 2 × panjang
        // jalur menentukan posisi dalam satu putaran (berangkat lalu pulang).
        for (int i = 0; i < JALUR_UNIT.length; i++) {
            int[] jalur = JALUR_UNIT[i];
            int dx = jalur[3] - jalur[1];
            int dy = jalur[4] - jalur[2];
            double panjang = Math.hypot(dx, dy);
            double tempuh = ms / 1000.0 * jalur[5] + i * SELISIH_FASE;
            double dalamPutaran = tempuh % (2 * panjang);
            boolean pulang = dalamPutaran > panjang;
            double t = (pulang ? 2 * panjang - dalamPutaran : dalamPutaran) / panjang; // 0 di titik 1, 1 di titik 2
            // Sprite asli menghadap kanan: dibalik jika sedang bergerak ke kiri.
            boolean hadapKiri = (dx < 0) != pulang;
            // Frame langkah mengikuti jarak tempuh, sama dengan PanelGame.gambarUnit.
            // Cast ke long, bukan int: tempuh dihitung dari jam (±10^10 px), hasil baginya melebihi Integer.MAX_VALUE,
            // dan (int) dari double sebesar itu selalu Integer.MAX_VALUE → frame tidak pernah berganti (kaki diam).
            int langkah = (int) ((long) (tempuh / PIKSEL_PER_LANGKAH) % PanelGame.URUTAN_LANGKAH.length);
            BufferedImage frame = ANIMASI_UNIT[jalur[0]][PanelGame.URUTAN_LANGKAH[langkah]];
            gambarSprite(g, frame, kiri, atas, skala, jalur[1] + dx * t, jalur[2] + dy * t, hadapKiri);
        }
    }

    /**
     * Sprite dengan pojok kiri atas (x, y) dalam koordinat gambar latar, dibesarkan seperti latar.
     * cermin: kotak tujuan ditulis kanan → kiri sehingga Java2D membalik gambar horizontal.
     */
    private static void gambarSprite(Graphics g, BufferedImage img, int kiri, int atas, double skala,
            double x, double y, boolean cermin) {
        if (img == null) {
            return; // file hilang: objek ini dilewati, latar tetap tampil
        }
        int x1 = kiri + (int) (x * skala);
        int y1 = atas + (int) (y * skala);
        int x2 = x1 + (int) Math.ceil(img.getWidth() * skala);
        int y2 = y1 + (int) Math.ceil(img.getHeight() * skala);
        g.drawImage(img, cermin ? x2 : x1, y1, cermin ? x1 : x2, y2, 0, 0, img.getWidth(), img.getHeight(), null);
    }

    /**
     * Tabel bergaya papan kayu di hutan: bingkai kayu berlapis, header kayu bertulisan emas,
     * baris hijau selang-seling (zebra) agar mudah dibaca. Hanya tampilan; data tetap dari Presenter.
     */
    private void hiasTabel(JScrollPane gulir) {
        // Renderer isi: dipanggil Swing untuk setiap sel saat menggambar, jadi warna bisa bergantung pada nomor baris.
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean terpilih,
                    boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, terpilih, false, baris, kolom); // false: tanpa kotak fokus sel
                if (terpilih) {
                    setBackground(WARNA_PILIH);
                } else {
                    setBackground(baris % 2 == 0 ? WARNA_BARIS_GENAP : WARNA_BARIS_GANJIL);
                }
                setForeground(WARNA_TEKS);
                setHorizontalAlignment(kolom == 0 ? LEFT : CENTER); // username rata kiri, angka di tengah
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        // Renderer header: renderer bawaan Look and Feel mengabaikan setBackground, jadi diganti sendiri.
        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false); // kolom tidak bisa digeser agar urutan tetap seperti contoh soal
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean terpilih,
                    boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, false, false, baris, kolom);
                setFont(header.getFont()); // super memakai font tabel, header punya font sendiri
                setBackground(WARNA_PAPAN);
                setForeground(WARNA_EMAS);
                setHorizontalAlignment(CENTER);
                // Garis bawah gelap = celah antara papan header dan isi; padding atas-bawah menambah tinggi header.
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 3, 0, WARNA_KAYU_GELAP),
                        BorderFactory.createEmptyBorder(6, 4, 6, 4)));
                return this;
            }
        });

        tabel.setShowGrid(false); // garis grid abu-abu bawaan diganti pembeda warna zebra
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setFillsViewportHeight(true); // area kosong di bawah baris terakhir ikut berwarna hijau
        tabel.setBackground(WARNA_BARIS_GANJIL);
        gulir.getViewport().setBackground(WARNA_BARIS_GANJIL);

        // Bingkai kayu tiga lapis (luar → dalam): garis tepi gelap, papan kayu 6 px, celah kayu gelap.
        gulir.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNA_GARIS, 3),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(6, 6, 6, 6, WARNA_PAPAN),
                        BorderFactory.createLineBorder(WARNA_KAYU_GELAP, 2))));

        // Scrollbar: UI Metal bawaan diganti BasicScrollBarUI yang digambar sendiri (rata, tanpa gradasi)
        // agar serasi dengan pixel art: jalur kayu gelap, pegangan papan kayu yang terang saat disorot mouse.
        // Pojok kosong di kanan header (di atas scrollbar) diisi warna kayu header; bawaannya putih.
        JPanel pojok = new JPanel();
        pojok.setBackground(WARNA_PAPAN);
        gulir.setCorner(JScrollPane.UPPER_RIGHT_CORNER, pojok);

        JScrollBar batang = gulir.getVerticalScrollBar();
        batang.setPreferredSize(new Dimension(14, 0)); // lebar 14 px; tinggi diatur JScrollPane
        batang.setUI(new BasicScrollBarUI() {
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(WARNA_KAYU_GELAP);
                g.fillRect(r.x, r.y, r.width, r.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty()) {
                    return; // semua baris muat, pegangan tidak perlu digambar
                }
                g.setColor(WARNA_GARIS); // garis tepi 1 px
                g.fillRect(r.x + 1, r.y, r.width - 2, r.height);
                g.setColor(isThumbRollover() ? WARNA_PAPAN_TERANG : WARNA_PAPAN);
                g.fillRect(r.x + 2, r.y + 1, r.width - 4, r.height - 2);
            }

            // Tombol panah atas/bawah dihilangkan; menggulir cukup lewat roda mouse atau menyeret pegangan.
            @Override
            protected JButton createDecreaseButton(int arah) {
                return tombolKosong();
            }

            @Override
            protected JButton createIncreaseButton(int arah) {
                return tombolKosong();
            }
        });
    }

    /**
     * Berpindah antara tabel (false) dan layar Option (true). Baris username dan tombol bawah ikut disembunyikan
     * agar papan Option mendapat ruang tengah yang lebih tinggi dan tidak ada dua tombol "keluar" sekaligus.
     */
    private void tampilkanOpsi(boolean tampil) {
        tataTengah.show(wadahTengah, tampil ? KARTU_OPSI : KARTU_TABEL);
        barisUsername.setVisible(!tampil);
        bawah.setVisible(!tampil);
    }

    /** Tombol berukuran 0×0: BasicScrollBarUI wajib punya tombol panah, ini cara menyembunyikannya. */
    private static JButton tombolKosong() {
        JButton tombol = new JButton();
        tombol.setPreferredSize(new Dimension(0, 0));
        return tombol;
    }

    /** Sprite dibesarkan bilangan bulat dengan SCALE_REPLICATE (nearest neighbor) agar pixel art tidak buram. */
    private static ImageIcon ikon(BufferedImage gambar, int skala) {
        if (gambar == null) {
            return null;
        }
        return new ImageIcon(gambar.getScaledInstance(gambar.getWidth() * skala, gambar.getHeight() * skala,
                Image.SCALE_REPLICATE));
    }

    /**
     * Mengganti tampilan JButton bawaan dengan sprite papan kayu; rollover icon = frame hover.
     * Jika salah satu gambar hilang, tombol teks biasa dibiarkan agar tetap bisa diklik.
     */
    static void pasangGambarTombol(JButton tombol, BufferedImage normal, BufferedImage hover) {
        if (normal == null || hover == null) {
            return;
        }
        tombol.setText(null);
        tombol.setIcon(ikon(normal, SKALA_TOMBOL));
        tombol.setRolloverIcon(ikon(hover, SKALA_TOMBOL));
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(false); // tanpa kotak abu-abu Look and Feel di belakang sprite
        tombol.setFocusPainted(false);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Font hasil createFont berukuran 1pt; jika file hilang atau rusak, pakai SansSerif agar menu tetap tampil.
     * Static package-private agar PanelGame (HUD) memakai font yang sama tanpa menulis ulang pemuatnya.
     */
    static Font muatFont() {
        return muatFont(PATH_FONT);
    }

    /** Sama seperti muatFont(), tetapi dari file font lain (dipakai HUD game untuk font piksel Upheaval). */
    static Font muatFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (IOException | FontFormatException e) {
            System.err.println("Font menu gagal dimuat, memakai SansSerif: " + e.getMessage());
            return new Font("SansSerif", Font.PLAIN, 1);
        }
    }

    /** Dipanggil JendelaUtama setiap menu ditampilkan. */
    public void segarkan() {
        presenter.muatData();
    }

    @Override
    public void tampilkanData(List<DataAchievement> daftar) {
        modelTabel.setRowCount(0); // kosongkan dulu agar data tidak dobel saat menu dibuka ulang
        for (DataAchievement d : daftar) {
            // Urutan kolom mengikuti contoh tampilan di soal.
            modelTabel.addRow(new Object[] {d.getUsername(), d.getAchievement(), d.getDestroyer(), d.getFire()});
        }
    }

    @Override
    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Eco Warrior", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void tampilkanPeringatan(String pesan) {
        labelPeringatan.setText(pesan.isEmpty() ? " " : pesan); // " " menjaga tinggi baris tetap
    }

    @Override
    public void bukaLayarGame(String username) {
        jendela.tampilkanGame(username);
    }
}
