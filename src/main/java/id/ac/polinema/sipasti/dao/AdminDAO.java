package id.ac.polinema.sipasti.dao;

import id.ac.polinema.sipasti.model.Admin;
import java.sql.SQLException;
import java.util.Optional;

public interface AdminDAO {
    boolean kosong() throws SQLException;
    Optional<Admin> cari(String username) throws SQLException;
    void buatPertama(String nama, String username, String hash) throws SQLException;
}
