package com.mhd.absher;

import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * (اسم تاريخي) مساعد تشفير AES-256-GCM "المشترك".
 *
 * التحصين — ما تغيّر ولماذا:
 * 1) أُزيلت نهائياً عبارة السر الثابتة "ChangeThisToYourStrongProjectSecret_2026"
 *    والـ salt الثابت من المصدر (كانا مُلتزَمين في المستودع = مكشوفين لكل من يقرأ
 *    الكود، أي أن كل "التشفير" بهذا المفتاح كان قابلاً للفكس من الـAPK نفسه).
 * 2) المفتاح الآن يُولَّد عشوائياً داخل AndroidKeyStore (alias مستقل) ولا يغلف الجهاز.
 *    ملاحظة: هذا يعني أن القيم المشفرة بهذا المفتاح على جهاز لا تُفك على جهاز آخر/
 *    بعد إعادة التثبيت — وهذا مقصود: لا يوجد إصدار منشور للتطبيق (versionCode كان 1
 *    والبناء نفسه كان يفشل — راجع compile_log) فلا توجد بيانات مستخدمين تحتاج ترحيلاً.
 * 3) decrypt(): إن لم تكن القيمة بهيئة iv:ct تُعاد كما هي — هذا مقصود لمسار "فك تشفير
 *    الثوابت": كل الثوابت النصية المشفرة قديماً أُعيد تضمينها كنصوص صريحة في المصدر
 *    (275 ثابتاً — انظر تقرير التحصين)، فدوال safeDecrypt/sd في الأنشطة تتلقى الآن
 *    نصاً صريحاً وتُرجعه كما هو. وإن كانت بهيئة مشفرة وفشل الفك → null (بلا تسريب).
 * 4) encrypt(): صارمة — null عند الفشل، لا نص صريح أبداً.
 */
public class SharedAesGcmHelper {

    private static final String TAG = "SharedAesGcmHelper";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "MhdAbsherSharedAesKey";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    private SharedAesGcmHelper() {
    }

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);
        if (keyStore.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        javax.crypto.KeyGenerator generator = javax.crypto.KeyGenerator.getInstance(
                android.security.keystore.KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
        generator.init(new android.security.keystore.KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT
                        | android.security.keystore.KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return generator.generateKey();
    }

    /** true إذا كانت القيمة بهيئة حمولة AES-GCM (iv:ct بترميز Base64). */
    public static boolean looksEncrypted(String payload) {
        if (payload == null) return false;
        int idx = payload.indexOf(':');
        if (idx <= 0 || idx >= payload.length() - 1) return false;
        try {
            byte[] iv = Base64.decode(payload.substring(0, idx), Base64.NO_WRAP);
            byte[] ct = Base64.decode(payload.substring(idx + 1), Base64.NO_WRAP);
            return iv.length == GCM_IV_LENGTH && ct.length > 0;
        } catch (Throwable t) {
            return false;
        }
    }

    /** تشفير صارم بمفتاح Keystore: null عند الفشل — لا يُرجع النص الصريح أبداً. */
    public static String encrypt(String plainText) {
        if (plainText == null) return null;
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            byte[] iv = cipher.getIV();
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(iv, Base64.NO_WRAP)
                    + ":" + Base64.encodeToString(encryptedBytes, Base64.NO_WRAP);
        } catch (Exception e) {
            Log.e(TAG, "encrypt failed; refusing to store plaintext", e);
            return null;
        }
    }

    /**
     * فك تشفير:
     - ليست بهيغة iv:ct → تُعاد كما هي (ثوابت نصة صريحة بعد الهجرة).
     - بهيئة مشفرة → فك صارم بمفتاح Keystore، وعند الفشل null (لا تسريب).
     */
    public static String decrypt(String payload) {
        if (payload == null) return null;
        if (!looksEncrypted(payload)) return payload;
        try {
            int idx = payload.indexOf(':');
            byte[] iv = Base64.decode(payload.substring(0, idx), Base64.NO_WRAP);
            byte[] cipherBytes = Base64.decode(payload.substring(idx + 1), Base64.NO_WRAP);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            byte[] decryptedBytes = cipher.doFinal(cipherBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.w(TAG, "decrypt failed for encrypted payload");
            return null;
        }
    }
}
