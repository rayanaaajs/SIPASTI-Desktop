package id.ac.polinema.sipasti.service;

import id.ac.polinema.sipasti.dao.AdminDAO;
import id.ac.polinema.sipasti.model.Admin;
import java.sql.SQLException;
import java.util.Arrays;

public final class AuthService {
    private final AdminDAO dao;
    private final KataSandi verifikasi = new KataSandi();

    public AuthService(AdminDAO dao) { this.dao = dao; }

    public boolean perluAdmin() throws SQLException { return dao.kosong(); }

    public void buatAdmin(String nama, String user, char[] sandi, char[] ulang) throws SQLException {
        if (nama.isBlank() || nama.trim().length() > 100 || user.isBlank() || user.trim().length() > 50)
            throw new IllegalArgumentException("Isi nama (maks. 100) dan username (maks. 50).");
        if (!Arrays.equals(sandi, ulang))
            throw new IllegalArgumentException("Konfirmasi kata sandi berbeda.");
        dao.buatPertama(nama.trim(), user.trim(), verifikasi.buat(sandi));
    }

    public Admin masuk(String user, char[] sandi) throws SQLException {
        if (user.isBlank() || user.length() > 50 || sandi.length == 0)
            throw new IllegalArgumentException("Isi username dan kata sandi.");
        Admin admin = dao.cari(user.trim()).orElse(null);
        if (admin == null || !verifikasi.cocok(sandi, admin.getPasswordHash()))
            throw new IllegalArgumentException("Username atau kata sandi salah.");
        return new Admin(admin.getIdAdmin(), admin.getNamaAdmin(), admin.getUsername(), null);
    }
}
