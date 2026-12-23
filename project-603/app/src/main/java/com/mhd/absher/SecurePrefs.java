package com.mhd.absher;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.util.HashMap;
import java.util.Map;

/**
 * مخزن تفضيلات آمن موحّد.
 *
 * التنفيذ:
 * - الأساسي: EncryptedSharedPreferences (AndroidX Security) بمفتاح MasterKey داخل
 *   AndroidKeyStore — لا شيء يُكتب بنص واضح على القرص.
 * - البديل (أجهزة بها أعطال Keystore معروفة): تفضيلات عادية لكن كل قيمة String
 *   تُغلّف مشفرة عبر CryptoHelper (Keystore AES-GCM) — لا نص صريح في الحالتين،
 *   ولا انهيار أبداً (شرط استقرار التطبيق).
 * - get(ctx, name) تُجري ترحيلاً تلقائياً لمرة واحدة: إن كان الملف المشفر فارغاً
 *   والملف القديم العادي يحوي قيماً، تُنسخ القيم ثم يُمسح الملف القديم.
 *
 * يُستخدم للمخازن الحساسة الجديدة/القابلة للترحيل الكامل (guest_prefs، مخزن PIN).
 * أما userData/user_session/USER_PREFS فبقيت على ملفاتها لأن أكثر من 10 أصناف تقرؤها
 * مباشرة عبر getSharedPreferences — ترحيلها يتطلب تعديل كل الأصناف دفعة واحدة،
 * وهو موثق كخطة يدوية متبقية في تقرير التحصين (قيمها نفسها تُخزَّن مشفرة عبر CryptoHelper).
 */
public final class SecurePrefs {

    private static final String TAG = "SecurePrefs";

    private SecurePrefs() {
    }

    public static SharedPreferences get(Context context, String name) {
        SharedPreferences secure = null;
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            secure = EncryptedSharedPreferences.create(
                    context,
                    name + "_secure",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (Throwable t) {
            Log.w(TAG, "EncryptedSharedPreferences unavailable, using Keystore-wrapped fallback", t);
        }

        SharedPreferences legacy = context.getSharedPreferences(name, Context.MODE_PRIVATE);

        if (secure != null) {
            migrateLegacyOnce(legacy, secure);
            return secure;
        }
        return new KeystoreWrappedPrefs(legacy);
    }

    /** ترحيل لمرة واحدة: قيم الملف القديم تُنسخ إلى المشفر ثم يُمسح القديم. */
    private static void migrateLegacyOnce(SharedPreferences legacy, SharedPreferences secure) {
        try {
            if (secure.getAll().isEmpty()) {
                Map<String, ?> all = null;
                try {
                    all = legacy.getAll();
                } catch (Throwable ignored) {
                }
                if (all != null && !all.isEmpty()) {
                    SharedPreferences.Editor ed = secure.edit();
                    for (Map.Entry<String, ?> e : all.entrySet()) {
                        String k = e.getKey();
                        Object v = e.getValue();
                        if (v instanceof String) ed.putString(k, (String) v);
                        else if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
                        else if (v instanceof Integer) ed.putInt(k, (Integer) v);
                        else if (v instanceof Long) ed.putLong(k, (Long) v);
                        else if (v instanceof Float) ed.putFloat(k, (Float) v);
                    }
                    if (ed.commit()) {
                        legacy.edit().clear().apply();
                        Log.i(TAG, "legacy prefs migrated to encrypted store");
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "legacy prefs migration skipped", t);
        }
    }

    /**
     * غلاف بديل: تفضيلات عادية تُخزَّن فيها قيم String مشفرة عبر Keystore.
     (مفتاح القيمة نفسه يبقى ظاهراً — أسماء المفاتيح ليست أسراراً — لكن القيم لا تُكتب بنص واضح).
     */
    private static final class KeystoreWrappedPrefs implements SharedPreferences {

        private final SharedPreferences base;

        KeystoreWrappedPrefs(SharedPreferences base) {
            this.base = base;
        }

        @Override
        public Map<String, ?> getAll() {
            Map<String, ?> raw = base.getAll();
            Map<String, Object> out = new HashMap<>();
            for (Map.Entry<String, ?> e : raw.entrySet()) {
                Object v = e.getValue();
                out.put(e.getKey(), v instanceof String ? CryptoHelper.decryptOrLegacy((String) v) : v);
            }
            return out;
        }

        @Override
        public String getString(String key, String defValue) {
            String v = base.getString(key, null);
            if (v == null) return defValue;
            String plain = CryptoHelper.decryptOrLegacy(v);
            return plain != null ? plain : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public java.util.Set<String> getStringSet(String key, java.util.Set<String> defValues) {
            java.util.Set<String> v = base.getStringSet(key, null);
            return v != null ? v : defValues;
        }

        @Override
        public int getInt(String key, int defValue) { return base.getInt(key, defValue); }

        @Override
        public long getLong(String key, long defValue) { return base.getLong(key, defValue); }

        @Override
        public float getFloat(String key, float defValue) { return base.getFloat(key, defValue); }

        @Override
        public boolean getBoolean(String key, boolean defValue) { return base.getBoolean(key, defValue); }

        @Override
        public boolean contains(String key) { return base.contains(key); }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
            base.registerOnSharedPreferenceChangeListener(l);
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
            base.unregisterOnSharedPreferenceChangeListener(l);
        }

        @Override
        public Editor edit() {
            final Editor be = base.edit();
            return new Editor() {
                @Override
                public Editor putString(String key, String value) {
                    if (value == null) { be.remove(key); return this; }
                    String enc = CryptoHelper.encrypt(value);
                    // فشل التشفير → نرفض الكتابة (لا نخزن نصاً صريحاً أبداً)
                    if (enc != null) be.putString(key, enc);
                    return this;
                }

                @Override
                public Editor putStringSet(String key, java.util.Set<String> values) {
                    be.putStringSet(key, values);
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) { be.putInt(key, value); return this; }

                @Override
                public Editor putLong(String key, long value) { be.putLong(key, value); return this; }

                @Override
                public Editor putFloat(String key, float value) { be.putFloat(key, value); return this; }

                @Override
                public Editor putBoolean(String key, boolean value) { be.putBoolean(key, value); return this; }

                @Override
                public Editor remove(String key) { be.remove(key); return this; }

                @Override
                public Editor clear() { be.clear(); return this; }

                @Override
                public boolean commit() { return be.commit(); }

                @Override
                public void apply() { be.apply(); }
            };
        }
    }
}
