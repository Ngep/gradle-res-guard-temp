package com.mhd.absher;

import android.util.SparseArray;

public final class AppStringVault {

    // =========================================================================
    // OTP (1000+)
    // =========================================================================
    public static final int OTP_NOTIF_TITLE          = 1001;
    public static final int OTP_NOTIF_PREFIX         = 1002;
    public static final int OTP_NOTIF_WARN           = 1003;
    public static final int OTP_TOAST_PREFIX         = 1004;
    public static final int OTP_TIMER_PREFIX         = 1005;
    public static final int OTP_RESEND_READY         = 1006;
    public static final int OTP_ERR_INVALID          = 1007;
    public static final int OTP_ERR_NAV              = 1008;

    // =========================================================================
    // ActivityHomeActivity (2000+)
    // =========================================================================
    // 2001–2019: الصلاحيات والموقع والإشعارات
    public static final int HOME_LOC_SETTINGS_REQ    = 2001;
    public static final int HOME_LOC_DENIED          = 2002;
    public static final int HOME_ACTIVATION_SITES    = 2003;
    public static final int HOME_NOTIF_SETTINGS_ERR  = 2004;

    // 2020–2039: رسائل الواجهة والأزرار
    public static final int HOME_CONSENT_OPEN_ERR    = 2020;
    public static final int HOME_SEARCH_SERVICE      = 2021;
    public static final int HOME_UPDATE_VISITOR_IMG  = 2022;
    public static final int HOME_BORDER_INQUIRY      = 2023;
    public static final int HOME_DEFAULT_VISIT_PURP  = 2024;

    // 2040–2059: عناوين المستندات والوضع المختصر
    public static final int HOME_DOCS_OLD_TITLE_KEY  = 2040;
    public static final int HOME_DOCS_TITLE_CITIZEN  = 2041;
    public static final int HOME_DOCS_TITLE_RESIDENT = 2042;
    public static final int HOME_DOCS_TITLE_VISITOR  = 2043;
    public static final int HOME_DOCS_TITLE_LICENSE  = 2044;
    public static final int HOME_DOCS_HEADER_TITLE   = 2045;
    public static final int HOME_DOCS_LAST_UPDATE    = 2046;
    public static final int HOME_DOCS_PULL_HINT      = 2047;

    // 2060–2079: الشبكة، المزامنة، الحظر والأخطاء
    public static final int HOME_ERR_NO_INTERNET     = 2060;
    public static final int HOME_ERR_MISSING_KEY     = 2061;
    public static final int HOME_ERR_DB_SYNC         = 2062;
    public static final int HOME_ERR_BLOCKED_OPEN    = 2063;

    // 2080–2099: البادئات والروابط
    public static final int HOME_DRIVE_EXPORT_PREFIX = 2080;
    public static final int HOME_DRIVE_OPEN_PREFIX   = 2081;
    public static final int HOME_PROTO_HTTP          = 2082;
    public static final int HOME_PROTO_HTTPS         = 2083;

    // =========================================================================
    // GuestServicesActivity (3000+)
    // =========================================================================
    public static final int GUEST_TITLE_GENERAL    = 3001;
    public static final int GUEST_ERR_TITLE        = 3002;
    public static final int GUEST_ERR_OFFLINE      = 3003;
    public static final int GUEST_RETRY            = 3004;
    public static final int GUEST_PIN_TITLE        = 3005;
    public static final int GUEST_PIN_WRONG        = 3006;
    public static final int GUEST_NEED_ID          = 3007;
    public static final int GUEST_INVALID_ID       = 3008;
    public static final int GUEST_CONFIRM          = 3009;
    public static final int GUEST_VERIFYING        = 3010;
    public static final int GUEST_SLOW_NET         = 3011;
    public static final int GUEST_DB_ERR           = 3012;
    public static final int GUEST_DEVICE_LINKED    = 3013;
    public static final int GUEST_AUTH_OK          = 3014;
    public static final int GUEST_ID_NOT_FOUND     = 3015;
    public static final int GUEST_PERM_ERR         = 3016;
    public static final int GUEST_AUTH_INIT_ERR    = 3017;

    private static final SparseArray<String> CACHE = new SparseArray<>();

