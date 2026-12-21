package id.ac.polinema.sipasti.dao;

import id.ac.polinema.sipasti.model.Kontak;
import id.ac.polinema.sipasti.model.Pelanggan;
import id.ac.polinema.sipasti.model.Teknisi;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author ACER
 */
public class KontakDAO {
    
    public List<Pelanggan> cariSemuaPelanggan() throws SQLException {
        String sql = "SELECT id, nama, no_telepon, alamat FROM pelanggan ORDER BY nama ASC";
        return Jdbc.transaksi(c -> Jdbc.daftar(c, sql, this::mapPelanggan));
    }

    public List<Teknisi> cariSemuaTeknisi() throws SQLException {
        String sql = "SELECT id, nama, no_telepon, status FROM teknisi ORDER BY nama ASC";
        return Jdbc.transaksi(c -> Jdbc.daftar(c, sql, this::mapTeknisi));
    }

    public void simpanPelanggan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_telepon, alamat) VALUES (?, ?, ?)";
        Jdbc.transaksi(c -> {
            Jdbc.ubah(c, sql, p.getNama(), p.getNoTelepon(), p.getAlamat());
            return null;
        });
    }

    public void perbaruiKontakPelanggan(Kontak kontak, String alamat) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_telepon = ?, alamat = ? WHERE id = ?";
        Jdbc.transaksi(c -> {
            Jdbc.ubah(c, sql, kontak.getNama(), kontak.getNoTelepon(), alamat, kontak.getId());
            return null;
        });
    }

    public void ubahStatusTeknisi(int idTeknisi, String statusBaru) throws SQLException {
        if (!"Aktif".equals(statusBaru) && !"Nonaktif".equals(statusBaru)) {
            throw new IllegalArgumentException("Status teknisi tidak valid.");
        }

        Jdbc.transaksi(c -> {
            String cekSql = "SELECT status FROM teknisi WHERE id = ?";
            String statusDb;
            try (PreparedStatement ps = c.prepareStatement(cekSql)) {
                ps.setInt(1, idTeknisi);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Data teknisi tidak ditemukan.");
                    }
                    statusDb = rs.getString("status");
                }
            }

            if ("Menunggu".equalsIgnoreCase(statusDb) && "Nonaktif".equals(statusBaru)) {
                throw new IllegalStateException("Teknisi berstatus Menunggu tidak bisa dinonaktifkan.");
            }

            String updateSql = "UPDATE teknisi SET status = ? WHERE id = ?";
            Jdbc.ubah(c, updateSql, statusBaru, idTeknisi);
            return null;
        });
    }

    private Pelanggan mapPelanggan(ResultSet rs) throws SQLException {
        return new Pelanggan(
            rs.getInt("id"),
            rs.getString("nama"),
            rs.getString("no_telepon"),
            rs.getString("alamat")
        );
    }

    private Teknisi mapTeknisi(ResultSet rs) throws SQLException {
        return new Teknisi(
            rs.getInt("id"),
            rs.getString("nama"),
            rs.getString("no_telepon"),
            rs.getString("status")
        );
    }
}