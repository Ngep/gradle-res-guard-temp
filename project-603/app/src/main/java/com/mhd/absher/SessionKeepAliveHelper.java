package com.mhd.absher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * إدارة إبقاء تسجيل الدخول والجلسة.
 *
 * المرحلة الثالثة — إصلاحات جوهرية:
 * 1) فصل "تفضيلات الجهاز" (معرف الوجه/تعتيم الصورة) عن "الجلسة الفعلية":
 *    كانت syncFromSettings() تفعّل session_authenticated=true في كل فتحة لشاشة
 *    الإعدادات — أي أنها كانت "تحيي" الجلسة حتى بعد تسجيل خروج! الآن مفاتيح
 *    الجلسة (login_active / session_authenticated) لا تُفعَّل إلا من مسار دخول
 *    ناجح أو من وجود المستخدم فعلياً في الرئيسية.
 * 2) "عدم تسجيل الخروج" (cbRememberMe في شاشة الدخول) أصبح مفعّلاً فعلياً:
 *    KEY_REMEMBER_LOGIN يُحفظ من شاشة OTP بعد نجاح الرمز.
 * 3) logoutCompletely(): إلغاء كامل للجلسة — يمسح مفاتيح الجلسة والكاش الشخصي
 *    مع الإبقاء على "ربط الحساب" المشفر (secretId) وزرّي التفضيل، وإلا تعذر
 *    على المستخدم إعادة الدخول برقم الهوية وكلمة المرور (كان هذا عطل الخروج
 *    القديم: يمسح الربط فيصبح الدخول مستحيلاً).
 */
public final class SessionKeepAliveHelper {

    public static final String PREFS_NAME = "USER_PREFS";
    public static final String KEY_BLUR_PHOTO = "blur_photo_enabled";
    public static final String KEY_FACE_ID = "face_id_enabled";
    public static final String KEY_KEEP_SESSION_HOME = "keep_session_home";
    public static final String KEY_SESSION_ACTIVE = "session_authenticated";
    public static final String KEY_LOGIN_ACTIVE = "login_active";
    public static final String KEY_REMEMBER_LOGIN = "remember_login";
    public static final String KEY_LAST_SCREEN = "last_active_screen";
    public static final String KEY_LEFT_EXTERNAL = "left_to_external_app";
    public static final String KEY_LAST_BG_TIME = "last_background_at";

    private SessionKeepAliveHelper() {
    }

    /** من شاشة الإعدادات: تفضيلات فقط — لا تُحيي جلسة ملغاة. */
    public static void syncFromSettings(Context ctx, boolean blurEnabled, boolean faceEnabled) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean keepRequested = blurEnabled || faceEnabled;
        SharedPreferences.Editor ed = sp.edit()
                .putBoolean(KEY_BLUR_PHOTO, blurEnabled)
                .putBoolean(KEY_FACE_ID, faceEnabled)
                .putBoolean(KEY_KEEP_SESSION_HOME, keepRequested);
        if (keepRequested) {
            ed.putString(KEY_LAST_SCREEN, "home");
        }
        ed.apply();
    }

    /** بعد نجاح رمز OTP: تثبيت جلسة الدخول + خيار "عدم تسجيل الخروج". */
    public static void setLoginSession(Context ctx, boolean rememberLogin) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putBoolean(KEY_LOGIN_ACTIVE, true)
                .putBoolean(KEY_SESSION_ACTIVE, true)
                .putBoolean(KEY_REMEMBER_LOGIN, rememberLogin)
                .putBoolean(KEY_LEFT_EXTERNAL, false)
                .putString(KEY_LAST_SCREEN, "home")
                .apply();
    }

    /** المستخدم فعلياً داخل الرئيسية — الجلسة قائمة. */
    public static void markForegroundHome(Context ctx) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putBoolean(KEY_SESSION_ACTIVE, true)
                .putBoolean(KEY_LOGIN_ACTIVE, true)
                .putBoolean(KEY_LEFT_EXTERNAL, false)
                .putString(KEY_LAST_SCREEN, "home")
                .apply();
    }

    public static void markBackgroundLeave(Context ctx) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean blurKeep = sp.getBoolean(KEY_KEEP_SESSION_HOME, false)
                || sp.getBoolean(KEY_REMEMBER_LOGIN, false);
        if (!blurKeep) return;
        sp.edit()
                .putBoolean(KEY_LEFT_EXTERNAL, true)
                .putLong(KEY_LAST_BG_TIME, System.currentTimeMillis())
                .apply();
    }

    public static boolean shouldStayOnHome(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean keepRequested = sp.getBoolean(KEY_KEEP_SESSION_HOME, false)
                || sp.getBoolean(KEY_REMEMBER_LOGIN, false);
        boolean active = sp.getBoolean(KEY_LOGIN_ACTIVE, false)
                && sp.getBoolean(KEY_SESSION_ACTIVE, false);
        boolean hasUserData = ctx.getSharedPreferences("userData", Context.MODE_PRIVATE).getAll().size() > 0
                || ctx.getSharedPreferences("user_session", Context.MODE_PRIVATE).getAll().size() > 0;
        return keepRequested && active && hasUserData;
    }

    public static boolean redirectToHomeIfKeepAlive(Activity currentActivity) {
        if (currentActivity == null || currentActivity.isFinishing()) return false;
        if (!shouldStayOnHome(currentActivity)) return false;

        try {
            Intent intent = new Intent(currentActivity, ActivityHomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            currentActivity.startActivity(intent);
            currentActivity.finish();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * إلغاء كامل للجلسة (تسجيل الخروج):
     * - يمسح كل مفاتيح الجلسة والكاش الشخصي من USER_PREFS و userData و user_session.
     * - يُبقي "ربط الحساب" المشفر (secretId/userKey/saved_id_number) وزرّي
     *   معرف الوجه/تعتيم الصورة — بدون الربط تصبح إعادة الدخول مستحيلة.
     * - يُبقي حالة الحظر المحلية إن كانت قائمة (قرار الحظر لا يُمسح محلياً).
     */
    public static void logoutCompletely(Context ctx) {
        if (ctx == null) return;

        Set<String> keepUserPrefs = new HashSet<>(Arrays.asList(
                "userSecretId", "saved_id_number", "guest_profile_synced",
                KEY_FACE_ID, KEY_BLUR_PHOTO, "calendar_type", "isBanned"));
        keepAllExcept(ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE), keepUserPrefs);

        Set<String> keepUserData = new HashSet<>(Arrays.asList(
                "userKey", "secretKey", "isBanned"));
        keepAllExcept(ctx.getSharedPreferences("userData", Context.MODE_PRIVATE), keepUserData);

        Set<String> keepSession = new HashSet<>(Arrays.asList(
                "saved_secret_key", "saved_id_number", "isBanned"));
        keepAllExcept(ctx.getSharedPreferences("user_session", Context.MODE_PRIVATE), keepSession);
    }

    private static void keepAllExcept(SharedPreferences sp, Set<String> keepKeys) {
        try {
            Map<String, ?> all = sp.getAll();
            SharedPreferences.Editor ed = sp.edit();
            for (String key : all.keySet()) {
                if (!keepKeys.contains(key)) {
                    ed.remove(key);
                }
            }
            ed.commit();
        } catch (Throwable ignored) {
        }
    }
}
