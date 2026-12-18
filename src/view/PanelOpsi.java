/*************************************************
 * Filename   : PanelOpsi.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-12-17
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, layar Option di menu awal: papan kayu berisi slider volume musik & efek,
 *              plus tombol Back
 *************************************************/

package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicSliderUI;

/**
 * Salah satu kartu di bagian tengah PanelMenu (bergantian dengan tabel tachievement), sehingga latar menu yang
 * beranimasi tetap terlihat di belakangnya.
 *
 * Pengecualian aturan "aksi diteruskan ke Presenter": volume murni urusan keluaran (View) tanpa data Model,
 * dan Presenter tidak boleh mengenal kelas View PemutarSuara, jadi slider langsung mengatur pemutar.
 */
public class PanelOpsi extends JPanel {

    // Papan kayu yang sama dengan menu jeda di game (bingkai kayu berpaku, isi gelap), digambar 2× seperti tombol.
    private static final BufferedImage PAPAN = PanelGame.muatGambar("papan_jeda");
    private static final BufferedImage BACK = PanelGame.muatGambar("tombol_back");
    private static final BufferedImage BACK_HOVER = PanelGame.muatGambar("tombol_back_hover");
    private static final int SKALA = 2;
    private static final Dimension UKURAN_PAPAN = new Dimension(180 * SKALA, 126 * SKALA);

    // Warna slider dari palet Pixelwright (nama token di komentar); warna lain memakai konstanta PanelMenu.
    private static final Color WARNA_ISI_JALUR = new Color(0xd39b3a); // gold.1, bagian jalur yang sudah terisi
    private static final Color WARNA_SOROT = new Color(0xc9a876);     // kilap atas pegangan

    // Ukuran pegangan slider: papan kayu kecil tegak, cukup besar untuk diseret dengan mouse.
    private static final int LEBAR_PEGANGAN = 14;
    private static final int TINGGI_PEGANGAN = 26;
    private static final int TEBAL_JALUR = 10;

