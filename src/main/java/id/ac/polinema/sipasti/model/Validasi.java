package id.ac.polinema.sipasti.model;

import java.time.OffsetDateTime;

// Status pembayaran dan pengambilan merupakan satu kesatuan.
public final class Validasi {
    private final String noNota;
    private final OffsetDateTime tanggalBayar;
    private final OffsetDateTime tanggalDiambil;

    public Validasi(String noNota) {
        this(noNota, null, null);
    }

    public Validasi(String noNota, OffsetDateTime tanggalBayar,
                    OffsetDateTime tanggalDiambil) {
        if (tanggalDiambil != null && tanggalBayar == null) {
            throw new IllegalArgumentException("Perangkat belum boleh diambil sebelum lunas.");
        }
        this.noNota = noNota;
        this.tanggalBayar = tanggalBayar;
        this.tanggalDiambil = tanggalDiambil;
    }

    public String getNoNota() { return noNota; }
    public OffsetDateTime getTanggalBayar() { return tanggalBayar; }
    public OffsetDateTime getTanggalDiambil() { return tanggalDiambil; }

    public boolean isLunas() { return tanggalBayar != null; }
    public boolean isSudahDiambil() { return tanggalDiambil != null; }

    public String getStatusPembayaran() {
        return isLunas() ? "Lunas" : "Belum Dibayar";
    }

    public String getStatusPengambilan() {
        return isSudahDiambil() ? "Sudah Diambil" : "Belum Diambil";
    }

    // Hanya agregat Servis yang mengubah keadaan finalisasi.
    Validasi lunasi() {
        if (isLunas()) {
            throw new IllegalStateException("Pembayaran sudah lunas.");
        }
        return new Validasi(noNota, OffsetDateTime.now(), null);
    }

    Validasi ambil() {
        if (!isLunas()) {
            throw new IllegalStateException("Perangkat belum boleh diambil sebelum lunas.");
        }
        if (isSudahDiambil()) {
            throw new IllegalStateException("Perangkat sudah diambil.");
        }
        return new Validasi(noNota, tanggalBayar, OffsetDateTime.now());
    }
}
