package id.ac.polinema.sipasti;

import id.ac.polinema.sipasti.view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;

public final class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                UIManager.getCrossPlatformLookAndFeelClassName()
            );

            UIManager.put("Button.focus", new Color(0, 0, 0, 0));

        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}