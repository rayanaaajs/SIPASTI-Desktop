package id.ac.polinema.sipasti.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;


public class DashboardDAO {
    public record Ringkasan(int antrean, int finalisasi, int riwayat, BigDecimal pendapatan,
                             List<Object[]> menunggu, List<Object[]> beban) {}

    public Ringkasan baca() throws SQLException {
        return Jdbc.transaksi(c -> {
            List<Object[]> menunggu = Jdbc.daftar(c, """
                SELECT no_nota, nama_pelanggan, merek_model, total_biaya, status_pembayaran,
                    status_pengambilan FROM public.v_servis
                WHERE kategori_transaksi = 'Finalisasi' ORDER BY tanggal_selesai
                """, r -> new Object[]{r.getString(1), r.getString(2), r.getString(3),
                    r.getBigDecimal(4), r.getString(5), r.getString(6)});
            List<Object[]> beban = Jdbc.daftar(c, """
                SELECT nama_teknisi, unit_aktif FROM public.v_beban_teknisi
                WHERE status='Aktif' ORDER BY unit_aktif DESC, nama_teknisi
                """, r -> new Object[]{r.getString(1),r.getInt(2)});
            return Jdbc.satu(c, """
                SELECT count(*) FILTER (WHERE kategori_transaksi='Antrean'),
                    count(*) FILTER (WHERE kategori_transaksi='Riwayat'),
                    coalesce(sum(total_biaya) FILTER (WHERE status_pembayaran='Lunas'
                       AND (tanggal_bayar AT TIME ZONE 'Asia/Jakarta')::date =
                           (now() AT TIME ZONE 'Asia/Jakarta')::date),0)
                FROM public.v_servis
                """, r -> new Ringkasan(r.getInt(1),menunggu.size(),r.getInt(2),
                     r.getBigDecimal(3),menunggu,beban));
        });
    }
}
