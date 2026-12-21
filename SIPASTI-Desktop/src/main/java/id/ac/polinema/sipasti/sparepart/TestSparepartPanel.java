/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package id.ac.polinema.sipasti.sparepart;

import id.ac.polinema.sipasti.config.DatabaseConnection;
import id.ac.polinema.sipasti.sparepart.tipe.TipeSparepartDAOImpl;

import javax.swing.*;
import java.io.IOException;

public class TestSparepartPanel {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                DatabaseConnection connection =
                    new DatabaseConnection();

                SparepartDAO sparepartDAO =
                    new SparepartDAOImpl(connection);

                TipeSparepartDAOImpl tipeDAO =
                    new TipeSparepartDAOImpl(connection);

                SparepartController controller =
                    new SparepartController(
                        sparepartDAO,
                        tipeDAO
                    );

                JFrame frame = new JFrame(
                    "SIPASTI - Manajemen Stok Sparepart"
                );

                frame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE
                );

                frame.setSize(1000, 600);
                frame.setLocationRelativeTo(null);
                frame.setContentPane(
                    new SparepartPanel(controller)
                );

                frame.setVisible(true);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Gagal membaca konfigurasi database: "
                    + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
