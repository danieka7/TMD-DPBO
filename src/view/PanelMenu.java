/*************************************************
 * Filename   : PanelMenu.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, tampilan menu awal (username, tabel tachievement, Play, Quit)
 *************************************************/

package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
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
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import model.entity.DataAchievement;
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
    private static final BufferedImage LATAR = PanelGame.muatGambar("menu_latar");
    private static final BufferedImage JUDUL = PanelGame.muatGambar("menu_judul");
    private static final BufferedImage PLAY = PanelGame.muatGambar("tombol_play");
    private static final BufferedImage PLAY_HOVER = PanelGame.muatGambar("tombol_play_hover");
    private static final BufferedImage QUIT = PanelGame.muatGambar("tombol_quit");
    private static final BufferedImage QUIT_HOVER = PanelGame.muatGambar("tombol_quit_hover");

    // Pembesaran sprite: judul 216×40 → 648×120 (setara font judul lama 90 pt), tombol 96×30 → 192×60.
    private static final int SKALA_JUDUL = 3;
    private static final int SKALA_TOMBOL = 2;
    private static final int LEBAR_TABEL = 600;

    // Warna tabel diambil dari palet Pixelwright proyek (nama token di komentar) agar serasi dengan sprite.
    private static final Color WARNA_GARIS = new Color(0x1d1922);       // outline
    private static final Color WARNA_PAPAN = new Color(0x7d6045);       // tanah.1, kayu bingkai & header
    private static final Color WARNA_PAPAN_TERANG = new Color(0xa08158); // tanah.2, pegangan scroll saat disorot
    private static final Color WARNA_KAYU_GELAP = new Color(0x3e2a22);  // leather.0, celah papan
    private static final Color WARNA_EMAS = new Color(0xf3d27a);        // gold.2, teks header
    private static final Color WARNA_TEKS = new Color(0xf4f1e8);        // eye, teks isi
    private static final Color WARNA_BARIS_GENAP = new Color(0x2f5233); // leaf.0
    private static final Color WARNA_BARIS_GANJIL = new Color(0x3d5a34); // rumput.0
    private static final Color WARNA_PILIH = new Color(0x4f8a4b);       // leaf.1, baris terpilih

    private final JendelaUtama jendela;
    private final KontrakMenuPresenter presenter;

    private JTextField fieldUsername;
    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JButton tombolPlay;
    private JButton tombolQuit;

    public PanelMenu(JendelaUtama jendela) {
        this.jendela = jendela;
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
        JPanel barisUsername = new JPanel(); // FlowLayout bawaan: komponen berjajar di tengah
        barisUsername.setOpaque(false); // panel transparan agar latar dari paintComponent terlihat
        barisUsername.add(labelUsername);
        barisUsername.add(fieldUsername);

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
        add(tengah, BorderLayout.CENTER);

        // Bawah: tombol.
        tombolPlay = new JButton("Play");
        tombolQuit = new JButton("Quit");
        tombolPlay.setFont(fontIsi);
        tombolQuit.setFont(fontIsi);
        pasangGambarTombol(tombolPlay, PLAY, PLAY_HOVER);
        pasangGambarTombol(tombolQuit, QUIT, QUIT_HOVER);
        tombolPlay.addActionListener(e -> presenter.playDiklik(fieldUsername.getText()));
        tombolQuit.addActionListener(e -> presenter.quitDiklik());

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.add(tombolPlay);
        bawah.add(tombolQuit);
        add(bawah, BorderLayout.SOUTH);
    }

    /**
     * Latar digambar sebelum komponen anak. Skala "cover": dibesarkan seragam sampai menutup panel
     * (rasio gambar tidak berubah), kelebihan di satu sisi terpotong rata di tengah.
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
        // Interpolasi bawaan Graphics2D adalah nearest neighbor, jadi piksel tetap tajam saat dibesarkan.
        g.drawImage(LATAR, (getWidth() - lebar) / 2, (getHeight() - tinggi) / 2, lebar, tinggi, null);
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
    private static void pasangGambarTombol(JButton tombol, BufferedImage normal, BufferedImage hover) {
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
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(PATH_FONT));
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
    public void bukaLayarGame(String username) {
        jendela.tampilkanGame(username);
    }
}
