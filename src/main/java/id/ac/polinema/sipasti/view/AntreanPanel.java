package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.service.ServisService;
import id.ac.polinema.sipasti.controller.Navigasi;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class AntreanPanel extends JPanel {
    private final ServisDAO dao;
    private List<ServisDAO.Baris> daftar = List.of();

    public AntreanPanel(ServisDAO dao, Navigasi nav) {
        this.dao = dao;
        initComponents();
        lblJudul.setFont(lblJudul.getFont().deriveFont(18f));
        Ui.tabel(tblData);
        Ui.isi(cmbFilter,List.of("Semua layanan", "Reguler", "Express"));
        Ui.filter(tblData,txtCari,cmbFilter,5);
        btnMuat.addActionListener(e -> Ui.aksi(this, this::muat));
        btnDetail.addActionListener(e -> Ui.aksi(this, () ->
                Ui.dialog(this, "Detail servis", new DetailServisPanel(baca().servis())).setVisible(true)));
        btnTambah.addActionListener(e -> Ui.aksi(this, () -> edit(nav, null)));
        btnEdit.addActionListener(e -> Ui.aksi(this, () -> edit(nav, baca())));
        btnSelesai.addActionListener(e -> Ui.aksi(this, () -> status(true)));
        btnBatal.addActionListener(e -> Ui.aksi(this, () -> status(false)));
        SwingUtilities.invokeLater(() -> Ui.aksi(this, this::muat));
    }

    private ServisDAO.Nota baca() {
        String nomor = daftar.get(Ui.baris(tblData)).nota();
        return Ui.proses(this, () -> dao.baca(nomor));
    }

    private void muat() {
        daftar = Ui.proses(this, () -> dao.daftar("Antrean"));
        DefaultTableModel tabel = (DefaultTableModel)tblData.getModel();
        tabel.setRowCount(0);
        for (ServisDAO.Baris b : daftar) tabel.addRow(new Object[]{b.nota(), Ui.waktu(b.masuk()), b.pelanggan(), b.perangkat(), b.teknisi(), b.layanan()});
        lblJumlah.setText("Total " + daftar.size() + " nota");
    }

    private void edit(Navigasi nav, ServisDAO.Nota nota) {
        if (nota != null && !"Antrean".equals(nota.servis().getKategoriTransaksi()))
            throw new IllegalStateException("Antrean sudah berubah. Muat ulang daftar.");
        if (new FormAntrean(dao,nav,nota).buka(this)) {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            muat();
        }
    }

    private void status(boolean selesai) {
        ServisDAO.Baris baris = daftar.get(Ui.baris(tblData));
        String pesan = selesai ? "Selesaikan servis dan pindahkan ke Finalisasi?"
                : "Batalkan servis dan pindahkan ke Riwayat tanpa tagihan?";
        if (Ui.yakin(this,baris.nota() + " • " + baris.pelanggan() + "\n" + pesan
                + "\nPerubahan ini tidak bisa dibatalkan.")) {
            Ui.proses(this,() -> { new ServisService(dao).ubahStatus(baris,selesai); return null; });
            muat();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblJudul = new javax.swing.JLabel();
        btnMuat = new javax.swing.JButton();
        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        cmbFilter = new javax.swing.JComboBox<>();
        tblData = new javax.swing.JTable();
        scrTblData = new javax.swing.JScrollPane();
        lblJumlah = new javax.swing.JLabel();
        btnDetail = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        btnSelesai = new javax.swing.JButton();
        btnTambah = new javax.swing.JButton();

        lblJudul.setText("Antrean servis");
        btnMuat.setText("Muat ulang");
        lblCari.setText("Cari");
        tblData.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Nota", "Masuk (WIB)", "Pelanggan", "Perangkat", "Teknisi", "Layanan"}) {
            @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
        });
        scrTblData.setViewportView(tblData);
        lblJumlah.setText("0 nota");
        btnDetail.setText("Detail");
        btnEdit.setText("Edit");
        btnBatal.setText("Batalkan servis");
        btnSelesai.setText("Selesaikan");
        btnTambah.setText("Tambah antrean");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblJudul, 0, 700, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(btnMuat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(txtCari, 0, 330, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(scrTblData, 0, 900, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblJumlah, 0, 125, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(btnDetail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(btnSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMuat, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCari, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(scrTblData, 0, 305, Short.MAX_VALUE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnMuat;
    private javax.swing.JButton btnSelesai;
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<Object> cmbFilter;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JScrollPane scrTblData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtCari;
    // End of variables declaration//GEN-END:variables
}
