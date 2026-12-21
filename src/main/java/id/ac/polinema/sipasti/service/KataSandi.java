package id.ac.polinema.sipasti.service;

import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class KataSandi {
    private static final int PUTARAN = 600000;
    private static final Base64.Encoder ENKODE = Base64.getEncoder();

    private byte[] kunci(char[] sandi, byte[] salt, int putaran) {
        PBEKeySpec spec = new PBEKeySpec(sandi, salt, putaran, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Fungsi kata sandi tidak tersedia.", e);
        } finally { spec.clearPassword(); }
    }

    public String buat(char[] sandi) {
        if (sandi.length < 8 || sandi.length > 128)
            throw new IllegalArgumentException("Gunakan kata sandi minimal 8 sampai 128 karakter.");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return "pbkdf2-sha256:" + PUTARAN + ":" + ENKODE.encodeToString(salt)
                + ":" + ENKODE.encodeToString(kunci(sandi, salt, PUTARAN));
    }

    public boolean cocok(char[] sandi, String hash) {
        if (hash == null || sandi.length > 128) return false;
        String[] bagian = hash.split(":");
        if (bagian.length != 4 || !bagian[0].equals("pbkdf2-sha256")) return false;
        try {
            int n = Integer.parseInt(bagian[1]);
            if (n < 100000 || n > 2000000) return false;
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] benar = Base64.getDecoder().decode(bagian[3]);
            return MessageDigest.isEqual(benar, kunci(sandi, salt, n));
        } catch (IllegalArgumentException e) { return false; }
    }
}
