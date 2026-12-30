package com.cinetix.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pengelola koneksi JDBC MySQL untuk aplikasi Cinetix.
 * Membaca konfigurasi dari classpath /db.properties dan mendukung override
 * melalui environment variable (CINETIX_DB_URL, CINETIX_DB_USER, CINETIX_DB_PASSWORD).
 */
public final class DatabaseConnection {
    private static final String PROPERTIES_FILE = "/db.properties";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/cinetix?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";

    private static String url;
    private static String user;
    private static String password;
    private static String driver;
    private static boolean initialized = false;

    private DatabaseConnection() {
        // Utility class
    }

    private static synchronized void init() {
        if (initialized) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("[Cinetix] Peringatan: gagal membaca " + PROPERTIES_FILE + " (" + e.getMessage() + "). Menggunakan konfigurasi fallback.");
        }

        url = firstNonBlank(System.getenv("CINETIX_DB_URL"), props.getProperty("db.url"), DEFAULT_URL);
        user = firstNonBlank(System.getenv("CINETIX_DB_USER"), props.getProperty("db.user"), DEFAULT_USER);
        password = System.getenv("CINETIX_DB_PASSWORD") != null
                ? System.getenv("CINETIX_DB_PASSWORD")
                : props.getProperty("db.password", "");
        driver = firstNonBlank(props.getProperty("db.driver"), DEFAULT_DRIVER, DEFAULT_DRIVER);

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            System.err.println("[Cinetix] Peringatan: JDBC driver tidak ditemukan: " + driver);
        }
        initialized = true;
    }

    public static Connection getConnection() throws SQLException {
        init();
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Mengembalikan true jika koneksi ke database berhasil dibuka.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Rollback transaksi dengan aman tanpa menutupi error utama.
     */
    public static void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Abaikan error sekunder saat rollback
        }
    }

    /**
     * Mengembalikan autoCommit ke true dan menutup koneksi JDBC dengan aman.
     */
    public static void closeQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignored) {
            // Abaikan
        }
        try {
            conn.close();
        } catch (SQLException ignored) {
            // Abaikan
        }
    }

    public static String getUrl() {
        init();
        return url;
    }

    public static String getUser() {
        init();
        return user;
    }

    private static String firstNonBlank(String primary, String secondary, String fallback) {
        if (primary != null && !primary.trim().isEmpty()) {
            return primary.trim();
        }
        if (secondary != null && !secondary.trim().isEmpty()) {
            return secondary.trim();
        }
        return fallback;
    }
}
