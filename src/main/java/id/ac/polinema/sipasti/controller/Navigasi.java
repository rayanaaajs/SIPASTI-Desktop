package id.ac.polinema.sipasti.controller;

import id.ac.polinema.sipasti.model.Admin;
import id.ac.polinema.sipasti.model.Pelanggan;
import javax.swing.JPanel;
import java.awt.Component;
import java.util.*;
import java.util.function.*;

public final class Navigasi {
    private final Admin admin;
    private final Map<String, Supplier<JPanel>> menu = new HashMap<>();
    private final BiConsumer<String,JPanel> tampil;
    private Function<Component, Pelanggan> tambah;

    public Navigasi(Admin admin, BiConsumer<String,JPanel> tampil) {
        this.admin = admin;
        this.tampil = tampil;
    }

    public Admin getAdmin() { return admin; }
    public void daftar(String nama, Supplier<JPanel> halaman) { menu.put(nama, halaman); }
    public boolean tersedia(String nama) { return menu.containsKey(nama); }
    public void buka(String nama) {
        if (!tersedia(nama)) throw new IllegalStateException("Modul " + nama + " belum dipasang.");
        tampil.accept(nama, menu.get(nama).get());
    }
    public void saatTambahPelanggan(Function<Component, Pelanggan> tambah) { this.tambah = tambah; }
    public Pelanggan tambahPelanggan(Component asal) {
        if (tambah == null) throw new IllegalStateException("Pasang modul Pelanggan terlebih dahulu.");
        return tambah.apply(asal);
    }

    // Daftar tetap memungkinkan tiap branch dikompilasi terpisah dari anggota lain.
    public void pasangModul() {
        for (String nama : List.of("KontakController","SparepartController","ServisController")) {
            try {
                Class<?> tipe = Class.forName("id.ac.polinema.sipasti.controller." + nama);
                Modul modul = tipe.asSubclass(Modul.class).getDeclaredConstructor().newInstance();
                modul.pasang(this);
            } catch (ClassNotFoundException belumDipasang) {
                // Menu diaktifkan otomatis begitu modul tersedia.
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Tidak bisa membuka " + nama, e);
            }
        }
    }
}
