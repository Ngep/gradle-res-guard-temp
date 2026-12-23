package com.mhd.absher;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.security.KeyStore;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public final class CardKeyStore {

    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String ALIAS = "AbsherCardKey";

    private CardKeyStore() {
    }

    /**
     * مفتاح تشفير خلفيات البطاقات (assets/sys_cache_42x/*.bin).
     *
     * حقيقة أمنية يجب أن تكون موثقة: هذا "تمويه أصول" وليس سراً حقيقياً — أي مفتاح
     * يُفك به ما يُشحن داخل الـAPK نفسه يمكن استخراجه من الـAPK حتماً (الأصول يجب أن
     * تُفك على أول تشغيل وقبل أي مصادقة). لذلك أُبقيت القيم كما هي (نفس بايتات
     * CARD_AES_KEY التي كانت مكررة في 3 أنشطة) ضماناً لعمل الصور، مع توحيدها هنا.
     * البديل الحقيقي مستقبلاً: جلب الصور من الخادم بعد مصادقة ناجحة.
     */
    public static byte[] getAssetObfuscationKey() {
        return new byte[]{
                0x12, 0x34, 0x56, 0x78, (byte) 0x9A, (byte) 0xBC, (byte) 0xDE, (byte) 0xF0,
                0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, (byte) 0x88,
                0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08,
                0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10
        };
    }

    public static SecretKey getOrCreateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);

        if (keyStore.containsAlias(ALIAS)) {
            KeyStore.Entry entry = keyStore.getEntry(ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }

        KeyGenerator generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE
        );

        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build();

        generator.init(spec);
        return generator.generateKey();
    }
}
