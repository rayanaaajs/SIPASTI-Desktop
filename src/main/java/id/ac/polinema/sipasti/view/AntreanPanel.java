package id.ac.polinema.sipasti.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.OffsetDateTime;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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

public class AntreanPanel extends JPanel {

    private final ServisDAO dao = new ServisDAO();
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JTextField txtCari = new JTextField(20);

    public AntreanPanel(Navigasi navigasi) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Header + Search + Tombol
        JPanel atas = new JPanel(new BorderLayout(10, 10));
        JLabel judul = new JLabel("Antrean Servis");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));
        atas.add(judul, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.add(new JLabel("Cari:"));
        kanan.add(txtCari);

        JButton btnMuat = new JButton("Muat ulang");
        JButton btnSelesai = new JButton("Selesaikan");
        JButton btnBatal = new JButton("Batalkan");

        kanan.add(btnMuat);
        kanan.add(btnSelesai);
        kanan.add(btnBatal);
        atas.add(kanan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        // Tabel
        String[] kolom = {"No Nota", "Pelanggan", "Perangkat", "Teknisi", "Layanan", "Status", "Masuk"};
        model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabel = new JTable(model);
        Ui.tabel(tabel);
        Ui.filter(tabel, txtCari, null, 0);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Aksi tombol
        btnMuat.addActionListener(e -> muatData());
        btnSelesai.addActionListener(e -> ubahStatusTerpilih("Selesai"));
        btnBatal.addActionListener(e -> ubahStatusTerpilih("Dibatalkan"));

        // Muat data otomatis saat panel dibuka
        SwingUtilities.invokeLater(this::muatData);
    }

    private void muatData() {
        Ui.aksi(this, () -> {
            List<Object[]> data = Ui.proses(this, () -> dao.daftarRingkas("Antrean"));
            model.setRowCount(0);
            for (Object[] row : data) {
                model.addRow(new Object[]{
                    row[0], // no_nota
                    row[1], // nama_pelanggan
                    row[2], // perangkat
                    row[3], // nama_teknisi
                    row[4], // jenis_layanan
                    row[5], // status_pengerjaan
                    Ui.waktu((OffsetDateTime) row[9])
                });
            }
        });
    }

    private void ubahStatusTerpilih(String statusBaru) {
        Ui.aksi(this, () -> {
            int row = Ui.baris(tabel);
            String noNota = String.valueOf(model.getValueAt(row, 0));
            if (!Ui.yakin(this, "Ubah status nota " + noNota + " menjadi " + statusBaru + "?")) {
                return;
            }
            Ui.proses(this, () -> {
                dao.ubahStatus(noNota, statusBaru);
                return null;
            });
            Ui.info(this, "Status nota " + noNota + " berhasil diubah ke " + statusBaru + ".");
            muatData();
        });
    }
}