package com.mhd.absher;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.util.Log;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * بوابة التحقق الخادمي (Cloudflare Worker absher-auth أو Cloud Functions).
 *
 * الغرض: نقل "التحقق الفعلي" من منطق العميل إلى الخادم.
 * يُقرأ العنوان بالترتيب:
 *   1) string/worker_base_url  (Cloudflare Worker — مفضّل، مصدره firebase/worker/absher-auth.js)
 *   2) string/firebase_functions_base_url (Cloud Functions — بديل)
 *   - كلاهما فارغ ⇒ البوابة معطلة، ويعمل التطبيق بمنطقه المحلي، وتبقى الحماية
 *     الحقيقية مفروضة بقواعد Firebase Security Rules على الخادم.
 *
 * نقاط النهاية المتوقعة (متوافقة مع الاثنين):
 *   POST {base}/verifyGuestPin   {secretId, pin}      → {ok}
 *   POST {base}/verifyLogin      {secretId, password} → {ok, token?}
 *       token: توكن Firebase مخصص (uid=secretId) — عند إرجاعه يرقّي العميل
 *       جلسته عبر signInWithCustomToken فتسمح القواعد الصارمة بقراءة بياناته فقط.
 *   POST {base}/logout           {secretId}           → {ok} (إشعار أفضل جهد)
 *
 * لا تنهار أبداً: أي خطأ شبكة/تهيئة يُرجع "غير متاح" وعلى المستدعي قرار السياسة.
 * التحصين (المرحلة الثالثة): فحص اتصال سريع قبل أي نداء — لا مهلة انتظار ولا
 * استهلاك عندما لا يوجد إنترنت (يفتح المستدعي NoInternetActivity فوراً).
 */
public final class ServerGate {

    private static final String TAG = "ServerGate";
    private static final int TIMEOUT_MS = 10000;
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    public interface Callback {
        /** ok=true قَبِل الخادم؛ ok=false رفض الخادم؛ available=false تعذر الوصول/غير مهيأ. */
        void onResult(boolean ok, boolean available);
    }

    /** نتيجة التحقق من الدخول مع توكن اختياري لترقية جلسة Firebase. */
    public interface TokenCallback {
        void onResult(boolean ok, boolean available, String customToken);
    }

    /** نتيجة التحقق من وجود المعرف وحالته (قبل الدخول — للقواعد الصارمة). */
    public interface IdCallback {
        void onResult(boolean exists, boolean banned, boolean available);
    }

    private ServerGate() {
    }

    public static boolean isConfigured(Context ctx) {
        return ctx != null && !baseUrl(ctx).isEmpty();
    }

    public static String baseUrl(Context ctx) {
        if (ctx == null) return "";
        try {
            String w = ctx.getString(R.string.worker_base_url);
            if (w != null && !w.trim().isEmpty()) {
                return w.trim().replaceAll("/+$", "");
            }
        } catch (Throwable ignored) {
        }
        try {
            String b = ctx.getString(R.string.firebase_functions_base_url);
            return b == null ? "" : b.trim().replaceAll("/+$", "");
        } catch (Throwable t) {
            return "";
        }
    }

    /** فحص اتصال خفيف — يُستدعى قبل أي نداء خادمي (لا استهلاك ولا انتظار بلا إنترنت). */
    public static boolean isOnline(Context ctx) {
        if (ctx == null) return false;
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                Network active = cm.getActiveNetwork();
                if (active == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(active);
                return caps != null
                        && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            }
            @SuppressWarnings("deprecation")
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        } catch (Throwable t) {
            return false;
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
        post(ctx, "/verifyGuestPin", body, cb, null);
    }

    /** تحقق خادمي من بيانات الدخول (اسم المستخدم/كلمة المرور) — بدون توكن. */
    public static void verifyLogin(Context ctx, String secretId, String password, Callback cb) {
        verifyLoginWithToken(ctx, secretId, password, new TokenCallback() {
            @Override
            public void onResult(boolean ok, boolean available, String customToken) {
                if (cb != null) cb.onResult(ok, available);
            }
        });
    }

