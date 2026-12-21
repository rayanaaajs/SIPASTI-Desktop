package id.ac.polinema.sipasti.util;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;

public final class Ui {
    private Ui() {}

    public static String rupiah(BigDecimal angka) {
        if (angka == null) return "—";
        NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        format.setMaximumFractionDigits(2);
        return "Rp" + format.format(angka);
    }

    public static BigDecimal nominal(String teks) {
        String isi = teks.trim();
        if (!isi.matches("[0-9]{1,12}([.,][0-9]{1,2})?"))
            throw new IllegalArgumentException("Masukkan angka tanpa pemisah ribuan, misalnya 75000.");
        return new BigDecimal(isi.replace(',', '.'));
    }

    public static int bilangan(String teks) {
        try {
            int n = Integer.parseInt(teks.trim());
            if (n >= 0) return n;
        } catch (NumberFormatException ignored) {}
        throw new IllegalArgumentException("Jumlah harus berupa bilangan bulat minimal 0.");
    }

    public static String waktu(OffsetDateTime waktu) {
        return waktu == null ? "—" : waktu.atZoneSameInstant(ZoneId.of("Asia/Jakarta"))
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID")));
    }

    public static void tabel(JTable tabel) {
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setAutoCreateRowSorter(true);
        tabel.setRowHeight(27);
        tabel.setFillsViewportHeight(true);
    }

    public static void berubah(JTextField input, Runnable aksi) {
        input.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { aksi.run(); }
            public void removeUpdate(DocumentEvent e) { aksi.run(); }
            public void changedUpdate(DocumentEvent e) { aksi.run(); }
        });
    }

    public static void filter(JTable tabel, JTextField cari, JComboBox<?> pilihan, int kolom) {
        TableRowSorter<TableModel> urut = new TableRowSorter<>(tabel.getModel());
        tabel.setRowSorter(urut);
        Runnable terapkan = () -> {
            String teks = cari.getText().strip().toLowerCase(Locale.ROOT);
            String kategori = pilihan == null || pilihan.getSelectedIndex() <= 0
                    ? "" : String.valueOf(pilihan.getSelectedItem());
            urut.setRowFilter(new RowFilter<TableModel, Integer>() {
                @Override public boolean include(Entry<? extends TableModel, ? extends Integer> e) {
                    if (!kategori.isEmpty() && !kategori.equals(e.getStringValue(kolom))) return false;
                    for (int i=0; i<e.getValueCount(); i++)
                        if (e.getStringValue(i).toLowerCase(Locale.ROOT).contains(teks)) return true;
                    return false;
                }
            });
        };
        berubah(cari, terapkan);
        if (pilihan != null) pilihan.addActionListener(e -> terapkan.run());
    }

    public static int baris(JTable tabel) {
        if (tabel.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih satu baris terlebih dahulu.");
        return tabel.convertRowIndexToModel(tabel.getSelectedRow());
    }

    public static void isi(JComboBox<Object> kotak, List<?> daftar) {
        kotak.removeAllItems();
        for (Object item : daftar) kotak.addItem(item);
    }

    public static boolean yakin(Component asal, String teks) {
        return JOptionPane.showConfirmDialog(asal, teks, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void info(Component asal, String teks) {
        JOptionPane.showMessageDialog(asal, teks, "SIPASTI", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aksi(Component asal, Runnable aksi) {
        try { aksi.run(); }
        catch (IllegalStateException | IllegalArgumentException e) { info(asal, e.getMessage()); }
    }

    // Dialog modal menjaga agar tombol tidak diklik ganda. JDBC berjalan di luar EDT.
    public static <T> T proses(Component asal, Callable<T> tugas) {
        JDialog tunggu = new JDialog(SwingUtilities.getWindowAncestor(asal),
                "SIPASTI", Dialog.ModalityType.APPLICATION_MODAL);
        tunggu.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setString("Memproses…");
        bar.setStringPainted(true);
        tunggu.add(bar);
        tunggu.setSize(250, 70);
        tunggu.setLocationRelativeTo(asal);
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override protected T doInBackground() throws Exception { return tugas.call(); }
            @Override protected void done() { tunggu.dispose(); }
        };
        worker.execute();
        tunggu.setVisible(true);
        try { return worker.get(); }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Proses terhenti.", e);
        } catch (ExecutionException e) {
            Throwable sebab = e.getCause();
            if (sebab instanceof IllegalArgumentException || sebab instanceof IllegalStateException)
                throw new IllegalStateException(sebab.getMessage(), sebab);
            if (sebab instanceof SQLException sql) {
                String kode = String.valueOf(sql.getSQLState());
                String pesan = switch (kode) {
                    case "23505" -> "Data sudah terdaftar. Muat ulang daftar.";
                    case "P0001" -> sql.getMessage().split("\\n")[0].replaceFirst("^ERROR: ", "");
                    case "28P01", "28000" -> "Periksa akun PostgreSQL di database.properties.";
                    case "42P01", "42703" -> "Periksa skema dan view pada database sipasti_desktop.";
                    case "42501" -> "Akun PostgreSQL tidak memiliki izin untuk operasi ini.";
                    case "08001", "08006", "3D000" -> "Periksa PostgreSQL, driver, dan database.properties.";
                    case "40001", "40P01", "55P03" -> "Data sedang dipakai. Muat ulang dan coba lagi.";
                    default -> "Operasi database gagal (SQLState " + kode + ").";
                };
                throw new IllegalStateException(pesan, sql);
            }
            throw new IllegalStateException("Proses gagal. Periksa konfigurasi aplikasi.", sebab);
        }
    }

    public static JDialog dialog(Component asal, String judul, JPanel panel) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(asal), judul,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(asal);
        return dialog;
    }

    public static void tutup(Component panel) {
        SwingUtilities.getWindowAncestor(panel).dispose();
    }
}
