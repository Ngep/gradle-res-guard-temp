package com.mhd.absher;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * تشفير AES-256-GCM بمفتاح داخل AndroidKeyStore (لا يغلف الجهاز أبداً).
 *
 * عقد هذه النسخة (التحصين):
 * - encrypt(): عند أي فشل تُرجع null — لا تُرجع النص الصريح أبداً.
 *   (النسخة السابقة كانت تُرجع النص الأصلي عند الفشل فتُخزَّن البيانات بنص واضح بصمت).
 * - decrypt(): عند أي فشل تُرجع null — لا تُرجع المدخل كما هو.
 * - decryptOrLegacy(): مسار هجرة صريح للقيم القديمة المخزنة قبل التشفير:
 *   إن لم يكن المدخل بهيئة iv:ct يُعامل كنص قديم ويُعاد كما هو، وإلا فُكّ بصرامة.
 *
 * على المستدعي معالجة null برسالة مضبوطة بدل الانهيار.
 */
public class CryptoHelper {

    private static final String TAG = "CryptoHelper";
    private static final String KEY_ALIAS = "MhdAbsherAesKey";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_BYTES = 12;

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);

        if (keyStore.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }

        KeyGenerator keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build();

        keyGenerator.init(spec);
        return keyGenerator.generateKey();
    }

    /** true إذا كانت القيمة بهيئة نص مشفر (iv:ct بترميز Base64). */
    public static boolean isEncrypted(String value) {
        if (value == null) return false;
        int idx = value.indexOf(':');
        if (idx <= 0 || idx >= value.length() - 1) return false;
        try {
            byte[] iv = Base64.decode(value.substring(0, idx), Base64.NO_WRAP);
            byte[] ct = Base64.decode(value.substring(idx + 1), Base64.NO_WRAP);
            return iv.length == GCM_IV_BYTES && ct.length > 0;
        } catch (Throwable t) {
            return false;
        }
    }

    /** تشفير صارم: يُرجع null عند الفشل — لا نص صريح أبداً. */
    public static String encrypt(String plainText) {
        if (plainText == null) return null;
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());

            byte[] iv = cipher.getIV();
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            String ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP);
            String ctB64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP);
            return ivB64 + ":" + ctB64;
        } catch (Exception e) {
            Log.e(TAG, "encrypt failed; refusing to store plaintext", e);
            return null;
        }
    }

    /** فك تشفير صارم: يُرجع null عند الفشل أو إن لم تكن القيمة مشفرة. */
    public static String decrypt(String encryptedPayload) {
        if (!isEncrypted(encryptedPayload)) return null;
        try {
            int idx = encryptedPayload.indexOf(':');
            byte[] iv = Base64.decode(encryptedPayload.substring(0, idx), Base64.NO_WRAP);
            byte[] cipherBytes = Base64.decode(encryptedPayload.substring(idx + 1), Base64.NO_WRAP);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), spec);

            byte[] decryptedBytes = cipher.doFinal(cipherBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e(TAG, "decrypt failed", e);
            return null;
        }
    }

    /**
     * مسار هجرة للقيم المقروءة من التخزين:
     - قيمة قديمة غير مشفرة (هيئة مختلفة عن iv:ct) تُعاد كما هي (بيانات ما قبل التحصين).
     - قيمة مشفرة تُفك بصرامة، وعند فكها تُرجع null (لا يُعاد النص المشفر ولا الصريح).
     يُستخدم في مواضع القراءة فقط؛ كل الكتابات الجديدة تمر عبر encrypt() الصارمة.
     */
    public static String decryptOrLegacy(String storedValue) {
        if (storedValue == null) return null;
        if (storedValue.isEmpty()) return storedValue;
        if (!isEncrypted(storedValue)) return storedValue;   // قيمة قديمة بنص واضح
        return decrypt(storedValue);                          // مشفرة: صارمة
    }
}
