package id.ac.polinema.sipasti.view;

import id.ac.polinema.sipasti.util.Ui;
import javax.swing.*;
import id.ac.polinema.sipasti.dao.AdminJdbcDAO;
import id.ac.polinema.sipasti.model.Admin;
import id.ac.polinema.sipasti.service.AuthService;
import java.util.Arrays;

public class LoginFrame extends JFrame {
    private final AuthService auth = new AuthService(new AdminJdbcDAO());
    private boolean pertama;
    private boolean siap;

    public LoginFrame() {
        initComponents();
        lblJudul.setFont(lblJudul.getFont().deriveFont(22f));
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnMasuk);
        btnMasuk.addActionListener(e -> Ui.aksi(this, this::kirim));
        SwingUtilities.invokeLater(() -> Ui.aksi(this, this::periksa));
    }

    private void periksa() {
        siap = false;
        btnMasuk.setText("Coba sambungkan lagi");
        lblPesan.setText("Periksa koneksi database lokal.");
        pertama = Ui.proses(lblPesan, auth::perluAdmin);
        siap = true;
        lblNama.setVisible(pertama);
        txtNama.setVisible(pertama);
        lblUlang.setVisible(pertama);
        pwdUlang.setVisible(pertama);
        lblPesan.setText(pertama ? "Buat Akun, Kata sandi minimal 8 karakter" : "Masuk sebagai admin");
        btnMasuk.setText(pertama ? "Buat akun admin" : "Masuk");
        pack();
        setLocationRelativeTo(null);
        (pertama ? txtNama : txtUser).requestFocusInWindow();
    }

    private void kirim() {
        if (!siap) { periksa(); return; }
        String user = txtUser.getText().trim();
        String nama = txtNama.getText();
        char[] sandi = pwdSandi.getPassword();
        char[] ulang = pwdUlang.getPassword();
        try {
            if (pertama) {
                try {
                    Ui.proses(lblPesan, () -> { auth.buatAdmin(nama, user, sandi, ulang); return null; });
                } catch (IllegalStateException gagal) {
                    if (gagal.getMessage().startsWith("Admin sudah dibuat")) periksa();
                    throw gagal;
                }
                Ui.info(this, "Admin berhasil dibuat. Silakan masuk.");
                periksa();
            } else {
                Admin admin = Ui.proses(lblPesan, () -> auth.masuk(user, sandi));
                new UtamaFrame(admin).setVisible(true);
                dispose();
            }
        } finally {
            Arrays.fill(sandi, (char) 0);
            Arrays.fill(ulang, (char) 0);
            pwdSandi.setText("");
            pwdUlang.setText("");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        lblPesan = new javax.swing.JLabel();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblSandi = new javax.swing.JLabel();
        pwdSandi = new javax.swing.JPasswordField();
        lblUlang = new javax.swing.JLabel();
        pwdUlang = new javax.swing.JPasswordField();
        btnMasuk = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIPASTI • Login admin");

        lblJudul.setText("SIPASTI Desktop");

        lblPesan.setText("Memeriksa akun admin…");

        lblNama.setText("Nama Lengkap");

        lblUser.setText("Username");

        lblSandi.setText("Kata sandi");

        lblUlang.setText("Ulangi kata sandi");

        btnMasuk.setText("Masuk");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudul, 0, 400, Short.MAX_VALUE)
                    .addComponent(lblPesan, 0, 400, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNama, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(txtNama, 0, 260, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblUser, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(txtUser, 0, 260, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblSandi, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(pwdSandi, 0, 260, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblUlang, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(pwdUlang, 0, 260, Short.MAX_VALUE))
                    .addComponent(btnMasuk, 0, 400, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblPesan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblNama, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblUser, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblSandi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pwdSandi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblUlang, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pwdUlang, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(btnMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnMasuk;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblPesan;
    private javax.swing.JLabel lblSandi;
    private javax.swing.JLabel lblUlang;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPasswordField pwdSandi;
    private javax.swing.JPasswordField pwdUlang;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
