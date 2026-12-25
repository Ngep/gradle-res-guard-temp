package com.mhd.absher;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * إدارة رمز الحماية المحلي (PIN) — بديل التحقق الثابت المُلتزَم في الكود.
 *
 * التحصين — ماذا أُزيل:
 *   كان في GuestServicesActivity ملح وهاش ثابتان لرمز افتراضي ضعيف من ست خانات
 *   (مكشوفان للجميع — حُذفا من المصدر نهائياً، وتجزئتهما معروفة في تاريخ المستودع القديم فقط).
 *
 * التصميم الجديد:
 * - لا يوجد أي رمز أو هاش ثابت في الكود إطلاقاً.
 * - عند أول استخدام يُنشئ المستخدم رمزه الخاص (6 أرقام) ويُرفض الرمز الضعيف
 *   (123456، 000000، 111111، تسلسلي تصاعدي/تنازلي).
 * - يُخزَّن الرمز كـ PBKDF2WithHmacSHA256 (150000 دورة) بملح عشوائي 16 بايت لكل تثبيت،
 *   داخل SecurePrefs (EncryptedSharedPreferences بمفتاح Keystore).
 * - عدّاد المحاولات والقفل الزمني هنا أيضاً (كانت في تفضيلات نص واضح).
 *
 * تنبيه أمني صريح: هذا قفل راحة محلي على الواجهة، وليس حدّ الحماية الحقيقي؛
 * الحماية الفعلية للبيانات تُفرض على الخادم عبر Firebase Security Rules
 * (انظر firebase/database.rules.json) ودالة verifyGuestPin السحابية
 * (firebase/functions/) التي يستدعيها ServerGate عند تهيئة عنوانها.
 */
public final class PinManager {

    private static final String TAG = "PinManager";
    private static final String PREFS_NAME = "guest_pin_secure";
    private static final String KEY_HASH = "pin_hash";
    private static final String KEY_SALT = "pin_salt";
    private static final String KEY_FAILS = "pin_fails";
    private static final String KEY_LOCK_UNTIL = "pin_lock_until";
    private static final String KEY_SEAL = "pin_seal_hmac";

    private static final int PIN_LENGTH = 6;
    private static final int ITERATIONS = 150000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final int MAX_FAILS = 5;
    private static final long LOCK_MS = 30000L;

    public static final int RESULT_OK = 0;
    public static final int RESULT_WRONG = 1;
    public static final int RESULT_LOCKED = 2;
    public static final int RESULT_NOT_SET = 3;
    public static final int RESULT_ERROR = 4;
    /** رُصد عبث في مخزن الرمز (فشل ختم HMAC) — مُسح الرمز ويجب إنشاء رمز جديد. */
    public static final int RESULT_TAMPERED = 5;

    private PinManager() {
    }

    private static SharedPreferences prefs(Context ctx) {
        return SecurePrefs.get(ctx, PREFS_NAME);
    }

    public static boolean hasPin(Context ctx) {
        try {
            String h = prefs(ctx).getString(KEY_HASH, null);
            String s = prefs(ctx).getString(KEY_SALT, null);
            return h != null && !h.isEmpty() && s != null && !s.isEmpty();
        } catch (Throwable t) {
            return false;
        }
    }

    /** true إذا كان الرمز مقبولاً (6 أرقام وغير ضعيف). */
    public static boolean isAcceptableFormat(String pin) {
        if (pin == null || !pin.matches("\\d{" + PIN_LENGTH + "}")) return false;
        return !isWeakPin(pin);
    }

    private static boolean isWeakPin(String pin) {
        // كل الأرقام متطابقة: 000000, 111111 ...
        boolean allSame = true;
        for (int i = 1; i < pin.length(); i++) {
            if (pin.charAt(i) != pin.charAt(0)) { allSame = false; break; }
        }
        if (allSame) return true;
        // تسلسلي تصاعدي/تنازلي: 123456, 654321 ...
        boolean asc = true, desc = true;
        for (int i = 1; i < pin.length(); i++) {
            int d = pin.charAt(i) - pin.charAt(i - 1);
            if (d != 1) asc = false;
            if (d != -1) desc = false;
        }
        if (asc || desc) return true;
        // أنماط شائعة معروفة
        return "123456".equals(pin) || "654321".equals(pin)
                || "121212".equals(pin) || "112233".equals(pin);
    }

