package id.ac.polinema.sipasti.dao;

import java.sql.*;
import java.util.Optional;
import id.ac.polinema.sipasti.model.Admin;

public class AdminJdbcDAO implements AdminDAO {
    @Override public boolean kosong() throws SQLException {
        return Jdbc.transaksi(c -> Jdbc.satu(c, "SELECT NOT EXISTS (SELECT 1 FROM public.admin)",
                r -> r.getBoolean(1)));
    }

    @Override public Optional<Admin> cari(String username) throws SQLException {
        return Jdbc.transaksi(c -> Jdbc.daftar(c, """
                SELECT id_admin, nama_admin, username, password_hash
                FROM public.admin 
                WHERE lower(btrim(username)) = lower(?)
                """, r -> new Admin(r.getInt(1), r.getString(2), r.getString(3), r.getString(4)),
                username).stream().findFirst());
    }

    @Override public void buatPertama(String nama, String username, String hash) throws SQLException {
        Jdbc.transaksi(c -> {
            try (PreparedStatement p = c.prepareStatement("LOCK TABLE public.admin IN SHARE ROW EXCLUSIVE MODE")) {
                p.execute();
            }
            if (!Jdbc.satu(c, "SELECT NOT EXISTS (SELECT 1 FROM public.admin)", r -> r.getBoolean(1)))
                throw new IllegalStateException("Admin sudah dibuat. Silakan masuk.");
            Jdbc.ubah(c, "INSERT INTO public.admin(nama_admin,username,password_hash) VALUES (?,?,?)",
                    nama, username, hash);
            return null;
        });
    }
}
