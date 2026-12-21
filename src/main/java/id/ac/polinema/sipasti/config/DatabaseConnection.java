package id.ac.polinema.sipasti.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.Properties;

public final class DatabaseConnection {
    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        // File lokal di root lebih diutamakan. Lokasi lama tetap diterima.
        Path file = Path.of("database.properties");
        if (!Files.isRegularFile(file)) file = Path.of("src/main/resources/database.properties");
        if (Files.isRegularFile(file)) {
            try (Reader in = Files.newBufferedReader(file)) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Konfigurasi tidak terbaca.", "08001", e);
            }
        }
        String url = nilai(p, "SIPASTI_DB_URL", "db.url", "url", "jdbc.url");
        String user = nilai(p, "SIPASTI_DB_USER", "db.user", "db.username", "user", "username", "jdbc.user");
        String pass = nilai(p, "SIPASTI_DB_PASSWORD", "db.password", "password", "jdbc.password");
        if (url == null || !url.startsWith("jdbc:postgresql:") || user == null || user.isBlank()) {
            throw new SQLException("Periksa db.url dan db.user pada database.properties.", "08001");
        }
        Properties akun = new Properties();
        akun.setProperty("user", user.trim());
        if (pass != null) akun.setProperty("password", pass);
        akun.setProperty("connectTimeout", "6");
        akun.setProperty("socketTimeout", "30");
        return DriverManager.getConnection(url.trim(), akun);
    }

    private static String nilai(Properties p, String env, String... keys) {
        if (System.getenv(env) != null) return System.getenv(env);
        for (String key : keys) if (p.containsKey(key)) return p.getProperty(key);
        return null;
    }
}
