
package id.ac.polinema.sipasti.sparepart;

import id.ac.polinema.sipasti.sparepart.tipe.TipeSparepart;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SparepartPanel extends JPanel {

    private final SparepartController controller;

    private JTable tabelSparepart;
    private DefaultTableModel modelTabel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtCari;
    private JComboBox<TipeSparepart> cmbFilterTipe;
    private JComboBox<String> cmbFilterStatus;

    private JButton btnTambah;
    private JButton btnEdit;
    private JButton btnDetail;
    private JButton btnRefresh;

    private final Map<Integer, String> daftarNamaTipe = new HashMap<>();

    public SparepartPanel(SparepartController controller) {
        this.controller = controller;

        initComponents();
        loadFilterTipe();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblJudul = new JLabel("MANAJEMEN STOK SPAREPART");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel panelAtas = new JPanel(new BorderLayout(5, 10));
        panelAtas.add(lblJudul, BorderLayout.NORTH);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtCari = new JTextField(15);
        cmbFilterTipe = new JComboBox<>();
        cmbFilterStatus = new JComboBox<>(
            new String[]{"Semua Status", "Tersedia", "Habis"}
        );

        btnRefresh = new JButton("Refresh");

        panelFilter.add(new JLabel("Cari:"));
        panelFilter.add(txtCari);
        panelFilter.add(new JLabel("Tipe:"));
        panelFilter.add(cmbFilterTipe);
        panelFilter.add(new JLabel("Status:"));
        panelFilter.add(cmbFilterStatus);
        panelFilter.add(btnRefresh);

        panelAtas.add(panelFilter, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
            new Object[]{
                "ID", "Tipe Sparepart", "Nama Sparepart",
                "Stok", "Harga Satuan", "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelSparepart = new JTable(modelTabel);
        tabelSparepart.setRowHeight(28);
        tabelSparepart.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        sorter = new TableRowSorter<>(modelTabel);
        tabelSparepart.setRowSorter(sorter);

        add(new JScrollPane(tabelSparepart), BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        btnTambah = new JButton("Tambah Sparepart");
        btnEdit = new JButton("Edit");
        btnDetail = new JButton("Detail");

        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);
        panelTombol.add(btnDetail);

        add(panelTombol, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> refreshData());
        btnTambah.addActionListener(e -> tambahSparepart());
        btnEdit.addActionListener(e -> editSparepart());
        btnDetail.addActionListener(e -> detailSparepart());

        txtCari.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(
                        javax.swing.event.DocumentEvent e) {
                    filterData();
                }

                @Override
                public void removeUpdate(
                        javax.swing.event.DocumentEvent e) {
                    filterData();
                }

                @Override
                public void changedUpdate(
                        javax.swing.event.DocumentEvent e) {
                    filterData();
                }
            }
        );

        cmbFilterTipe.addActionListener(e -> filterData());
        cmbFilterStatus.addActionListener(e -> filterData());
    }

    private void loadData() {
        try {
            modelTabel.setRowCount(0);

            for (Sparepart s : controller.getAllSparepart()) {

                String namaTipe = daftarNamaTipe.getOrDefault(
                    s.getIdTipe(), "Tidak diketahui"
                );

                String status = s.getStokTersedia() > 0
                    ? "Tersedia" : "Habis";

                modelTabel.addRow(new Object[]{
                    s.getIdSparepart(),
                    namaTipe,
                    s.getNamaSparepart(),
                    s.getStokTersedia(),
                    s.getHargaSatuan(),
                    status
                });
            }

            filterData();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadFilterTipe() {
        try {
            cmbFilterTipe.removeAllItems();
            cmbFilterTipe.addItem(null);
            daftarNamaTipe.clear();

            for (TipeSparepart tipe : controller.getAllTipe()) {
                cmbFilterTipe.addItem(tipe);
                daftarNamaTipe.put(
                    tipe.getIdTipe(),
                    tipe.getNamaTipe()
                );
            }

            cmbFilterTipe.setSelectedIndex(0);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat tipe: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void filterData() {
        if (sorter == null) {
            return;
        }

        String keyword = txtCari.getText().trim();

        TipeSparepart tipe = (TipeSparepart)
            cmbFilterTipe.getSelectedItem();

        String status = (String)
            cmbFilterStatus.getSelectedItem();

        List<RowFilter<DefaultTableModel, Object>> filters =
            new ArrayList<>();

        if (!keyword.isEmpty()) {
            filters.add(RowFilter.regexFilter(
                "(?i)" + java.util.regex.Pattern.quote(keyword), 2
            ));
        }

        if (tipe != null) {
            filters.add(RowFilter.regexFilter(
                "(?i)^" + java.util.regex.Pattern.quote(
                    tipe.getNamaTipe()
                ) + "$", 1
            ));
        }

        if (status != null && !status.equals("Semua Status")) {
            filters.add(RowFilter.regexFilter(
                "^" + status + "$", 5
            ));
        }

        sorter.setRowFilter(filters.isEmpty()
            ? null : RowFilter.andFilter(filters));
    }

    private void refreshData() {
        loadFilterTipe();
        loadData();
    }

    private void tambahSparepart() {
        FormSparepart form = new FormSparepart(
            SwingUtilities.getWindowAncestor(this),
            controller,
            null
        );

        form.setVisible(true);
        refreshData();
    }

    private void editSparepart() {
        Sparepart sparepart = getSparepartTerpilih();

        if (sparepart == null) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih sparepart yang ingin diedit."
            );
            return;
        }

        FormSparepart form = new FormSparepart(
            SwingUtilities.getWindowAncestor(this),
            controller,
            sparepart
        );

        form.setVisible(true);
        refreshData();
    }

    private void detailSparepart() {
        Sparepart sparepart = getSparepartTerpilih();

        if (sparepart == null) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih sparepart yang ingin dilihat."
            );
            return;
        }

        String namaTipe = daftarNamaTipe.getOrDefault(
            sparepart.getIdTipe(), "Tidak diketahui"
        );

        String status = sparepart.getStokTersedia() > 0
            ? "Tersedia" : "Habis";

        String informasi = """
            DETAIL SPAREPART

            ID Sparepart   : %d
            Nama           : %s
            Tipe           : %s
            Stok Tersedia  : %d
            Harga Satuan   : Rp %s
            Status         : %s
            """.formatted(
                sparepart.getIdSparepart(),
                sparepart.getNamaSparepart(),
                namaTipe,
                sparepart.getStokTersedia(),
                sparepart.getHargaSatuan().toPlainString(),
                status
            );

        JOptionPane.showMessageDialog(
            this,
            informasi,
            "Detail Sparepart",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private Sparepart getSparepartTerpilih() {
        int barisView = tabelSparepart.getSelectedRow();

        if (barisView == -1) {
            return null;
        }

        int barisModel = tabelSparepart.convertRowIndexToModel(
            barisView
        );

        int id = (int) modelTabel.getValueAt(barisModel, 0);

        try {
            for (Sparepart s : controller.getAllSparepart()) {
                if (s.getIdSparepart() == id) {
                    return s;
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data sparepart: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }

        return null;
    }
}
