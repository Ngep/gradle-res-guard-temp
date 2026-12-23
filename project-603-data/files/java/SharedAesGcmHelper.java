
package com.mhd.absher;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class SharedAesGcmHelper {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;
    private static final int KEY_SIZE = 256;
    private static final int PBKDF2_ITERATIONS = 10000;

    // غيّر نص السر والـ salt بقيم خاصة بمشروعك قبل البناء
    private static final String SHARED_PASSPHRASE = "ChangeThisToYourStrongProjectSecret_2026";
    private static final byte[] SHARED_SALT = new byte[] {
        0x41, 0x62, 0x73, 0x68, 0x65, 0x72, 0x53, 0x61,
        0x6C, 0x74, 0x32, 0x30, 0x32, 0x36, 0x21, 0x40
    };

    private static volatile SecretKey cachedKey;

    private static SecretKey getKey() throws Exception {
        if (cachedKey != null) return cachedKey;
        synchronized (SharedAesGcmHelper.class) {
            if (cachedKey != null) return cachedKey;
            PBEKeySpec spec = new PBEKeySpec(
                    SHARED_PASSPHRASE.toCharArray(),
                    SHARED_SALT,
                    PBKDF2_ITERATIONS,
                    KEY_SIZE
            );
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            cachedKey = new SecretKeySpec(keyBytes, "AES");
            return cachedKey;
        }
    }

    public static String encrypt(String plainText) {
        if (plainText == null) return null;
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getKey(), new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            String ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP);
            String ctB64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP);
            return ivB64 + ":" + ctB64;
        } catch (Exception e) {
            return null;
        }
    }

    public static String decrypt(String payload) {
        if (payload == null || !payload.contains(":")) return payload;
        try {
            String[] parts = payload.split(":", 2);
            byte[] iv = Base64.decode(parts[0], Base64.NO_WRAP);
            byte[] cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getKey(), new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] decryptedBytes = cipher.doFinal(cipherBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }
}