package id.ac.polinema.sipasti.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import id.ac.polinema.sipasti.controller.Navigasi;
import id.ac.polinema.sipasti.dao.ServisDAO;
import id.ac.polinema.sipasti.util.Ui;

public class RiwayatPanel extends JPanel {

    private final ServisDAO dao = new ServisDAO();
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JTextField txtCari = new JTextField(20);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua", "Selesai", "Dibatalkan"});

    public RiwayatPanel(Navigasi navigasi) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Header + Search + Filter Status + Tombol Muat Ulang
        JPanel atas = new JPanel(new BorderLayout(10, 10));
        JLabel judul = new JLabel("Riwayat Servis");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));
        atas.add(judul, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.add(new JLabel("Cari:"));
        kanan.add(txtCari);
        kanan.add(new JLabel("Status:"));
        kanan.add(cmbStatus);

        JButton btnMuat = new JButton("Muat ulang");
        kanan.add(btnMuat);
        atas.add(kanan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        // Tabel (read-only)
        String[] kolom = {"No Nota", "Pelanggan", "Perangkat", "Teknisi", "Layanan", "Status", "Total Biaya", "Pembayaran", "Pengambilan", "Masuk"};
        model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabel = new JTable(model);
        Ui.tabel(tabel);
        // Kolom index 5 adalah "Status" (Selesai / Dibatalkan)
        Ui.filter(tabel, txtCari, cmbStatus, 5);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Aksi tombol
        btnMuat.addActionListener(e -> muatData());

        // Muat data otomatis saat panel dibuka
        SwingUtilities.invokeLater(this::muatData);
    }

    private void muatData() {
        Ui.aksi(this, () -> {
            List<Object[]> data = Ui.proses(this, () -> dao.daftarRingkas("Riwayat"));
            model.setRowCount(0);
            for (Object[] row : data) {
                model.addRow(new Object[]{
                    row[0], // no_nota
                    row[1], // nama_pelanggan
                    row[2], // perangkat
                    row[3], // nama_teknisi
                    row[4], // jenis_layanan
                    row[5], // status_pengerjaan
                    Ui.rupiah((BigDecimal) row[6]), // total_biaya
                    row[7], // status_pembayaran
                    row[8], // status_pengambilan
                    Ui.waktu((OffsetDateTime) row[9]) // tanggal_masuk
                });
            }
        });
    }
}