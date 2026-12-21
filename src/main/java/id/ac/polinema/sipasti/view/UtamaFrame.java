package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import id.ac.polinema.sipasti.controller.Navigasi;
import id.ac.polinema.sipasti.model.Admin;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class UtamaFrame extends JFrame {
    private final Map<String,JButton> menu = new LinkedHashMap<>();
    private final Navigasi navigasi;

    public UtamaFrame(Admin admin) {
        initComponents();
        lblNama.setFont(lblNama.getFont().deriveFont(Font.BOLD, 20f));
        lblAdmin.setText(admin.getNamaAdmin());
        navigasi = new Navigasi(admin, this::tampilkan);
        navigasi.daftar("Dashboard", () -> new DashboardPanel(navigasi));
        navigasi.pasangModul();
        menu.put("Dashboard", btnDashboard);
        menu.put("Antrean", btnAntrean);
        menu.put("Finalisasi", btnFinalisasi);
        menu.put("Riwayat", btnRiwayat);
        menu.put("Teknisi", btnTeknisi);
        menu.put("Pelanggan", btnPelanggan);
        menu.put("Sparepart", btnSparepart);
        menu.forEach((nama, tombol) -> {
            tombol.setEnabled(navigasi.tersedia(nama));
            if (!tombol.isEnabled()) tombol.setToolTipText("Modul belum digabung");
            tombol.addActionListener(e -> Ui.aksi(this, () -> navigasi.buka(nama)));
        });
        btnKeluar.addActionListener(e -> {
            if (Ui.yakin(this, "Keluar dari akun ini?")) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        setMinimumSize(new Dimension(990, 635));
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(() -> Ui.aksi(this, () -> navigasi.buka("Dashboard")));
    }

    private void tampilkan(String nama, JPanel halaman) {
        menu.forEach((key, tombol) -> {
            boolean aktif = key.equals(nama);

            tombol.setOpaque(true);
            tombol.setContentAreaFilled(true);

            tombol.setBackground(aktif
                    ? new Color(0, 153, 255)
                    : Color.WHITE);

            tombol.setForeground(aktif
                    ? Color.WHITE
                    : Color.BLACK);

            tombol.setFont(tombol.getFont()
                    .deriveFont(aktif ? Font.BOLD : Font.PLAIN));
        });

        setTitle("SIPASTI • " + nama);
        pnlKonten.removeAll();
        pnlKonten.add(halaman, BorderLayout.CENTER);
        pnlKonten.revalidate();
        pnlKonten.repaint();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNama = new javax.swing.JLabel();
        lblAdmin = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();
        btnDashboard = new javax.swing.JButton();
        btnAntrean = new javax.swing.JButton();
        btnFinalisasi = new javax.swing.JButton();
        btnRiwayat = new javax.swing.JButton();
        btnTeknisi = new javax.swing.JButton();
        btnPelanggan = new javax.swing.JButton();
        btnSparepart = new javax.swing.JButton();
        pnlKonten = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIPASTI Desktop");

        lblNama.setText("SIPASTI Desktop");

        lblAdmin.setText("Admin");

        btnKeluar.setBackground(new java.awt.Color(204, 0, 0));
        btnKeluar.setForeground(new java.awt.Color(255, 255, 255));
        btnKeluar.setText("Keluar");
        btnKeluar.addActionListener(this::btnKeluarActionPerformed);

        btnDashboard.setBackground(new java.awt.Color(0, 153, 255));
        btnDashboard.setForeground(new java.awt.Color(255, 255, 255));
        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(this::btnDashboardActionPerformed);

        btnAntrean.setText("Antrean");

        btnFinalisasi.setText("Finalisasi");

        btnRiwayat.setText("Riwayat");

        btnTeknisi.setText("Teknisi");

        btnPelanggan.setText("Pelanggan");

        btnSparepart.setText("Sparepart");

        pnlKonten.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNama, 0, 450, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(lblAdmin)
                        .addGap(8, 8, 8)
                        .addComponent(btnKeluar))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnDashboard, 0, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnAntrean, 0, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnFinalisasi, 0, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnRiwayat, 0, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnTeknisi, 0, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnPelanggan, 0, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnSparepart, 0, 140, Short.MAX_VALUE))
                    .addComponent(pnlKonten, 0, 1028, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblNama, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAntrean, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFinalisasi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(pnlKonten, 0, 540, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKeluarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnKeluarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAntrean;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnFinalisasi;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnPelanggan;
    private javax.swing.JButton btnRiwayat;
    private javax.swing.JButton btnSparepart;
    private javax.swing.JButton btnTeknisi;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblNama;
    private javax.swing.JPanel pnlKonten;
    // End of variables declaration//GEN-END:variables
}
