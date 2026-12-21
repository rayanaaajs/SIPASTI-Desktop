package id.ac.polinema.sipasti.controller;

import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.view.*;

public final class ServisController implements Modul {
    private final ServisDAO dao = new ServisDAO();

    @Override public void pasang(Navigasi nav) {
        nav.daftar("Antrean", () -> new AntreanPanel(dao, nav));
        nav.daftar("Finalisasi", () -> new FinalisasiPanel(dao));
        nav.daftar("Riwayat", () -> new RiwayatPanel(dao));
    }
}
