/*************************************************
 * Filename   : PanelKredit.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-18
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, layar Kredit di menu awal: papan kayu berisi daftar pembuat program dan aset
 *              (sprite, font, musik, efek suara), plus tombol Back
 *************************************************/

package view;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Kartu ketiga di bagian tengah PanelMenu (selain tabel tachievement dan layar Option), disusun seperti PanelOpsi.
 *
 * Isi kredit ditulis langsung di View: teks tetap tanpa data Model maupun aksi, jadi tidak lewat Presenter.
 * Sumber kebenarannya assets/KREDIT.md; jika aset diganti, perbarui keduanya.
 */
public class PanelKredit extends JPanel {

    // Papan layar Game Over bagian hasil (332×150), digambar 2×: lebih lebar dari papan_jeda agar daftar muat.
    private static final BufferedImage PAPAN = PanelGame.muatGambar("papan_hasil");
    private static final BufferedImage BACK = PanelGame.muatGambar("tombol_back");
    private static final BufferedImage BACK_HOVER = PanelGame.muatGambar("tombol_back_hover");
    private static final int SKALA = 2;
    private static final Dimension UKURAN_PAPAN = new Dimension(332 * SKALA, 150 * SKALA);

    // {bagian, pembuat}: kolom kiri emas, kolom kanan teks terang.
    private static final String[][] DAFTAR = {
        {"Program & desain", "Dani Eka Saputra (NIM 2501158)"},
        {"Sprite & latar", "digenerate AI menggunakan Pixelwright"},
        {"Font HUD", "Upheaval TT - Brian Kent"},
        {"Font menu", "Coolvetica - Ray Larabie"},
        {"Efek suara", "Arcade Sound FX Pack - Chequered Ink (CC0)"},
        {"Musik menu", "8bit Music for Game - annoyedCactus"},
        {"Musik game", "Alien Ambush - NoahBroah"},
        {"Game Over", "8-Bit Game Over - Chisper"},
        {"Naik pangkat", "Game Bonus 02 - Universfield"}
    };
    // Lisensi bersama empat file terakhir (Pixabay), cukup sekali di baris bawah.
    private static final String CATATAN = "Musik & efek dari Pixabay (Pixabay Content License)";

    /**
     * @param saatKembali dipanggil saat tombol Back diklik; PanelMenu yang memutuskan layar apa yang tampil
     */
    public PanelKredit(PemutarSuara pemutar, Font font, Runnable saatKembali) {
        setOpaque(false); // transparan agar latar menu terlihat
        setLayout(new GridBagLayout()); // tanpa weight: papan & tombol berkumpul di tengah kartu

        JPanel papan = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                if (PAPAN != null) {
                    g.drawImage(PAPAN, 0, 0, getWidth(), getHeight(), null);
                } else {
                    // Cadangan jika sprite hilang: kotak kayu polos dengan isi gelap, sama seperti PanelOpsi.
                    g.setColor(PanelMenu.WARNA_PAPAN);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(PanelMenu.WARNA_KAYU_GELAP);
                    g.fillRect(10, 10, getWidth() - 20, getHeight() - 20);
                }
            }
        };
        papan.setOpaque(false); // paintComponent di atas sudah mengisi seluruh papan
        papan.setPreferredSize(UKURAN_PAPAN);

        JLabel judul = new JLabel("KREDIT", SwingConstants.CENTER);
        judul.setFont(font.deriveFont(32f));
        judul.setForeground(PanelMenu.WARNA_EMAS); // sama dengan judul "OPTION"

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 8, 0);
        papan.add(judul, c);

        // Baris daftar: kolom kiri rata kanan, kolom kanan rata kiri, dipisah celah 16 px.
        Font fontIsi = font.deriveFont(15f);
        c.gridwidth = 1;
        for (int i = 0; i < DAFTAR.length; i++) {
            c.gridy = i + 1;

            JLabel bagian = new JLabel(DAFTAR[i][0]);
            bagian.setFont(fontIsi);
            bagian.setForeground(PanelMenu.WARNA_EMAS);
            c.gridx = 0;
            c.anchor = GridBagConstraints.EAST;
            c.insets = new Insets(1, 0, 1, 16);
            papan.add(bagian, c);

            JLabel pembuat = new JLabel(DAFTAR[i][1]);
            pembuat.setFont(fontIsi);
            pembuat.setForeground(PanelMenu.WARNA_TEKS);
            c.gridx = 1;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(1, 0, 1, 0);
            papan.add(pembuat, c);
        }

        JLabel catatan = new JLabel(CATATAN, SwingConstants.CENTER);
        catatan.setFont(font.deriveFont(13f));
        catatan.setForeground(PanelMenu.WARNA_PAPAN_TERANG); // kayu terang: keterangan, kalah menonjol dari isi
        c.gridx = 0;
        c.gridy = DAFTAR.length + 1;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(8, 0, 0, 0);
        papan.add(catatan, c);

        JButton tombolBack = new JButton("Back");
        tombolBack.setFont(font.deriveFont(18f));
        PanelMenu.pasangGambarTombol(tombolBack, BACK, BACK_HOVER);
        tombolBack.addActionListener(e -> {
            pemutar.mainkan(JenisSuara.TOMBOL);
            saatKembali.run();
        });

        GridBagConstraints luar = new GridBagConstraints();
        luar.gridx = 0;
        add(papan, luar);
        luar.insets = new Insets(16, 0, 0, 0);
        add(tombolBack, luar);
    }
}
