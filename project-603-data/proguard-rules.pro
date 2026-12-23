# ---------- إعدادات عامة لتجنب أخطاء البناء ----------
-optimizationpasses 3
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose
-allowaccessmodification

# الحفاظ على أسماء الملفات وأسطر الأخطاء لتسهيل اكتشاف المشاكل
-keepattributes SourceFile,LineNumberTable

# ---------- حماية الأنشطة والخدمات الأساسية في أندرويد ----------
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends androidx.appcompat.app.AppCompatActivity

# ---------- حزمة تطبيقك الخاصة ----------
-keep class com.mhd.absher.** { *; }

# ---------- مكتبة Glide لتحميل وعرض الصور ----------
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
    <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
    *** rewind();
}
-keep class com.bumptech.glide.** { *; }
-dontwarn com.bumptech.glide.**
-dontwarn okio.**
-dontwarn okhttp3.**
-dontwarn org.conscrypt.**

# ---------- Firebase و Google Play Services ----------
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ---------- Gson (مهم لتحويل بيانات JSON) ----------
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# ---------- ZXing (مكتبة الباركود و QR) ----------
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# ---------- AndroidX / Support ----------
-keep class androidx.** { *; }
-dontwarn androidx.**

# ---------- حماية الـ Enums و Parcelable ----------
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
