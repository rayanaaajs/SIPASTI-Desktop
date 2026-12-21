package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.controller.Navigasi;
import id.ac.polinema.sipasti.model.*;
import id.ac.polinema.sipasti.model.layanan.*;

public class FormAntrean extends JPanel {
    private final ServisDAO dao;
    private final ServisDAO.Nota data;
    private final Navigasi nav;
    private final List<Pelanggan> pelanggan = new ArrayList<>();
    private boolean tersimpan;

    public FormAntrean(ServisDAO dao, Navigasi nav, ServisDAO.Nota data) {
        this.dao = dao;
        this.nav = nav;
        this.data = data;
        initComponents();
        areaKeluhan.setLineWrap(true);
        areaKeluhan.setWrapStyleWord(true);
        areaCatatan.setLineWrap(true);
        areaCatatan.setWrapStyleWord(true);
        Ui.isi(cmbLayanan,List.of("Reguler","Express"));
        cmbPelanggan.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object o, int i,
                    boolean dipilih, boolean fokus) {
                if (o instanceof Pelanggan p) o = p.getNama() + "  •  " + p.getNoTelepon() + "  (#" + p.getId() + ")";
                return super.getListCellRendererComponent(l,o,i,dipilih,fokus);
            }
        });
        cmbTeknisi.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object o, int i,
                    boolean dipilih, boolean fokus) {
                if (o instanceof Teknisi t) o = t.getNama() + "  (#" + t.getId() + ")";
                return super.getListCellRendererComponent(l,o,i,dipilih,fokus);
            }
        });
        Ui.berubah(txtCari,this::cariPelanggan);
        btnBaru.setEnabled(nav.tersedia("Pelanggan"));
        btnBaru.addActionListener(e -> Ui.aksi(this, this::tambahPelanggan));
        btnBatal.addActionListener(e -> Ui.tutup(this));
        btnSimpan.addActionListener(e -> Ui.aksi(this, this::simpan));
    }

    public boolean buka(Component asal) {
        ServisDAO.Pilihan opsi = Ui.proses(asal, dao::pilihan);
        if (opsi.teknisi().isEmpty()) throw new IllegalStateException("Tambahkan teknisi aktif lebih dulu.");
        pelanggan.addAll(opsi.pelanggan());
        cariPelanggan();
        Ui.isi(cmbTeknisi,opsi.teknisi());
        cmbTeknisi.setSelectedIndex(-1);
        if (data != null) {
            Servis s = data.servis();
            for (Pelanggan p : pelanggan)
                if (p.getId() == s.getPelanggan().getId()) cmbPelanggan.setSelectedItem(p);
            for (Teknisi t : opsi.teknisi())
                if (t.getId() == s.getTeknisi().getId()) cmbTeknisi.setSelectedItem(t);
            txtJenis.setText(s.getJenisPerangkat());
            txtMerek.setText(s.getMerekModel());
            areaKeluhan.setText(s.getKeluhan());
            areaCatatan.setText(s.getCatatan());
            cmbLayanan.setSelectedItem(s.getJenisLayanan());
            lblInfo.setText(s.getNoNota());
        }
        Ui.dialog(asal, data == null ? "Tambah antrean" : "Edit antrean", this).setVisible(true);
        return tersimpan;
    }

    private void cariPelanggan() {
        String q = txtCari.getText().trim().toLowerCase(Locale.ROOT);
        cmbPelanggan.removeAllItems();
        for (Pelanggan p : pelanggan) {
            if (p.getNama().toLowerCase(Locale.ROOT).contains(q) || p.getNoTelepon().contains(q))
                cmbPelanggan.addItem(p);
        }
        if (cmbPelanggan.getItemCount() != 1 || q.isEmpty()) cmbPelanggan.setSelectedIndex(-1);
        if (cmbPelanggan.getItemCount() == 0) lblInfo.setText("Pelanggan tidak ditemukan.");
        else lblInfo.setText(data == null ? "Nomor nota otomatis" : data.servis().getNoNota());
    }

    private void tambahPelanggan() {
        Pelanggan p = nav.tambahPelanggan(this);
        if (p == null) return;
        pelanggan.add(p);
        txtCari.setText("");
        cariPelanggan();
        cmbPelanggan.setSelectedItem(p);
    }

    private void simpan() {
        Pelanggan p = (Pelanggan)cmbPelanggan.getSelectedItem();
        Teknisi t = (Teknisi)cmbTeknisi.getSelectedItem();
        if (p == null || t == null) throw new IllegalArgumentException("Pilih pelanggan dan teknisi.");
        Layanan layanan = "Express".equals(cmbLayanan.getSelectedItem())
                ? new LayananExpress() : new LayananReguler();
        Servis s;
        if (data == null) {
            s = new Servis(p,t,nav.getAdmin(),txtJenis.getText(),txtMerek.getText(),
                    areaKeluhan.getText(),areaCatatan.getText(),layanan);
        } else {
            s = data.servis();
            s.setPelanggan(p);
            s.setTeknisi(t);
            s.setJenisPerangkat(txtJenis.getText());
            s.setMerekModel(txtMerek.getText());
            s.setKeluhan(areaKeluhan.getText());
            s.setCatatan(areaCatatan.getText());
            s.setLayanan(layanan);
        }
        String nomor = Ui.proses(this, () -> dao.simpanAntrean(s, data == null ? null : data.versi()));
        tersimpan = true;
        Ui.info(this, "Antrean " + nomor + " berhasil disimpan.");
        Ui.tutup(this);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        btnBaru = new javax.swing.JButton();
        lblPelanggan = new javax.swing.JLabel();
        cmbPelanggan = new javax.swing.JComboBox<>();
        lblTeknisi = new javax.swing.JLabel();
        cmbTeknisi = new javax.swing.JComboBox<>();
        lblLayanan = new javax.swing.JLabel();
        cmbLayanan = new javax.swing.JComboBox<>();
        lblJenis = new javax.swing.JLabel();
        txtJenis = new javax.swing.JTextField();
        lblMerek = new javax.swing.JLabel();
        txtMerek = new javax.swing.JTextField();
        lblKeluhan = new javax.swing.JLabel();
        areaKeluhan = new javax.swing.JTextArea();
        scrAreaKeluhan = new javax.swing.JScrollPane();
        lblCatatan = new javax.swing.JLabel();
        areaCatatan = new javax.swing.JTextArea();
        scrAreaCatatan = new javax.swing.JScrollPane();
        lblInfo = new javax.swing.JLabel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        lblCari.setText("Cari nama / telepon");
        btnBaru.setText("Tambah pelanggan");
        lblPelanggan.setText("Pelanggan");
        lblTeknisi.setText("Teknisi");
        lblLayanan.setText("Layanan");
        lblJenis.setText("Jenis perangkat");
        lblMerek.setText("Merek dan model");
        lblKeluhan.setText("Keluhan");
        scrAreaKeluhan.setViewportView(areaKeluhan);
        lblCatatan.setText("Catatan (opsional)");
        scrAreaCatatan.setViewportView(areaCatatan);
        lblInfo.setText("Nomor nota otomatis");
        btnBatal.setText("Batal");
        btnSimpan.setText("Simpan antrean");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblCari, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(txtCari, 0, 275, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(btnBaru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(cmbPelanggan, 0, 450, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(cmbTeknisi, 0, 450, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(cmbLayanan, 0, 450, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblJenis, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(txtJenis, 0, 450, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblMerek, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(txtMerek, 0, 450, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblKeluhan, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(scrAreaKeluhan, 0, 450, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblCatatan, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(scrAreaCatatan, 0, 450, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblInfo, 0, 320, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCari, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblJenis, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJenis, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblMerek, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMerek, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblKeluhan, 0, 78, Short.MAX_VALUE)
                    .addComponent(scrAreaKeluhan, 0, 78, Short.MAX_VALUE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCatatan, 0, 66, Short.MAX_VALUE)
                    .addComponent(scrAreaCatatan, 0, 66, Short.MAX_VALUE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBaru;
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<Object> cmbLayanan;
    private javax.swing.JComboBox<Object> cmbPelanggan;
    private javax.swing.JComboBox<Object> cmbTeknisi;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblCatatan;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblJenis;
    private javax.swing.JLabel lblKeluhan;
    private javax.swing.JLabel lblLayanan;
    private javax.swing.JLabel lblMerek;
    private javax.swing.JLabel lblPelanggan;
    private javax.swing.JLabel lblTeknisi;
    private javax.swing.JScrollPane scrAreaCatatan;
    private javax.swing.JScrollPane scrAreaKeluhan;
    private javax.swing.JTextArea areaCatatan;
    private javax.swing.JTextArea areaKeluhan;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtJenis;
    private javax.swing.JTextField txtMerek;
    // End of variables declaration//GEN-END:variables
}
