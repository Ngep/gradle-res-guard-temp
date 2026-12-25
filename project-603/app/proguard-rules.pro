# ============================================================================
# proguard-rules.pro — قواعد R8 الدقيقة لمشروع com.mhd.absher
# ============================================================================
# فلسفة هذا الملف (بديل -keep class com.mhd.absher.** { *; } الذي كان يلغي
# التقليص والتشويش بالكامل):
#   1) لا نُبقي شيئاً إلا ما يُستدعى فعلاً بالانعكاس أو من المانيفست.
#   2) الأنشطة/الخدمات/الموفِّرات في المانيفست يحميها AADT تلقائياً عبر قواعد
#      aapt_rules.txt المولَّدة أثناء البناء، ونضيف هنا -keepnames فقط للفئات
#      التي تُستدعى بـ Class.forName(...) داخل الكود.
#   3) المكتبات (Firebase/Glide/Gson/ZXing/OkHttp/GIF drawable) تشحن قواعد
#      المستهلك الخاصة بها؛ نكتفي بـ -dontwarn ومنع كسر الاستدعاءات الانعكاسية.
#   4) تُحذف سجلات Log.v/d/i من نسخة الإصدار (تقليل تسريب معلومات + حجم).
# ============================================================================

# ---------- إعدادات عامة آمنة ----------
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-allowaccessmodification
-repackageclasses ''

# إبقاء أرقام الأسطر بدون كشف اسم الملف الأصلي (لتتبع الانهيارات دون تسريب البنية)
-keepattributes LineNumberTable
-renamesourcefileattribute SourceFile

# ---------- إزالة سجلات التصحيح في الإصدار (تبقى Log.e و Log.w لتشخيص الأعطال) ----------
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# ---------- مكوّنات المانيفست: الأسماء فقط (المانيفست نفسه محمي بـ aapt rules) ----------
# تُستدعى بالانعكاس عبر resolveActivityClass / Class.forName بأسماء نصية:
# "BlockedActivity", "MainActivity", "ActivityHomeActivity", ... إلخ.
# أي نشاط يُستدعى بالاسم يجب أن يحتفظ باسمه بعد التشويش:
-keepnames class com.mhd.absher.MainActivity
-keepnames class com.mhd.absher.SplashActivity
-keepnames class com.mhd.absher.GuestServicesActivity
-keepnames class com.mhd.absher.ActivityHomeActivity
-keepnames class com.mhd.absher.BlockedActivity
-keepnames class com.mhd.absher.NoInternetActivity
-keepnames class com.mhd.absher.OtpActivity
-keepnames class com.mhd.absher.SettingsActivity
-keepnames class com.mhd.absher.ProfileActivity
-keepnames class com.mhd.absher.GuestSettingsActivity
-keepnames class com.mhd.absher.LayoutLoadingOverlayActivity
-keepnames class com.mhd.absher.LayoutAuthOverlayActivity
# مرشحات تُجرَّب بالانعكاس في ActivityHomeActivity/NationalIdActivity/ProfileActivity/AiConsentActivity
# (قد لا تكون موجودة — إبقاء اسمها إن وُجدت لا يضر):
-keepnames class com.mhd.absher.AbsherActivationSitesActivity
-keepnames class com.mhd.absher.ServicesActivity
-keepnames class com.mhd.absher.VerificationActivity

# ---------- ViewBinding (فئات com.mhd.absher.databinding) ----------
# تُنشأ بكود مولَّد يُشير إليها مباشرة؛ لا تحتاج keep، لكن نمنع حذف
# دوال inflate/bind التي قد تُستدعى من كود مولَّد خارج الحزمة:
-keep class com.mhd.absher.databinding.* { *; }

# ---------- GifDrawable: يُستدعى بالانعكاس من LayoutLoadingOverlayActivity ----------
# (getMethod("setLoopCount", int.class) و getMethod("start"))
-keepclassmembers class pl.droidsonroids.gif.GifDrawable {
    public void setLoopCount(int);
    public void start();
}

