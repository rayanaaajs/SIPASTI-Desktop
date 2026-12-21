
package id.ac.polinema.sipasti.sparepart;

import id.ac.polinema.sipasti.sparepart.tipe.TipeSparepart;
import id.ac.polinema.sipasti.sparepart.tipe.TipeSparepartDAO;
import java.sql.SQLException;
import java.util.List;

public class SparepartController {

    private final SparepartDAO sparepartDAO;
    private final TipeSparepartDAO tipeSparepartDAO;

    public SparepartController(
            SparepartDAO sparepartDAO,
            TipeSparepartDAO tipeSparepartDAO) {

        this.sparepartDAO = sparepartDAO;
        this.tipeSparepartDAO = tipeSparepartDAO;
    }

    // Mengambil seluruh data sparepart
    public List<Sparepart> getAllSparepart() throws SQLException {
        return sparepartDAO.getAll();
    }

    // Mengambil seluruh tipe sparepart
    public List<TipeSparepart> getAllTipe() throws SQLException {
        return tipeSparepartDAO.getAll();
    }

    // Menambahkan sparepart
    public void tambahSparepart(Sparepart sparepart) throws SQLException {
        validasiSparepart(sparepart);
        sparepartDAO.insert(sparepart);
    }

    // Mengubah informasi sparepart
    public void editSparepart(Sparepart sparepart) throws SQLException {
        validasiSparepart(sparepart);

        if (sparepart.getIdSparepart() <= 0) {
            throw new IllegalArgumentException("ID sparepart tidak valid.");
        }

        sparepartDAO.update(sparepart);
    }

    // Menambahkan tipe sparepart
    public void tambahTipe(TipeSparepart tipe) throws SQLException {
        if (tipe == null || tipe.getNamaTipe() == null
                || tipe.getNamaTipe().isBlank()) {
            throw new IllegalArgumentException("Nama tipe wajib diisi.");
        }

        tipeSparepartDAO.insert(tipe);
    }

    // Mengubah tipe sparepart
    public void editTipe(TipeSparepart tipe) throws SQLException {
        if (tipe == null || tipe.getIdTipe() <= 0
                || tipe.getNamaTipe() == null
                || tipe.getNamaTipe().isBlank()) {
            throw new IllegalArgumentException("Data tipe tidak valid.");
        }

        tipeSparepartDAO.update(tipe);
    }

    // Validasi data sparepart
    private void validasiSparepart(Sparepart sparepart) {
        if (sparepart == null) {
            throw new IllegalArgumentException("Data sparepart tidak boleh kosong.");
        }

        if (sparepart.getIdTipe() <= 0) {
            throw new IllegalArgumentException("Tipe sparepart wajib dipilih.");
        }

        if (sparepart.getNamaSparepart() == null
                || sparepart.getNamaSparepart().isBlank()) {
            throw new IllegalArgumentException("Nama sparepart wajib diisi.");
        }

        if (sparepart.getStokTersedia() < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }

        if (sparepart.getHargaSatuan() == null
                || sparepart.getHargaSatuan().signum() < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }
    }
}
