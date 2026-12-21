
package id.ac.polinema.sipasti.sparepart;

import id.ac.polinema.sipasti.config.DatabaseConnection;
import java.io.IOException;
import java.sql.SQLException;

public class TestSparepartDAO {

    public static void main(String[] args) {

        try {
            DatabaseConnection connection = new DatabaseConnection();

            SparepartDAO dao = new SparepartDAOImpl(connection);

            System.out.println("=== DATA SPAREPART ===");

            for (Sparepart sparepart : dao.getAll()) {

                System.out.println(
                    "ID: " + sparepart.getIdSparepart()
                    + " | Nama: " + sparepart.getNamaSparepart()
                    + " | Stok: " + sparepart.getStokTersedia()
                    + " | Harga: " + sparepart.getHargaSatuan()
                );
            }

            System.out.println("======================");
            System.out.println("Pengujian berhasil!");

        } catch (IOException | SQLException e) {

            System.out.println("Pengujian gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
