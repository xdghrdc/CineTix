package com.cinetix.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Helper koneksi JDBC MySQL (mengacu konfigurasi XAMPP/MySQL Modul 12).
 * Dapat dioverride melalui system property atau environment variable:
 * DB_URL, DB_USER, DB_PASSWORD.
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/cinetix?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String URL = readConfig("DB_URL", DEFAULT_URL);
    private static final String USER = readConfig("DB_USER", DEFAULT_USER);
    private static final String PASSWORD = readConfig("DB_PASSWORD", DEFAULT_PASSWORD);

    static {
        loadDriver();
    }

    private DBConnection() {
    }

    private static void loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException primary) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException fallback) {
                throw new ExceptionInInitializerError(
                        "MySQL JDBC Driver tidak ditemukan. Tambahkan mysql-connector-j ke classpath."
                );
            }
        }
    }

    private static String readConfig(String key, String defaultValue) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.trim().isEmpty()) {
            return sysProp.trim();
        }
        String envVar = System.getenv(key);
        if (envVar != null && !envVar.trim().isEmpty()) {
            return envVar.trim();
        }
        return defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String getUrl() {
        return URL;
    }
}
