/*************************************************
 * Filename   : TabelAchievement.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.database untuk mengakses tabel tachievement
 *************************************************/

package model.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.entity.DataAchievement;

/**
 * Semua query ke tabel tachievement. Username berasal dari input pengguna, jadi selalu lewat PreparedStatement.
 * SQLException dilempar ke Presenter, yang memilih pesan untuk pengguna.
 */
public class TabelAchievement {

    /** Urut dari achievement terbesar; dipanggil setiap menu tampil. */
    public List<DataAchievement> ambilSemua() throws SQLException {
        String sql = "SELECT username, destroyer, fire, achievement FROM tachievement "
                   + "ORDER BY achievement DESC";
        List<DataAchievement> daftar = new ArrayList<>();

        // Ketiga resource tertutup otomatis walaupun terjadi exception.
        try (Connection koneksi = KoneksiDB.getKoneksi();
             PreparedStatement perintah = koneksi.prepareStatement(sql);
             ResultSet hasil = perintah.executeQuery()) {

            while (hasil.next()) {
                daftar.add(new DataAchievement(
                        hasil.getString("username"),
                        hasil.getInt("destroyer"),
                        hasil.getInt("fire"),
                        hasil.getInt("achievement")));
            }
        }
        return daftar;
    }

    /** Dipanggil saat Play diklik (soal); username yang sudah ada dibiarkan. */
    public void daftarkanJikaBelum(String username) throws SQLException {
        // INSERT IGNORE melewati bentrok PRIMARY KEY; kolom angka terisi 0 dari DEFAULT tabel.
        String sql = "INSERT IGNORE INTO tachievement (username) VALUES (?)";

        try (Connection koneksi = KoneksiDB.getKoneksi();
             PreparedStatement perintah = koneksi.prepareStatement(sql)) {
            perintah.setString(1, username);
            perintah.executeUpdate();
        }
    }

    /** Achievement total untuk menentukan Pangkat saat permainan dimulai; 0 jika username tidak ditemukan. */
    public int ambilAchievement(String username) throws SQLException {
        String sql = "SELECT achievement FROM tachievement WHERE username = ?";

        try (Connection koneksi = KoneksiDB.getKoneksi();
             PreparedStatement perintah = koneksi.prepareStatement(sql)) {
            perintah.setString(1, username);
            try (ResultSet hasil = perintah.executeQuery()) {
                return hasil.next() ? hasil.getInt("achievement") : 0;
            }
        }
    }

    /** Ditambahkan ke nilai lama, bukan menimpa; dipanggil sekali saat permainan berakhir. */
    public void akumulasi(String username, int destroyer, int fire, int achievement) throws SQLException {
        // Penjumlahan dikerjakan MySQL dalam satu UPDATE, jadi tidak perlu SELECT nilai lama dulu.
        String sql = "UPDATE tachievement SET destroyer = destroyer + ?, fire = fire + ?, "
                   + "achievement = achievement + ? WHERE username = ?";

        try (Connection koneksi = KoneksiDB.getKoneksi();
             PreparedStatement perintah = koneksi.prepareStatement(sql)) {
            perintah.setInt(1, destroyer);
            perintah.setInt(2, fire);
            perintah.setInt(3, achievement);
            perintah.setString(4, username);
            perintah.executeUpdate();
        }
    }
}
