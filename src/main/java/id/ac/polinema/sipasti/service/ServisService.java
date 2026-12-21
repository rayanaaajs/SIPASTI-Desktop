package id.ac.polinema.sipasti.service;

import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.model.Validasi;
import java.sql.SQLException;

public final class ServisService {
    private final ServisDAO dao;

    public ServisService(ServisDAO dao) { this.dao = dao; }

    public void ubahStatus(ServisDAO.Baris baris, boolean selesai) throws SQLException {
        ServisDAO.Nota nota = dao.baca(baris.nota());
        if (!nota.versi().equals(baris.versi()))
            throw new IllegalStateException("Antrean berubah. Muat ulang daftar.");
        if (selesai) nota.servis().selesaikan();
        else nota.servis().batalkan();
        dao.simpanStatus(nota);
    }

    public void finalisasi(ServisDAO.Nota nota, boolean bayar, boolean ambil) throws SQLException {
        Validasi tujuan = nota.servis().rencanaFinalisasi(bayar, ambil);
        dao.finalisasi(nota, tujuan);
    }
}
