package id.ac.polinema.sipasti.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

public class ServisDAO {

    
      //Mengambil daftar ringkas dari view public.v_servis
      //kategori: "Antrean", "Finalisasi", atau "Riwayat"//

    public List<Object[]> daftarRingkas(String kategori) throws SQLException {
        String sql = """
            SELECT no_nota, nama_pelanggan, jenis_perangkat, merek_model,
                   nama_teknisi, jenis_layanan, status_pengerjaan,
                   total_biaya, status_pembayaran, status_pengambilan, tanggal_masuk
            FROM public.v_servis
            WHERE kategori_transaksi = ?
            ORDER BY tanggal_masuk DESC
            """;

        return Jdbc.transaksi(c -> Jdbc.daftar(c, sql, rs -> new Object[]{
            rs.getString("no_nota"),
            rs.getString("nama_pelanggan"),
            rs.getString("jenis_perangkat") + " - " + rs.getString("merek_model"),
            rs.getString("nama_teknisi"),
            rs.getString("jenis_layanan"),
            rs.getString("status_pengerjaan"),
            rs.getBigDecimal("total_biaya"),
            rs.getString("status_pembayaran"),
            rs.getString("status_pengambilan"),
            rs.getObject("tanggal_masuk", OffsetDateTime.class)
        }, kategori));
    }

    
    //Ubah status antrean menjadi 'Selesai' atau 'Dibatalkan'.
    //Kalau 'Selesai', trigger database otomatis membuat baris di tabel validasi.
    
    public void ubahStatus(String noNota, String statusBaru) throws SQLException {
        String sql = "UPDATE public.servis SET status_pengerjaan = ? WHERE no_nota = ?";
        Jdbc.transaksi(c -> {
            Jdbc.ubah(c, sql, statusBaru, noNota);
            return null;
        });
    }

    //Simpan biaya jasa, biaya express, lalu (opsional) lunasi dan tandai sudah diambil
    //dalam satu transaksi JDBC.
    
    public void finalisasi(String noNota, BigDecimal biayaJasa, BigDecimal biayaExpress,
                           boolean lunasi, boolean sudahDiambil) throws SQLException {
        Jdbc.transaksi(c -> {
            Jdbc.ubah(c,
                "UPDATE public.servis SET biaya_jasa = ?, biaya_express = ? WHERE no_nota = ?",
                biayaJasa, biayaExpress, noNota);

            if (lunasi) {
                Jdbc.ubah(c,
                    "UPDATE public.validasi SET status_pembayaran = 'Lunas' WHERE no_nota = ?",
                    noNota);
            }

            if (sudahDiambil) {
                Jdbc.ubah(c,
                    "UPDATE public.validasi SET status_pengambilan = 'Sudah Diambil' WHERE no_nota = ?",
                    noNota);
            }
            return null;
        });
    }
}