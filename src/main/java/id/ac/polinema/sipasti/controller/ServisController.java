package id.ac.polinema.sipasti.controller;

import id.ac.polinema.sipasti.view.AntreanPanel;
import id.ac.polinema.sipasti.view.FinalisasiPanel;
import id.ac.polinema.sipasti.view.RiwayatPanel;

public class ServisController implements Modul {

    @Override
    public void pasang(Navigasi navigasi) {
        navigasi.daftar("Antrean", () -> new AntreanPanel(navigasi));
        navigasi.daftar("Finalisasi", () -> new FinalisasiPanel(navigasi));
        navigasi.daftar("Riwayat", () -> new RiwayatPanel(navigasi));
    }
}