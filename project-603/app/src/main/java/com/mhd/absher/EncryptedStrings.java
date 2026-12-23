package com.mhd.absher;

/**
 * نصوص الواجهة العربية — بعد التحصين.
 *
 * ملاحظة تحصين مهمة: كانت هذه الثوابت "مشقرة" بترميز AES-GCM بمفتاح غائب عن
 * المستودع (وُلد في Termux ولم يُرفع — وVaultKeyProvider.KEY_CODES كانت فارغة)،
 * فكانت كل محاولات فكها تفشل وتُعرض للمستخدم مفاتيح خام مثل "err_network" بدل
 * الرسائل! إخفاء نصوص واجهة ليس تشفيراً — النصوص تُشحن في كل APK على أي حال.
 * القيم الآن نصوص عربية صريحة (يفضل نقلها لاحقاً إلى strings.xml)، ويبقي
 * vaultText() في GuestServicesActivity على محاولة فك أي حمولة مشفرة قديمة
 * والتراجع إلى النص الصريح تلقائياً.
 */
public final class EncryptedStrings {
    private EncryptedStrings() {}

    public static final String ERR_NO_ID = "الرجاء إدخال رقم الهوية";
    public static final String ERR_BAD_ID = "رقم الهوية غير صالح";
    public static final String ERR_NOT_FOUND = "رقم الهوية غير مسجل في النظام";
    public static final String ERR_DENIED = "تم رفض الوصول، لا تملك صلاحية عرض هذه البيانات";
    public static final String ERR_NETWORK = "تعذر الاتصال بالخادم، تحقق من اتصالك بالإنترنت";
    public static final String ERR_PIN_LOCKED = "تم إيقاف المحاولات مؤقتاً بسبب تكرار رمز خاطئ، حاول لاحقاً";
    public static final String NOTIF_TITLE = "أبشر";
    public static final String NOTIF_EMPTY = "لا توجد إشعارات حالياً";
}
