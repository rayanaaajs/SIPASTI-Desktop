package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.controller.Navigasi;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class FinalisasiPanel extends JPanel {
    private final ServisDAO dao;
    private List<ServisDAO.Baris> daftar = List.of();

    public FinalisasiPanel(ServisDAO dao) {
        this.dao = dao;
        initComponents();
        lblJudul.setFont(lblJudul.getFont().deriveFont(18f));
        Ui.tabel(tblData);
        Ui.isi(cmbFilter,List.of("Semua pembayaran", "Belum Dibayar", "Lunas"));
        Ui.filter(tblData,txtCari,cmbFilter,4);
        btnMuat.addActionListener(e -> Ui.aksi(this, this::muat));
        btnDetail.addActionListener(e -> Ui.aksi(this, () ->
                Ui.dialog(this, "Detail servis", new DetailServisPanel(baca().servis())).setVisible(true)));
        btnBiaya.addActionListener(e -> Ui.aksi(this, () -> {
            ServisDAO.Nota nota = baca();
            if (!"Finalisasi".equals(nota.servis().getKategoriTransaksi()))
                throw new IllegalStateException("Nota sudah masuk riwayat. Muat ulang daftar.");
            if (new FormFinalisasi(dao,nota).buka(this)) muat();
        }));
        SwingUtilities.invokeLater(() -> Ui.aksi(this, this::muat));
    }

    private ServisDAO.Nota baca() {
        String nomor = daftar.get(Ui.baris(tblData)).nota();
        return Ui.proses(this, () -> dao.baca(nomor));
    }

    private void muat() {
        daftar = Ui.proses(this, () -> dao.daftar("Finalisasi"));
        DefaultTableModel tabel = (DefaultTableModel)tblData.getModel();
        tabel.setRowCount(0);
        for (ServisDAO.Baris b : daftar) tabel.addRow(new Object[]{b.nota(), b.pelanggan(), b.perangkat(), Ui.rupiah(b.total()), b.pembayaran(), b.pengambilan()});
        lblJumlah.setText("Total " + daftar.size() + " nota");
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
        btnBiaya = new javax.swing.JButton();

        lblJudul.setText("Finalisasi servis");
        btnMuat.setText("Muat ulang");
        lblCari.setText("Cari");
        tblData.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Nota", "Pelanggan", "Perangkat", "Jumlah", "Pembayaran", "Pengambilan"}) {
            @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
        });
        scrTblData.setViewportView(tblData);
        lblJumlah.setText("0 nota");
        btnDetail.setText("Detail");
        btnBiaya.setText("Proses finalisasi");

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
                    .addComponent(btnBiaya, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(btnBiaya, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBiaya;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnMuat;
    private javax.swing.JComboBox<Object> cmbFilter;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JScrollPane scrTblData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtCari;
    // End of variables declaration//GEN-END:variables
}
