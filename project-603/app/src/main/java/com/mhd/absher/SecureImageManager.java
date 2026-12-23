package com.mhd.absher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.KeyStore;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class SecureImageManager {

    private static final String KEY_ALIAS = "AbsherSecureImageKey";
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    // 1. الحصول على المفتاح من Android Keystore أو توليده إذا لم يكن موجوداً
    private static SecretKey getOrCreateSecretKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        if (keyStore.containsAlias(KEY_ALIAS)) {
            KeyStore.SecretKeyEntry entry = (KeyStore.SecretKeyEntry) keyStore.getEntry(KEY_ALIAS, null);
            return entry.getSecretKey();
        }

        KeyGenerator keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE);

        KeyGenParameterSpec keyGenParameterSpec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build();

        keyGenerator.init(keyGenParameterSpec);
        return keyGenerator.generateKey();
    }

    // 2. تشفير وتحفظ الصورة المشفرة في ملف سري داخل التطبيق
    public static void saveEncryptedImage(Context context, String fileName, Bitmap bitmap) throws Exception {
        // تحويل Bitmap إلى مصفوفة بايتات
        java.io.ByteArrayOutputStream stream = new java.io.ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] imageBytes = stream.toByteArray();

        // التشفير باستخدام مفتاح Keystore
        SecretKey secretKey = getOrCreateSecretKey();
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        byte[] iv = cipher.getIV();
        byte[] encryptedBytes = cipher.doFinal(imageBytes);

        // دمج IV مع البيانات المشفرة
        byte[] combined = new byte[iv.length + encryptedBytes.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);

        // حفظ الملف في التخزين الداخلي للتطبيق
        File file = new File(context.getFilesDir(), fileName);
        FileOutputStream fos = new FileOutputStream(file);
        fos.write(combined);
        fos.close();
    }

    // 3. قراءة الملف المشفر، فك تشفيره، وإرجاعه كـ Bitmap لعرضه
    public static Bitmap loadEncryptedImage(Context context, String fileName) throws Exception {
        File file = new File(context.getFilesDir(), fileName);
        if (!file.exists()) {
            return null; // الملف غير موجود
        }

        FileInputStream fis = new FileInputStream(file);
        byte[] combinedBytes = new byte[(int) file.length()];
        fis.read(combinedBytes);
        fis.close();

        // استخراج IV (أول 12 بايت) والبيانات المشفرة
        byte[] iv = Arrays.copyOfRange(combinedBytes, 0, 12);
        byte[] encryptedBytes = Arrays.copyOfRange(combinedBytes, 12, combinedBytes.length);

        // فك التشفير
        SecretKey secretKey = getOrCreateSecretKey();
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        // تحويل البايتات إلى Bitmap
        return BitmapFactory.decodeByteArray(decryptedBytes, 0, decryptedBytes.length);
    }
}
