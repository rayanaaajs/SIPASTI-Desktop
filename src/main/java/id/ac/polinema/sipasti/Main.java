package id.ac.polinema.sipasti;

import id.ac.polinema.sipasti.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {
            DatabaseConnection database = new DatabaseConnection();

            try (Connection connection = database.getConnection()) {
                System.out.println("Koneksi PostgreSQL berhasil!");
            }

        } catch (IOException | SQLException e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
        }
    }
}