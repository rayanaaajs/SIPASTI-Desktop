
package id.ac.polinema.sipasti.sparepart;

import id.ac.polinema.sipasti.sparepart.tipe.TipeSparepart;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class FormSparepart extends JDialog {

    private final SparepartController controller;
    private final Sparepart sparepart;
    private final boolean modeEdit;

    private JComboBox<TipeSparepart> cmbTipe;
    private JTextField txtNama;
    private JTextField txtStok;
    private JTextField txtHarga;

    private JButton btnSimpan;
    private JButton btnBatal;

    public FormSparepart(
            Window parent,
            SparepartController controller,
            Sparepart sparepart) {

        super(parent, "Form Sparepart", ModalityType.APPLICATION_MODAL);

        this.controller = controller;
        this.sparepart = sparepart;
        this.modeEdit = sparepart != null;

        initComponents();
        loadTipe();

        if (modeEdit) {
            isiData();
        }

        setSize(430, 330);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents() {
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 12));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 15, 20));

        cmbTipe = new JComboBox<>();
        txtNama = new JTextField();
        txtStok = new JTextField();
        txtHarga = new JTextField();

        panelForm.add(new JLabel("Tipe Sparepart"));
        panelForm.add(cmbTipe);

        panelForm.add(new JLabel("Nama Sparepart"));
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Stok Awal"));
        panelForm.add(txtStok);

        panelForm.add(new JLabel("Harga Satuan"));
        panelForm.add(txtHarga);

        btnSimpan = new JButton("Simpan");
        btnBatal = new JButton("Batal");

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnBatal);
        panelTombol.add(btnSimpan);

        add(panelForm, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);

        if (modeEdit) {
            txtStok.setEditable(false);
            txtStok.setToolTipText("Stok dikelola melalui fitur stok masuk.");
        }

        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpanData());
    }

    private void loadTipe() {
        try {
            List<TipeSparepart> daftarTipe = controller.getAllTipe();

            for (TipeSparepart tipe : daftarTipe) {
                cmbTipe.addItem(tipe);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat tipe: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );

            btnSimpan.setEnabled(false);
        }
    }

    private void isiData() {
        txtNama.setText(sparepart.getNamaSparepart());
        txtStok.setText(String.valueOf(sparepart.getStokTersedia()));
        txtHarga.setText(sparepart.getHargaSatuan().toPlainString());

        for (int i = 0; i < cmbTipe.getItemCount(); i++) {
            TipeSparepart tipe = cmbTipe.getItemAt(i);

            if (tipe.getIdTipe() == sparepart.getIdTipe()) {
                cmbTipe.setSelectedIndex(i);
                break;
            }
        }
    }

    private void simpanData() {
        try {
            TipeSparepart tipe =
                (TipeSparepart) cmbTipe.getSelectedItem();

            if (tipe == null) {
                throw new IllegalArgumentException(
                    "Silakan pilih tipe sparepart."
                );
            }

            String nama = txtNama.getText().trim();

            if (nama.isEmpty()) {
                throw new IllegalArgumentException(
                    "Nama sparepart wajib diisi."
                );
            }

            BigDecimal harga = new BigDecimal(
                txtHarga.getText().trim()
            );

            if (harga.signum() < 0) {
                throw new IllegalArgumentException(
                    "Harga tidak boleh negatif."
                );
            }

            if (modeEdit) {
                sparepart.setIdTipe(tipe.getIdTipe());
                sparepart.setNamaSparepart(nama);
                sparepart.setHargaSatuan(harga);

                controller.editSparepart(sparepart);

            } else {
                int stok = Integer.parseInt(
                    txtStok.getText().trim()
                );

                if (stok < 0) {
                    throw new IllegalArgumentException(
                        "Stok tidak boleh negatif."
                    );
                }

                Sparepart baru = new Sparepart(
                    tipe.getIdTipe(),
                    nama,
                    stok,
                    harga
                );

                controller.tambahSparepart(baru);
            }

            JOptionPane.showMessageDialog(
                this,
                "Data sparepart berhasil disimpan."
            );

            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Stok harus berupa bilangan bulat dan harga harus berupa angka.",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan data: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
