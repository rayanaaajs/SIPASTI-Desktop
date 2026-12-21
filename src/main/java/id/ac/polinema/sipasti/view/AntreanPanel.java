package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.controller.Navigasi;
import javax.swing.*;
import java.awt.*;

public class AntreanPanel extends JPanel {
    public AntreanPanel(Navigasi navigasi) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(new JLabel("Halaman Antrean Servis (berhasil dibuka!)"), BorderLayout.NORTH);
    }
}