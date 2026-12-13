/*************************************************
 * Filename   : JendelaUtama.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package view, JFrame utama yang berpindah antara menu dan permainan
 *************************************************/

package view;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.GraphicsDevice;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Satu-satunya JFrame: menu dan game adalah dua kartu CardLayout di jendela yang sama.
 * Pindah layar adalah urusan tampilan, jadi ditangani di View, bukan Presenter.
 */
public class JendelaUtama extends JFrame {

    private static final String KARTU_MENU = "menu";
    private static final String KARTU_GAME = "game";

    private CardLayout tataKartu;
    private JPanel wadah;
    private PanelMenu panelMenu;
    private PanelGame panelGame;

    public JendelaUtama() {
        super("Eco Warrior");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        tataKartu = new CardLayout();
        wadah = new JPanel(tataKartu);

        panelMenu = new PanelMenu(this);
        panelGame = new PanelGame(this);
        wadah.add(panelMenu, KARTU_MENU);
        wadah.add(panelGame, KARTU_GAME);

        // Bingkai tanpa layout manager agar posisi & ukuran wadah diatur sendiri: selalu 16:9 di tengah, sisanya pita hitam.
        JPanel bingkai = new JPanel(null);
        bingkai.setBackground(Color.BLACK);
        bingkai.setPreferredSize(wadah.getPreferredSize());
        bingkai.add(wadah);
        bingkai.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                aturUkuranWadah(e.getComponent().getWidth(), e.getComponent().getHeight());
            }
        });
        add(bingkai);

        // pack() memberi ukuran saat jendela di-restore; MAXIMIZED_BOTH membuatnya memenuhi layar tanpa menutupi taskbar.
        pack();
        setLocationRelativeTo(null); // null = tengah layar
        setExtendedState(MAXIMIZED_BOTH);

        // Key binding di root pane berlaku di kartu mana pun yang sedang tampil.
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), "gantiFullscreen");
        getRootPane().getActionMap().put("gantiFullscreen", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gantiFullscreen();
            }
        });

        tampilkanMenu();
    }

    /** Persegi panjang 16:9 terbesar yang muat di bingkai, diletakkan di tengah. */
    private void aturUkuranWadah(int lebarBingkai, int tinggiBingkai) {
        int lebar = Math.min(lebarBingkai, tinggiBingkai * 16 / 9);
        int tinggi = lebar * 9 / 16;
        wadah.setBounds((lebarBingkai - lebar) / 2, (tinggiBingkai - tinggi) / 2, lebar, tinggi);
        wadah.validate(); // tanpa layout manager di induk, isi wadah tidak otomatis ditata ulang
    }

    /** F11: bolak-balik fullscreen (tanpa bingkai, menutupi taskbar) ↔ windowed yang dimaksimalkan. */
    private void gantiFullscreen() {
        GraphicsDevice layar = getGraphicsConfiguration().getDevice();
        boolean sedangFullscreen = layar.getFullScreenWindow() == this;

        // setUndecorated hanya boleh dipanggil saat jendela tidak displayable, jadi dispose() dulu.
        dispose();
        if (sedangFullscreen) {
            layar.setFullScreenWindow(null);
            setUndecorated(false);
            setExtendedState(MAXIMIZED_BOTH);
            setVisible(true);
        } else {
            setUndecorated(true);
            layar.setFullScreenWindow(this); // sekaligus menampilkan jendela
        }
    }

    /** Tabel dimuat ulang karena data bisa berubah setelah bermain. */
    public void tampilkanMenu() {
        tataKartu.show(wadah, KARTU_MENU);
        panelMenu.segarkan();
    }

    public void tampilkanGame(String username) {
        tataKartu.show(wadah, KARTU_GAME);
        panelGame.mulai(username);
    }
}
