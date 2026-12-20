package id.ac.polinema.sipasti.model;

public class Admin {
    private final int idAdmin;
    private final String namaAdmin;
    private final String username;
    private final String passwordHash;

    public Admin(int idAdmin, String namaAdmin, String username, String passwordHash) {
        this.idAdmin = idAdmin;
        this.namaAdmin = namaAdmin;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public int getIdAdmin(){
        return idAdmin; 
    }

    public String getNamaAdmin(){ 
        return namaAdmin; 
    }

    public String getUsername(){ 
        return username; 
    }

    public String getPasswordHash(){ 
        return passwordHash; 
    }

}
