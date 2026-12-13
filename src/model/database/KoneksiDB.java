/*************************************************
 * Filename   : KoneksiDB.java
 * Programmer : Dani Eka Saputra (NIM 2501158)
 * Date       : 2026-11-24
 * Email      : danieka307@gmail.com
 * Deskripsi  : package model.database untuk membuka koneksi ke basis data MySQL
 *************************************************/

package model.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu-satunya tempat yang tahu alamat dan akun database.
 * Koneksi dibuka per pemanggilan dan ditutup pemanggil (try-with-resources); DB jarang diakses, jadi tanpa pool.
 */
public class KoneksiDB {

    // Bawaan XAMPP: user root tanpa password.
    private static final String URL = "jdbc:mysql://localhost:3306/dbecowarrior";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Hanya berisi method static.
    private KoneksiDB() {
    }

    /** @throws SQLException jika MySQL mati, database belum diimpor, atau akun salah */
    public static Connection getKoneksi() throws SQLException {
        // Connector/J di lib/ terdaftar otomatis (JDBC 4), jadi Class.forName tidak perlu.
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
