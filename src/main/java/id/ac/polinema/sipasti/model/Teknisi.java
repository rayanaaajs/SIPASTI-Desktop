package id.ac.polinema.sipasti.model;

public class Teknisi extends Kontak {
    private String status;

    public Teknisi(int id, String nama, String noTelepon, String status) {
        super(id, nama, noTelepon);
        if (!"Aktif".equals(status) && !"Nonaktif".equals(status)) {
            throw new IllegalArgumentException("Status teknisi tidak valid.");
        }
        this.status = status;
    }

    public Teknisi(String nama, String noTelepon) {
        this(0, nama, noTelepon, "Aktif");
    }

    public String getStatus(){
        return status; 
    }
    
    public boolean isAktif(){
        return "Aktif".equals(status); 
    }

    public void aktifkan(){
        status = "Aktif"; 
    }

    public void nonaktifkan(){ 
        status = "Nonaktif"; 
    }
}
