package com.mhd.absher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public final class SessionKeepAliveHelper {

    public static final String PREFS_NAME = "USER_PREFS";
    public static final String KEY_BLUR_PHOTO = "blur_photo_enabled";
    public static final String KEY_FACE_ID = "face_id_enabled";
    public static final String KEY_KEEP_SESSION_HOME = "keep_session_home";
    public static final String KEY_SESSION_ACTIVE = "session_authenticated";
    public static final String KEY_LAST_SCREEN = "last_active_screen";
    public static final String KEY_LEFT_EXTERNAL = "left_to_external_app";
    public static final String KEY_LAST_BG_TIME = "last_background_at";

    private SessionKeepAliveHelper() {
    }

    public static void syncFromSettings(Context ctx, boolean blurEnabled, boolean faceEnabled) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit()
                .putBoolean(KEY_BLUR_PHOTO, blurEnabled)
                .putBoolean(KEY_FACE_ID, faceEnabled)
                .putBoolean(KEY_KEEP_SESSION_HOME, blurEnabled)
                .putBoolean(KEY_SESSION_ACTIVE, true);
        if (blurEnabled) {
            ed.putString(KEY_LAST_SCREEN, "home");
        }
        ed.apply();
    }

    public static void markForegroundHome(Context ctx) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putBoolean(KEY_SESSION_ACTIVE, true)
                .putBoolean(KEY_LEFT_EXTERNAL, false)
                .putString(KEY_LAST_SCREEN, "home")
                .apply();
    }

    public static void markBackgroundLeave(Context ctx) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean blurKeep = sp.getBoolean(KEY_BLUR_PHOTO, true) && sp.getBoolean(KEY_KEEP_SESSION_HOME, true);
        if (!blurKeep) return;
        sp.edit()
                .putBoolean(KEY_LEFT_EXTERNAL, true)
                .putLong(KEY_LAST_BG_TIME, System.currentTimeMillis())
                .apply();
    }

    public static boolean shouldStayOnHome(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean blurKeep = sp.getBoolean(KEY_BLUR_PHOTO, true) && sp.getBoolean(KEY_KEEP_SESSION_HOME, true);
        boolean active = sp.getBoolean(KEY_SESSION_ACTIVE, false);
        boolean hasUserData = ctx.getSharedPreferences("userData", Context.MODE_PRIVATE).getAll().size() > 0
                || ctx.getSharedPreferences("user_session", Context.MODE_PRIVATE).getAll().size() > 0;
        return blurKeep && active && hasUserData;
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
}
