package id.ac.polinema.sipasti.model;

public class Pelanggan extends Kontak {
    private String alamat;

    public Pelanggan(int id, String nama, String noTelepon, String alamat) {
        super(id, nama, noTelepon);
        setAlamat(alamat);
    }

    public Pelanggan(String nama, String noTelepon, String alamat) {
        this(0, nama, noTelepon, alamat);
    }

    public String getAlamat(){ 
        return alamat; 
    }

    public void setAlamat(String alamat) {
        if (alamat != null && alamat.length() > 255) {
            throw new IllegalArgumentException("Alamat maksimal 255 karakter.");
        }
        this.alamat = alamat;
    }

    @Override
    public void setNoTelepon(String noTelepon) {
        if (noTelepon == null || noTelepon.isBlank()) {
            throw new IllegalArgumentException("Nomor telepon wajib diisi.");
        }
        super.setNoTelepon(noTelepon);
    }
}