# ---------- SwipeRefreshLayout: يُستدعى بالانعكاس من DigitalDocumentsActivity ----------
# (Class.forName + getMethod("setOnRefreshListener"/"setRefreshing"))
-keep class androidx.swiperefreshlayout.widget.SwipeRefreshLayout { public *; }
-keep public interface androidx.swiperefreshlayout.widget.SwipeRefreshLayout$OnRefreshListener { *; }

# ---------- فئات التشفير والحماية: إبقاء الواجهة العامة (منع NoSuchMethodError) ----------
# هذه الأصناف تُستدعى بكود مباشر فلا تحتاج keep وظيفياً، لكن تثبيت واجهتها العامة
# يحمي من أي تغيير اسم/توقعت مع R8 fullMode ويجعل تتبع mapping.txt واضحاً.
-keep class com.mhd.absher.CryptoHelper { public *; }
-keep class com.mhd.absher.SharedAesGcmHelper { public *; }
-keep class com.mhd.absher.PinManager { public *; }
-keep class com.mhd.absher.SecurePrefs { public *; }
-keep class com.mhd.absher.ServerGate { public *; }
-keep interface com.mhd.absher.ServerGate$Callback { *; }
-keep interface com.mhd.absher.ServerGate$TokenCallback { *; }
-keep interface com.mhd.absher.ServerGate$IdCallback { *; }
-keep class com.mhd.absher.SecretUrls { public *; }
-keep class com.mhd.absher.VaultKeyProvider { public *; }
-keep class com.mhd.absher.SecureStringVault { public *; }
-keep class com.mhd.absher.BanGuard { public *; }
-keep class com.mhd.absher.CardKeyStore { public *; }
-keep class com.mhd.absher.AppStringVault { public *; }
-keep class com.mhd.absher.EncryptedStrings { public *; }
-keep class com.mhd.absher.ThemeEngine { public *; }
-keep class com.mhd.absher.SessionManager { public *; }
-keep class com.mhd.absher.SessionKeepAliveHelper { public *; }
-keep class com.mhd.absher.NetworkGuard { public *; }

# ---------- معالجات النقر من XML (إن وُجدت android:onClick في أي تخطيط) ----------
-keepclassmembers class * {
    public void *(android.view.View);
}

# ---------- سمات لازمة لردود النداء المجهولة والأصناف الداخلية ----------
-keepattributes EnclosingMethod,InnerClasses

# ---------- Firebase ----------
# firebase-auth و firebase-database يشنان قواعد مستهلك؛ نضيف فوقها تثبيت
# الواجهات العامة (دقيق: public فقط) منعاً لأي NoSuchMethodError في الاستدعاء
# الديناميكي الداخلي — الحجم يزيد قليلاً مقابل استقرار أعلى (أولوية المشروع):
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-keep class com.google.firebase.auth.** { public *; }
-keep class com.google.firebase.database.** { public *; }
# الأنواع تُقرأ بـ getValue(Boolean.class) و String.valueOf — أنواع أساسية لا تحتاج keep.
# لو أضفت لاحقاً نماذج POJO مع Firebase Database فأضف:
# -keepclassmembers class com.mhd.absher.model.** { *; }

# ---------- Gson ----------
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn com.google.gson.**
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# ---------- Glide ----------
-dontwarn com.bumptech.glide.**
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** { **[] $VALUES; public *; }

# ---------- OkHttp / Okio / Conscrypt ----------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**

# ---------- ZXing ----------
# لا انعكاس في zxing core — لا حاجة لـ keep، فقط تحذيرات:
-dontwarn com.google.zxing.**

# ---------- android-gif-drawable / Relinker ----------
-dontwarn pl.droidsonroids.gif.**
-dontwarn com.getkeepsafe.relinker.**

# ---------- AndroidX / Material ----------
# قواعد المستهلك تشحن مع المكتبات؛ نمنع فقط فشل البناء بسبب مراجع اختيارية:
-dontwarn androidx.**
-dontwarn com.google.android.material.**
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# ---------- فئات يُحتاج بانية الإبلاغ عن الأعطال بها ----------
-keep class com.mhd.absher.SketchApplication
-keep class com.mhd.absher.BuildConfig { *; }
