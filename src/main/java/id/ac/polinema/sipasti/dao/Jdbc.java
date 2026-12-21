package id.ac.polinema.sipasti.dao;

import id.ac.polinema.sipasti.config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class Jdbc {
    private Jdbc() {}

    @FunctionalInterface
    public interface Pembaca<T> { T baca(ResultSet hasil) throws SQLException; }
    @FunctionalInterface
    public interface Transaksi<T> { T jalankan(Connection koneksi) throws SQLException; }

    public static <T> T transaksi(Transaksi<T> aksi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                T hasil = aksi.jalankan(c);
                c.commit();
                return hasil;
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException gagal) { e.addSuppressed(gagal); }
                throw e;
            }
        }
    }

    private static void parameter(PreparedStatement p, Object... data) throws SQLException {
        for (int i = 0; i < data.length; i++) p.setObject(i + 1, data[i]);
    }

    public static <T> List<T> daftar(Connection c, String sql, Pembaca<T> baca, Object... data)
            throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            parameter(p, data);
            try (ResultSet rs = p.executeQuery()) {
                List<T> hasil = new ArrayList<>();
                while (rs.next()) hasil.add(baca.baca(rs));
                return hasil;
            }
        }
    }

    public static <T> T satu(Connection c, String sql, Pembaca<T> baca, Object... data)
            throws SQLException {
        List<T> hasil = daftar(c, sql, baca, data);
        if (hasil.size() != 1) throw new IllegalStateException("Data berubah. Muat ulang daftar.");
        return hasil.get(0);
    }

    public static void ubah(Connection c, String sql, Object... data) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            parameter(p, data);
            if (p.executeUpdate() != 1)
                throw new IllegalStateException("Data sudah berubah. Muat ulang daftar.");
        }
    }
}
