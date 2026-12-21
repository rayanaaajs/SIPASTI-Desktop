package id.ac.polinema.sipasti.model;

public class TipeSparepart {
    private final int idTipe;
    private String namaTipe;

    public TipeSparepart(int idTipe, String namaTipe) {
        this.idTipe = idTipe;
        setNamaTipe(namaTipe);
    }

    public TipeSparepart(String namaTipe) {
        this(0, namaTipe);
    }

    public int getIdTipe() {
        return idTipe;
    }

    public String getNamaTipe() {
        return namaTipe;
    }

    public void setNamaTipe(String namaTipe) {
        if (namaTipe == null || namaTipe.isBlank() || namaTipe.trim().length() > 100) {
            throw new IllegalArgumentException("Nama tipe sparepart tidak valid.");
        }
        this.namaTipe = namaTipe.trim();
    }

    @Override
    public String toString() {
        return namaTipe;
    }
}
