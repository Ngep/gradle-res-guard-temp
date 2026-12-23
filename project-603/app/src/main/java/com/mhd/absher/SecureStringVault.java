package com.mhd.absher;

import android.os.Build;
import android.util.Base64;
import android.util.LruCache;

import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class SecureStringVault {

    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;
    private static final LruCache<String, String> CACHE = new LruCache<String, String>(64);

    private static volatile SecretKey sKey;

    private SecureStringVault() {
    }

    /**
     * تهيئة بعد التحصين: مفتاح عشوائي عالي الإنتروبيا من VaultKeyProvider
     * (لا عبارة سر ولا ملح ثابتين في المصدر). ملح PBKDF2 هنا ثابت تسموي لأن
     * المفتاح نفسه عشوائي 256-بت لكل تثبيت — الملح لا يُفترض أن يكون سراً.
     */
    public static synchronized void init(char[] passphrase) {
        byte[] labelSalt = "absher_string_vault_v2".getBytes(StandardCharsets.UTF_8);
        init(passphrase, labelSalt, 100000);
    }

    /** @deprecated استخدم init(char[]) — الإبقاء للتوافق فقط. */
    @Deprecated
    public static synchronized void init(char[] passphrase, byte[] salt, int iterations) {
        if (passphrase == null || passphrase.length == 0 || salt == null || salt.length == 0) {
            sKey = null;
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
            sKey = null;
            return;
        }
        int safeIter = iterations > 0 ? iterations : 100000;
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(passphrase, salt, safeIter, 256);
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            sKey = new SecretKeySpec(keyBytes, "AES");
            CACHE.evictAll();
        } catch (Throwable ignored) {
            sKey = null;
        }
    }

    public static String decrypt(String keyId, String payloadB64) {
        if (payloadB64 == null || payloadB64.length() == 0 || sKey == null) {
            return "";
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
            return "";
        }
        String safeKeyId = keyId != null ? keyId : "";
        String cacheKey = safeKeyId + ":" + payloadB64.hashCode();
        String cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        try {
            byte[] raw = Base64.decode(payloadB64, Base64.DEFAULT);
            if (raw == null || raw.length <= IV_LEN + 16) {
                return "";
            }

            byte[] iv = new byte[IV_LEN];
            byte[] ct = new byte[raw.length - IV_LEN];
            System.arraycopy(raw, 0, iv, 0, IV_LEN);
            System.arraycopy(raw, IV_LEN, ct, 0, ct.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(TAG_BITS, iv);
            cipher.init(Cipher.DECRYPT_MODE, sKey, spec);
            if (safeKeyId.length() > 0) {
                cipher.updateAAD(safeKeyId.getBytes(StandardCharsets.UTF_8));
            }
            byte[] plain = cipher.doFinal(ct);
            String result = new String(plain, StandardCharsets.UTF_8);
            CACHE.put(cacheKey, result);
            return result;
        } catch (Throwable ignored) {
            return "";
        }
    }
}
