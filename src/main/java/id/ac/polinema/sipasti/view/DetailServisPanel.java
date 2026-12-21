package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import id.ac.polinema.sipasti.model.*;
import javax.swing.table.DefaultTableModel;
import java.util.Objects;

public class DetailServisPanel extends JPanel {
    public DetailServisPanel(Servis s) {
        initComponents();
        lblNota.setText(s.getNoNota() + "  •  " + s.getJenisLayanan());
        lblNota.setFont(lblNota.getFont().deriveFont(18f));
        lblStatus.setText(s.getStatusPengerjaan());
        String teks = "Pelanggan     " + s.getPelanggan().getNama() + "  •  " + s.getPelanggan().getNoTelepon()
                + "\nAdmin             " + s.getAdmin().getNamaAdmin()
                + "\nTeknisi           " + s.getTeknisi().getNama()
                + "\nPerangkat      " + s.getJenisPerangkat() + "  •  " + s.getMerekModel()
                + "\nKeluhan         " + s.getKeluhan()
                + "\nCatatan          " + Objects.toString(s.getCatatan(),"—")
                + "\nMasuk (WIB)   " + Ui.waktu(s.getTanggalMasuk());
        if (s.getTanggalDibatalkan() != null) teks += "\nDibatalkan      " + Ui.waktu(s.getTanggalDibatalkan());
        Validasi v = s.getValidasi();
        if (v != null) {
            teks += "\nSelesai           " + Ui.waktu(s.getTanggalSelesai())
                    + "\nPembayaran   " + v.getStatusPembayaran() + "   " + Ui.waktu(v.getTanggalBayar())
                    + "\nPengambilan  " + v.getStatusPengambilan() + "   " + Ui.waktu(v.getTanggalDiambil());
        }
        areaData.setEditable(false);
        areaData.setLineWrap(true);
        areaData.setWrapStyleWord(true);
        areaData.setText(teks);
        areaData.setCaretPosition(0);
        Ui.tabel(tblRincian);
        DefaultTableModel model = (DefaultTableModel)tblRincian.getModel();
        for (DetailServis d : s.getDetailServis()) {
            if (d.getJumlahDipakai() > 0) model.addRow(new Object[]{d.getSparepart().getNamaSparepart(),
                    d.getJumlahDipakai(),Ui.rupiah(d.getHargaSatuan()),Ui.rupiah(d.hitungSubtotal())});
        }
        lblBiaya.setText("Jasa   " + Ui.rupiah(s.getBiayaJasa()) + "      Express   "
                + Ui.rupiah(s.getBiayaExpress()) + "      Sparepart   " + Ui.rupiah(s.hitungTotalSparepart()));
        lblTotal.setText("Total biaya   " + Ui.rupiah(s.hitungTotalBiaya()));
        btnTutup.addActionListener(e -> Ui.tutup(this));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblNota = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        areaData = new javax.swing.JTextArea();
        scrAreaData = new javax.swing.JScrollPane();
        lblPart = new javax.swing.JLabel();
        tblRincian = new javax.swing.JTable();
        scrTblRincian = new javax.swing.JScrollPane();
        lblBiaya = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnTutup = new javax.swing.JButton();

        lblNota.setText("Detail servis");
        lblStatus.setText("Status");
        scrAreaData.setViewportView(areaData);
        lblPart.setText("Pemakaian sparepart");
        tblRincian.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Sparepart","Jumlah","Harga satuan","Subtotal"}) {
            @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
        });
        scrTblRincian.setViewportView(tblRincian);
        lblBiaya.setText("Rincian biaya");
        lblTotal.setText("Total biaya");
        btnTutup.setText("Tutup");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblNota, 0, 490, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(scrAreaData, 0, 680, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblPart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(scrTblRincian, 0, 680, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblBiaya, 0, 680, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblTotal, 0, 480, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblNota, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(scrAreaData, 0, 236, Short.MAX_VALUE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPart, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(scrTblRincian, 0, 125, Short.MAX_VALUE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblBiaya, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTutup;
    private javax.swing.JLabel lblBiaya;
    private javax.swing.JLabel lblNota;
    private javax.swing.JLabel lblPart;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JScrollPane scrAreaData;
    private javax.swing.JScrollPane scrTblRincian;
    private javax.swing.JTable tblRincian;
    private javax.swing.JTextArea areaData;
    // End of variables declaration//GEN-END:variables
}
