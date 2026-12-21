package id.ac.polinema.sipasti.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import id.ac.polinema.sipasti.controller.Navigasi;
import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.util.Ui;

public class FinalisasiPanel extends JPanel {

    private final ServisDAO dao = new ServisDAO();
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JTextField txtCari = new JTextField(20);

    public FinalisasiPanel(Navigasi navigasi) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Header + Search + Tombol
        JPanel atas = new JPanel(new BorderLayout(10, 10));
        JLabel judul = new JLabel("Finalisasi Servis");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));
        atas.add(judul, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.add(new JLabel("Cari:"));
        kanan.add(txtCari);

        JButton btnMuat = new JButton("Muat ulang");
        JButton btnProses = new JButton("Proses Finalisasi");
        kanan.add(btnMuat);
        kanan.add(btnProses);
        atas.add(kanan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        // Tabel
        String[] kolom = {"No Nota", "Pelanggan", "Perangkat", "Layanan", "Total Biaya", "Pembayaran", "Pengambilan"};
        model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabel = new JTable(model);
        Ui.tabel(tabel);
        Ui.filter(tabel, txtCari, null, 0);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Aksi tombol
        btnMuat.addActionListener(e -> muatData());
        btnProses.addActionListener(e -> bukaDialogFinalisasi());

        // Muat data otomatis saat panel dibuka
        SwingUtilities.invokeLater(this::muatData);
    }

    private void muatData() {
        Ui.aksi(this, () -> {
            List<Object[]> data = Ui.proses(this, () -> dao.daftarRingkas("Finalisasi"));
            model.setRowCount(0);
            for (Object[] row : data) {
                model.addRow(new Object[]{
                    row[0], // no_nota
                    row[1], // nama_pelanggan
                    row[2], // perangkat
                    row[4], // jenis_layanan
                    Ui.rupiah((BigDecimal) row[6]), // total_biaya
                    row[7], // status_pembayaran
                    row[8]  // status_pengambilan
                });
            }
        });
    }

    private void bukaDialogFinalisasi() {
        Ui.aksi(this, () -> {
            int row = Ui.baris(tabel);
            String noNota = String.valueOf(model.getValueAt(row, 0));
            String layanan = String.valueOf(model.getValueAt(row, 3));
            String bayarSaatIni = String.valueOf(model.getValueAt(row, 5));
            String ambilSaatIni = String.valueOf(model.getValueAt(row, 6));

            JTextField txtJasa = new JTextField("0", 15);
            JTextField txtExpress = new JTextField("Express".equalsIgnoreCase(layanan) ? "25000" : "0", 15);
            JCheckBox chkLunas = new JCheckBox("Tandai Sudah Lunas", "Lunas".equalsIgnoreCase(bayarSaatIni));
            JCheckBox chkDiambil = new JCheckBox("Tandai Sudah Diambil", "Sudah Diambil".equalsIgnoreCase(ambilSaatIni));

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            form.add(new JLabel("No Nota:"));
            form.add(new JLabel(noNota));
            form.add(new JLabel("Layanan:"));
            form.add(new JLabel(layanan));
            form.add(new JLabel("Biaya Jasa (Rp):"));
            form.add(txtJasa);
            form.add(new JLabel("Biaya Express (Rp):"));
            form.add(txtExpress);
            form.add(chkLunas);
            form.add(chkDiambil);

            int pilih = JOptionPane.showConfirmDialog(this, form,
                    "Proses Finalisasi - " + noNota,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (pilih == JOptionPane.OK_OPTION) {
                BigDecimal biayaJasa = Ui.nominal(txtJasa.getText());
                BigDecimal biayaExpress = Ui.nominal(txtExpress.getText());
                boolean lunasi = chkLunas.isSelected();
                boolean diambil = chkDiambil.isSelected();

                Ui.proses(this, () -> {
                    dao.finalisasi(noNota, biayaJasa, biayaExpress, lunasi, diambil);
                    return null;
                });
                Ui.info(this, "Finalisasi nota " + noNota + " berhasil disimpan.");
                muatData();
            }
        });
    }
}