package id.ac.polinema.sipasti.dao;

import id.ac.polinema.sipasti.model.*;
import id.ac.polinema.sipasti.model.layanan.*;
import java.sql.*;
import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class ServisDAO {
    public record Baris(String nota, String pelanggan, String perangkat, String teknisi,
                        String layanan, String status, String pembayaran, String pengambilan,
                        BigDecimal total, OffsetDateTime masuk, String versi) {}
    public record Nota(Servis servis, String versi) {}
    public record Pilihan(List<Pelanggan> pelanggan, List<Teknisi> teknisi) {}

    public List<Baris> daftar(String kategori) throws SQLException {
        return Jdbc.transaksi(c -> Jdbc.daftar(c, """
                SELECT v.no_nota, v.nama_pelanggan, v.merek_model, v.nama_teknisi,
                    v.jenis_layanan, v.status_pengerjaan, v.status_pembayaran,
                    v.status_pengambilan, v.total_biaya, v.tanggal_masuk, s.xmin::text
                FROM public.v_servis v JOIN public.servis s USING (no_nota)
                WHERE v.kategori_transaksi=?
                ORDER BY CASE WHEN v.kategori_transaksi='Antrean' AND v.jenis_layanan='Express'
                              THEN 0 ELSE 1 END,
                    CASE WHEN v.kategori_transaksi='Riwayat'
                         THEN coalesce(v.tanggal_diambil,v.tanggal_dibatalkan) END DESC,
                    v.tanggal_masuk, v.no_nota
                """, r -> new Baris(r.getString(1),r.getString(2),r.getString(3),
                     r.getString(4),r.getString(5),r.getString(6),r.getString(7),r.getString(8),
                     r.getBigDecimal(9), r.getObject(10,OffsetDateTime.class),r.getString(11)),kategori));
    }

    public Pilihan pilihan() throws SQLException {
        return Jdbc.transaksi(c -> new Pilihan(
                Jdbc.daftar(c, """
                    SELECT id_pelanggan,nama_pelanggan,no_telepon,alamat FROM public.pelanggan
                    ORDER BY nama_pelanggan,id_pelanggan
                    """, r -> new Pelanggan(r.getInt(1),r.getString(2),r.getString(3),r.getString(4))),
                Jdbc.daftar(c, """
                    SELECT id_teknisi,nama_teknisi,no_telepon,status FROM public.teknisi
                    WHERE status='Aktif' ORDER BY nama_teknisi,id_teknisi
                    """, r -> new Teknisi(r.getInt(1),r.getString(2),r.getString(3),r.getString(4)))));
    }

    private Sparepart part(ResultSet r) throws SQLException {
        return new Sparepart(r.getInt("id_sparepart"),
                new TipeSparepart(r.getInt("id_tipe"),r.getString("nama_tipe")),
                r.getString("nama_sparepart"),r.getInt("stok_tersedia"),r.getBigDecimal("harga_satuan"));
    }

    public List<Sparepart> stok() throws SQLException {
        return Jdbc.transaksi(c -> Jdbc.daftar(c, """
                SELECT id_sparepart,id_tipe,nama_tipe,nama_sparepart,stok_tersedia,harga_satuan
                FROM public.v_sparepart ORDER BY nama_sparepart,id_sparepart
                """, this::part));
    }

    public Nota baca(String nomor) throws SQLException {
        return Jdbc.transaksi(c -> {
            c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            List<DetailServis> detail = Jdbc.daftar(c, """
                SELECT d.id_detail,d.jumlah_dipakai,d.harga_satuan AS harga_transaksi,
                       p.id_sparepart,p.id_tipe,p.nama_tipe,p.nama_sparepart,p.stok_tersedia,p.harga_satuan
                FROM public.detail_servis d JOIN public.v_sparepart p USING(id_sparepart)
                WHERE d.no_nota=? ORDER BY d.id_detail
                """, r -> new DetailServis(r.getInt("id_detail"),part(r),
                        r.getInt("jumlah_dipakai"),r.getBigDecimal("harga_transaksi")),nomor);
            return Jdbc.satu(c, """
                SELECT v.no_nota,v.id_pelanggan,v.nama_pelanggan,v.telepon_pelanggan,p.alamat,
                   v.id_teknisi,v.nama_teknisi,t.no_telepon,t.status,v.id_admin,v.nama_admin,
                   v.tanggal_masuk,v.tanggal_selesai,v.tanggal_dibatalkan,v.jenis_perangkat,
                   v.merek_model,v.keluhan,v.catatan,v.jenis_layanan,v.status_pengerjaan,
                   v.biaya_jasa,v.biaya_express,v.tanggal_bayar,v.tanggal_diambil,
                   s.xmin::text AS versi, v.status_pembayaran
                FROM public.v_servis v JOIN public.servis s USING(no_nota)
                JOIN public.teknisi t ON t.id_teknisi=v.id_teknisi
                JOIN public.pelanggan p ON p.id_pelanggan=v.id_pelanggan
                WHERE v.no_nota=?
                """, r -> {
                    Pelanggan pelanggan = new Pelanggan(r.getInt(2),r.getString(3),r.getString(4),r.getString(5));
                    Teknisi teknisi = new Teknisi(r.getInt(6),r.getString(7),r.getString(8),r.getString(9));
                    Admin admin = new Admin(r.getInt(10),r.getString(11),null,null);
                    Layanan layanan = "Express".equals(r.getString(19))
                            ? new LayananExpress() : new LayananReguler();
                    Validasi validasi = r.getString("status_pembayaran") == null ? null :
                            new Validasi(nomor,r.getObject(23,OffsetDateTime.class),
                                    r.getObject(24,OffsetDateTime.class));
                    Servis servis = new Servis(nomor,pelanggan,teknisi,admin,
                            r.getObject(12,OffsetDateTime.class),r.getObject(13,OffsetDateTime.class),
                            r.getObject(14,OffsetDateTime.class),r.getString(15),r.getString(16),
                            r.getString(17),r.getString(18),layanan,r.getString(20),r.getBigDecimal(21),
                            r.getBigDecimal(22),validasi,detail);
                    return new Nota(servis,r.getString("versi"));
                },nomor);
        });
    }

    public String simpanAntrean(Servis s, String versi) throws SQLException {
        if (!"Menunggu".equals(s.getStatusPengerjaan()))
            throw new IllegalStateException("Servis sudah keluar dari antrean.");
        return Jdbc.transaksi(c -> {
            if (s.getNoNota() == null) {
                return Jdbc.satu(c, """
                    INSERT INTO public.servis(id_pelanggan,id_teknisi,id_admin,jenis_perangkat,
                        merek_model,keluhan,catatan,jenis_layanan)
                    VALUES (?,?,?,?,?,?,?,?) RETURNING no_nota
                    """, r -> r.getString(1), s.getPelanggan().getId(),s.getTeknisi().getId(),
                    s.getAdmin().getIdAdmin(),s.getJenisPerangkat(),s.getMerekModel(),s.getKeluhan(),
                    s.getCatatan(),s.getJenisLayanan());
            }
            Jdbc.ubah(c, """
                UPDATE public.servis SET id_pelanggan=?,id_teknisi=?,jenis_perangkat=?,
                    merek_model=?,keluhan=?,catatan=?,jenis_layanan=?
                WHERE no_nota=? AND status_pengerjaan='Menunggu' AND xmin::text=?
                """, s.getPelanggan().getId(), s.getTeknisi().getId(),s.getJenisPerangkat(),
                s.getMerekModel(),s.getKeluhan(),s.getCatatan(),s.getJenisLayanan(),s.getNoNota(),versi);
            return s.getNoNota();
        });
    }

    public void simpanStatus(Nota data) throws SQLException {
        Jdbc.transaksi(c -> {
            Jdbc.ubah(c, """
                UPDATE public.servis SET status_pengerjaan=?
                WHERE no_nota=? AND status_pengerjaan='Menunggu' AND xmin::text=?
                """, data.servis().getStatusPengerjaan(),data.servis().getNoNota(),data.versi());
            return null;
        });
    }

    // Penguncian dan pemeriksaan versi mencegah dua admin menimpa nota yang sama.
    public void finalisasi(Nota data, Validasi tujuan) throws SQLException {
        Servis s = data.servis();
        Validasi awal = s.getValidasi();
        if (awal == null || s.isRiwayat()) throw new IllegalStateException("Nota tidak dapat diubah.");
        if (tujuan.isSudahDiambil() && !tujuan.isLunas())
            throw new IllegalArgumentException("Lunasi tagihan terlebih dahulu.");
        Jdbc.transaksi(c -> {
            String nota = s.getNoNota();
            String versi = Jdbc.satu(c, """
                SELECT xmin::text FROM public.servis WHERE no_nota=? AND status_pengerjaan='Selesai'
                FOR UPDATE
                """,r -> r.getString(1),nota);
            if (!Objects.equals(versi,data.versi()))
                throw new IllegalStateException("Tagihan berubah. Tutup dan buka lagi nota.");
            String status = Jdbc.satu(c, """
                SELECT status_pembayaran FROM public.validasi
                WHERE no_nota=? AND status_pengambilan='Belum Diambil' FOR UPDATE
                """,r -> r.getString(1),nota);
            if (!status.equals(awal.getStatusPembayaran()))
                throw new IllegalStateException("Pembayaran berubah. Buka lagi nota.");
            if (!awal.isLunas()) {
                if (s.getBiayaJasa() == null) throw new IllegalArgumentException("Isi biaya jasa.");
                Jdbc.ubah(c, "UPDATE public.servis SET biaya_jasa=?, biaya_express=? WHERE no_nota=?",
                        s.getBiayaJasa(),s.getBiayaExpress(),nota);
                for (DetailServis d : s.getDetailServis()) simpanDetail(c,nota,d);
                BigDecimal total = Jdbc.satu(c, "SELECT total_biaya FROM public.v_servis WHERE no_nota=?",
                        r -> r.getBigDecimal(1), nota);
                if (total == null || total.compareTo(s.hitungTotalBiaya()) != 0)
                    throw new IllegalStateException("Harga berubah. Tutup dan buka lagi nota.");
            }
            if (tujuan.isLunas()) {
                Jdbc.ubah(c, """
                    UPDATE public.validasi SET status_pembayaran='Lunas',status_pengambilan=?
                    WHERE no_nota=? AND status_pengambilan='Belum Diambil'
                    """,tujuan.getStatusPengambilan(),nota);
            }
            return null;
        });
    }

    private void simpanDetail(Connection c, String nota, DetailServis detail) throws SQLException {
        if (detail.getIdDetail() == 0) {
            // Trigger PostgreSQL menyimpan harga saat transaksi dan memotong stok.
            BigDecimal harga = Jdbc.satu(c, """
                    INSERT INTO public.detail_servis(no_nota,id_sparepart,jumlah_dipakai,harga_satuan)
                    VALUES (?,?,?,?) RETURNING harga_satuan
                    """, r -> r.getBigDecimal(1),nota,detail.getSparepart().getIdSparepart(),
                    detail.getJumlahDipakai(),detail.getHargaSatuan());
            if (harga.compareTo(detail.getHargaSatuan()) != 0)
                throw new IllegalStateException("Harga sparepart berubah. Buka ulang nota.");
        } else {
            Jdbc.ubah(c, """
                    UPDATE public.detail_servis SET jumlah_dipakai=?
                    WHERE id_detail=? AND no_nota=? AND id_sparepart=?
                    """, detail.getJumlahDipakai(),detail.getIdDetail(),nota,detail.getSparepart().getIdSparepart());
        }
    }
}
