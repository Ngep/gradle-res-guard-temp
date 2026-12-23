package com.mhd.absher;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import java.security.SecureRandom;

/**
 * مزوّد مفتاح خزنة السلاسل (SecureStringVault).
 *
 * التحصين — إصلاح العطل الجوهري:
 * كانت KEY_CODES مصفوفة فارغة (تعليق "استبدل هذه الأرقام برموز ASCII/Hex لكلمة السر")
 * فكانت getPassChars() تُرجع مصفوفة فارغة ⇒ لا تُهيَّأ الخزنة أبداً وكل نصوص الواجهة
 * "المشفرة" تظهر فارغة.
 *
 * الآن: يُولَّد مفتاح عشوائي 256-بت عند أول تشغيل (SecureRandom) ويُخزَّن مشفراً
 * عبر AndroidKeyStore (CryptoHelper) في تفضيلات خاصة. لا يوجد أي سر ثابت في المصدر.
 * مفتاح عشوائي عالي الإنتروبيا لكل تثبيت — لا يمكن استخراجه من الـAPK.
 */
public final class VaultKeyProvider {

    private static final String TAG = "VaultKeyProvider";
    private static final String PREFS_NAME = "vault_key_prefs";
    private static final String KEY_VAULT_PASS = "vk";
    private static final int SECRET_BYTES = 32;

    private VaultKeyProvider() {
    }

    /** يُرجع محارف مفتاح الخزنة الخاصة بهذا التثبيت، أو مصفوفة فارغة عند تعذّر Keystore. */
    public static char[] getPassChars(Context ctx) {
        if (ctx == null) return new char[0];
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String stored = sp.getString(KEY_VAULT_PASS, null);
            String secret = null;
            if (stored != null && !stored.isEmpty()) {
                secret = CryptoHelper.decrypt(stored);   // فك صارم بمفتاح Keystore
            }
            if (secret == null || secret.isEmpty()) {
                byte[] raw = new byte[SECRET_BYTES];
                new SecureRandom().nextBytes(raw);
                secret = Base64.encodeToString(raw, Base64.NO_WRAP);
                String enc = CryptoHelper.encrypt(secret);
                if (enc == null) {
                    // Keystore غير متاح — نعطّل الخزنة بأمان بدل أي سر ثابت
                    return new char[0];
                }
                sp.edit().putString(KEY_VAULT_PASS, enc).apply();
            }
            return secret.toCharArray();
        } catch (Throwable t) {
            Log.w(TAG, "vault key unavailable", t);
            return new char[0];
        }
    }
}
