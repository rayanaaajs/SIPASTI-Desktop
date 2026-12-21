
package id.ac.polinema.sipasti.sparepart.tipe;

import javax.swing.*;
import java.awt.*;

public class FormTipeSparepart extends JDialog {

    private final TipeSparepartDAO dao;
    private final TipeSparepart tipe;

    private JTextField txtNamaTipe;
    private JButton btnSimpan;
    private JButton btnBatal;

    public FormTipeSparepart(
            Window parent,
            TipeSparepartDAO dao,
            TipeSparepart tipe
    ) {
        super(parent, "Form Tipe Sparepart", ModalityType.APPLICATION_MODAL);

        this.dao = dao;
        this.tipe = tipe;

        initComponents();
        isiData();

        setSize(400, 220);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(2, 1, 5, 5));
        panelForm.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        JLabel lblNama = new JLabel("Nama Tipe Sparepart");
        txtNamaTipe = new JTextField();

        panelForm.add(lblNama);
        panelForm.add(txtNamaTipe);

        add(panelForm, BorderLayout.CENTER);

        btnSimpan = new JButton("Simpan");
        btnBatal = new JButton("Batal");

        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        panelTombol.add(btnBatal);
        panelTombol.add(btnSimpan);

        add(panelTombol, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpanData());
        btnBatal.addActionListener(e -> dispose());
    }

    private void isiData() {
        if (tipe != null) {
            txtNamaTipe.setText(tipe.getNamaTipe());
        }
    }

    private void simpanData() {
        String nama = txtNamaTipe.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama tipe wajib diisi."
            );
            txtNamaTipe.requestFocus();
            return;
        }

        try {
            if (tipe == null) {
                TipeSparepart dataBaru =
                    new TipeSparepart(0, nama);

                dao.insert(dataBaru);

                JOptionPane.showMessageDialog(
                    this,
                    "Tipe sparepart berhasil ditambahkan."
                );

            } else {
                TipeSparepart dataEdit =
                    new TipeSparepart(tipe.getIdTipe(), nama);

                dao.update(dataEdit);

                JOptionPane.showMessageDialog(
                    this,
                    "Tipe sparepart berhasil diperbarui."
                );
            }

            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan tipe: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
