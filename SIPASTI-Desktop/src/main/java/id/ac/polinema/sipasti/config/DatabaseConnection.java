/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.sipasti.config;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author raffa
 */
public class DatabaseConnection {
    private final String url;
    private final String username;
    private final String password;

    public DatabaseConnection() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = getClass()
                .getResourceAsStream("/database.properties")) {

            if (input == null) {
                throw new IOException(
                        "File database.properties tidak ditemukan.");
            }

            properties.load(input);
        }

        url = properties.getProperty("db.url");
        username = properties.getProperty("db.username");
        password = properties.getProperty("db.password");
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
