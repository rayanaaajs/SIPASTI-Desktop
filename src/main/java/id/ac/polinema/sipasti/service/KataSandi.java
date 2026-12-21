package id.ac.polinema.sipasti.service;

import org.mindrot.jbcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

public final class KataSandi {
    private static final int COST = 12;

    public String buat(char[] sandi) {
        String password = new String(sandi);
        if (sandi.length < 8) {
            throw new IllegalArgumentException(
                "Kata sandi minimal 8 karakter."
            );
        }
        if (!valid(password)) {
            throw new IllegalArgumentException(
                "Kata sandi terlalu panjang atau tidak valid."
            );
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    public boolean cocok(char[] sandi, String hash) {
        String password = new String(sandi);
        if (hash == null || !valid(password)) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    private boolean valid(String password) {
        return password.indexOf('\0') < 0 && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}