    /**
     * @param saatKembali dipanggil saat tombol Back diklik; PanelMenu yang memutuskan layar apa yang tampil
     *                    (pindah layar urusan View pemilik kartu, bukan panel ini)
     */
    public PanelOpsi(PemutarSuara pemutar, Font font, Runnable saatKembali) {
        setOpaque(false); // transparan agar latar menu terlihat
        setLayout(new GridBagLayout()); // tanpa weight: papan & tombol berkumpul di tengah kartu

        // Papan: GridBagLayout di dalamnya menyusun judul dan dua baris slider dari atas ke bawah.
        JPanel papan = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                if (PAPAN != null) {
                    g.drawImage(PAPAN, 0, 0, getWidth(), getHeight(), null);
                } else {
                    // Cadangan jika sprite hilang: kotak kayu polos dengan isi gelap.
                    g.setColor(PanelMenu.WARNA_PAPAN);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(PanelMenu.WARNA_KAYU_GELAP);
                    g.fillRect(10, 10, getWidth() - 20, getHeight() - 20);
                }
            }
        };
        papan.setOpaque(false); // paintComponent di atas sudah mengisi seluruh papan
        papan.setPreferredSize(UKURAN_PAPAN);

        JLabel judul = new JLabel("OPTION", SwingConstants.CENTER);
        judul.setFont(font.deriveFont(40f));
        judul.setForeground(PanelMenu.WARNA_EMAS); // sama dengan judul "JEDA" di menu jeda game

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 3;
        c.insets = new Insets(0, 0, 24, 0);
        papan.add(judul, c);

        c.gridwidth = 1;
        c.insets = new Insets(6, 0, 6, 0);
        tambahBarisVolume(papan, c, 1, "Musik", font, pemutar.getVolumeMusik(), false, pemutar::setVolumeMusik);
        tambahBarisVolume(papan, c, 2, "Efek", font, pemutar.getVolumeEfek(), true, nilai -> {
            pemutar.setVolumeEfek(nilai);
            pemutar.mainkan(JenisSuara.TOMBOL); // contoh bunyi agar volume efek bisa dinilai
        });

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

    /**
     * Satu baris papan: label | slider | persen.
     *
     * @param baris      baris GridBagLayout (0 = judul)
     * @param tungguLepas true: volume diatur saat slider dilepas, bukan selama digeser. Dipakai slider efek
     *                    agar contoh bunyinya tidak diputar puluhan kali; musik langsung terdengar selama digeser.
     * @param pengatur   menerima volume 0..1
     */
    private void tambahBarisVolume(JPanel papan, GridBagConstraints c, int baris, String teks, Font font,
            float volumeAwal, boolean tungguLepas, Consumer<Float> pengatur) {
        c.gridy = baris;

        JLabel label = new JLabel(teks);
        label.setFont(font.deriveFont(20f));
        label.setForeground(PanelMenu.WARNA_TEKS);
        label.setPreferredSize(new Dimension(70, 30)); // lebar tetap agar kedua slider sejajar

        JSlider slider = buatSlider(volumeAwal);

        JLabel persen = new JLabel(slider.getValue() + "%", SwingConstants.RIGHT);
        persen.setFont(font.deriveFont(18f));
        persen.setForeground(PanelMenu.WARNA_EMAS);
        persen.setPreferredSize(new Dimension(52, 30)); // muat "100%" tanpa menggeser slider

        slider.addChangeListener(e -> {
            persen.setText(slider.getValue() + "%");
            if (!tungguLepas || !slider.getValueIsAdjusting()) {
                pengatur.accept(slider.getValue() / 100f);
            }
        });

        c.gridx = 0;
        papan.add(label, c);
        c.gridx = 1;
        papan.add(slider, c);
        c.gridx = 2;
        papan.add(persen, c);
    }

    /** Slider 0–100 bergaya kayu: jalur parit gelap terisi emas, pegangan papan kayu kecil. */
    private static JSlider buatSlider(float volumeAwal) {
        JSlider slider = new JSlider(0, 100, Math.round(volumeAwal * 100));
        slider.setOpaque(false);
        slider.setFocusable(false); // tanpa kotak fokus bawaan
        slider.setPreferredSize(new Dimension(180, TINGGI_PEGANGAN + 4));
        slider.setUI(new BasicSliderUI(slider) {
            @Override
            protected Dimension getThumbSize() {
                return new Dimension(LEBAR_PEGANGAN, TINGGI_PEGANGAN);
            }

            @Override
            public void paintTrack(Graphics g) {
                Rectangle r = trackRect;
                int y = r.y + (r.height - TEBAL_JALUR) / 2;
                int xPegangan = thumbRect.x + thumbRect.width / 2;
                // Parit kayu: garis tepi gelap, isi kayu tua, lalu bagian kiri pegangan diisi emas.
                g.setColor(PanelMenu.WARNA_GARIS);
                g.fillRect(r.x, y, r.width, TEBAL_JALUR);
                g.setColor(PanelMenu.WARNA_KAYU_GELAP);
                g.fillRect(r.x + 2, y + 2, r.width - 4, TEBAL_JALUR - 4);
                g.setColor(WARNA_ISI_JALUR);
                g.fillRect(r.x + 2, y + 2, Math.max(0, xPegangan - r.x - 2), TEBAL_JALUR - 4);
            }

            @Override
            public void paintThumb(Graphics g) {
                Rectangle r = thumbRect;
                // Papan kecil: garis tepi 2 px, isi kayu (lebih terang saat disorot/diseret), kilap di atas.
                g.setColor(PanelMenu.WARNA_GARIS);
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(isDragging() ? PanelMenu.WARNA_PAPAN_TERANG : PanelMenu.WARNA_PAPAN);
                g.fillRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
                g.setColor(WARNA_SOROT);
                g.fillRect(r.x + 2, r.y + 2, r.width - 4, 2);
                // Satu garis serat di tengah pegangan, gaya serat kayu tombol.
                g.setColor(PanelMenu.WARNA_GARIS);
                g.fillRect(r.x + 5, r.y + r.height / 2, r.width - 10, 1);
            }

            @Override
            public void paintFocus(Graphics g) {
                // Kotak fokus bawaan LAF dihilangkan; slider memang tidak bisa difokus.
            }
        });
        return slider;
    }
}
