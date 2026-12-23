package com.mhd.absher;

import android.content.Context;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.KeyStore;

import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;

/**
 * حارس الحظر المحلي.
 * - السجل في 3 أماكن مستقلة، ووجود أي منها يعني الحظر.
 * - موقّع بمفتاح HMAC داخل Android Keystore.
 * - سجل تالف أو معدّل يُعامل كحظر (fail-closed).
 * - الأماكن الناقصة تُرمَّم تلقائياً.
 * - لا يُرفع الحظر إلا بـ clear() بعد تأكيد الخادم.
 */
public final class BanGuard {

    private static final String PREFS_A = "sys_cfg_a";
    private static final String PREFS_B = "gs_state_b";
    private static final String PREF_KEY = "k";
    private static final String FILE_C = ".gs_lock";
    private static final String KS_ALIAS = "guest_ban_hmac_v1";
    private static final String VERSION = "v1";
    private static final String SEP = "\n";

    private BanGuard() {
    }

    /** هل يوجد أي أثر حظر محلي؟ ويرمّم الأماكن الناقصة. */
    public static synchronized boolean isBanned(Context c) {
        String a = read(c, 0);
        String b = read(c, 1);
        String f = read(c, 2);
        boolean hasA = a.length() > 0;
        boolean hasB = b.length() > 0;
        boolean hasF = f.length() > 0;
        if (!hasA && !hasB && !hasF) return false;
        if (hasA && hasB && hasF) return true;

        // ترميم: نفضّل سجلاً سليم التوقيع
        String best = null;
        if (verifiedId(a) != null) best = a;
        else if (verifiedId(b) != null) best = b;
        else if (verifiedId(f) != null) best = f;
        if (best == null) best = hasA ? a : (hasB ? b : f);
        if (!hasA) write(c, 0, best);
        if (!hasB) write(c, 1, best);
        if (!hasF) write(c, 2, best);
        return true;
    }

    /** المعرف المحظور من سجل سليم التوقيع، أو فارغ. */
    public static synchronized String bannedId(Context c) {
        for (int i = 0; i < 3; i++) {
            String id = verifiedId(read(c, i));
            if (id != null && id.length() > 0) return id;
        }
        return "";
    }

    /** يسجّل الحظر في الأماكن الثلاثة. */
    public static synchronized void markBanned(Context c, String id) {
        String safeId = id == null ? "" : id;
        if (safeId.length() == 0 && bannedId(c).length() > 0) return;
        String body = VERSION + SEP + safeId + SEP + System.currentTimeMillis();
        String record = body + SEP + sign(body);
        for (int i = 0; i < 3; i++) write(c, i, record);
    }

    /** يرفع الحظر المحلي. لا يُستدعى إلا بعد تأكيد الخادم. */
    public static synchronized void clear(Context c) {
        c.getSharedPreferences(PREFS_A, Context.MODE_PRIVATE).edit().remove(PREF_KEY).commit();
        c.getSharedPreferences(PREFS_B, Context.MODE_PRIVATE).edit().remove(PREF_KEY).commit();
        try {
            File f = new File(c.getFilesDir(), FILE_C);
            if (f.exists()) f.delete();
        } catch (Exception ignored) {
        }
    }

    // ---------------- التخزين ----------------

    private static String read(Context c, int slot) {
        try {
            if (slot == 0) {
                return c.getSharedPreferences(PREFS_A, Context.MODE_PRIVATE).getString(PREF_KEY, "").trim();
            }
            if (slot == 1) {
                return c.getSharedPreferences(PREFS_B, Context.MODE_PRIVATE).getString(PREF_KEY, "").trim();
            }
            File f = new File(c.getFilesDir(), FILE_C);
            if (!f.exists()) return "";
            FileInputStream in = new FileInputStream(f);
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[256];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                return new String(out.toByteArray(), "UTF-8").trim();
            } finally {
                in.close();
            }
        } catch (Exception e) {
            // وجود الملف وتعذّر قراءته يُعامل كحظر
            return slot == 2 && new File(c.getFilesDir(), FILE_C).exists() ? "corrupt" : "";
        }
    }

    private static void write(Context c, int slot, String record) {
        try {
            if (slot == 0) {
                c.getSharedPreferences(PREFS_A, Context.MODE_PRIVATE).edit().putString(PREF_KEY, record).commit();
            } else if (slot == 1) {
                c.getSharedPreferences(PREFS_B, Context.MODE_PRIVATE).edit().putString(PREF_KEY, record).commit();
            } else {
                FileOutputStream out = c.openFileOutput(FILE_C, Context.MODE_PRIVATE);
                try {
                    out.write(record.getBytes("UTF-8"));
                    out.getFD().sync();
                } finally {
                    out.close();
                }
            }
        } catch (Exception ignored) {
        }
    }

    // ---------------- التوقيع ----------------

    private static String verifiedId(String record) {
        if (record == null || record.length() == 0) return null;
        String[] p = record.split(SEP, -1);
        if (p.length != 4 || !VERSION.equals(p[0])) return null;
        String body = p[0] + SEP + p[1] + SEP + p[2];
        if (!sign(body).equals(p[3])) return null;
        return p[1];
    }

    private static String sign(String data) {
        if (Build.VERSION.SDK_INT < 23) return "-";
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            if (!ks.containsAlias(KS_ALIAS)) {
                KeyGenerator kg = KeyGenerator.getInstance(
                        KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore");
                kg.init(new KeyGenParameterSpec.Builder(KS_ALIAS, KeyProperties.PURPOSE_SIGN).build());
                kg.generateKey();
            }
            SecretKey key = (SecretKey) ks.getKey(KS_ALIAS, null);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            byte[] raw = mac.doFinal(data.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(raw.length * 2);
            for (int i = 0; i < raw.length; i++) {
                sb.append(String.format("%02x", raw[i] & 0xff));
            }
            return sb.toString();
        } catch (Throwable t) {
            return "-";
        }
    }
}