
package id.ac.polinema.sipasti.sparepart.tipe;

public class TipeSparepart {

    private int idTipe;
    private String namaTipe;

    public TipeSparepart(int idTipe, String namaTipe) {
        this.idTipe = idTipe;
        this.namaTipe = namaTipe;
    }

    public int getIdTipe() {
        return idTipe;
    }

    public String getNamaTipe() {
        return namaTipe;
    }

    @Override
    public String toString() {
        return namaTipe;
    }
}
