package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import id.ac.polinema.sipasti.model.*;
import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.service.ServisService;
import java.awt.Component;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.math.BigDecimal;
import javax.swing.table.DefaultTableModel;

public class FormFinalisasi extends JPanel {
    private final ServisDAO dao;
    private final ServisDAO.Nota data;
    private final Servis servis;
    private final boolean lunas;
    private boolean tersimpan;
    private final Map<Integer,Integer> awal = new HashMap<>();

    public FormFinalisasi(ServisDAO dao, ServisDAO.Nota data) {
        this.dao = dao;
        this.data = data;
        this.servis = data.servis();
        this.lunas = servis.getValidasi().isLunas();
        initComponents();
        Ui.tabel(tblPart);
        lblNota.setText(servis.getNoNota() + "  •  " + servis.getPelanggan().getNama());
        lblNota.setFont(lblNota.getFont().deriveFont(17f));
        lblStatus.setText(servis.getValidasi().getStatusPembayaran());
        for (DetailServis d : servis.getDetailServis())
            awal.put(d.getSparepart().getIdSparepart(), d.getJumlahDipakai());
        txtJasa.setText(servis.getBiayaJasa() == null ? "" : servis.getBiayaJasa().toPlainString());
        txtJasa.setEditable(!lunas);
        chkLunas.setSelected(lunas);
        chkLunas.setEnabled(!lunas);
        chkAmbil.setEnabled(lunas);
        cmbPart.setEnabled(!lunas);
        txtJumlah.setEnabled(!lunas);
        btnPart.setEnabled(!lunas);
        if (lunas) {
            lblBantu.setText("Tagihan sudah lunas. Rincian biaya terkunci.");
            lblInfo.setText("Konfirmasi pengambilan perangkat.");
        }
        chkLunas.addActionListener(e -> {
            chkAmbil.setEnabled(chkLunas.isSelected());
            if (!chkLunas.isSelected()) chkAmbil.setSelected(false);
        });
        tblPart.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPart.getSelectedRow() >= 0 && !lunas) {
                DetailServis d = servis.getDetailServis().get(Ui.baris(tblPart));
                for (int i=0; i<cmbPart.getItemCount(); i++) {
                    Sparepart p = (Sparepart)cmbPart.getItemAt(i);
                    if (p.getIdSparepart() == d.getSparepart().getIdSparepart()) cmbPart.setSelectedIndex(i);
                }
                txtJumlah.setText(String.valueOf(d.getJumlahDipakai()));
            }
        });
        cmbPart.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object o, int index,
                    boolean dipilih, boolean fokus) {
                if (o instanceof Sparepart p) o = "#" + p.getIdSparepart() + "  " + p.getNamaSparepart()
                        + "  •  " + Ui.rupiah(p.getHargaSatuan()) + "  •  stok " + p.getStokTersedia();
                return super.getListCellRendererComponent(list,o,index,dipilih,fokus);
            }
        });
        Ui.berubah(txtJasa,this::total);
        btnPart.addActionListener(e -> Ui.aksi(this, this::terapkan));
        btnSimpan.addActionListener(e -> Ui.aksi(this, this::simpan));
        btnBatal.addActionListener(e -> Ui.tutup(this));
        tampilkan();
    }

    public boolean buka(Component asal) {
        if (!lunas) {
            List<Sparepart> stok = Ui.proses(asal, dao::stok);
            Ui.isi(cmbPart,stok);
            cmbPart.setSelectedIndex(-1);
        }
        Ui.dialog(asal,"Finalisasi servis",this).setVisible(true);
        return tersimpan;
    }

    private void terapkan() {
        Sparepart p = (Sparepart)cmbPart.getSelectedItem();
        if (p == null) throw new IllegalArgumentException("Pilih sparepart dahulu.");
        int jumlah = Ui.bilangan(txtJumlah.getText());
        int id = p.getIdSparepart();
        if (jumlah > (long)p.getStokTersedia() + awal.getOrDefault(id,0))
            throw new IllegalArgumentException("Stok tidak mencukupi.");
        boolean ada = servis.getDetailServis().stream().anyMatch(d -> d.getSparepart().getIdSparepart() == id);
        if (ada) servis.ubahJumlahSparepart(id,jumlah);
        else servis.tambahSparepart(p,jumlah);
        tampilkan();
        txtJumlah.setText("");
        cmbPart.setSelectedIndex(-1);
    }

    private void tampilkan() {
        tblPart.clearSelection();
        DefaultTableModel model = (DefaultTableModel)tblPart.getModel();
        model.setRowCount(0);
        for (DetailServis d : servis.getDetailServis())
            model.addRow(new Object[]{d.getSparepart().getNamaSparepart(),d.getJumlahDipakai(),
                    Ui.rupiah(d.getHargaSatuan()),Ui.rupiah(d.hitungSubtotal())});
        total();
    }

    private void total() {
        BigDecimal tambahan = servis.getBiayaJasa() == null && servis.getBiayaExpress().signum() == 0
                ? servis.getLayanan().getBiayaTambahan() : servis.getBiayaExpress();
        lblExpress.setText(servis.getJenisLayanan() + "   + " + Ui.rupiah(tambahan));
        lblPart.setText("Sparepart   " + Ui.rupiah(servis.hitungTotalSparepart()));
        try {
            BigDecimal biaya = Ui.nominal(txtJasa.getText()).add(tambahan).add(servis.hitungTotalSparepart());
            lblTotal.setText("Total   " + Ui.rupiah(biaya));
        } catch (IllegalArgumentException e) { lblTotal.setText("Total   —"); }
    }

    private void simpan() {
        boolean bayar = chkLunas.isSelected();
        boolean ambil = chkAmbil.isSelected();
        if (lunas && !ambil) throw new IllegalArgumentException("Centang pengambilan atau pilih Batal.");
        if (!lunas) {
            if (!txtJumlah.getText().isBlank() && cmbPart.getSelectedItem() != null) {
                Sparepart p = (Sparepart)cmbPart.getSelectedItem();
                int jumlah = Ui.bilangan(txtJumlah.getText());
                boolean sama = servis.getDetailServis().stream().anyMatch(d ->
                        d.getSparepart().getIdSparepart() == p.getIdSparepart() && d.getJumlahDipakai() == jumlah);
                if (!sama) throw new IllegalArgumentException("Klik Terapkan jumlah sebelum menyimpan.");
            }
            servis.setBiayaJasa(Ui.nominal(txtJasa.getText()));
        }
        String pesan = ambil ? "Konfirmasi lunas dan sudah diambil? Nota akan masuk riwayat."
                : bayar ? "Konfirmasi pembayaran lunas? Biaya akan dikunci." : "Simpan rincian biaya?";
        if (!Ui.yakin(this,servis.getNoNota() + "  •  " + Ui.rupiah(servis.hitungTotalBiaya()) + "\n" + pesan)) return;
        Ui.proses(this, () -> { new ServisService(dao).finalisasi(data,bayar,ambil); return null; });
        tersimpan = true;
        Ui.tutup(this);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblNota = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblJasa = new javax.swing.JLabel();
        txtJasa = new javax.swing.JTextField();
        lblExpress = new javax.swing.JLabel();
        lblPakai = new javax.swing.JLabel();
        cmbPart = new javax.swing.JComboBox<>();
        lblJumlah = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        btnPart = new javax.swing.JButton();
        tblPart = new javax.swing.JTable();
        scrTblPart = new javax.swing.JScrollPane();
        lblBantu = new javax.swing.JLabel();
        lblPart = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        chkLunas = new javax.swing.JCheckBox();
        chkAmbil = new javax.swing.JCheckBox();
        lblInfo = new javax.swing.JLabel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        lblNota.setText("Finalisasi servis");
        lblStatus.setText("Belum Dibayar");
        lblJasa.setText("Biaya jasa (Rp)");
        lblExpress.setText("Express");
        lblPakai.setText("Sparepart yang digunakan");
        lblJumlah.setText("Jumlah");
        btnPart.setText("Terapkan jumlah");
        tblPart.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Sparepart","Jumlah","Harga satuan","Subtotal"}) {
            @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
        });
        scrTblPart.setViewportView(tblPart);
        lblBantu.setText("Pilih baris untuk koreksi. Gunakan jumlah 0 untuk membatalkan pemakaian sebelum lunas.");
        lblPart.setText("Subtotal sparepart");
        lblTotal.setText("Total tagihan");
        chkLunas.setText("Pembayaran lunas");
        chkAmbil.setText("Perangkat sudah diambil");
        lblInfo.setText("Isi biaya jasa, termasuk 0 untuk servis gratis.");
        btnBatal.setText("Batal");
        btnSimpan.setText("Simpan finalisasi");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblNota, 0, 430, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblJasa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(txtJasa, 0, 230, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblExpress, 0, 280, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblPakai, 0, 500, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(cmbPart, 0, 418, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(8)
                    .addComponent(btnPart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(scrTblPart, 0, 750, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblBantu, 0, 735, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblPart, 0, 374, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(lblTotal, 0, 370, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(chkLunas, 0, 300, Short.MAX_VALUE)
                    .addGap(8)
                    .addComponent(chkAmbil, 0, 390, Short.MAX_VALUE)
                    .addGap(16))
                .addGroup(layout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(lblInfo, 0, 430, Short.MAX_VALUE)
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
                    .addComponent(lblNota, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblJasa, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJasa, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblExpress, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPakai, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(cmbPart, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPart, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(scrTblPart, 0, 152, Short.MAX_VALUE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblBantu, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPart, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(chkLunas, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkAmbil, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnPart;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JCheckBox chkAmbil;
    private javax.swing.JCheckBox chkLunas;
    private javax.swing.JComboBox<Object> cmbPart;
    private javax.swing.JLabel lblBantu;
    private javax.swing.JLabel lblExpress;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblJasa;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblNota;
    private javax.swing.JLabel lblPakai;
    private javax.swing.JLabel lblPart;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JScrollPane scrTblPart;
    private javax.swing.JTable tblPart;
    private javax.swing.JTextField txtJasa;
    private javax.swing.JTextField txtJumlah;
    // End of variables declaration//GEN-END:variables
}
