package id.ac.polinema.sipasti.model;

public abstract class Kontak {
    private final int id;
    private String nama;
    private String noTelepon;

    protected Kontak(int id, String nama, String noTelepon) {
        this.id = id;
        setNama(nama);
        setNoTelepon(noTelepon);
    }

    public int getId(){ 
        return id; 
    }

    public String getNama(){
        return nama; 
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }
        if (nama.trim().length() > 100) {
            throw new IllegalArgumentException("Nama maksimal 100 karakter.");
        }
        this.nama = nama.trim();
    }

    public String getNoTelepon(){ 
        return noTelepon; 
    }

    public void setNoTelepon(String noTelepon) {
        if (noTelepon != null && noTelepon.trim().length() > 20) {
            throw new IllegalArgumentException("Nomor telepon maksimal 20 karakter.");
        }
        this.noTelepon = noTelepon == null ? null : noTelepon.trim();
    }

    @Override
    public String toString() { return nama; }
}
