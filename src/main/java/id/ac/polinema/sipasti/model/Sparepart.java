package id.ac.polinema.sipasti.model;

import java.math.BigDecimal;

public class Sparepart {
    private final int idSparepart;
    private TipeSparepart tipe;
    private String namaSparepart;
    private int stokTersedia;
    private BigDecimal hargaSatuan;

    public Sparepart(int idSparepart, TipeSparepart tipe, String namaSparepart,
                     int stokTersedia, BigDecimal hargaSatuan) {
        this.idSparepart = idSparepart;
        setTipe(tipe);
        setNamaSparepart(namaSparepart);
        setStokTersedia(stokTersedia);
        setHargaSatuan(hargaSatuan);
    }

    public Sparepart(TipeSparepart tipe, String namaSparepart, int stokTersedia,
                     BigDecimal hargaSatuan) {
        this(0, tipe, namaSparepart, stokTersedia, hargaSatuan);
    }

    public int getIdSparepart() {
        return idSparepart;
    }

    public TipeSparepart getTipe() {
        return tipe;
    }

    public void setTipe(TipeSparepart tipe) {
        if (tipe == null) {
            throw new IllegalArgumentException("Tipe sparepart wajib dipilih.");
        }
        this.tipe = tipe;
    }

    public String getNamaSparepart() {
        return namaSparepart;
    }

    public void setNamaSparepart(String namaSparepart) {
        if (namaSparepart == null || namaSparepart.isBlank()
                || namaSparepart.trim().length() > 150) {
            throw new IllegalArgumentException("Nama sparepart tidak valid.");
        }
        this.namaSparepart = namaSparepart.trim();
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        if (stokTersedia < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stokTersedia = stokTersedia;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        if (hargaSatuan == null || hargaSatuan.signum() < 0) {
            throw new IllegalArgumentException("Harga sparepart tidak valid.");
        }
        this.hargaSatuan = hargaSatuan;
    }

    public boolean isTersedia() {
        return stokTersedia > 0;
    }

    public String getStatusStok() {
        return isTersedia() ? "Tersedia" : "Habis";
    }

    @Override
    public String toString() {
        return namaSparepart;
    }
}
