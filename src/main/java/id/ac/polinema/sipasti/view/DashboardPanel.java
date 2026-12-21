package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import id.ac.polinema.sipasti.controller.Navigasi;
import id.ac.polinema.sipasti.dao.DashboardDAO;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {
    private final DashboardDAO dao = new DashboardDAO();

    public DashboardPanel(Navigasi nav) {
        initComponents();
        lblJudul.setFont(lblJudul.getFont().deriveFont(18f));
        Ui.tabel(tblFinalisasi);
        Ui.tabel(tblBeban);
        btnBuka.setEnabled(nav.tersedia("Finalisasi"));
        btnBuka.addActionListener(e -> Ui.aksi(this, () -> nav.buka("Finalisasi")));
        btnMuat.addActionListener(e -> Ui.aksi(this, this::muat));
        SwingUtilities.invokeLater(() -> Ui.aksi(this, this::muat));
    }

    private void muat() {
        DashboardDAO.Ringkasan hasil = Ui.proses(this, dao::baca);
        lblAntrean.setText("Antrean  " + hasil.antrean());
        lblFinalisasi.setText("Finalisasi  " + hasil.finalisasi());
        lblRiwayat.setText("Riwayat  " + hasil.riwayat());
        lblPendapatan.setText("Dibayar hari ini  " + Ui.rupiah(hasil.pendapatan()));
        DefaultTableModel servis = (DefaultTableModel) tblFinalisasi.getModel();
        DefaultTableModel beban = (DefaultTableModel) tblBeban.getModel();
        servis.setRowCount(0);
        beban.setRowCount(0);
        for (Object[] baris : hasil.menunggu()) {
            baris[3] = Ui.rupiah((java.math.BigDecimal)baris[3]);
            servis.addRow(baris);
        }
        hasil.beban().forEach(beban::addRow);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblJudul = new javax.swing.JLabel();
        btnMuat = new javax.swing.JButton();
        lblAntrean = new javax.swing.JLabel();
        lblFinalisasi = new javax.swing.JLabel();
        lblRiwayat = new javax.swing.JLabel();
        lblPendapatan = new javax.swing.JLabel();
        lblBelum = new javax.swing.JLabel();
        btnBuka = new javax.swing.JButton();
        tblFinalisasi = new javax.swing.JTable();
        scrTblFinalisasi = new javax.swing.JScrollPane();
        lblBeban = new javax.swing.JLabel();
        tblBeban = new javax.swing.JTable();
        scrTblBeban = new javax.swing.JScrollPane();

        lblJudul.setText("Ringkasan servis");
        btnMuat.setText("Muat ulang");
        lblAntrean.setText("Antrean");
        lblFinalisasi.setText("Finalisasi");
        lblRiwayat.setText("Riwayat");
        lblPendapatan.setText("Pendapatan hari ini");
        lblBelum.setText("Servis selesai yang belum dibayar atau diambil");
        btnBuka.setText("Buka finalisasi");
        tblFinalisasi.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Nota", "Pelanggan", "Perangkat", "Tagihan", "Pembayaran", "Pengambilan"}) {
            @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
        });
        scrTblFinalisasi.setViewportView(tblFinalisasi);
        lblBeban.setText("Beban teknisi aktif");
        tblBeban.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Teknisi", "Unit menunggu"}) {
            @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
        });
        scrTblBeban.setViewportView(tblBeban);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblJudul, 0, 600, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(btnMuat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblAntrean, 0, 140, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblFinalisasi, 0, 140, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblRiwayat, 0, 140, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblPendapatan, 0, 320, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblBelum, 0, 600, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(btnBuka, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(scrTblFinalisasi, 0, 900, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblBeban, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(scrTblBeban, 0, 900, Short.MAX_VALUE)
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
                    .addComponent(lblAntrean, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFinalisasi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblBelum, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuka, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(scrTblFinalisasi, 0, 175, Short.MAX_VALUE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblBeban, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(scrTblBeban, 0, 102, Short.MAX_VALUE))
                .addGap(16)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuka;
    private javax.swing.JButton btnMuat;
    private javax.swing.JLabel lblAntrean;
    private javax.swing.JLabel lblBeban;
    private javax.swing.JLabel lblBelum;
    private javax.swing.JLabel lblFinalisasi;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblPendapatan;
    private javax.swing.JLabel lblRiwayat;
    private javax.swing.JScrollPane scrTblBeban;
    private javax.swing.JScrollPane scrTblFinalisasi;
    private javax.swing.JTable tblBeban;
    private javax.swing.JTable tblFinalisasi;
    // End of variables declaration//GEN-END:variables
}