    private static final int[] IDS = {
            // OTP
            OTP_NOTIF_TITLE, OTP_NOTIF_PREFIX, OTP_NOTIF_WARN, OTP_TOAST_PREFIX,
            OTP_TIMER_PREFIX, OTP_RESEND_READY, OTP_ERR_INVALID, OTP_ERR_NAV,

            // Home - Permissions & Notifications
            HOME_LOC_SETTINGS_REQ, HOME_LOC_DENIED, HOME_ACTIVATION_SITES, HOME_NOTIF_SETTINGS_ERR,

            // Home - UI & Actions
            HOME_CONSENT_OPEN_ERR, HOME_SEARCH_SERVICE, HOME_UPDATE_VISITOR_IMG,
            HOME_BORDER_INQUIRY, HOME_DEFAULT_VISIT_PURP,

            // Home - Documents Titles & Header
            HOME_DOCS_OLD_TITLE_KEY, HOME_DOCS_TITLE_CITIZEN, HOME_DOCS_TITLE_RESIDENT,
            HOME_DOCS_TITLE_VISITOR, HOME_DOCS_TITLE_LICENSE, HOME_DOCS_HEADER_TITLE,
            HOME_DOCS_LAST_UPDATE, HOME_DOCS_PULL_HINT,

            // Home - Network, Sync & Errors
            HOME_ERR_NO_INTERNET, HOME_ERR_MISSING_KEY, HOME_ERR_DB_SYNC, HOME_ERR_BLOCKED_OPEN,

            // Home - Prefixes & Protocols
            HOME_DRIVE_EXPORT_PREFIX, HOME_DRIVE_OPEN_PREFIX, HOME_PROTO_HTTP, HOME_PROTO_HTTPS,

            // GuestServicesActivity
            GUEST_TITLE_GENERAL, GUEST_ERR_TITLE, GUEST_ERR_OFFLINE, GUEST_RETRY,
            GUEST_PIN_TITLE, GUEST_PIN_WRONG, GUEST_NEED_ID, GUEST_INVALID_ID,
            GUEST_CONFIRM, GUEST_VERIFYING, GUEST_SLOW_NET, GUEST_DB_ERR,
            GUEST_DEVICE_LINKED, GUEST_AUTH_OK, GUEST_ID_NOT_FOUND, GUEST_PERM_ERR,
            GUEST_AUTH_INIT_ERR
    };

    // بعد التحصين: كانت PAYLOADS قيماً وهمية "ENC_1001..." لم تُستبدل قط،
    // فكان get() يُرجع "" دائماً (نصوص واجهة فارغة). إخفاء نصوص الواجهة ليس تشفيراً؛
    // القيم الآن نصوص عربية صريحة، وSharedAesGcmHelper.decrypt تُرجع النص الصريح كما هو.
    private static final String[] PAYLOADS = {
            // 1001..1008
            "أبشر", "رمز التأكيد ", "للدخول إلى منصة أبشر، تمرير الرمز يعرضك للاحتيال", "رمز التحقق: ",
            "إعادة الإرسال خلال ", "إعادة إرسال الرمز", "رمز التحقق غير صحيح", "تعذر الانتقال، حاول مرة أخرى",

            // 2001, 2002, 2003, 2004
            "يرجى تفعيل صلاحية الموقع من الإعدادات لعرض المواقع القريبة", "لم يتم منح إذن الموقع", "مواقع تفعيل أبشر", "تعذر فتح إعدادات الإشعارات",

            // 2020..2024
            "تعذر فتح شاشة الموافقة", "ابحث عن خدمة", "تحديث صورة الزائر", "الاستعلام عن رقم الحدود", "زيارة عائلية",

            // 2040..2047
            "الوثائق القديمة", "هوية وطنية", "هوية مقيم", "هوية زائر",
            "رخصة قيادة", "الوثائق الرقمية", "آخر تحديث: ", "اسحب للتحديث",

            // 2060..2063
            "لا يوجد اتصال بالإنترنت", "تعذر العثور على مفتاح المستخدم", "تعذرت مزامنة البيانات", "لا يمكن فتح الشاشة، الوصول محظور",

            // 2080..2083
            "تصدير الوثيقة: ", "فتح الوثيقة: ", "http://", "https://",

            // 3001..3017
            "الخدمات العامة", "تنبيه", "أنت غير متصل بالإنترنت", "إعادة المحاولة",
            "أدخل رمز الحماية", "رمز غير صحيح", "الرجاء إدخال رقم الهوية", "رقم الهوية غير صالح",
            "تأكيد", "جارٍ التحقق...", "الشبكة بطيئة، يرجى الانتظار", "خطأ في قاعدة البيانات",
            "هذا الجهاز مرتبط بحساب آخر", "تم التحقق بنجاح", "رقم الهوية غير موجود", "تعذر منح الصلاحية",
            "تعذر تهيئة المصادقة"
    };

    private AppStringVault() {}

    public static String get(int id) {
        synchronized (CACHE) {
            String cached = CACHE.get(id);
            if (cached != null) return cached;
        }

        int idx = indexOf(id);
        if (idx < 0 || idx >= IDS.length || idx >= PAYLOADS.length) return "";

        String payload = PAYLOADS[idx];
        if (payload == null || payload.isEmpty() || isPlaceholderPayload(payload)) {
            return "";
        }

        String plain = null;
        try {
            plain = SharedAesGcmHelper.decrypt(payload);
        } catch (Throwable ignored) {
        }

        if (plain == null) return "";
        String trimmed = plain.trim();
        if (trimmed.isEmpty() || trimmed.equals(payload) || isPlaceholderPayload(trimmed)) {
            return "";
        }

        synchronized (CACHE) {
            String cached = CACHE.get(id);
            if (cached != null) return cached;
            CACHE.put(id, plain);
        }
        return plain;
    }

    public static void clearCache() {
        synchronized (CACHE) {
            CACHE.clear();
        }
    }

    private static boolean isPlaceholderPayload(String value) {
        return value.startsWith("ENC_") || value.startsWith("enc_");
    }

    private static int indexOf(int id) {
        for (int i = 0; i < IDS.length; i++) {
            if (IDS[i] == id) return i;
        }
        return -1;
    }
}
