package com.mhd.absher;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.util.Log;

import com.google.android.material.color.DynamicColors;

/**
 * نقطة دخول التطبيق — بعد التحصين.
 *
 * - DebugActivity و SketchLogger نُقلا إلى مجموعة المصدر debug (app/src/debug):
 *   لا يدخلان حزمة الإصدار إطلاقاً (كان SketchLogger يبث كامل logcat عبر intent
 *   غير محمي "pro.sketchware.ACTION_NEW_DEBUG_LOG" في كل النسخ).
 * - في release: لا يُثبَّت معالج انهيار مخصص (سلوك النظام الافتراضي أفضل من
 *   تسريب تتبعات الأخطاء للمستخدم)، ولا يوجد أي بث للسجلات.
 * - في debug: نفس سلوك Sketchware الأصلي (شاشة الانهيار + بث السجلات) لكن
 *   باستدعاء انعكاس آمن حتى يُترجم المصدر في الحالتين.
 */
public class SketchApplication extends Application {

    private static final String TAG = "SketchApplication";

    private static Context mApplicationContext;

    public static Context getContext() {
        return mApplicationContext;
    }

    @Override
    public void onCreate() {
        mApplicationContext = getApplicationContext();
        DynamicColors.applyToActivitiesIfAvailable(this);

        // تهيئة Firebase الآمنة: إن فشلت التهيئة (مثلاً google_app_id ناقص)
        // نكمل بدل الانهيار — الشاشات تعالج غياب Firebase برسائل مضبوطة.
        try {
            com.google.firebase.FirebaseApp.initializeApp(this);
            // المرحلة الثالثة: تفعيل ذاكرة Firebase المحلية (قراءات أقل من الخطة
            // المجانية + عمل أفضل دون إنترنت) وخفض ضجيج السجلات.
            try {
                com.google.firebase.database.FirebaseDatabase.getInstance().setPersistenceEnabled(true);
            } catch (Throwable ignored) {
            }
            try {
                com.google.firebase.database.FirebaseDatabase.getInstance()
                        .setLogLevel(com.google.firebase.database.Logger.Level.WARNING);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Log.e(TAG, "Firebase init failed; continuing without it", t);
        }

        // المرحلة الثالثة: تهيئة حارس الشبكة العام — كانت NetworkGuard.init لا
        // تُستدعى من أي مكان فكانت حماية "لا إنترنت" العامة معطلة بالكامل.
        try {
            NetworkGuard.init(this);
        } catch (Throwable t) {
            Log.e(TAG, "NetworkGuard init failed", t);
        }

        if (BuildConfig.DEBUG) {
            installDebugCrashHandler();
            invokeSketchLogger("startLogging");
        }

        super.onCreate();
    }

    /** معالج انهيار نسخة التجربة فقط: يعرض الأثر في DebugActivity (موجودة في src/debug حصراً). */
    private void installDebugCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler(
                new Thread.UncaughtExceptionHandler() {
                    @Override
                    public void uncaughtException(Thread thread, Throwable throwable) {
                        try {
                            String trace = Log.getStackTraceString(throwable);
                            // استدعاء انعكاس آمن: الصنف موجود في src/debug فقط
                            Intent intent = new Intent();
                            intent.setClassName(getApplicationContext(), "com.mhd.absher.DebugActivity");
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            intent.putExtra("error", trace);
                            startActivity(intent);
                            invokeSketchLoggerWithArg("broadcastLog", trace);
                        } catch (Throwable ignored) {
                        } finally {
                            Process.killProcess(Process.myPid());
                            System.exit(1);
                        }
                    }
                });
    }

    private void invokeSketchLogger(String method) {
        try {
            Class<?> cls = Class.forName("com.mhd.absher.SketchLogger");
            cls.getMethod(method).invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private void invokeSketchLoggerWithArg(String method, String arg) {
        try {
            Class<?> cls = Class.forName("com.mhd.absher.SketchLogger");
            cls.getMethod(method, String.class).invoke(null, arg);
        } catch (Throwable ignored) {
        }
    }
}
