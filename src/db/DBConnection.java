package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton helper untuk mengelola koneksi ke MySQL.
 * Pastikan mysql-connector-j-*.jar sudah ada di folder lib/.
 *
 * Sesuaikan konstanta DB_URL, USER, dan PASSWORD dengan konfigurasi lokal Anda.
 */
public class DBConnection {

    // ── Konfigurasi koneksi ──────────────────────────────────────────────────
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/java_thread_db?useSSL=false&serverTimezone=UTC";
    private static final String USER    = "root";
    private static final String PASSWORD = "";          // ganti sesuai password MySQL Anda
    // ────────────────────────────────────────────────────────────────────────

    private static Connection instance = null;

    private DBConnection() { /* singleton — tidak di-instantiate langsung */ }

    /**
     * Mengembalikan koneksi tunggal (re-connect otomatis jika sudah tertutup).
     */
    public static Connection getConnection() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver tidak ditemukan. " +
                        "Pastikan mysql-connector-j-*.jar ada di folder lib/.", e);
            }
            instance = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            System.out.println("[DB] Koneksi berhasil dibuka.");
        }
        return instance;
    }

    /** Menutup koneksi (panggil saat aplikasi ditutup). */
    public static void closeConnection() {
        if (instance != null) {
            try {
                instance.close();
                System.out.println("[DB] Koneksi ditutup.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