    /** يعين رمزاً جديداً (يستبدل أي رمز سابق). false عند رمز ضعيف أو فشل تخزين. */
    public static boolean setPin(Context ctx, String pin) {
        if (ctx == null || !isAcceptableFormat(pin)) return false;
        try {
            byte[] salt = new byte[SALT_BYTES];
            new SecureRandom().nextBytes(salt);
            String hash = pbkdf2(pin, salt);
            if (hash == null) return false;
            String saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP);
            String seal = computeSeal(ctx, hash, saltB64);
            SharedPreferences.Editor ed = prefs(ctx).edit()
                    .putString(KEY_HASH, hash)
                    .putString(KEY_SALT, saltB64)
                    .putInt(KEY_FAILS, 0)
                    .remove(KEY_LOCK_UNTIL);
            if (seal != null) {
                ed.putString(KEY_SEAL, seal);
            } else {
                ed.remove(KEY_SEAL);
            }
            boolean ok = ed.commit();
            return ok;
        } catch (Throwable t) {
            Log.e(TAG, "setPin failed", t);
            return false;
        }
    }

    /** يتحقق من الرمز مع عدّاد محاولات وقفل زمني. */
    public static int verify(Context ctx, String pin) {
        if (ctx == null || pin == null) return RESULT_ERROR;
        try {
            SharedPreferences sp = prefs(ctx);
            String hash = sp.getString(KEY_HASH, null);
            String saltB64 = sp.getString(KEY_SALT, null);
            if (hash == null || saltB64 == null || hash.isEmpty() || saltB64.isEmpty()) {
                return RESULT_NOT_SET;
            }
            long lockUntil = sp.getLong(KEY_LOCK_UNTIL, 0L);
            if (System.currentTimeMillis() < lockUntil) return RESULT_LOCKED;

            // ختم السلامة (المرحلة الثالثة): أي تعديل مباشر على ملفات التخزين
            // (Termux/MT Manager) يكسر الختم فيُمسح الرمز ويُبلَّغ عن العبث.
            String storedSeal = sp.getString(KEY_SEAL, null);
            String expectedSeal = computeSeal(ctx, hash, saltB64);
            if (expectedSeal != null) {
                if (storedSeal == null || storedSeal.isEmpty()) {
                    // ترحيل تثبيتات قديمة بلا ختم: نختمها الآن
                    sp.edit().putString(KEY_SEAL, expectedSeal).apply();
                } else if (!constantTimeEquals(storedSeal, expectedSeal)) {
                    clear(ctx);
                    return RESULT_TAMPERED;
                }
            }

            byte[] salt = Base64.decode(saltB64, Base64.NO_WRAP);
            String actual = pbkdf2(pin, salt);
            if (actual == null) return RESULT_ERROR;

            if (constantTimeEquals(actual, hash)) {
                sp.edit().putInt(KEY_FAILS, 0).remove(KEY_LOCK_UNTIL).apply();
                return RESULT_OK;
            }

            int fails = sp.getInt(KEY_FAILS, 0) + 1;
            if (fails >= MAX_FAILS) {
                sp.edit()
                        .putInt(KEY_FAILS, 0)
                        .putLong(KEY_LOCK_UNTIL, System.currentTimeMillis() + LOCK_MS)
                        .apply();
                return RESULT_LOCKED;
            }
            sp.edit().putInt(KEY_FAILS, fails).apply();
            return RESULT_WRONG;
        } catch (Throwable t) {
            Log.e(TAG, "verify failed", t);
            return RESULT_ERROR;
        }
    }

    public static long lockRemainingMs(Context ctx) {
        try {
            long lockUntil = prefs(ctx).getLong(KEY_LOCK_UNTIL, 0L);
            long rem = lockUntil - System.currentTimeMillis();
            return rem > 0 ? rem : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    /** مسح الرمز (مثلاً عند تسجيل الخروج) — لا يُستدعى إلا من تدفق موثوق. */
    public static void clear(Context ctx) {
        try {
            prefs(ctx).edit().clear().apply();
        } catch (Throwable ignored) {
        }
    }

    /**
     * ختم HMAC-SHA256 فوق (hash|salt) بمفتاح مشتق من مفتاح الخزنة الخاص بالتثبيت
     * (عشوائي داخل AndroidKeyStore — لا يمكن لمهاجم خارجي حسابه). يُرجع null
     * إن تعذر Keystore، وعندها يُتخطى الختم بأمان (لا نقفل المستخدم خارج تطبيقه).
     */
    private static String computeSeal(Context ctx, String hash, String saltB64) {
        try {
            char[] pass = VaultKeyProvider.getPassChars(ctx);
            if (pass == null || pass.length == 0) return null;
            byte[] keyBytes = new byte[pass.length];
            for (int i = 0; i < pass.length; i++) keyBytes[i] = (byte) pass[i];
            try {
                javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
                mac.init(new javax.crypto.spec.SecretKeySpec(keyBytes, "HmacSHA256"));
                byte[] tag = mac.doFinal((hash + "|" + saltB64).getBytes("UTF-8"));
                return Base64.encodeToString(tag, Base64.NO_WRAP);
            } finally {
                java.util.Arrays.fill(keyBytes, (byte) 0);
                java.util.Arrays.fill(pass, '\0');
            }
        } catch (Throwable t) {
            return null;
        }
    }

    private static String pbkdf2(String pin, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS);
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] key = f.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.encodeToString(key, Base64.NO_WRAP);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        if (a.length() != b.length()) return false;
        int diff = 0;
        for (int i = 0; i < a.length(); i++) diff |= a.charAt(i) ^ b.charAt(i);
        return diff == 0;
    }
}
