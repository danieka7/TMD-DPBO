/*
 * Saya Dani Eka Saputra dengan NIM 2501158 sebagai manusia yang berTuhan, saya mengerjakan
 * evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/*************************************************
 * Filename   : Main.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : program utama, memanggil modul view sebagai tampilan
 *************************************************/


import javax.swing.SwingUtilities;

import view.JendelaUtama;

/**
 * Titik masuk program; sesuai soal, Main hanya memanggil View. Dari folder TMD (Windows):
 *   javac -d bin -cp "lib/*" src/Main.java src/model/database/*.java src/model/entity/*.java src/presenter/*.java src/view/*.java
 *   java -cp "bin;lib/*" Main
 */
public class Main {

    /** Membuka jendela utama (menu awal). Argumen baris perintah tidak dipakai. */
    public static void main(String[] args) {
        // Komponen Swing hanya aman dibuat di EDT, jadi jendela dijadwalkan lewat invokeLater.
        SwingUtilities.invokeLater(() -> new JendelaUtama().setVisible(true));
    }
}
