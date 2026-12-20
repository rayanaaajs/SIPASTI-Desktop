package id.ac.polinema.sipasti.model;

import java.math.BigDecimal;

public class DetailServis {
    private final int idDetail;
    private final Sparepart sparepart;
    private int jumlahDipakai;
    // Harga transaksi disimpan terpisah dari harga master sparepart.
    private final BigDecimal hargaSatuan;

    public DetailServis(int idDetail, Sparepart sparepart, int jumlahDipakai,
                        BigDecimal hargaSatuan) {
        if (sparepart == null) {
            throw new IllegalArgumentException("Sparepart wajib dipilih.");
        }
        if (hargaSatuan == null || hargaSatuan.signum() < 0) {
            throw new IllegalArgumentException("Harga satuan tidak valid.");
        }
        this.idDetail = idDetail;
        this.sparepart = sparepart;
        this.hargaSatuan = hargaSatuan;
        setJumlahDipakai(jumlahDipakai);
    }

    public DetailServis(Sparepart sparepart, int jumlahDipakai) {
        this(0, sparepart, jumlahDipakai,
             sparepart == null ? null : sparepart.getHargaSatuan());
    }

    public int getIdDetail() {
        return idDetail;
    }

    public Sparepart getSparepart() {
        return sparepart;
    }

    public int getJumlahDipakai() {
        return jumlahDipakai;
    }

    public void setJumlahDipakai(int jumlahDipakai) {
        if (jumlahDipakai < 0 || (idDetail == 0 && jumlahDipakai == 0)) {
            throw new IllegalArgumentException("Jumlah pemakaian tidak valid.");
        }
        // Nol diperbolehkan untuk koreksi detail yang sudah tersimpan.
        // Perubahan stok aktual ditangani trigger database.
        this.jumlahDipakai = jumlahDipakai;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public BigDecimal hitungSubtotal() {
        return hargaSatuan.multiply(BigDecimal.valueOf(jumlahDipakai));
    }
}
