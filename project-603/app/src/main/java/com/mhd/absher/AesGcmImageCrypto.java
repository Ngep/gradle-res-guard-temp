package com.mhd.absher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AesGcmImageCrypto {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;      // الطول الموصى به لـ GCM
    private static final int TAG_LENGTH_BITS = 128;     // طول وسم المصادقة (16 بايت)
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private AesGcmImageCrypto() {
    }

    /**
     * يشفر مصفوفة بايتات الصورة ويرجع: [12 بايت IV] + [البيانات المشفرة مع Auth Tag]
     */
    public static byte[] encryptBytes(byte[] plainBytes, byte[] keyBytes) throws Exception {
        validateKey(keyBytes);
        SecretKey key = new SecretKeySpec(keyBytes, "AES");
        return encryptBytes(plainBytes, key);
    }

    /**
     * يشفر مصفوفة بايتات الصورة باستخدام مفتاح SecretKey (مثلاً من AndroidKeyStore)
     */
    public static byte[] encryptBytes(byte[] plainBytes, SecretKey key) throws Exception {
        validateSecretKey(key);
        if (plainBytes == null) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("البيانات الأصلية غير صالحة."));
        }

        byte[] iv = new byte[IV_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] cipherText = cipher.doFinal(plainBytes);

        ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + cipherText.length);
        byteBuffer.put(iv);
        byteBuffer.put(cipherText);
        return byteBuffer.array();
    }

    /**
     * يفك تشفير البيانات التي تحتوي على [12 بايت IV] متبوعة بالبيانات المشفرة
     */
    public static byte[] decryptBytes(byte[] encryptedPayload, byte[] keyBytes) throws Exception {
        validateKey(keyBytes);
        SecretKey key = new SecretKeySpec(keyBytes, "AES");
        return decryptBytes(encryptedPayload, key);
    }

    /**
     * يفك تشفير البيانات التي تحتوي على [12 بايت IV] متبوعة بالبيانات المشفرة باستخدام SecretKey
     */
    public static byte[] decryptBytes(byte[] encryptedPayload, SecretKey key) throws Exception {
        validateSecretKey(key);

        if (encryptedPayload == null || encryptedPayload.length <= IV_LENGTH_BYTES) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("البيانات المشفرة غير صالحة أو قصيرة جداً."));
        }

        ByteBuffer byteBuffer = ByteBuffer.wrap(encryptedPayload);
        byte[] iv = new byte[IV_LENGTH_BYTES];
        byteBuffer.get(iv);

        byte[] cipherText = new byte[byteBuffer.remaining()];
        byteBuffer.get(cipherText);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        return cipher.doFinal(cipherText); // يرمي AEADBadTagException إذا تم تعديل البيانات أو المفتاح خاطئ
    }

    /**
     * يشفر ملف صورة من مسار معين ويحفظ الناتج المشفر في ملف هدف
     */
    public static void encryptImageFile(File inputImageFile, File outputEncryptedFile, byte[] keyBytes) throws Exception {
        validateKey(keyBytes);
        SecretKey key = new SecretKeySpec(keyBytes, "AES");
        encryptImageFile(inputImageFile, outputEncryptedFile, key);
    }

    /**
     * يشفر ملف صورة من مسار معين ويحفظ الناتج المشفر في ملف هدف باستخدام SecretKey
     */
    public static void encryptImageFile(File inputImageFile, File outputEncryptedFile, SecretKey key) throws Exception {
        validateSecretKey(key);
        if (inputImageFile == null || outputEncryptedFile == null) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("ملف الإدخال أو الإخراج غير صالح."));
        }
        if (!inputImageFile.exists() || !inputImageFile.isFile()) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("ملف الإدخال غير موجود."));
        }

        File parentDir = outputEncryptedFile.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IllegalStateException(SharedAesGcmHelper.decrypt("تعذر إنشاء مجلد الإخراج."));
        }

        byte[] plainBytes = readAllBytesFromFile(inputImageFile);
        byte[] encryptedPayload = encryptBytes(plainBytes, key);

        try (FileOutputStream fos = new FileOutputStream(outputEncryptedFile)) {
            fos.write(encryptedPayload);
            fos.flush();
        }
    }

    /**
     * يقرأ صورة مشفرة من مجلد assets ويفك تشفيرها مباشرة في الذاكرة إلى Bitmap
     */
    public static Bitmap decryptBitmapFromAssets(Context context, String assetPath, byte[] keyBytes) throws Exception {
        validateKey(keyBytes);
        SecretKey key = new SecretKeySpec(keyBytes, "AES");
        return decryptBitmapFromAssets(context, assetPath, key);
    }

    /**
     * يقرأ صورة مشفرة من مجلد assets ويفك تشفيرها مباشرة في الذاكرة إلى Bitmap باستخدام SecretKey
     */
    public static Bitmap decryptBitmapFromAssets(Context context, String assetPath, SecretKey key) throws Exception {
        validateSecretKey(key);
        if (context == null) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("Context غير صالح."));
        }
        if (assetPath == null || assetPath.trim().isEmpty()) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("مسار ملف الأصول غير صالح."));
        }

        byte[] encryptedPayload = readAllBytesFromAssets(context, assetPath);
        byte[] decryptedBytes = decryptBytes(encryptedPayload, key);

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bitmap = BitmapFactory.decodeByteArray(decryptedBytes, 0, decryptedBytes.length, options);
        if (bitmap == null) {
            throw new IllegalStateException(SharedAesGcmHelper.decrypt("تعذر تحويل البيانات المفكوكة إلى صورة Bitmap."));
        }
        return bitmap;
    }

    private static void validateKey(byte[] keyBytes) {
        if (keyBytes == null || (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32)) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("طول مفتاح AES يجب أن يكون 16 أو 24 أو 32 بايت (128/192/256 بت)."));
        }
    }

    private static void validateSecretKey(SecretKey key) {
        if (key == null) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("مفتاح التشفير غير صالح."));
        }
    }

    private static byte[] readAllBytesFromFile(File file) throws Exception {
        try (InputStream is = new FileInputStream(file)) {
            return readStreamToByteArray(is);
        }
    }

    private static byte[] readAllBytesFromAssets(Context context, String assetPath) throws Exception {
        try (InputStream is = context.getAssets().open(assetPath)) {
            return readStreamToByteArray(is);
        }
    }

    private static byte[] readStreamToByteArray(InputStream is) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int bytesRead;
        while ((bytesRead = is.read(chunk, 0, chunk.length)) != -1) {
            buffer.write(chunk, 0, bytesRead);
        }
        return buffer.toByteArray();
    }
}