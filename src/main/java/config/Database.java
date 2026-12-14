package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Konfigurasi koneksi MySQL lokal; dapat dioverride melalui properti atau environment. */
public final class Database {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/db_sikursus";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "";

    private Database() { }

    public static Connection getConnection() throws SQLException {
        String url = setting("sikursus.db.url", "SIKURSUS_DB_URL", DEFAULT_URL);
        String user = setting("sikursus.db.user", "SIKURSUS_DB_USER", DEFAULT_USER);
        String pass = setting("sikursus.db.password", "SIKURSUS_DB_PASSWORD", DEFAULT_PASS);
        return DriverManager.getConnection(url, user, pass);
    }

    private static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.trim().isEmpty()) value = System.getenv(environment);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
