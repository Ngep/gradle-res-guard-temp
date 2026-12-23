package com.mhd.absher;

import android.content.Context;
import android.util.Log;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * بوابة التحقق الخادمي (اختيارية التفعيل).
 *
 * الغرض: نقل "التحقق الفعلي" من منطق العميل إلى الخادم (Cloud Functions).
 * تُبنى عناوين الدوال من المورد string/firebase_functions_base_url:
 *   - فارغ (الوضع الافتراضي) ⇒ البوابة معطلة، ويعمل التطبيق بمنطقه المحلي،
 *     وتبقى الحماية الحقيقية مفروضة بقواعد Firebase Security Rules على الخادم.
 *   - مضبوط (مثال: https://europe-west1-absher-b01bb.cloudfunctions.net) ⇒
 *     تُستدعى الدوال:
 *       POST {base}/verifyGuestPin   {secretId, pin}  → {ok: bool}
 *       POST {base}/verifyLogin      {secretId, password} → {ok: bool}
 *     (مصدر الدوال جاهز في المستودع: firebase/functions/index.js — انشرها بدليل
 *      firebase/README.md ثم ضع الرابط في secrets.xml).
 *
 * لا تنهار أبداً: أي خطأ شبكة/تهيئة يُرجع "غير متاح" وعلى المستدعي قرار السياسة.
 */
public final class ServerGate {

    private static final String TAG = "ServerGate";
    private static final int TIMEOUT_MS = 10000;
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    public interface Callback {
        /** ok=true قَبِل الخادم؛ ok=false رفض الخادم؛ available=false تعذر الوصول/غير مهيأ. */
        void onResult(boolean ok, boolean available);
    }

    private ServerGate() {
    }

    public static boolean isConfigured(Context ctx) {
        return ctx != null && !baseUrl(ctx).isEmpty();
    }

    private static String baseUrl(Context ctx) {
        try {
            String b = ctx.getString(R.string.firebase_functions_base_url);
            return b == null ? "" : b.trim().replaceAll("/+$", "");
        } catch (Throwable t) {
            return "";
        }
    }

    /** تحقق خادمي من رمز الضيف. غير مهيأ → onResult(false, false) فوراً. */
    public static void verifyGuestPin(Context ctx, String secretId, String pin, Callback cb) {
        JSONObject body = new JSONObject();
        try {
            body.put("secretId", secretId == null ? "" : secretId);
            body.put("pin", pin == null ? "" : pin);
        } catch (Throwable ignored) {
        }
        post(ctx, "/verifyGuestPin", body, cb);
    }

    /** تحقق خادمي من بيانات الدخول (اسم المستخدم/كلمة المرور). */
    public static void verifyLogin(Context ctx, String secretId, String password, Callback cb) {
        JSONObject body = new JSONObject();
        try {
            body.put("secretId", secretId == null ? "" : secretId);
            body.put("password", password == null ? "" : password);
        } catch (Throwable ignored) {
        }
        post(ctx, "/verifyLogin", body, cb);
    }

    private static void post(final Context ctx, final String path, final JSONObject body, final Callback cb) {
        final String base = baseUrl(ctx);
        if (base.isEmpty()) {
            if (cb != null) cb.onResult(false, false);
            return;
        }
        EXEC.execute(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                boolean available = false;
                HttpURLConnection conn = null;
                try {
                    URL url = new URL(base + path);
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(TIMEOUT_MS);
                    conn.setReadTimeout(TIMEOUT_MS);
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setDoOutput(true);
                    byte[] out = body.toString().getBytes(StandardCharsets.UTF_8);
                    OutputStream os = conn.getOutputStream();
                    try {
                        os.write(out);
                    } finally {
                        os.close();
                    }
                    int code = conn.getResponseCode();
                    if (code >= 200 && code < 300) {
                        java.io.InputStream in = conn.getInputStream();
                        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                        byte[] buf = new byte[2048];
                        int n;
                        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
                        in.close();
                        JSONObject resp = new JSONObject(bos.toString("UTF-8"));
                        ok = resp.optBoolean("ok", false);
                        available = true;
                    } else {
                        // استجابة وصلت لكن رفضت/خطأ خادم: متاح لكن غير ناجح
                        available = code > 0;
                        ok = false;
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "server verification unavailable: " + t.getMessage());
                    ok = false;
                    available = false;
                } finally {
                    if (conn != null) conn.disconnect();
                }
                final boolean fok = ok;
                final boolean fav = available;
                if (cb != null) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            cb.onResult(fok, fav);
                        }
                    });
                }
            }
        });
    }
}
