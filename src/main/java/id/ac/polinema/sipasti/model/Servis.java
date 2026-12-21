package id.ac.polinema.sipasti.model;

import id.ac.polinema.sipasti.model.layanan.Layanan;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Servis {
    private final String noNota;
    private final Admin admin;
    private final OffsetDateTime tanggalMasuk;
    private Pelanggan pelanggan;
    private Teknisi teknisi;
    private String jenisPerangkat;
    private String merekModel;
    private String keluhan;
    private String catatan;
    private Layanan layanan;
    private String statusPengerjaan;
    private OffsetDateTime tanggalSelesai;
    private OffsetDateTime tanggalDibatalkan;
    private BigDecimal biayaJasa;
    private BigDecimal biayaExpress;
    private Validasi validasi;
    private final List<DetailServis> detailServis = new ArrayList<>();

    // Antrean baru. Nomor nota resmi diberikan PostgreSQL saat INSERT.
    public Servis(Pelanggan pelanggan, Teknisi teknisi, Admin admin,
                  String jenisPerangkat, String merekModel, String keluhan,
                  String catatan, Layanan layanan) {
        this(null, pelanggan, teknisi, admin, OffsetDateTime.now(), null, null,
             jenisPerangkat, merekModel, keluhan, catatan, layanan, "Menunggu",
             null, BigDecimal.ZERO, null, List.of());
        cekTeknisiAktif(teknisi);
    }

    // Membentuk objek dari data yang telah disimpan di database.
    // Harga express dan harga detail transaksi dibaca apa adanya, bukan tarif terkini.
    public Servis(String noNota, Pelanggan pelanggan, Teknisi teknisi, Admin admin,
                  OffsetDateTime tanggalMasuk, OffsetDateTime tanggalSelesai,
                  OffsetDateTime tanggalDibatalkan, String jenisPerangkat,
                  String merekModel, String keluhan, String catatan, Layanan layanan,
                  String statusPengerjaan, BigDecimal biayaJasa,
                  BigDecimal biayaExpress, Validasi validasi, List<DetailServis> detail) {
        if (noNota != null && (noNota.isBlank() || noNota.length() > 10)) {
            throw new IllegalArgumentException("Nomor nota tidak valid.");
        }
        this.noNota = noNota;
        this.admin = Objects.requireNonNull(admin, "Admin wajib diisi.");
        this.tanggalMasuk = Objects.requireNonNull(tanggalMasuk, "Tanggal masuk wajib diisi.");
        this.pelanggan = Objects.requireNonNull(pelanggan, "Pelanggan wajib dipilih.");
        this.teknisi = Objects.requireNonNull(teknisi, "Teknisi wajib dipilih.");
        this.jenisPerangkat = teksWajib(jenisPerangkat, 50, "Jenis perangkat");
        this.merekModel = teksWajib(merekModel, 120, "Merek/model");
        this.keluhan = teksWajib(keluhan, Integer.MAX_VALUE, "Keluhan");
        this.catatan = catatan;
        this.layanan = Objects.requireNonNull(layanan, "Layanan wajib dipilih.");
        if (!List.of("Menunggu", "Selesai", "Dibatalkan").contains(
                statusPengerjaan == null ? "" : statusPengerjaan)) {
            throw new IllegalArgumentException("Status pengerjaan tidak valid.");
        }
        this.statusPengerjaan = statusPengerjaan;
        this.tanggalSelesai = tanggalSelesai;
        this.tanggalDibatalkan = tanggalDibatalkan;
        this.biayaJasa = biayaJasa == null ? null : biayaValid(biayaJasa);
        this.biayaExpress = biayaValid(biayaExpress);
        this.validasi = validasi;

        for (DetailServis item : Objects.requireNonNull(detail, "Detail wajib berupa list.")) {
            if (cariDetail(item.getSparepart().getIdSparepart()) != null) {
                throw new IllegalArgumentException("Sparepart duplikat pada nota.");
            }
            detailServis.add(salinDetail(item));
        }
        cekKonsistensi();
    }

    private void cekKonsistensi() {
        boolean selesai = "Selesai".equals(statusPengerjaan);
        boolean batal = "Dibatalkan".equals(statusPengerjaan);
        if (selesai != (tanggalSelesai != null) || batal != (tanggalDibatalkan != null)
                || selesai != (validasi != null)) {
            throw new IllegalArgumentException("Status, tanggal atau validasi tidak konsisten.");
        }
        if (!selesai && (biayaJasa != null || biayaExpress.signum() != 0
                || !detailServis.isEmpty())) {
            throw new IllegalArgumentException("Biaya hanya berlaku pada servis selesai.");
        }
        if ("Reguler".equals(layanan.getNama()) && biayaExpress.signum() != 0) {
            throw new IllegalArgumentException("Layanan reguler tidak memiliki biaya express.");
        }
        if (validasi != null && (!Objects.equals(noNota, validasi.getNoNota())
                || (validasi.isLunas() && biayaJasa == null))) {
            throw new IllegalArgumentException("Data pembayaran tidak konsisten.");
        }
    }

    private static String teksWajib(String nilai, int maks, String nama) {
        if (nilai == null || nilai.isBlank() || nilai.trim().length() > maks) {
            throw new IllegalArgumentException(nama + " tidak valid.");
        }
        return nilai.trim();
    }

    private static BigDecimal biayaValid(BigDecimal biaya) {
        if (biaya == null || biaya.signum() < 0) {
            throw new IllegalArgumentException("Biaya tidak valid.");
        }
        return biaya;
    }

    private static void cekTeknisiAktif(Teknisi teknisi) {
        if (teknisi == null || !teknisi.isAktif()) {
            throw new IllegalArgumentException("Pilih teknisi aktif.");
        }
    }

    private void wajibMenunggu() {
        if (!"Menunggu".equals(statusPengerjaan)) {
            throw new IllegalStateException("Antrean sudah tidak dapat diubah.");
        }
    }

    private void wajibFinalisasiBelumLunas() {
        if (!"Selesai".equals(statusPengerjaan) || validasi == null || validasi.isLunas()) {
            throw new IllegalStateException("Rincian hanya dapat diubah saat finalisasi belum lunas.");
        }
    }

    public String getNoNota() { return noNota; }
    public Admin getAdmin() { return admin; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public Teknisi getTeknisi() { return teknisi; }
    public OffsetDateTime getTanggalMasuk() { return tanggalMasuk; }
    public OffsetDateTime getTanggalSelesai() { return tanggalSelesai; }
    public OffsetDateTime getTanggalDibatalkan() { return tanggalDibatalkan; }
    public String getJenisPerangkat() { return jenisPerangkat; }
    public String getMerekModel() { return merekModel; }
    public String getKeluhan() { return keluhan; }
    public String getCatatan() { return catatan; }
    public Layanan getLayanan() { return layanan; }
    public String getJenisLayanan() { return layanan.getNama(); }
    public String getStatusPengerjaan() { return statusPengerjaan; }
    public BigDecimal getBiayaJasa() { return biayaJasa; }
    public BigDecimal getBiayaExpress() { return biayaExpress; }
    public Validasi getValidasi() { return validasi; }

    public void setPelanggan(Pelanggan pelanggan) {
        wajibMenunggu();
        this.pelanggan = Objects.requireNonNull(pelanggan, "Pelanggan wajib dipilih.");
    }

    public void setTeknisi(Teknisi teknisi) {
        wajibMenunggu();
        cekTeknisiAktif(teknisi);
        this.teknisi = teknisi;
    }

    public void setJenisPerangkat(String jenisPerangkat) {
        wajibMenunggu();
        this.jenisPerangkat = teksWajib(jenisPerangkat, 50, "Jenis perangkat");
    }

    public void setMerekModel(String merekModel) {
        wajibMenunggu();
        this.merekModel = teksWajib(merekModel, 120, "Merek/model");
    }

    public void setKeluhan(String keluhan) {
        wajibMenunggu();
        this.keluhan = teksWajib(keluhan, Integer.MAX_VALUE, "Keluhan");
    }

    public void setCatatan(String catatan) {
        wajibMenunggu();
        this.catatan = catatan;
    }

    public void setLayanan(Layanan layanan) {
        wajibMenunggu();
        this.layanan = Objects.requireNonNull(layanan, "Layanan wajib dipilih.");
    }

    public void selesaikan() {
        wajibMenunggu();
        cekTeknisiAktif(teknisi);
        statusPengerjaan = "Selesai";
        tanggalSelesai = OffsetDateTime.now();
        validasi = new Validasi(noNota);
    }

    public void batalkan() {
        wajibMenunggu();
        cekTeknisiAktif(teknisi);
        statusPengerjaan = "Dibatalkan";
        tanggalDibatalkan = OffsetDateTime.now();
    }

    // Tarif ditentukan objek Layanan; biaya aktual disimpan sebagai snapshot.
    public void setBiayaJasa(BigDecimal biayaJasa) {
        wajibFinalisasiBelumLunas();
        BigDecimal jasa = biayaValid(biayaJasa);
        BigDecimal express = this.biayaJasa != null || biayaExpress.signum() != 0
                ? biayaExpress : biayaValid(layanan.getBiayaTambahan());
        this.biayaJasa = jasa;
        this.biayaExpress = express;
    }

    private DetailServis cariDetail(int idSparepart) {
        for (DetailServis item : detailServis) {
            if (item.getSparepart().getIdSparepart() == idSparepart) {
                return item;
            }
        }
        return null;
    }

    private static DetailServis salinDetail(DetailServis item) {
        return new DetailServis(item.getIdDetail(), item.getSparepart(),
                item.getJumlahDipakai(), item.getHargaSatuan());
    }

    public List<DetailServis> getDetailServis() {
        // Salinan mencegah perubahan jumlah lewat getter setelah lunas.
        List<DetailServis> hasil = new ArrayList<>();
        for (DetailServis item : detailServis) {
            hasil.add(salinDetail(item));
        }
        return List.copyOf(hasil);
    }

    public void tambahSparepart(Sparepart sparepart, int jumlah) {
        wajibFinalisasiBelumLunas();
        if (sparepart == null || sparepart.getIdSparepart() <= 0 || jumlah <= 0) {
            throw new IllegalArgumentException("Pilih sparepart yang tersimpan dan jumlah positif.");
        }
        if (cariDetail(sparepart.getIdSparepart()) != null) {
            throw new IllegalArgumentException("Sparepart sudah ada. Ubah jumlahnya.");
        }
        if (jumlah > sparepart.getStokTersedia()) {
            throw new IllegalArgumentException("Stok tidak mencukupi.");
        }
        detailServis.add(new DetailServis(sparepart, jumlah));
    }

    public void ubahJumlahSparepart(int idSparepart, int jumlah) {
        wajibFinalisasiBelumLunas();
        DetailServis item = cariDetail(idSparepart);
        if (item == null) {
            throw new IllegalArgumentException("Detail sparepart tidak ditemukan.");
        }
        // Koreksi ke nol hanya untuk detail yang sudah tersimpan.
        // Draft yang belum tersimpan cukup dikeluarkan dari daftar.
        if (jumlah == 0 && item.getIdDetail() == 0) {
            detailServis.remove(item);
            return;
        }
        item.setJumlahDipakai(jumlah);
        // Validasi stok akhir dan pemotongan selisih dilakukan database.
    }

    public BigDecimal hitungTotalSparepart() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailServis item : detailServis) {
            total = total.add(item.hitungSubtotal());
        }
        return total;
    }

    public BigDecimal hitungTotalBiaya() {
        if ("Dibatalkan".equals(statusPengerjaan)) {
            return BigDecimal.ZERO;
        }
        if (biayaJasa == null) {
            return null; // Biaya jasa belum diisi, sama seperti v_servis.
        }
        BigDecimal sparepart = hitungTotalSparepart();
        // Polimorfisme untuk tarif yang sama; snapshot untuk harga transaksi lama.
        if (biayaExpress.compareTo(layanan.getBiayaTambahan()) == 0) {
            return layanan.hitungTotalBiaya(biayaJasa, sparepart);
        }
        return biayaJasa.add(biayaExpress).add(sparepart);
    }

    // Simulasi di salinan agar kegagalan transaksi tidak mengunci input admin.
    public Validasi rencanaFinalisasi(boolean lunas, boolean diambil) {
        if (validasi == null || isRiwayat())
            throw new IllegalStateException("Nota sudah terkunci atau belum selesai.");
        Servis salinan = new Servis(noNota, pelanggan, teknisi, admin, tanggalMasuk, tanggalSelesai,
                tanggalDibatalkan, jenisPerangkat, merekModel, keluhan, catatan, layanan,
                statusPengerjaan, biayaJasa, biayaExpress, validasi, detailServis);
        if (lunas && !validasi.isLunas()) salinan.lunasi();
        if (diambil) salinan.tandaiSudahDiambil();
        return salinan.getValidasi();
    }

    public void lunasi() {
        wajibFinalisasiBelumLunas();
        if (biayaJasa == null) {
            throw new IllegalStateException("Isi biaya jasa terlebih dahulu (0 jika gratis).");
        }
        validasi = validasi.lunasi();
    }

    public void tandaiSudahDiambil() {
        if (!"Selesai".equals(statusPengerjaan) || validasi == null) {
            throw new IllegalStateException("Servis belum selesai.");
        }
        validasi = validasi.ambil();
    }

    public String getKategoriTransaksi() {
        if ("Menunggu".equals(statusPengerjaan)) {
            return "Antrean";
        }
        if ("Dibatalkan".equals(statusPengerjaan)
                || (validasi != null && validasi.isLunas() && validasi.isSudahDiambil())) {
            return "Riwayat";
        }
        return "Finalisasi";
    }

    public boolean isRiwayat() {
        return "Riwayat".equals(getKategoriTransaksi());
    }
}