    /**
     * تحقق خادمي من بيانات الدخول مع استلام توكن Firebase مخصص (إن منحه الخادم).
     * التوكن يُستخدم للترقية signInWithCustomToken فتقرأ القواعد بيانات صاحبها فقط.
     */
    public static void verifyLoginWithToken(Context ctx, String secretId, String password,
                                            TokenCallback cb) {
        JSONObject body = new JSONObject();
        try {
            body.put("secretId", secretId == null ? "" : secretId);
            body.put("password", password == null ? "" : password);
        } catch (Throwable ignored) {
        }
        post(ctx, "/verifyLogin", body, null, cb);
    }

    /**
     * تحقق خادمي من وجود المعرف وحالة الحظر — يُستخدم قبل الدخول عندما تكون
     * قواعد Firebase صارمة (القراءة المباشرة للعميل ممنوعة قبل منح التوكن).
     */
    public static void checkId(final Context ctx, String secretId, final IdCallback cb) {
        final String base = baseUrl(ctx);
        if (base.isEmpty() || !isOnline(ctx)) {
            dispatchId(cb, false, false, false);
            return;
        }
        final JSONObject body = new JSONObject();
        try {
            body.put("secretId", secretId == null ? "" : secretId);
        } catch (Throwable ignored) {
        }
        EXEC.execute(new Runnable() {
            @Override
            public void run() {
                boolean exists = false;
                boolean banned = false;
                boolean available = false;
                HttpURLConnection conn = null;
                try {
                    URL url = new URL(base + "/checkId");
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(TIMEOUT_MS);
                    conn.setReadTimeout(TIMEOUT_MS);
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setDoOutput(true);
                    OutputStream os = conn.getOutputStream();
                    try {
                        os.write(body.toString().getBytes(StandardCharsets.UTF_8));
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
                        if (!(resp.opt("exists") instanceof Boolean)
                                || !(resp.opt("banned") instanceof Boolean)) {
                            available = false;
                        } else {
                            exists = resp.optBoolean("exists", false);
                            banned = resp.optBoolean("banned", false);
                            available = true;
                        }
                    } else {
                        Log.w(TAG, "checkId HTTP " + code);
                        available = false;
                    }
                } catch (Throwable t) {
                    available = false;
                } finally {
                    if (conn != null) conn.disconnect();
                }
                dispatchId(cb, exists, banned, available);
            }
        });
    }

    private static void dispatchId(final IdCallback cb, final boolean exists,
                                   final boolean banned, final boolean available) {
        if (cb == null) return;
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                cb.onResult(exists, banned, available);
            }
        });
    }

    /** إشعار خادمي أفضل جهد بإلشاء الجلسة (لا ينتظر ولا يعطل تسجيل الخروج). */
    public static void notifyLogout(Context ctx, String secretId) {
        if (ctx == null || secretId == null || secretId.isEmpty()) return;
        if (baseUrl(ctx).isEmpty() || !isOnline(ctx)) return;
        JSONObject body = new JSONObject();
        try {
            body.put("secretId", secretId);
        } catch (Throwable ignored) {
        }
        post(ctx, "/logout", body, null, null);
    }

    private static void post(final Context ctx, final String path, final JSONObject body,
                             final Callback cb, final TokenCallback tcb) {
        final String base = baseUrl(ctx);
        if (base.isEmpty() || !isOnline(ctx)) {
            dispatch(cb, tcb, false, false, null);
            return;
        }
        EXEC.execute(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                boolean available = false;
                String token = null;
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
                        if (!(resp.opt("ok") instanceof Boolean)) {
                            available = false;
                        } else {
                            ok = resp.optBoolean("ok", false);
                            available = true;
                        }
                        String t = resp.optString("token", "");
                        if (available && t != null && !t.isEmpty() && !"null".equals(t)) {
                            token = t;
                        }
                    } else {
                        Log.w(TAG, "verification HTTP " + code);
                        available = false;
                        ok = false;
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "server verification unavailable: " + t.getMessage());
                    ok = false;
                    available = false;
                } finally {
                    if (conn != null) conn.disconnect();
                }
                dispatch(cb, tcb, ok, available, token);
            }
        });
    }

    private static void dispatch(final Callback cb, final TokenCallback tcb,
                                 final boolean ok, final boolean available, final String token) {
        if (cb == null && tcb == null) return;
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (cb != null) cb.onResult(ok, available);
                if (tcb != null) tcb.onResult(ok, available, token);
            }
        });
    }
}
