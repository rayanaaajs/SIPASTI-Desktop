
package id.ac.polinema.sipasti.sparepart;

import id.ac.polinema.sipasti.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SparepartDAOImpl implements SparepartDAO {

    private final DatabaseConnection databaseConnection;

    public SparepartDAOImpl(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    // Mengambil seluruh data sparepart
    @Override
    public List<Sparepart> getAll() throws SQLException {

        List<Sparepart> daftarSparepart = new ArrayList<>();

        String sql = """
            SELECT id_sparepart, id_tipe,
                   nama_sparepart, stok_tersedia, harga_satuan
            FROM sparepart
            ORDER BY id_sparepart
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Sparepart sparepart = new Sparepart(
                    result.getInt("id_sparepart"),
                    result.getInt("id_tipe"),
                    result.getString("nama_sparepart"),
                    result.getInt("stok_tersedia"),
                    result.getBigDecimal("harga_satuan")
                );

                daftarSparepart.add(sparepart);
            }
        }

        return daftarSparepart;
    }

    // Menambahkan sparepart baru
    @Override
    public void insert(Sparepart sparepart) throws SQLException {

        String sql = """
            INSERT INTO sparepart
                (id_tipe, nama_sparepart, stok_tersedia, harga_satuan)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sparepart.getIdTipe());
            statement.setString(2, sparepart.getNamaSparepart());
            statement.setInt(3, sparepart.getStokTersedia());
            statement.setBigDecimal(4, sparepart.getHargaSatuan());

            statement.executeUpdate();
        }
    }

    // Mengubah informasi sparepart tanpa mengubah stok
    @Override
    public void update(Sparepart sparepart) throws SQLException {

        String sql = """
            UPDATE sparepart
            SET id_tipe = ?,
                nama_sparepart = ?,
                harga_satuan = ?
            WHERE id_sparepart = ?
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sparepart.getIdTipe());
            statement.setString(2, sparepart.getNamaSparepart());
            statement.setBigDecimal(3, sparepart.getHargaSatuan());
            statement.setInt(4, sparepart.getIdSparepart());

            statement.executeUpdate();
        }
    }

    // Penghapusan permanen tidak diizinkan oleh aturan database
    @Override
    public void delete(int idSparepart) throws SQLException {

        throw new UnsupportedOperationException(
            "Penghapusan permanen sparepart tidak diizinkan."
        );
    }
}
