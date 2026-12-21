
package id.ac.polinema.sipasti.sparepart.tipe;

import id.ac.polinema.sipasti.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TipeSparepartDAOImpl implements TipeSparepartDAO {

    private final DatabaseConnection databaseConnection;

    public TipeSparepartDAOImpl(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public List<TipeSparepart> getAll() throws SQLException {
        List<TipeSparepart> daftarTipe = new ArrayList<>();

        String sql = """
            SELECT id_tipe, nama_tipe
            FROM tipe_sparepart
            ORDER BY id_tipe
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                daftarTipe.add(new TipeSparepart(
                    result.getInt("id_tipe"),
                    result.getString("nama_tipe")
                ));
            }
        }

        return daftarTipe;
    }

    @Override
    public void insert(TipeSparepart tipe) throws SQLException {
        String sql = """
            INSERT INTO tipe_sparepart (nama_tipe)
            VALUES (?)
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, tipe.getNamaTipe());
            statement.executeUpdate();
        }
    }

    @Override
    public void update(TipeSparepart tipe) throws SQLException {
        String sql = """
            UPDATE tipe_sparepart
            SET nama_tipe = ?
            WHERE id_tipe = ?
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, tipe.getNamaTipe());
            statement.setInt(2, tipe.getIdTipe());
            statement.executeUpdate();
        }
    }
}
