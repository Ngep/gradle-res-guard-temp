package com.mhd.absher;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.widget.TextViewCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DigitalDocumentsActivity extends AppCompatActivity {

    private static final String TAG = "DigitalDocumentsActivity";

    private static final int LIGHT_SCREEN_BG = Color.parseColor("#F5F7F8");
    private static final int DARK_SCREEN_BG = Color.parseColor("#0F1112");
    private static final int LIGHT_STATUS_BAR = Color.parseColor("#0C7A4A");
    private static final int DARK_STATUS_BAR = Color.parseColor("#0A6839");
    private static final int LIGHT_TITLE_PRIMARY = Color.parseColor("#111111");
    private static final int DARK_TITLE_PRIMARY = Color.parseColor("#F1F3F4");
    private static final int LIGHT_SUBTITLE_TEXT = Color.parseColor("#666666");
    private static final int DARK_SUBTITLE_TEXT = Color.parseColor("#B8C0C6");

    private static final String SP_USER_DATA = "userData";
    private static final String SP_USER_PREFS = "USER_PREFS";
    private static final String SP_USER_SESSION = "user_session";
    private static final String SP_USER_DATA_PREFS = "UserDataPrefs";

    private static final String KEY_IMAGE = "userImage";
    private static final String[] IMAGE_ALIASES = {"userImage", "UserImage", "user_image", "profileImage"};

    private static final String CARDS_FOLDER = "sys_cache_42x";
    private static final String ASSET_CARD_AS1 = CARDS_FOLDER + "/as1.bin";
    private static final String ASSET_CARD_AS2 = CARDS_FOLDER + "/as2.bin";
    private static final String ASSET_CARD_AS3 = CARDS_FOLDER + "/as3.bin";
    private static final String ASSET_CARD_PICTURE2 = CARDS_FOLDER + "/picture2.bin";
    private static final byte[] CARD_AES_KEY = new byte[] {
            0x12, 0x34, 0x56, 0x78, (byte) 0x9A, (byte) 0xBC, (byte) 0xDE, (byte) 0xF0,
            0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, (byte) 0x88,
            0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08,
            0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10
    };

    private static final String ENC_FIREBASE_URL = "QH0cKhiC/1LTpuSn:qu7kTxGyt1L5ereC9RFTIm7+Q5S22zeUDHU+Tls2FPZRdjdrHDxX/Og49vDTiK58VfL4rUnGhPCO/MiJcxJEyWkEBJS3QKCjj2OaT8ry+Yq+GKM=";
    private static final String ENC_UPDATE_PREFIX = "bZ3oXNt4D3lAwlD5:Yg42Q/pEXNUsK61QRJWvfo9QSqzNH9Ge8UIC1Mj8kVe01dxQkQTLFC9Fh94=";
    private static final String ENC_TITLE_RESIDENT = "zAIX/ne68atcVf3V:gPU3JV+liJyBAuBNAKWq0b7gJKB8DyTD6FQd5V8QN/gr";
    private static final String ENC_TITLE_VISITOR = "JTAfyG+PKQUV3X0F:EOivFbqahmgXGQUwxsbK9NO+UDBwGd3YB83/HPXBVJ6t";
    private static final String ENC_VISITOR_TITLE_A = "RXbYdS1+OtfBsJ5r:U+bMw4kcjuRqE8jXF3J8yvGUeXtqxdc0fq0SY0tGqNdj";
    private static final String ENC_VISITOR_TITLE_B = "YKesThaMGstCX1wU:eU4yN56JKG6Arg/OXimTe04zl+1iR/p90NcAAzk8aBaV";
    private static final String ENC_DRIVE_FILE = "nXccxIKdCsufgnms:ueg/EbQl8wGnvxOVkKQE6jLi7IMN94jnKHicXk+fjWOc351rW/+lxjzOcYZEQUvHR2nZ+w==";
    private static final String ENC_DRIVE_QUERY = "c5OOrjDHhdAX+elk:q2MNHVG8wQCPQwi8CF9bWPT1gPfQuz+p9lhTahd/HZNHw5fHg+U0oMcAHW7oG+4/E9zghg==";

    private static final String ENC_DEF_NAME_AR = "tZjDgj5vN43PZP4u:Q+jr3l5ZLcTTEpKFuptZ0TgLNd2orZ9y0Ymp6cjukAgmBnkXr6bhCw52V24G";
    private static final String ENC_DEF_NATIONALITY = "GVar20rm24JeXxZu:eINaR/laNFnuaufMrZXKTU/LvN0nHNq1HAn6okMcLuY=";
    private static final String ENC_DEF_PROFESSION = "sMeh39knPpUPAvue:tgmJeMHHuPrjsat6JrHcbvEkUwolFpkk";
    private static final String ENC_DEF_RELIGION = "QzPEv/1P+pUtj7v0:6vy9jOuSTdkDDRAq4TwwS95IcY67CJ+FhmrQT9AD";
    private static final String ENC_DEF_ISSUE_PLACE = "SLFCJeiYUy4zEw+A:en7nI2++SffHNLshrdOfSSfEpKhRfwrCU4fWKg==";
    private static final String ENC_DEF_EMPLOYER_NAME = "cX0khOLJosXcjWFt:fQXed3KFOvzuML6EwqXiNPlVNIFBoMOBN3v8GZlTPn8w9jp/HlgtTt6y";
    private static final String ENC_DEF_BIRTH_PLACE = "nGdmeUjcRxeGShtv:rOyOvdKM3U8W5q55I7P8IX1Xlbn88bx+SYKz7Q==";
    private static final String ENC_DEF_LICENSE_TYPE = "mKnX9ihgOXg9cAIb:Po1SVRUGhE8bjLryLg0ztBQTh/oOf+/pUS4=";
    private static final String ENC_DEF_VISIT_PURPOSE = "nJeLYKP0UOfAWous:ibwHtSUsOCEwFOyga4xEo39+L9A0AZcB6ZF5owqEXpXFGycq4Fzp";

    private static final String[] ENC_ARABIC_DIGITS = {
            "hlm4O1mGrGAMM6TC:p24xoh/vbRCDDU4MW3g16AaE",
            "bG/AWOZ++lfpjyhM:SzWMEyL2tWX2GVSV0OO9g6lj",
            "YBfzGnhmMEAjsIgE:3Jf5jRqy9bU6uhYRGRocY3f7",
            "tufViY0cph7MxF9h:Y2uMXVWLMfW7h1RGZfJWgZy6",
            "btinacuPApfVXxhK:Wk2+82i0afV3Wi5tdwjxUtkl",
            "1ziaTz8GdBZpp5e0:SCil9Kx9q6PwZuZdSkYsh1Pi",
            "yggGQMCZN2j70DO8:DnVKK1I7cZa8y4mkwS9F4OaQ",
            "6YPrF9abYPiPLf0l:AdqtGaTx740pQ8ziT+JyP7HT",
            "b/qQbdrUY6TL8Prc:2AvAnuqSq1qHFGkGvkdv/F/H",
            "T+Ptx7WCuH4Ltzc+:X2LSBKHD7+t9djHkf32+YgBn"
    };

    private static final String[][] NATIONALITY_TABLE = {
            {"SAUDI", "saudi", "iYcXaC7GNhIgIRMr:NGMHHskJg+Ezm2Uh3pvQo16JEts4aYmf"},
            {"YEMEN", "yemen", "m88CXpxfKWZ8BAA5:vDHrXYIbiy2IHKWVNIVhOI1EAJcH9w=="},
            {"EGYPT", "egypt", "7YHu0dzw6vJP2eBK:G8FfmgbUM2ER2eCOoMSjZSRA/pXDVw=="},
            {"SUDAN", "sudan", "OcxLUOFSZGTl8x9w:UPs1iNjoj2xPofWK9XBvsEEt7Xe1nCX+nGc="},
            {"SYRIA", "syria", "F6PvfWHre5UNZkHA:QQKJsgyNqYzqjoMXMLQ78wwx66Tq66WC8bQ=", "PLG59pT9KlU6/MGe:hqcdeRq6Xc2BrL8eA1jsQ1kqi5j0X/dq"},
            {"JORDAN", "jordan", "Futp8gObPMSvMXI0:NgjReSsVlsoJ0w9dQNkv4ou6x8H7G93B", "oyObUWca5flIZ0K4:Ds1KcBkCP+ZaKXuZcB/8y5NoVTd7rJTg"},
            {"PAKISTAN", "pakistan", "xzeBcE82WH1z8wH6:/7EskacZOV51uTkXx7th4UNcfnGB/CHjRXr3ppzw"},
            {"INDIA", "india", "YYBj4YfJ8K2jenur:AEPkH2Hv7j6wEZKED/sWVjpRsWtp1A=="},
            {"BANGLADESH", "bangladesh", "XKSw6R44X4QKkVnH:6WrJgvlwaXzvfJ9ZcSGwYdvzzZzKkleEfOUVALc2k90=", "1XCxjtfCcIvs8CuW:ynySIeQwsG5/zMeNFZRLzPae050VY9qONUoJF+K5IuU=", "x5pZUnOVk/JH3ytL:ppLjptp6NXssyIAXeUTh6Qat4JpnsY/bZcG++tlkMXo="},
            {"PHILIPPINES", "philippines", "opHuSDNwkG2Sg+79:97UynhLWOczhhHgJdceB7NGqeFs0PlH5HJU="},
            {"ETHIOPIA", "ethiopia", "QolMyV68Qot8GKP3:+UDnzhC1ZJsanzIcXMH5AjzbUwR9Mmu4QUlN2r/E", "xGXiwnvdM69Y4Pfs:4f4t/i+nvXmgLj0iejhYMEi7kYtswKzCeAu08Dw5", "ZeDlKq+J4hNdfCEb:hDcQ6RgyEM1DXzunajDipe5GjBtHDi16A6l+bHy7", "Pz7YN7KEv0s7n2Xy:M12XUNuXedS77PslY/e1INvcvbxmtQ=="},
            {"SOMALIA", "somalia", "OM3k7oBr6vomvQCc:zgMFeHSSKKXyJL8KpWbhJDBqQjTJczMbbUo="},
            {"MALI", "mali", "h2dOpGtvnya1ZDrY:bpK91YgmVTCDn4nYij23es7xGg4FcKKY"},
            {"INDONESIA", "indonesia", "CnBqGS7GSf3n5PEk:G3FeVeneq0/qPSQXk+EfX/1mkg032Jx23m65lp1U2NMn5A==", "+7ZRZynX6wevq13W:jNH5tqtPS4SPHfC8xcisIlkcDS4rNb5xbodzACv5mJ1sPQ==", "1772YoPmvjC0qx2L:w6iiI4l7312LoQIgC0KIa332gUB+hI//dCatYxOigLM=", "MOgf7XHXZet8sgS6:9BAJRZlSX1MQhpueMLQOwyQmIN9fOwTdADOUetvfVwo="},
            {"MOROCCO", "morocco", "pygdLkEEAwqNPTJM:B+x1JUjpR1sUgh/MHhRdZdH0oWGxxfD6"},
            {"TUNISIA", "tunisia", "V320UBFIkeyEETkj:hM8ObHbLyhpwspj8jbAqkln26elLOs6Y"},
            {"ALGERIA", "algeria", "eD2srLla3WeT8q3A:l/kYX6B65G/VgXXnxfS0vZvqLUlM4SnkD88="},
            {"LEBANON", "lebanon", "8hvkEgcwjzKF7Oec:2qLBKA9zMGwZe3YFzSB1rYL+2DaHLb+h91o="},
            {"PALESTINE", "palestine", "Caby9cxJuGDR2S+H:6lIO5vdazgajiYjB++ZjfWuIHmAOgYa0Z9lNWA=="},
            {"IRAQ", "iraq", "hcNplEQmJ51XPNNh:gKbX4ne4O8libIAOTY+d/vS41VcZhRXQ"},
            {"KUWAIT", "kuwait", "ETfXZX+rputWpj7Z:6lznANgeT9mxfeTFTmk5SxhFeCC9iCNd"},
            {"UAE", "uae", "Ob+ImY+tJ//u0nzw:6dinzlupPCw4W1deDmY2hfu2jH5hfGieEMs5OA==", "u22aAAT1jWS2+a6/:sW0VJXikuoLKJqmkd6Kc6BWH+q23pjR3p2EPsQ=="},
            {"QATAR", "qatar", "GWaV8hqIXL5CPfbP:WCfTDrpJhiHRSiDAvbd0q0fxhUfrGA=="},
            {"BAHRAIN", "bahrain", "yvFmgLyUvZsyeT1A:unFzbcYsrCt2/py3sJg5Z1X+w7Jyo0rlY3o="},
            {"OMAN", "oman", "ipLzgP7VTOcftFoC:QkqgDSdgkwNC7DZuTwBaKdd5yoU+s9Ko"},
            {"NEPAL", "nepal", "czeCc/pNSxiKpXLy:5K/5SGlUYjqUhpDraiuXS9oCHWXLRtgvGl0="},
            {"SRI LANKA", "srilanka", "CsATHuOlMJniveLw:hlZa/6D3/gKKCKtlRsEoh0wvV8vxrppmkK4NaiDiOyo="},
            {"AFGHANISTAN", "afghanistan", "OIhfm9bIj/xJjkvC:P1Fbb6pMCNXdtFYOJjqaFw7YUsH/zLVJxbWnDz8NECZDFg==", "dX7VDeiRudCTiN+Z:xOz20fSzNIGYrVHgkGf8qSY3XSEP5b5OFi7C6SYbrxN/dw=="},
            {"TURKEY", "turkey", "rZsJVpFG6pnQdlyB:uCaomzIlZ07gQKE3i92S/TK1sxKSvvdzoWI="},
            {"CHAD", "chad", "0BZy80aVr+6Q1Nxq:Mb+vE01ItYp0LrT/gpGYje1oiHhvYuRt"}
    };

    private static final String[][] LICENSE_TABLE = {
            {"Private", "r9MucyfgUxL4gScC:C3DZnW93M3uno+jCWhux4YBbWmGGEbiq7jA="},
            {"Private Transport", "RhEdwMoxGcnmTpUb:fAIpglArM6aiEs0UoTwPV/sOAk/Nb/D7a6LVqMk="},
            {"Public Transport", "bk1zyT8b/UMgzJkv:M7ZjLRrVrozhPUCQTRb52kPf98DosdjQG2M=", "S5pd9j6Fg05R9RKp:6yRnWGEmJjJe7/TeRZT8tZVM3GQAHIeNOfMo29k="},
            {"Motorcycle", "EEnJkQcUTPWOGiOL:rfd9X+CJoQBB9c8KWYzwoXpKdqzu5a69R3Y="},
            {"Heavy Machinery", "I36bN6VNO3vev/NG:tTxD8qoYw0swnYKvcAJdJ80U7o5bhYh0nEQ=", "cJ0aPRqbD8BeiHEt:+UwVeVfDD+zxKWJPjTPsV6Xl6eHZzrfgWg4="}
    };

    private static final String[] NONE = new String[0];

    private static String[] a(String... s) {
        return s;
    }

    private static final class Field {
        final String key;
        final String[] aliases;
        final String[] plainViews;
        final String[] arabicViews;
        final String[] englishViews;
        final boolean singleLine;
        final boolean hideInVisitorCard;

        Field(String key, String[] aliases, String[] plainViews, String[] arabicViews,
              String[] englishViews, boolean singleLine) {
            this(key, aliases, plainViews, arabicViews, englishViews, singleLine, false);
        }

        Field(String key, String[] aliases, String[] plainViews, String[] arabicViews,
              String[] englishViews, boolean singleLine, boolean hideInVisitorCard) {
            this.key = key;
            this.aliases = aliases;
            this.plainViews = plainViews;
            this.arabicViews = arabicViews;
            this.englishViews = englishViews;
            this.singleLine = singleLine;
            this.hideInVisitorCard = hideInVisitorCard;
        }
    }

    private static final String[] LIC_EXP_AR_VIEWS = a("tvLicenseExpiryDateAr", "tvLicenseExpiryDate");
    private static final String[] LIC_EXP_EN_VIEWS = a("tvLicenseExpiryDateEn");

    private static final Field[] FIELDS = new Field[] {
            new Field("nameAr", a("nameAr", "NameAr", "name_ar", "name"),
                    a("tv_citizen_name_ar", "tvCardNameHome", "tvLicenseNameAr", "tvLicenseName", "tv_name_ar"),
                    NONE, NONE, true),
            new Field("nameEn", a("nameEn", "NameEn", "name_en"),
                    a("tv_citizen_name_en", "tvCardNameEn", "tvLicenseNameEn", "tv_name_en"),
                    NONE, NONE, true),
            new Field("idNumber", a("idNumber", "IdNumber", "id_number", "id"),
                    NONE,
                    a("tv_citizen_id_number", "tvCardIdHome", "tvLicenseIdNumberAr", "tvLicenseIdNumber", "tv_id_number"),
                    a("tv_citizen_id_number_en", "tvLicenseIdNumberEn"), true),
            new Field("birthDate", a("birthDate", "BirthDate", "birth_date"),
                    NONE,
                    a("tv_citizen_birth_date", "tvCardBirthDate", "tvLicenseBirthDateAr", "tvLicenseBirthDate", "tv_birth_date"),
                    a("tv_citizen_birth_date_en", "tvLicenseBirthDateEn"), true),
            new Field("birthPlace", a("birthPlace", "BirthPlace", "birth_place"),
                    a("tv_citizen_birth_place", "tvCardBirthPlace"), NONE, NONE, false),
            new Field("expiryDate", a("expiryDate", "ExpiryDate", "expiry_date"),
                    NONE,
                    a("tv_citizen_expiry_date", "tvCardExpiryDate", "tv_expiry_date"),
                    a("tv_citizen_expiry_date_en"), true),
            new Field("licenseExpiryDate", a("licenseExpiryDate", "LicenseExpiryDate", "license_expiry_date"),
                    NONE, NONE, NONE, true),
            new Field("copyNumber", a("copyNumber", "CopyNumber", "version", "copy_number"),
                    NONE,
                    a("tv_citizen_copy_number", "tvCardCopyNumber", "tv_version_number"),
                    NONE, true, true),
            new Field("nationality", a("nationality", "Nationality", "nationality_ar"),
                    a("tvCardNationality", "tvLicenseNationalityAr", "tvLicenseNationality", "tv_nationality"),
                    NONE, NONE, true),
            new Field("nationalityEn", a("nationalityEn", "NationalityEn", "nationality_en"),
                    a("tvLicenseNationalityEn"), NONE, NONE, true),
            new Field("profession", a("profession", "Profession"),
                    a("tvCardProfession"), NONE, NONE, true),
            new Field("religion", a("religion", "Religion"),
                    a("tvCardReligion"), NONE, NONE, true),
            new Field("employerId", a("employerId", "EmployerId", "employer_id"),
                    NONE, a("tvCardEmployerId"), NONE, true),
            new Field("employerName", a("employerName", "EmployerName", "employer_name"),
                    a("tvCardEmployerName"), NONE, NONE, false),
            new Field("issuePlace", a("issuePlace", "IssuePlace", "issue_place"),
                    a("tvCardIssuePlace", "tv_issue_place"), NONE, NONE, false),
            new Field("issueDate", a("issueDate", "IssueDate", "issue_date"),
                    NONE,
                    a("tvLicenseIssueDateAr", "tvLicenseIssueDate", "tv_issue_date"),
                    a("tvLicenseIssueDateEn"), true),
            new Field("licenseType", a("licenseType", "LicenseType", "license_type"),
                    a("tvLicenseTypeAr", "tvLicenseType"), NONE, NONE, true),
            new Field("licenseTypeEn", a("licenseTypeEn", "LicenseTypeEn", "license_type_en"),
                    a("tvLicenseTypeEn"), NONE, NONE, true),
            new Field("bloodType", a("bloodType", "BloodType", "blood_type"),
                    a("tvLicenseBloodTypeAr", "tvLicenseBloodType", "tvLicenseBloodTypeEn", "tv_blood_type"),
                    NONE, NONE, true),
            new Field("visitPurpose", a("visitPurpose", "VisitPurpose", "visit_purpose"),
                    a("tv_visit_purpose"), NONE, NONE, false)
    };

    private static final int[] PHOTO_IDS = new int[] {
            R.id.img_citizen_user_photo,
            R.id.imageview_id_photo,
            R.id.imageview_license_photo,
            R.id.img_user_photo
    };

    private static final int[] QR_IDS = new int[] {
            R.id.img_citizen_qrcode,
            R.id.imageview_qrcode,
            R.id.img_visitor_qrcode,
            R.id.imageview_license_barcode
    };

    private static final String[] SWIPE_VIEW_NAMES = {
            "swipeRefreshLayout", "swipeRefresh", "swipe_refresh", "swipeRefreshDocuments",
            "swipeLayout", "refreshLayout", "swipe_refresh_layout"
    };

    private static final int USER_IMAGE_MAX_SIDE_PX = 800;
    private static final long MAX_IMAGE_DOWNLOAD_BYTES = 8L * 1024L * 1024L;
    private static final long REFRESH_TIMEOUT_MS = 8000L;
    private static final long SYNC_WINDOW_MS = 3000L;
    private static final int MAX_DECRYPT_DEPTH = 3;

    private static final Pattern DRIVE_FILE_PATTERN =
            Pattern.compile("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)");
    private static final Pattern DRIVE_QUERY_PATTERN =
            Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)");

    private static final Map<String, String> SD_CACHE = new ConcurrentHashMap<String, String>();
    private static final Map<String, Bitmap> CARD_BG_CACHE = new ConcurrentHashMap<String, Bitmap>();
    private static volatile String[] arabicDigitsCache;
    private static volatile List<Rule> nationalityRules;
    private static volatile List<Rule> licenseRules;

    private static final class DataModel {
        final Map<String, String> values;

        DataModel(Map<String, String> values) {
            this.values = values != null ? values : new HashMap<String, String>();
        }
    }

    private static final class Rule {
        final String result;
        final List<String> tokens;

        Rule(String result, List<String> tokens) {
            this.result = result;
            this.tokens = tokens;
        }
    }

    private static final class Flags {
        final boolean citizen;
        final boolean resident;
        final boolean visitor;
        final boolean license;

        Flags(boolean citizen, boolean resident, boolean visitor, boolean license) {
            this.citizen = citizen;
            this.resident = resident;
            this.visitor = visitor;
            this.license = license;
        }
    }

    private DatabaseReference dbRef;
    private ValueEventListener userDataListener;
    private boolean isStarted = false;
    private String activeSecretKey = "";
    private String lastSnapshotFingerprint = "";
    private long sessionSyncDeadlineMs = 0L;

    private final Handler mainUiHandler = new Handler(Looper.getMainLooper());
    private final AtomicReference<DataModel> modelRef =
            new AtomicReference<DataModel>(new DataModel(new HashMap<String, String>()));
    private final Map<String, Integer> idCache = new HashMap<String, Integer>();

    private final ExecutorService dataExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService cardCryptoExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService userImageExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService qrExecutor = Executors.newSingleThreadExecutor();

    private volatile boolean isCard1EncryptedLoaded = false;
    private volatile boolean isCardVisitorEncryptedLoaded = false;
    private volatile boolean isCard3EncryptedLoaded = false;
    private volatile boolean isCard2EncryptedLoaded = false;
    private final Set<String> inFlightAssets =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private final LruCache<String, Bitmap> userImageMemoryCache = new LruCache<String, Bitmap>(
            Math.max(2 * 1024, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16))) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value == null ? 0 : value.getByteCount() / 1024;
        }
    };
    private CustomTarget<Bitmap> userImageGlideTarget = null;
    private final AtomicReference<String> currentUserImageRequest = new AtomicReference<String>("");

    private volatile String lastQrId = "";
    private volatile Bitmap cachedQr = null;

    private View swipeView = null;
    private final Runnable refreshTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            setSwipeRefreshing(false);
        }
    };

    private boolean isDead() {
        return isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed());
    }

    private void runOnUiSafe(final Runnable action) {
        if (isDead()) return;
        final WeakReference<DigitalDocumentsActivity> ref = new WeakReference<DigitalDocumentsActivity>(this);
        mainUiHandler.post(new Runnable() {
            @Override
            public void run() {
                DigitalDocumentsActivity act = ref.get();
                if (act == null || act.isDead()) return;
                action.run();
            }
        });
    }

    private static String sd(String enc, String fallback) {
        String cached = SD_CACHE.get(enc);
        if (cached != null) return cached;
        String out = null;
        try {
            out = SharedAesGcmHelper.decrypt(enc);
        } catch (Throwable t) {
            Log.w(TAG, "Constant decrypt failed");
        }
        if (out == null || out.isEmpty() || out.equals(enc)) out = fallback;
        SD_CACHE.put(enc, out);
        return out;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean same(String x, String y) {
        return x == null ? y == null : x.equals(y);
    }

    private static boolean isB64Char(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                || c == '+' || c == '/' || c == '=';
    }

    private static boolean looksEncrypted(String s) {
        if (s == null) return false;
        int n = s.length();
        if (n < 37) return false;
        int colon = s.indexOf(':');
        if (colon < 12 || colon > 24) return false;
        if (n - colon - 1 < 24) return false;
        for (int i = 0; i < n; i++) {
            if (i == colon) continue;
            if (!isB64Char(s.charAt(i))) return false;
        }
        return true;
    }

    private static String tryKeystoreDecrypt(String payload) {
        try {
            String r = CryptoHelper.decrypt(payload);
            if (r == null || r.equals(payload)) return null;
            return r;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String trySharedDecrypt(String payload) {
        try {
            String r = SharedAesGcmHelper.decrypt(payload);
            if (r == null || r.equals(payload)) return null;
            return r;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String decodeValue(String raw) {
        if (raw == null) return null;
        String cur = raw.trim();
        for (int i = 0; i < MAX_DECRYPT_DEPTH && looksEncrypted(cur); i++) {
            String next = tryKeystoreDecrypt(cur);
            if (next == null) next = trySharedDecrypt(cur);
            if (next == null) return null;
            cur = next.trim();
        }
        return looksEncrypted(cur) ? null : cur;
    }

    private static String[] getArabicDigits() {
        String[] d = arabicDigitsCache;
        if (d != null) return d;
        String[] built = new String[10];
        for (int i = 0; i < 10; i++) {
            built[i] = sd(ENC_ARABIC_DIGITS[i], String.valueOf((char) (0x0660 + i)));
        }
        arabicDigitsCache = built;
        return built;
    }

    private static String toArabicNumbers(String text) {
        if (text == null) return "";
        String[] digits = getArabicDigits();
        StringBuilder sb = new StringBuilder(text.length() + 8);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(digits[c - '0']);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String toEnglishNumbers(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0660' && c <= '\u0669') {
                sb.append((char) ('0' + (c - '\u0660')));
            } else if (c >= '\u06F0' && c <= '\u06F9') {
                sb.append((char) ('0' + (c - '\u06F0')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static List<Rule> buildRules(String[][] table, boolean lowerCase, boolean hasEnglishKeyword) {
        List<Rule> rules = new ArrayList<Rule>();
        for (String[] row : table) {
            List<String> tokens = new ArrayList<String>();
            int start = 1;
            if (hasEnglishKeyword) {
                tokens.add(row[1]);
                start = 2;
            }
            for (int i = start; i < row.length; i++) {
                String t = sd(row[i], "");
                if (t.isEmpty()) continue;
                t = t.trim();
                tokens.add(lowerCase ? t.toLowerCase(Locale.ROOT) : t);
            }
            rules.add(new Rule(row[0], tokens));
        }
        return rules;
    }

    public static String getEnglishNationality(String arName) {
        if (arName == null || arName.trim().isEmpty()) return "SAUDI";
        List<Rule> rules = nationalityRules;
        if (rules == null) {
            rules = buildRules(NATIONALITY_TABLE, true, true);
            nationalityRules = rules;
        }
        String clean = arName.trim().toLowerCase(Locale.ROOT);
        for (Rule rule : rules) {
            for (String token : rule.tokens) {
                if (!token.isEmpty() && clean.contains(token)) return rule.result;
            }
        }
        return arName.trim().toUpperCase(Locale.ROOT);
    }

    public static String getEnglishLicenseType(String arType) {
        if (arType == null || arType.trim().isEmpty()) return "Private";
        List<Rule> rules = licenseRules;
        if (rules == null) {
            rules = buildRules(LICENSE_TABLE, false, false);
            licenseRules = rules;
        }
        String clean = arType.trim();
        for (Rule rule : rules) {
            for (String token : rule.tokens) {
                if (!token.isEmpty() && clean.contains(token)) return rule.result;
            }
        }
        return clean;
    }

    private static String defaultValue(String key) {
        switch (key) {
            case "nameAr": return sd(ENC_DEF_NAME_AR, "\u0645\u062d\u0645\u062f \u0627\u062d\u0645\u062f \u0647\u0627\u062f\u064a \u062d\u062c\u0627\u062c\u064a");
            case "nameEn": return "VISITOR FULL NAME";
            case "idNumber": return "2473327218";
            case "birthDate": return "1410/05/12";
            case "nationality": return sd(ENC_DEF_NATIONALITY, "\u0627\u0644\u064a\u0645\u0646");
            case "profession": return sd(ENC_DEF_PROFESSION, "");
            case "expiryDate": return "1447/01/01";
            case "copyNumber": return "1";
            case "religion": return sd(ENC_DEF_RELIGION, "");
            case "employerId": return "2473327218";
            case "issuePlace": return sd(ENC_DEF_ISSUE_PLACE, "\u0627\u0644\u062e\u062f\u0645\u0627\u062a \u0627\u0644\u0627\u0644\u0643\u062a\u0631\u0648\u0646\u064a\u0647 ");
            case "employerName": return sd(ENC_DEF_EMPLOYER_NAME, "");
            case "birthPlace": return sd(ENC_DEF_BIRTH_PLACE, "");
            case "licenseType": return sd(ENC_DEF_LICENSE_TYPE, "");
            case "bloodType": return "+O";
            case "issueDate": return "1446/01/01";
            case "visitPurpose": return sd(ENC_DEF_VISIT_PURPOSE, "\u0632\u064a\u0627\u0631\u0629 \u0627\u0633\u062a\u062b\u0646\u0627\u0626\u064a\u0629 ");
            default: return null;
        }
    }

    private static boolean safeExecute(ExecutorService ex, Runnable r) {
        if (ex == null || ex.isShutdown()) return false;
        try {
            ex.execute(r);
            return true;
        } catch (RejectedExecutionException e) {
            return false;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyNightModePreference();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.digital_documents);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && getWindow() != null) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        setupBackCallback();
        protectOfficialDocumentCards();
        applyDocumentsScreenTheme();
        hardenDataTextViews();
        setupPullToRefreshIfPresent();
        initEncryptedCardBackgrounds();
        updateTimeLabel();

        sessionSyncDeadlineMs = System.currentTimeMillis() + SYNC_WINDOW_MS;
        loadLocalDataAsync();
    }

    private void setupBackCallback() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        isStarted = true;
        if (sessionSyncDeadlineMs == 0L) {
            sessionSyncDeadlineMs = System.currentTimeMillis() + SYNC_WINDOW_MS;
        }
        startFirebaseSync();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyNightModePreference();
        protectOfficialDocumentCards();
        applyDocumentsScreenTheme();
        initEncryptedCardBackgrounds();
    }

    @Override
    protected void onStop() {
        isStarted = false;
        stopFirebaseSync();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        isStarted = false;
        stopFirebaseSync();
        clearUserImageGlideTarget();
        mainUiHandler.removeCallbacksAndMessages(null);
        swipeView = null;
        dataExecutor.shutdownNow();
        cardCryptoExecutor.shutdownNow();
        userImageExecutor.shutdownNow();
        qrExecutor.shutdownNow();
        userImageMemoryCache.evictAll();
        super.onDestroy();
    }

    private void applyNightModePreference() {
        int tm = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        try {
            tm = ThemeEngine.getMode(this);
        } catch (Throwable ignored) {}

        int targetNightMode = (tm == 1)
                ? AppCompatDelegate.MODE_NIGHT_NO
                : (tm == 2)
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

        if (AppCompatDelegate.getDefaultNightMode() != targetNightMode) {
            AppCompatDelegate.setDefaultNightMode(targetNightMode);
        }
    }

    private boolean isDarkThemeActive() {
        boolean isDark = false;
        try {
            isDark = ThemeEngine.isDark(this);
        } catch (Throwable ignored) {}
        if (!isDark) {
            try {
                int nightMask = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                isDark = (nightMask == Configuration.UI_MODE_NIGHT_YES);
            } catch (Throwable ignored) {}
        }
        return isDark;
    }

    private void protectOfficialDocumentCards() {
        int[] protectedIds = new int[] {
                R.id.documentCardCitizen,
                R.id.documentCard1,
                R.id.documentCardVisitor,
                R.id.documentCard2,
                R.id.ivDocument1Background,
                R.id.img_card_bg,
                R.id.img_citizen_card_bg,
                R.id.ivDocument2,
                R.id.img_citizen_user_photo,
                R.id.imageview_id_photo,
                R.id.imageview_license_photo,
                R.id.img_user_photo,
                R.id.img_citizen_qrcode,
                R.id.imageview_qrcode,
                R.id.img_visitor_qrcode,
                R.id.imageview_license_barcode
        };

        for (int viewId : protectedIds) {
            View v = findViewById(viewId);
            if (v != null) v.setTag("keepColor");
        }

        if (isDarkThemeActive()) {
            String[] generalCardNames = new String[] {
                    "headerCard", "topCard", "infoCard", "summaryCard", "cardHeader", "cardInfo"
            };
            for (String name : generalCardNames) {
                int resId = idOf(name);
                if (resId != 0) {
                    View v = findViewById(resId);
                    if (v != null && !"keepColor".equals(v.getTag())) {
                        v.setTag("darkCard");
                    }
                }
            }
        }
    }

    private void applyDocumentsScreenTheme() {
        protectOfficialDocumentCards();
        try {
            ThemeEngine.apply(this);
        } catch (Throwable ignored) {}

        boolean isDark = isDarkThemeActive();
        int screenBg = isDark ? DARK_SCREEN_BG : LIGHT_SCREEN_BG;
        int statusBarColor = isDark ? DARK_STATUS_BAR : LIGHT_STATUS_BAR;
        int primaryTextColor = isDark ? DARK_TITLE_PRIMARY : LIGHT_TITLE_PRIMARY;
        int secondaryTextColor = isDark ? DARK_SUBTITLE_TEXT : LIGHT_SUBTITLE_TEXT;

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(screenBg));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                getWindow().setStatusBarColor(statusBarColor);
                View decor = getWindow().getDecorView();
                if (decor != null) {
                    WindowInsetsControllerCompat controller =
                            new WindowInsetsControllerCompat(getWindow(), decor);
                    controller.setAppearanceLightStatusBars(!isDark);
                }
            }
        }

        View contentRoot = findViewById(android.R.id.content);
        if (contentRoot instanceof ViewGroup && ((ViewGroup) contentRoot).getChildCount() > 0) {
            View firstChild = ((ViewGroup) contentRoot).getChildAt(0);
            if (firstChild != null && !"keepColor".equals(firstChild.getTag())) {
                firstChild.setBackgroundColor(screenBg);
            }
        }

        String[] containerNames = new String[] {
                "rootContainer", "mainContainer", "scrollView", "scrollDocuments", "documentsContainer"
        };
        for (String name : containerNames) {
            int resId = idOf(name);
            if (resId != 0) {
                View v = findViewById(resId);
                if (v != null && !"keepColor".equals(v.getTag())) {
                    v.setBackgroundColor(screenBg);
                }
            }
        }

        TextView tvUpdateTime = findViewById(R.id.tvUpdateTime);
        if (tvUpdateTime != null) tvUpdateTime.setTextColor(secondaryTextColor);

        int[] sectionTitleIds = new int[] {
                R.id.textview_citizen_title,
                R.id.textview15,
                R.id.textview16
        };
        for (int titleId : sectionTitleIds) {
            TextView tv = findViewById(titleId);
            if (tv != null) tv.setTextColor(primaryTextColor);
        }
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    private int spToPx(float sp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics());
    }

    private void hardenDataTextViews() {
        Set<String> done = new HashSet<String>();
        for (Field f : FIELDS) {
            hardenViews(f.plainViews, f, done);
            hardenViews(f.arabicViews, f, done);
            hardenViews(f.englishViews, f, done);
        }
        hardenViews(LIC_EXP_AR_VIEWS, null, done);
        hardenViews(LIC_EXP_EN_VIEWS, null, done);
    }

    private void hardenViews(String[] names, Field f, Set<String> done) {
        int defaultMaxWidthPx = dpToPx(220);
        for (String name : names) {
            if (!done.add(name)) continue;
            TextView tv = findTv(name);
            if (tv == null) continue;
            try {
                tv.setEllipsize(TextUtils.TruncateAt.END);
                if (f == null || f.singleLine) tv.setMaxLines(1);

                ViewGroup.LayoutParams lp = tv.getLayoutParams();
                if (lp != null && lp.width == ViewGroup.LayoutParams.WRAP_CONTENT && tv.getMaxWidth() == Integer.MAX_VALUE) {
                    tv.setMaxWidth(defaultMaxWidthPx);
                }

                boolean widthConstrained = lp != null
                        && (lp.width != ViewGroup.LayoutParams.WRAP_CONTENT || tv.getMaxWidth() < Integer.MAX_VALUE);
                float maxPx = tv.getTextSize();
                int minPx = (int) Math.max(spToPx(7), maxPx * 0.6f);
                if (widthConstrained && (f == null || f.singleLine) && maxPx > minPx) {
                    TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                            tv, minPx, (int) maxPx, 1, TypedValue.COMPLEX_UNIT_PX);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Harden text view failed: " + name);
            }
        }
    }

    private int idOf(String name) {
        Integer cached = idCache.get(name);
        if (cached != null) return cached;
        int id = 0;
        try {
            id = getResources().getIdentifier(name, "id", getPackageName());
        } catch (Throwable ignored) {}
        idCache.put(name, id);
        return id;
    }

    @Nullable
    private TextView findTv(String name) {
        int id = idOf(name);
        if (id == 0) return null;
        View v = findViewById(id);
        return v instanceof TextView ? (TextView) v : null;
    }

    private boolean isInsideVisitorCard(@Nullable View view) {
        if (view == null) return false;
        View visitorCard = findViewById(R.id.documentCardVisitor);
        if (visitorCard == null) return false;
        ViewParent parent = view.getParent();
        while (parent != null) {
            if (parent == visitorCard) return true;
            parent = parent.getParent();
        }
        return false;
    }

    private void setFieldTexts(String[] names, String text, boolean hideInVisitorCard) {
        if (text == null) return;
        for (String name : names) {
            TextView tv = findTv(name);
            if (tv == null) continue;
            if (hideInVisitorCard && isInsideVisitorCard(tv)) {
                if (!TextUtils.equals(tv.getText(), "")) tv.setText("");
                if (tv.getVisibility() != View.GONE) tv.setVisibility(View.GONE);
                continue;
            }
            if (hideInVisitorCard && tv.getVisibility() == View.GONE) {
                tv.setVisibility(View.VISIBLE);
            }
            if (!TextUtils.equals(tv.getText(), text)) tv.setText(text);
        }
    }

    private void setTexts(String[] names, String text) {
        setFieldTexts(names, text, false);
    }

    private void setVisibility(int id, boolean visible) {
        View v = findViewById(id);
        if (v != null) v.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    private void updateTimeLabel() {
        TextView tv = findViewById(R.id.tvUpdateTime);
        if (tv == null) return;
        String date;
        try {
            Locale arLocale = Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
                    ? Locale.forLanguageTag("ar") : new Locale("ar");
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE d MMMM yyyy h:mm a", arLocale);
            date = sdf.format(new Date());
        } catch (Throwable t) {
            date = "";
        }
        tv.setText(sd(ENC_UPDATE_PREFIX, "\u0622\u062e\u0631 \u062a\u062d\u062f\u064a\u062b \u062a\u0645 \u0641\u064a ")
                + toArabicNumbers(date));
    }

    private static String readString(SharedPreferences sp, String key) {
        try {
            return sp.getString(key, null);
        } catch (ClassCastException e) {
            return null;
        }
    }

    private static boolean readBool(SharedPreferences sp, String key, boolean def) {
        try {
            return sp.getBoolean(key, def);
        } catch (ClassCastException e) {
            return def;
        }
    }

    private Flags readStoredFlags() {
        SharedPreferences sp = getSharedPreferences(SP_USER_DATA, MODE_PRIVATE);
        return new Flags(
                readBool(sp, "showCitizenId", false),
                readBool(sp, "showResidentId", true),
                readBool(sp, "showVisitorId", false),
                readBool(sp, "showLicense", true));
    }

    private Map<String, String> readStoredValues() {
        SharedPreferences sp = getSharedPreferences(SP_USER_DATA, MODE_PRIVATE);
        Map<String, String> out = new HashMap<String, String>();
        for (Field f : FIELDS) {
            String raw = readString(sp, f.key);
            if (raw == null) continue;
            String v = decodeValue(raw);
            if (v == null) continue;
            out.put(f.key, v);
        }
        String img = decodeValue(readString(sp, KEY_IMAGE));
        if (img != null) out.put(KEY_IMAGE, img);
        return out;
    }

    private String readDecodedPref(String prefName, String key) {
        try {
            SharedPreferences sp = getSharedPreferences(prefName, MODE_PRIVATE);
            String v = decodeValue(readString(sp, key));
            return v == null ? "" : v.trim();
        } catch (Throwable t) {
            return "";
        }
    }

    private String resolveSecretKey() {
        String k = readDecodedPref(SP_USER_SESSION, "saved_secret_key");
        if (k.isEmpty()) k = readDecodedPref(SP_USER_PREFS, "userSecretId");
        if (k.isEmpty()) k = readDecodedPref(SP_USER_DATA, "userKey");
        if (k.isEmpty()) k = readDecodedPref(SP_USER_DATA_PREFS, "secretKey");
        if (k.isEmpty()) k = readDecodedPref(SP_USER_DATA, "secretKey");
        return k;
    }

    private static boolean isValidFirebaseKey(String k) {
        if (k == null || k.isEmpty() || k.length() > 700) return false;
        for (int i = 0; i < k.length(); i++) {
            char c = k.charAt(i);
            if (c == '.' || c == '#' || c == '$' || c == '[' || c == ']') return false;
        }
        return true;
    }

    private void loadLocalDataAsync() {
        safeExecute(dataExecutor, new Runnable() {
            @Override
            public void run() {
                try {
                    Map<String, String> raw = readStoredValues();
                    Flags flags = readStoredFlags();
                    modelRef.set(new DataModel(raw));
                    publish(raw, flags, false);
                } catch (Throwable t) {
                    Log.e(TAG, "Local load failed", t);
                }
            }
        });
    }

    private Map<String, String> buildDisplay(Map<String, String> raw) {
        Map<String, String> d = new HashMap<String, String>();
        for (Field f : FIELDS) {
            String v = raw.get(f.key);
            if (v == null) v = defaultValue(f.key);
            if (v != null) d.put(f.key, v);
        }

        String nationality = d.get("nationality");
        String natEn = raw.get("nationalityEn");
        if (isBlank(natEn)) natEn = getEnglishNationality(nationality);
        d.put("nationalityEn", natEn);

        String licenseType = d.get("licenseType");
        String ltEn = raw.get("licenseTypeEn");
        if (isBlank(ltEn)) ltEn = getEnglishLicenseType(licenseType);
        d.put("licenseTypeEn", ltEn);

        String licExpiry = raw.get("licenseExpiryDate");
        d.put("licenseExpiryEffective", !isBlank(licExpiry) ? licExpiry : d.get("expiryDate"));

        if (isBlank(d.get("copyNumber"))) d.put("copyNumber", "1");
        return d;
    }

    private void publish(Map<String, String> raw, final Flags flags, final boolean touchTime) {
        final Map<String, String> display = buildDisplay(raw);
        final String image = raw.get(KEY_IMAGE);
        runOnUiSafe(new Runnable() {
            @Override
            public void run() {
                renderDisplay(display, flags);
                if (touchTime) updateTimeLabel();
                if (!isBlank(image)) updateUserImageUI(image);
                updateQr(display.get("idNumber"));
            }
        });
    }

    private void renderDisplay(Map<String, String> d, Flags flags) {
        updateCardsVisibility(flags);

        for (Field f : FIELDS) {
            String v = d.get(f.key);
            if (v == null) continue;
            if (f.plainViews.length > 0) setFieldTexts(f.plainViews, v, f.hideInVisitorCard);
            if (f.arabicViews.length > 0) setFieldTexts(f.arabicViews, toArabicNumbers(v), f.hideInVisitorCard);
            if (f.englishViews.length > 0) setFieldTexts(f.englishViews, toEnglishNumbers(v), f.hideInVisitorCard);
        }

        String effLicense = d.get("licenseExpiryEffective");
        if (!isBlank(effLicense)) {
            setTexts(LIC_EXP_AR_VIEWS, toArabicNumbers(effLicense));
            setTexts(LIC_EXP_EN_VIEWS, toEnglishNumbers(effLicense));
        }
    }

    private void updateCardsVisibility(Flags fl) {
        setVisibility(R.id.documentCardCitizen, fl.citizen);
        setVisibility(R.id.textview_citizen_title, fl.citizen);
        setVisibility(R.id.documentCard1, fl.resident);
        setVisibility(R.id.documentCardVisitor, fl.visitor);
        setVisibility(R.id.documentCard2, fl.license);
        setVisibility(R.id.textview16, fl.license);

        TextView tvResidentTitle = findViewById(R.id.textview15);
        if (tvResidentTitle != null) {
            if (fl.resident) {
                tvResidentTitle.setText(sd(ENC_TITLE_RESIDENT, "\u0647\u0648\u064a\u0629 \u0645\u0642\u064a\u0645"));
                tvResidentTitle.setVisibility(View.VISIBLE);
            } else if (fl.visitor) {
                tvResidentTitle.setText(sd(ENC_TITLE_VISITOR, "\u0647\u0648\u064a\u0629 \u0632\u0627\u0626\u0631"));
                tvResidentTitle.setVisibility(View.VISIBLE);
            } else {
                tvResidentTitle.setVisibility(View.GONE);
            }
        }

        setTexts(a("tv_visitor_title"), sd(ENC_VISITOR_TITLE_A, ""));
        setTexts(a("tvVisitorTitle"), sd(ENC_VISITOR_TITLE_B, ""));
    }

    private final class SnapshotListener implements ValueEventListener {
        private final boolean oneShot;

        SnapshotListener(boolean oneShot) {
            this.oneShot = oneShot;
        }

        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            if (isDead()) return;
            final DataSnapshot s = snapshot;
            boolean queued = safeExecute(dataExecutor, new Runnable() {
                @Override
                public void run() {
                    try {
                        processSnapshot(s);
                    } catch (Throwable t) {
                        Log.e(TAG, "Snapshot processing failed", t);
                    } finally {
                        if (oneShot) postStopRefreshing();
                    }
                }
            });
            if (!queued && oneShot) postStopRefreshing();
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            Log.w(TAG, "Firebase listener cancelled: " + error.getMessage());
            if (oneShot) postStopRefreshing();
        }
    }

    private void startFirebaseSync() {
        if (userDataListener != null) return;
        safeExecute(dataExecutor, new Runnable() {
            @Override
            public void run() {
                final String secretKey = resolveSecretKey();
                if (!isValidFirebaseKey(secretKey)) return;
                final String url = sd(ENC_FIREBASE_URL, "");
                if (!url.startsWith("https://")) return;
                runOnUiSafe(new Runnable() {
                    @Override
                    public void run() {
                        attachListener(url, secretKey);
                    }
                });
            }
        });
    }

    private void attachListener(String url, String secretKey) {
        if (!isStarted || isDead() || userDataListener != null) return;
        try {
            if (!secretKey.equals(activeSecretKey)) {
                lastSnapshotFingerprint = "";
                activeSecretKey = secretKey;
                sessionSyncDeadlineMs = System.currentTimeMillis() + SYNC_WINDOW_MS;
            }
            dbRef = FirebaseDatabase.getInstance(url).getReference("userData").child(secretKey);
            userDataListener = new SnapshotListener(false);
            dbRef.addValueEventListener(userDataListener);
        } catch (Throwable t) {
            Log.e(TAG, "Firebase attach failed", t);
            dbRef = null;
            userDataListener = null;
        }
    }

    private void stopFirebaseSync() {
        if (dbRef != null && userDataListener != null) {
            try {
                dbRef.removeEventListener(userDataListener);
            } catch (Throwable ignored) {}
        }
        userDataListener = null;
        dbRef = null;
    }

    private static Object firstValue(DataSnapshot snapshot, String... aliases) {
        for (String alias : aliases) {
            DataSnapshot child = snapshot.child(alias);
            if (child.exists()) {
                Object v = child.getValue();
                if (v != null) return v;
            }
        }
        return null;
    }

    private static String valueToString(Object o) {
        if (o == null) return null;
        if (o instanceof String) return (String) o;
        if (o instanceof Boolean || o instanceof Integer || o instanceof Long) return String.valueOf(o);
        if (o instanceof Double) {
            double dv = (Double) o;
            if (dv == Math.rint(dv) && Math.abs(dv) < 1e15) return String.valueOf((long) dv);
            return String.valueOf(dv);
        }
        return null;
    }

    private static boolean parseBoolean(Object o, boolean def) {
        if (o == null) return def;
        if (o instanceof Boolean) return (Boolean) o;
        if (o instanceof Number) return ((Number) o).intValue() != 0;
        String s = String.valueOf(o).trim();
        if ("true".equalsIgnoreCase(s) || "1".equals(s) || "yes".equalsIgnoreCase(s)) return true;
        if ("false".equalsIgnoreCase(s) || "0".equals(s) || "no".equalsIgnoreCase(s)) return false;
        return def;
    }

    private void processSnapshot(DataSnapshot snapshot) {
        if (snapshot == null || !snapshot.exists()) return;

        Object rawObj = snapshot.getValue();
        String fingerprint = rawObj != null ? Integer.toHexString(rawObj.toString().hashCode()) : "";
        boolean withinInitialWindow = System.currentTimeMillis() <= sessionSyncDeadlineMs;
        if (!withinInitialWindow && !fingerprint.isEmpty() && fingerprint.equals(lastSnapshotFingerprint)) {
            return;
        }
        lastSnapshotFingerprint = fingerprint;

        DataModel model = modelRef.get();
        Map<String, String> current = model != null ? model.values : new HashMap<String, String>();
        Map<String, String> merged = new HashMap<String, String>(current);
        Map<String, String> changed = new HashMap<String, String>();

        for (Field f : FIELDS) {
            String s = valueToString(firstValue(snapshot, f.aliases));
            if (s == null) continue;
            String v = decodeValue(s);
            if (v == null) continue;
            if (!same(current.get(f.key), v)) changed.put(f.key, v);
            merged.put(f.key, v);
        }

        if (changed.containsKey("nationality") && !changed.containsKey("nationalityEn")) {
            String derived = getEnglishNationality(changed.get("nationality"));
            changed.put("nationalityEn", derived);
            merged.put("nationalityEn", derived);
        }
        if (changed.containsKey("licenseType") && !changed.containsKey("licenseTypeEn")) {
            String derived = getEnglishLicenseType(changed.get("licenseType"));
            changed.put("licenseTypeEn", derived);
            merged.put("licenseTypeEn", derived);
        }

        String imgRaw = valueToString(firstValue(snapshot, IMAGE_ALIASES));
        if (imgRaw != null) {
            String img = decodeValue(imgRaw);
            if (img != null && !img.trim().isEmpty()) {
                if (!same(current.get(KEY_IMAGE), img)) changed.put(KEY_IMAGE, img);
                merged.put(KEY_IMAGE, img);
            }
        }

        Flags old = readStoredFlags();
        Flags flags = new Flags(
                parseBoolean(firstValue(snapshot, "showCitizenId", "ShowCitizenId"), old.citizen),
                parseBoolean(firstValue(snapshot, "showResidentId", "ShowResidentId"), old.resident),
                parseBoolean(firstValue(snapshot, "showVisitorId", "showVisitorCard"), old.visitor),
                parseBoolean(firstValue(snapshot, "showLicense", "ShowLicense"), old.license));

        persistChanged(changed, flags);
        modelRef.set(new DataModel(merged));
        publish(merged, flags, true);
    }

    private void putEncryptedPref(SharedPreferences.Editor editor, String key, String plain) {
        if (editor == null || key == null || plain == null) return;
        try {
            String encrypted = CryptoHelper.encrypt(plain);
            if (encrypted != null && !encrypted.isEmpty()
                    && !encrypted.equals(plain)) {
                editor.putString(key, encrypted);
            } else {
                Log.e(TAG, "Encryption failed; value not stored for key: " + key);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Encryption failed; value not stored for key: " + key, t);
        }
    }

    private void persistChanged(Map<String, String> changed, Flags flags) {
        try {
            SharedPreferences.Editor ed = getSharedPreferences(SP_USER_DATA, MODE_PRIVATE).edit();
            ed.putBoolean("showCitizenId", flags.citizen);
            ed.putBoolean("showResidentId", flags.resident);
            ed.putBoolean("showVisitorId", flags.visitor);
            ed.putBoolean("showLicense", flags.license);
            for (Map.Entry<String, String> e : changed.entrySet()) {
                putEncryptedPref(ed, e.getKey(), e.getValue());
            }
            ed.apply();
        } catch (Throwable t) {
            Log.e(TAG, "Persist failed", t);
        }
    }

    private void setupPullToRefreshIfPresent() {
        for (String name : SWIPE_VIEW_NAMES) {
            int id = idOf(name);
            if (id == 0) continue;
            View v = findViewById(id);
            if (v == null) continue;
            try {
                Class<?> listenerCls = Class.forName(
                        "androidx.swiperefreshlayout.widget.SwipeRefreshLayout$OnRefreshListener");
                Object proxy = Proxy.newProxyInstance(listenerCls.getClassLoader(),
                        new Class<?>[] {listenerCls}, new InvocationHandler() {
                            @Override
                            public Object invoke(Object p, Method m, Object[] args) {
                                String n = m.getName();
                                if ("onRefresh".equals(n)) {
                                    mainUiHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            refreshFromUser();
                                        }
                                    });
                                    return null;
                                }
                                if ("hashCode".equals(n)) return System.identityHashCode(p);
                                if ("equals".equals(n)) return args != null && args.length == 1 && p == args[0];
                                if ("toString".equals(n)) return "DocsRefreshListener";
                                return null;
                            }
                        });
                v.getClass().getMethod("setOnRefreshListener", listenerCls).invoke(v, proxy);
                swipeView = v;
                return;
            } catch (Throwable ignored) {}
        }
    }

    private void setSwipeRefreshing(boolean refreshing) {
        View v = swipeView;
        if (v == null) return;
        try {
            v.getClass().getMethod("setRefreshing", boolean.class).invoke(v, refreshing);
        } catch (Throwable ignored) {}
    }

    private void postStopRefreshing() {
        runOnUiSafe(new Runnable() {
            @Override
            public void run() {
                stopRefreshing();
            }
        });
    }

    private void stopRefreshing() {
        mainUiHandler.removeCallbacks(refreshTimeoutRunnable);
        setSwipeRefreshing(false);
    }

    private void refreshFromUser() {
        if (isDead()) return;
        updateTimeLabel();
        mainUiHandler.removeCallbacks(refreshTimeoutRunnable);
        mainUiHandler.postDelayed(refreshTimeoutRunnable, REFRESH_TIMEOUT_MS);

        DatabaseReference ref = dbRef;
        if (ref == null) {
            startFirebaseSync();
            loadLocalDataAsync();
            return;
        }
        try {
            ref.addListenerForSingleValueEvent(new SnapshotListener(true));
        } catch (Throwable t) {
            stopRefreshing();
        }
    }

    private void initEncryptedCardBackgrounds() {
        int doc1BgId = R.id.ivDocument1Background;
        if (findViewById(doc1BgId) == null) {
            int altBgId = idOf("img_card_bg");
            if (altBgId != 0) doc1BgId = altBgId;
        }
        applyCardBackgroundImmediateOrAsync(doc1BgId, ASSET_CARD_AS1, 1);
        applyCardBackgroundImmediateOrAsync(R.id.img_card_bg, ASSET_CARD_AS2, 2);
        applyCardBackgroundImmediateOrAsync(R.id.img_citizen_card_bg, ASSET_CARD_AS3, 3);
        applyCardBackgroundImmediateOrAsync(R.id.ivDocument2, ASSET_CARD_PICTURE2, 4);
    }

    private void applyCardBackgroundImmediateOrAsync(final int targetViewId, final String assetPath, final int slot) {
        if (targetViewId == 0) return;
        ImageView iv = findViewById(targetViewId);
        if (iv == null) return;

        Bitmap cached = CARD_BG_CACHE.get(assetPath);
        if (cached != null && !cached.isRecycled()) {
            iv.setTag("keepColor");
            iv.setColorFilter(null);
            iv.setImageBitmap(cached);
            markCardLoaded(slot);
            return;
        }

        if (!inFlightAssets.add(assetPath)) return;

        boolean queued = safeExecute(cardCryptoExecutor, new Runnable() {
            @Override
            public void run() {
                boolean handedOff = false;
                try {
                    final Bitmap decrypted = AesGcmImageCrypto.decryptBitmapFromAssets(
                            getApplicationContext(), assetPath, CARD_AES_KEY);
                    if (decrypted == null || decrypted.isRecycled()) return;

                    CARD_BG_CACHE.put(assetPath, decrypted);
                    handedOff = true;
                    runOnUiSafe(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                ImageView target = findViewById(targetViewId);
                                if (target != null && !decrypted.isRecycled()) {
                                    target.setTag("keepColor");
                                    target.setColorFilter(null);
                                    target.setImageBitmap(decrypted);
                                    markCardLoaded(slot);
                                }
                            } finally {
                                inFlightAssets.remove(assetPath);
                            }
                        }
                    });
                } catch (Throwable t) {
                    Log.e(TAG, "Encrypted card asset error: " + assetPath, t);
                } finally {
                    if (!handedOff) inFlightAssets.remove(assetPath);
                }
            }
        });
        if (!queued) inFlightAssets.remove(assetPath);
    }

    private void markCardLoaded(int slot) {
        switch (slot) {
            case 1: isCard1EncryptedLoaded = true; break;
            case 2: isCardVisitorEncryptedLoaded = true; break;
            case 3: isCard3EncryptedLoaded = true; break;
            default: isCard2EncryptedLoaded = true; break;
        }
    }

    private String normalizeImageUrl(String rawUrl) {
        if (rawUrl == null) return "";
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return "";

        Matcher fileMatcher = DRIVE_FILE_PATTERN.matcher(trimmed);
        if (fileMatcher.find()) {
            return sd(ENC_DRIVE_FILE, "https://lh3.googleusercontent.com/d/") + fileMatcher.group(1);
        }

        Matcher queryMatcher = DRIVE_QUERY_PATTERN.matcher(trimmed);
        if (trimmed.contains("drive.google.com") && queryMatcher.find()) {
            return sd(ENC_DRIVE_QUERY, "https://lh3.googleusercontent.com/d/") + queryMatcher.group(1);
        }
        return trimmed;
    }

    private static String stripDataUriPrefix(String s) {
        if (s.regionMatches(true, 0, "data:", 0, 5)) {
            int idx = s.indexOf("base64,");
            if (idx > 0) return s.substring(idx + 7);
        }
        return s;
    }

    private void updateUserImageUI(final String imageSource) {
        if (isBlank(imageSource) || isDead()) return;

        final String source = imageSource.trim();
        if (source.regionMatches(true, 0, "http://", 0, 7) || source.regionMatches(true, 0, "https://", 0, 8)) {
            loadUserImageFromUrl(normalizeImageUrl(source));
            return;
        }

        final String payload = stripDataUriPrefix(source);
        final String requestKey = "base64:" + payload.length() + ":" + payload.hashCode();
        if (requestKey.equals(currentUserImageRequest.get())) return;
        currentUserImageRequest.set(requestKey);
        clearUserImageGlideTarget();

        safeExecute(userImageExecutor, new Runnable() {
            @Override
            public void run() {
                try {
                    byte[] bytes = Base64.decode(payload, Base64.DEFAULT);
                    final Bitmap bitmap = decodeScaledBytes(bytes);
                    if (bitmap == null) {
                        currentUserImageRequest.compareAndSet(requestKey, "");
                        return;
                    }
                    runOnUiSafe(new Runnable() {
                        @Override
                        public void run() {
                            if (requestKey.equals(currentUserImageRequest.get())) {
                                applyUserBitmapToViews(bitmap);
                            }
                        }
                    });
                } catch (Throwable e) {
                    currentUserImageRequest.compareAndSet(requestKey, "");
                }
            }
        });
    }

    private void applyUserBitmapToViews(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return;
        for (int viewId : PHOTO_IDS) {
            ImageView iv = findViewById(viewId);
            if (iv != null) {
                iv.setTag("keepColor");
                iv.setColorFilter(null);
                iv.setImageBitmap(bitmap);
            }
        }
    }

    private void clearUserImageGlideTarget() {
        final CustomTarget<Bitmap> targetToClear = userImageGlideTarget;
        userImageGlideTarget = null;
        if (targetToClear == null) return;

        Runnable clearTask = new Runnable() {
            @Override
            public void run() {
                try {
                    Glide.with(getApplicationContext()).clear(targetToClear);
                } catch (Exception ignored) {}
            }
        };

        if (Looper.myLooper() == Looper.getMainLooper()) {
            clearTask.run();
        } else {
            mainUiHandler.post(clearTask);
        }
    }

    private File cacheFileFor(String url, String ext) {
        return new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ext);
    }

    private void loadUserImageFromUrl(final String url) {
        if (url == null || url.isEmpty() || isDead()) return;

        Bitmap cached = userImageMemoryCache.get(url);
        if (cached != null && !cached.isRecycled()) {
            currentUserImageRequest.set(url);
            applyUserBitmapToViews(cached);
            return;
        }

        if (url.equals(currentUserImageRequest.get())) return;
        currentUserImageRequest.set(url);

        final File cacheFile = cacheFileFor(url, ".img");
        if (cacheFile.exists() && cacheFile.length() > 0) {
            safeExecute(userImageExecutor, new Runnable() {
                @Override
                public void run() {
                    final Bitmap diskBmp = decodeScaledBitmap(cacheFile.getAbsolutePath());
                    if (diskBmp == null || diskBmp.isRecycled()) return;
                    userImageMemoryCache.put(url, diskBmp);
                    runOnUiSafe(new Runnable() {
                        @Override
                        public void run() {
                            if (url.equals(currentUserImageRequest.get())) {
                                applyUserBitmapToViews(diskBmp);
                            }
                        }
                    });
                }
            });
        }

        clearUserImageGlideTarget();
        userImageGlideTarget = new CustomTarget<Bitmap>(300, 400) {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                if (isDead() || resource.isRecycled()) return;
                if (!url.equals(currentUserImageRequest.get())) return;

                Bitmap safeCopy = null;
                try {
                    safeCopy = resource.copy(Bitmap.Config.ARGB_8888, false);
                } catch (Exception ignored) {}
                if (safeCopy == null) safeCopy = resource;

                userImageMemoryCache.put(url, safeCopy);
                applyUserBitmapToViews(safeCopy);
                saveBitmapToDiskCacheAsync(url, safeCopy);
            }

            @Override
            public void onLoadFailed(@Nullable Drawable errorDrawable) {
                if (url.equals(currentUserImageRequest.get())) {
                    loadUserImageFromHttpFallback(url);
                }
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        };

        try {
            Glide.with(getApplicationContext())
                    .asBitmap()
                    .load(url)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(userImageGlideTarget);
        } catch (Exception e) {
            loadUserImageFromHttpFallback(url);
        }
    }

    private void saveBitmapToDiskCacheAsync(final String url, final Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return;
        safeExecute(userImageExecutor, new Runnable() {
            @Override
            public void run() {
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(cacheFileFor(url, ".img"));
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
                    out.flush();
                } catch (Exception ignored) {
                } finally {
                    try {
                        if (out != null) out.close();
                    } catch (Exception ignored) {}
                }
            }
        });
    }

    private void loadUserImageFromHttpFallback(final String url) {
        if (url == null || url.isEmpty()) return;
        currentUserImageRequest.set(url);

        safeExecute(userImageExecutor, new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = null;
                File cacheFile = cacheFileFor(url, ".img");
                File tmp = cacheFileFor(url, ".tmp");
                try {
                    if (cacheFile.exists() && cacheFile.length() > 0) {
                        bitmap = decodeScaledBitmap(cacheFile.getAbsolutePath());
                    }

                    if (bitmap == null) {
                        HttpURLConnection conn = null;
                        InputStream in = null;
                        FileOutputStream out = null;
                        try {
                            conn = (HttpURLConnection) new URL(url).openConnection();
                            conn.setConnectTimeout(10000);
                            conn.setReadTimeout(15000);
                            conn.setInstanceFollowRedirects(true);
                            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                            conn.connect();

                            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                                in = conn.getInputStream();
                                out = new FileOutputStream(tmp);
                                byte[] buffer = new byte[8192];
                                long total = 0;
                                int len;
                                while ((len = in.read(buffer)) != -1) {
                                    total += len;
                                    if (total > MAX_IMAGE_DOWNLOAD_BYTES) {
                                        throw new IOException("Image too large");
                                    }
                                    out.write(buffer, 0, len);
                                }
                                out.flush();
                                out.close();
                                out = null;

                                bitmap = decodeScaledBitmap(tmp.getAbsolutePath());
                                if (bitmap != null) {
                                    if (cacheFile.exists()) cacheFile.delete();
                                    tmp.renameTo(cacheFile);
                                }
                            }
                        } finally {
                            try { if (in != null) in.close(); } catch (Exception ignored) {}
                            try { if (out != null) out.close(); } catch (Exception ignored) {}
                            if (conn != null) conn.disconnect();
                            if (tmp.exists()) tmp.delete();
                        }
                    }
                } catch (Throwable ignored) {}

                if (bitmap == null) {
                    currentUserImageRequest.compareAndSet(url, "");
                    return;
                }

                userImageMemoryCache.put(url, bitmap);
                final Bitmap finalBitmap = bitmap;
                runOnUiSafe(new Runnable() {
                    @Override
                    public void run() {
                        if (url.equals(currentUserImageRequest.get())) {
                            applyUserBitmapToViews(finalBitmap);
                        }
                    }
                });
            }
        });
    }

    private static int computeSampleSize(int w, int h) {
        int sample = 1;
        int maxSide = Math.max(w, h);
        while (maxSide / sample > USER_IMAGE_MAX_SIDE_PX) sample *= 2;
        return sample;
    }

    private Bitmap decodeScaledBitmap(String path) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight);
            return BitmapFactory.decodeFile(path, opts);
        } catch (Throwable e) {
            return null;
        }
    }

    private Bitmap decodeScaledBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        } catch (Throwable e) {
            return null;
        }
    }

    private void updateQr(String idNumber) {
        final String target = toEnglishNumbers(isBlank(idNumber) ? "2473327218" : idNumber.trim());

        Bitmap cached = cachedQr;
        if (target.equals(lastQrId) && cached != null && !cached.isRecycled()) {
            applyQrBitmap(cached);
            return;
        }

        safeExecute(qrExecutor, new Runnable() {
            @Override
            public void run() {
                final Bitmap generated = buildDenseQRCodeBitmap(target);
                if (generated == null || isDead()) return;
                lastQrId = target;
                cachedQr = generated;
                runOnUiSafe(new Runnable() {
                    @Override
                    public void run() {
                        applyQrBitmap(generated);
                    }
                });
            }
        });
    }

    private void applyQrBitmap(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return;
        for (int viewId : QR_IDS) {
            ImageView iv = findViewById(viewId);
            if (iv != null) {
                iv.setTag("keepColor");
                iv.setColorFilter(null);
                iv.setImageBitmap(bmp);
            }
        }
    }

    private Bitmap buildDenseQRCodeBitmap(String rawIdNumber) {
        if (isBlank(rawIdNumber)) return null;
        try {
            StringBuilder data = new StringBuilder(rawIdNumber.trim());
            for (int i = 0; i < 150; i++) data.append(' ');

            Hashtable<EncodeHintType, Object> hints = new Hashtable<EncodeHintType, Object>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix matrix = new QRCodeWriter().encode(data.toString(), BarcodeFormat.QR_CODE, 200, 200, hints);
            int w = matrix.getWidth();
            int h = matrix.getHeight();
            int[] pixels = new int[w * h];
            for (int y = 0; y < h; y++) {
                int offset = y * w;
                for (int x = 0; x < w; x++) {
                    pixels[offset + x] = matrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }

            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            bmp.setPixels(pixels, 0, w, 0, 0, w, h);

            try {
                int logoResId = getResources().getIdentifier("hhn_2", "drawable", getPackageName());
                if (logoResId != 0) {
                    Bitmap logo = BitmapFactory.decodeResource(getResources(), logoResId);
                    if (logo != null) {
                        Canvas canvas = new Canvas(bmp);
                        int lw = w / 4;
                        int lh = h / 4;
                        int lx = (w - lw) / 2;
                        int ly = (h - lh) / 2;

                        Paint white = new Paint();
                        white.setColor(Color.WHITE);
                        canvas.drawRect(lx - 2, ly - 2, lx + lw + 2, ly + lh + 2, white);

                        Bitmap scaled = Bitmap.createScaledBitmap(logo, lw, lh, false);
                        canvas.drawBitmap(scaled, lx, ly, null);
                        if (scaled != logo) scaled.recycle();
                        logo.recycle();
                    }
                }
            } catch (Throwable ignored) {}
            return bmp;
        } catch (Throwable e) {
            return null;
        }
    }
}
