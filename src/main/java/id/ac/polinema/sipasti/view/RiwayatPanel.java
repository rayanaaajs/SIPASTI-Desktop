package id.ac.polinema.sipasti.view;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import id.ac.polinema.sipasti.controller.Navigasi;

public class RiwayatPanel extends JPanel {
    public RiwayatPanel(Navigasi navigasi) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(new JLabel("Halaman Riwayat (berhasil dibuka!)"), BorderLayout.NORTH);
    }
}