/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package id.ac.polinema.sipasti.sparepart.tipe;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TipeSparepartPanel extends JPanel {

    private final TipeSparepartDAO dao;

    private JTable tabel;
    private DefaultTableModel model;

    private JButton btnTambah;
    private JButton btnEdit;
    private JButton btnRefresh;

    public TipeSparepartPanel(TipeSparepartDAO dao) {
        this.dao = dao;

        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel judul = new JLabel("MANAJEMEN TIPE SPAREPART");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));

        add(judul, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new Object[]{"ID Tipe", "Nama Tipe"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(28);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnTambah = new JButton("Tambah Tipe");
        btnEdit = new JButton("Edit Tipe");
        btnRefresh = new JButton("Refresh");

        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        panelTombol.add(btnRefresh);
        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);

        add(panelTombol, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadData());
        btnTambah.addActionListener(e -> tambahTipe());
        btnEdit.addActionListener(e -> editTipe());
    }

    private void loadData() {
        try {
            model.setRowCount(0);

            for (TipeSparepart tipe : dao.getAll()) {
                model.addRow(new Object[]{
                    tipe.getIdTipe(),
                    tipe.getNamaTipe()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat tipe: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tambahTipe() {
        FormTipeSparepart form = new FormTipeSparepart(
            SwingUtilities.getWindowAncestor(this),
            dao,
            null
        );

        form.setVisible(true);
        loadData();
    }

    private void editTipe() {
        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih tipe yang ingin diedit."
            );
            return;
        }

        int barisModel = tabel.convertRowIndexToModel(baris);

        int id = (int) model.getValueAt(barisModel, 0);
        String nama = model.getValueAt(barisModel, 1).toString();

        TipeSparepart tipe = new TipeSparepart(id, nama);

        FormTipeSparepart form = new FormTipeSparepart(
            SwingUtilities.getWindowAncestor(this),
            dao,
            tipe
        );

        form.setVisible(true);
        loadData();
    }
}
