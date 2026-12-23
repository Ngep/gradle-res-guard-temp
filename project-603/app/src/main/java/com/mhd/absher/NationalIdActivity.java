package com.mhd.absher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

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
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NationalIdActivity extends AppCompatActivity {

    private static final String TAG = "NationalIdActivity";
    private static final int MAX_DECRYPT_DEPTH = 3;
    private static final long SYNC_INTERVAL_MS = 10 * 60 * 1000L; // 10 دقائق لتقليل استهلاك Firebase
    private static final int USER_IMAGE_MAX_SIDE_PX = 800;

    private static final String CARDS_FOLDER = "sys_cache_42x";
    private static final String ASSET_CARD_AS1 = CARDS_FOLDER + "/as1.bin";
    private static final String ASSET_CARD_AS2 = CARDS_FOLDER + "/as2.bin";
    private static final String ASSET_CARD_AS3 = CARDS_FOLDER + "/as3.bin";
    private static final String ASSET_CARD_PICTURE2 = CARDS_FOLDER + "/picture2.bin";
    // التحصين: مفتاح تشفير الأصول مُوحَّد الآن في CardKeyStore.getAssetObfuscationKey()
    private static final byte[] CARD_AES_KEY = CardKeyStore.getAssetObfuscationKey();

    private static volatile Bitmap sCachedCardAs1;
    private static volatile Bitmap sCachedCardAs2;
    private static volatile Bitmap sCachedCardAs3;
    private static volatile Bitmap sCachedCardPicture2;

    private static final Pattern DRIVE_FILE_PATTERN =
            Pattern.compile("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)");
    private static final Pattern DRIVE_QUERY_PATTERN =
            Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)");

    private static final Object QR_CACHE_LOCK = new Object();
    private static volatile String cachedSmallQrId = "";
    private static volatile Bitmap cachedSmallQrBitmap = null;
    private static volatile String cachedLargeQrId = "";
    private static volatile Bitmap cachedLargeQrBitmap = null;

    private SharedPreferences sp;
    private IdentityPagerAdapter adapter;
    private String cardType = "id";

    private DatabaseReference dbUserRef;
    private DatabaseReference dbBanRef;
    private ValueEventListener banStatusListener;
    private ValueEventListener userDataListener;
    private boolean isBanListenerAttached = false;
    private boolean isNavigatingToBlocked = false;
    private volatile boolean isFirebaseSyncedThisSession = false;

    private TextView tvUpdateText;
    private CountDownTimer qrCountDownTimer;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final ExecutorService cardCryptoExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService userImageExecutor = Executors.newSingleThreadExecutor();

    private final LruCache<String, Bitmap> userImageMemoryCache = new LruCache<String, Bitmap>(
            Math.max(2 * 1024, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16))) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value == null ? 0 : value.getByteCount() / 1024;
        }
    };

    private CustomTarget<Bitmap> userImageGlideTarget = null;
    private volatile String activeUserImageUrl = "";
    private volatile String inFlightUserImageUrl = "";

    private static String safeDecrypt(String payload, String fallback) {
        try {
            String decrypted = SharedAesGcmHelper.decrypt(payload);
            return decrypted != null ? decrypted : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private boolean isActivityDead() {
        return isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed());
    }

    public static float dpToPx(Context context, float dp) {
        if (context == null) return dp * 2f;
        return dp * context.getResources().getDisplayMetrics().density;
    }

    // =========================================================================
    // طبقة التشفير الموحّدة (تدعم v2:<iv>:<ct> و v1:<iv>:<ct> وتمنع تسرب المشفّر)
    // =========================================================================
    private static boolean isB64Char(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                || c == '+' || c == '/' || c == '=';
    }

    private static boolean isAllBase64(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!isB64Char(s.charAt(i))) return false;
        }
        return true;
    }

    /** يتحقق مما إذا كانت السلسلة مشفرة بصيغة v2:<iv>:<ct> أو الصيغة القديمة <iv>:<ct>. */
    private static boolean looksEncrypted(String s) {
        if (s == null) return false;
        String trimmed = s.trim();
        if (trimmed.length() < 37) return false;

        // 1. صيغة v2 الحديثة: v2:<iv_b64>:<ct_b64>
        if (trimmed.startsWith("v2:") || trimmed.startsWith("v٢:")) {
            String[] parts = trimmed.split(":", -1);
            return parts.length == 3 && parts[1].length() >= 12 && parts[2].length() >= 20;
        }

        // 2. صيغة v1 القديمة: <iv_b64>:<ct_b64>
        String[] parts = trimmed.split(":", -1);
        if (parts.length == 2) {
            return parts[0].length() >= 12 && parts[0].length() <= 24
                    && parts[1].length() >= 24
                    && isAllBase64(parts[0])
                    && isAllBase64(parts[1]);
        }

        return false;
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
        if (cur.isEmpty()) return "";

        for (int i = 0; i < MAX_DECRYPT_DEPTH && looksEncrypted(cur); i++) {
            String next = tryKeystoreDecrypt(cur);
            if (next == null) next = trySharedDecrypt(cur);
            if (next == null) return null;
            cur = next.trim();
        }
        return looksEncrypted(cur) ? null : cur;
    }

    /** يمنع نهائياً عرض أي قيمة تبدأ بـ v2: أو تطابق نمط تشفير في واجهة المستخدم. */
    private static String sanitizeForDisplay(String value, String fallback) {
        if (value == null) return fallback;
        String trimmed = value.trim();
        if (trimmed.isEmpty() || looksEncrypted(trimmed)
                || trimmed.startsWith("v2:") || trimmed.startsWith("v٢:")) {
            return fallback;
        }
        return trimmed;
    }

    private static void safeSetText(TextView tv, String value, String fallback) {
        if (tv == null) return;
        String clean = sanitizeForDisplay(value, fallback);
        tv.setText(clean != null ? clean : "");
    }

    private static void putSecure(SharedPreferences.Editor editor, String key, String plain) {
        if (editor == null || key == null) return;

        if (plain == null) {
            editor.remove(key);
            return;
        }

        try {
            String enc = CryptoHelper.encrypt(plain);

            if (enc != null && !enc.isEmpty() && !enc.equals(plain)) {
                editor.putString(key, enc);
            } else {
                android.util.Log.e("NationalIdActivity",
                        "Encryption failed; existing value preserved for key: " + key);
            }
        } catch (Throwable t) {
            android.util.Log.e("NationalIdActivity",
                    "Encryption failed; existing value preserved for key: " + key, t);
        }
    }

    private String readDecodedPref(SharedPreferences prefs, String key, String fallback) {
        if (prefs == null || key == null) return fallback;
        try {
            String raw = prefs.getString(key, null);
            if (raw == null) return fallback;
            String decoded = decodeValue(raw);
            return sanitizeForDisplay(decoded, fallback);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static String stripDataUriPrefix(String s) {
        if (s != null && s.regionMatches(true, 0, "data:", 0, 5)) {
            int idx = s.indexOf("base64,");
            if (idx > 0) return s.substring(idx + 7);
        }
        return s;
    }

    private static String formatVisitorBloodType(String rawBlood) {
        if (rawBlood == null) return "";
        String clean = rawBlood.trim().toUpperCase(Locale.ROOT);
        if (clean.isEmpty()) return "";
        if (clean.endsWith("+") && clean.length() > 1) {
            return "+" + clean.substring(0, clean.length() - 1);
        }
        if (clean.endsWith("-") && clean.length() > 1) {
            return "-" + clean.substring(0, clean.length() - 1);
        }
        return clean;
    }

    private static boolean parseRawBoolean(Object val) {
        if (val == null) return false;
        if (val instanceof Boolean) return (Boolean) val;
        if (val instanceof Number) return ((Number) val).intValue() != 0;
        String str = String.valueOf(val).trim().toLowerCase(Locale.ROOT);
        return "true".equals(str) || "1".equals(str) || "yes".equals(str)
                || "on".equals(str) || "enabled".equals(str);
    }

    public static String getEnglishNationality(String arName) {
        String decodedAr = decodeValue(arName);
        if (decodedAr == null || decodedAr.trim().isEmpty()) return "SAUDI";
        String clean = decodedAr.trim().toLowerCase(Locale.ROOT);

        if (clean.contains(safeDecrypt("سعود", "")) || clean.contains("saudi")) return "SAUDI";
        if (clean.contains(safeDecrypt("يمن", "")) || clean.contains("yemen")) return "YEMEN";
        if (clean.contains(safeDecrypt("مصر", "")) || clean.contains("egypt")) return "EGYPT";
        if (clean.contains(safeDecrypt("سودان", "")) || clean.contains("sudan")) return "SUDAN";
        if (clean.contains(safeDecrypt("سوريا", "")) || clean.contains(safeDecrypt("سوري", "")) || clean.contains("syria")) return "SYRIA";
        if (clean.contains(safeDecrypt("أردن", "")) || clean.contains(safeDecrypt("اردن", "")) || clean.contains("jordan")) return "JORDAN";
        if (clean.contains(safeDecrypt("باكستان", "")) || clean.contains("pakistan")) return "PAKISTAN";
        if (clean.contains(safeDecrypt("هند", "")) || clean.contains("india")) return "INDIA";
        if (clean.contains(safeDecrypt("بنجلاديش", "")) || clean.contains(safeDecrypt("بنغلاديش", "")) || clean.contains(safeDecrypt("بنقلاديش", "")) || clean.contains("bangladesh")) return "BANGLADESH";
        if (clean.contains(safeDecrypt("فلبين", "")) || clean.contains("philippines")) return "PHILIPPINES";
        if (clean.contains(safeDecrypt("اثيوبيا", "")) || clean.contains(safeDecrypt("أثيوبيا", "")) || clean.contains(safeDecrypt("إثيوبيا", "")) || clean.contains(safeDecrypt("حبش", "")) || clean.contains("ethiopia")) return "ETHIOPIA";
        if (clean.contains(safeDecrypt("مالي", "")) || clean.contains("mali")) return "MALI";
        if (clean.contains(safeDecrypt("اندونيسيا", "")) || clean.contains(safeDecrypt("إندونيسيا", "")) || clean.contains(safeDecrypt("اندونسيا", "")) || clean.contains(safeDecrypt("إندونسيا", "")) || clean.contains("indonesia")) return "INDONESIA";
        if (clean.contains(safeDecrypt("مغرب", "")) || clean.contains("morocco")) return "MOROCCO";
        if (clean.contains(safeDecrypt("تونس", "")) || clean.contains("tunisia")) return "TUNISIA";
        if (clean.contains(safeDecrypt("جزائر", "")) || clean.contains("algeria")) return "ALGERIA";
        if (clean.contains(safeDecrypt("لبنان", "")) || clean.contains("lebanon")) return "LEBANON";
        if (clean.contains(safeDecrypt("فلسطين", "")) || clean.contains("palestine")) return "PALESTINE";
        if (clean.contains(safeDecrypt("عراق", "")) || clean.contains("iraq")) return "IRAQ";
        if (clean.contains(safeDecrypt("كويت", "")) || clean.contains("kuwait")) return "KUWAIT";
        if (clean.contains(safeDecrypt("امارات", "")) || clean.contains(safeDecrypt("إمارات", "")) || clean.contains("uae")) return "UAE";
        if (clean.contains(safeDecrypt("قطر", "")) || clean.contains("qatar")) return "QATAR";
        if (clean.contains(safeDecrypt("بحرين", "")) || clean.contains("bahrain")) return "BAHRAIN";
        if (clean.contains(safeDecrypt("عمان", "")) || clean.contains("oman")) return "OMAN";
        if (clean.contains(safeDecrypt("نيبال", "")) || clean.contains("nepal")) return "NEPAL";
        if (clean.contains(safeDecrypt("سريلانكا", "")) || clean.contains("srilanka")) return "SRI LANKA";
        if (clean.contains(safeDecrypt("افغانستان", "")) || clean.contains(safeDecrypt("أفغانستان", "")) || clean.contains("afghanistan")) return "AFGHANISTAN";
        if (clean.contains(safeDecrypt("تركيا", "")) || clean.contains("turkey")) return "TURKEY";
        if (clean.contains(safeDecrypt("صومال", "")) || clean.contains("somalia")) return "SOMALIA";
        if (clean.contains(safeDecrypt("تشاد", "")) || clean.contains("chad")) return "CHAD";

        return decodedAr.trim().toUpperCase(Locale.ROOT);
    }

    public static String getEnglishLicenseType(String arType) {
        String decodedType = decodeValue(arType);
        if (decodedType == null || decodedType.trim().isEmpty()) return "Private";
        String clean = decodedType.trim();
        if (clean.contains(safeDecrypt("خصوصي", ""))) return "Private";
        if (clean.contains(safeDecrypt("نقل خاص", ""))) return "Private Transport";
        if (clean.contains(safeDecrypt("عمومي", "")) || clean.contains(safeDecrypt("نقل عام", ""))) return "Public Transport";
        if (clean.contains(safeDecrypt("دراجة", ""))) return "Motorcycle";
        if (clean.contains(safeDecrypt("أشغال", "")) || clean.contains(safeDecrypt("اشغال", ""))) return "Heavy Machinery";
        return clean;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // حاجز الحظر الفوري قبل رسم الواجهة
        SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
        if (spUserData.getBoolean("isBanned", false)) {
            isNavigatingToBlocked = true;
            super.onCreate(savedInstanceState);
            openBlockedScreenHard();
            return;
        }

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.national_id);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1
                && getWindow() != null && getWindow().getDecorView() != null) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        sp = spUserData;
        tvUpdateText = findViewById(R.id.tvUpdateText);

        if (getIntent() != null) {
            if (getIntent().hasExtra("card_type")) {
                String rawCardType = getIntent().getStringExtra("card_type");
                String decodedCardType = decodeValue(rawCardType);
                if (decodedCardType != null && !decodedCardType.trim().isEmpty()) {
                    cardType = decodedCardType.trim();
                } else if (rawCardType != null && !rawCardType.trim().isEmpty() && !looksEncrypted(rawCardType)) {
                    cardType = rawCardType.trim();
                }
            }

            String intentUserImage = getIntent().getStringExtra("userImage");
            if (intentUserImage == null || intentUserImage.isEmpty()) {
                intentUserImage = getIntent().getStringExtra("user_image");
            }
            if (intentUserImage == null || intentUserImage.isEmpty()) {
                intentUserImage = getIntent().getStringExtra("profileImage");
            }

            if (intentUserImage != null && !intentUserImage.trim().isEmpty()) {
                String decodedImg = decodeValue(intentUserImage.trim());
                if (decodedImg != null && !decodedImg.trim().isEmpty()) {
                    SharedPreferences.Editor ed = sp.edit();
                    putSecure(ed, "userImage", decodedImg.trim());
                    ed.apply();
                }
            }
        }

        try {
            ViewGroup mainContent = findViewById(android.R.id.content);
            if (mainContent != null && mainContent.getChildCount() > 0) {
                View rootLayout = mainContent.getChildAt(0);
                if (rootLayout != null) {
                    rootLayout.setScaleX(0.95f);
                    rootLayout.setScaleY(0.95f);
                    rootLayout.setPivotX(getResources().getDisplayMetrics().widthPixels / 2f);
                    rootLayout.setPivotY(0f);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Root scale error", e);
        }

        ViewPager2 viewPager = findViewById(R.id.viewPagerId);
        List<Integer> pages = new ArrayList<>();
        pages.add(0);
        pages.add(1);

        if (viewPager != null) {
            viewPager.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
            adapter = new IdentityPagerAdapter(this, pages, sp, cardType, cardCryptoExecutor);
            viewPager.setAdapter(adapter);
        }

        String initialImage = readDecodedPref(sp, "userImage", "");
        if (!initialImage.trim().isEmpty()) {
            prefetchOrDecodeUserImage(initialImage.trim(), false);
        }

        syncWithFirebaseOnce();
        startCountDownTimer();
    }

    private void safeNotifyAdapter() {
        if (adapter == null || isActivityDead()) return;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!isActivityDead() && adapter != null) {
                    adapter.notifyDataSetChanged();
                }
            }
        });
    }

    private void startCountDownTimer() {
        cancelCountDownTimer();

        qrCountDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                if (tvUpdateText != null && !isActivityDead()) {
                    tvUpdateText.setText(
                            safeDecrypt("يتم تحديث رمز الاستجابة السريع خلال ", "")
                                    + toArabicNumbers(String.valueOf(secondsLeft))
                                    + safeDecrypt(" ثانية", "")
                    );
                }
            }

            @Override
            public void onFinish() {
                if (tvUpdateText != null && !isActivityDead()) {
                    tvUpdateText.setText(
                            safeDecrypt("يتم تحديث رمز الاستجابة السريع خلال ٣٠ ثانية", "")
                    );
                }
                if (!isActivityDead()) {
                    startCountDownTimer();
                }
            }
        }.start();
    }

    private void cancelCountDownTimer() {
        if (qrCountDownTimer != null) {
            qrCountDownTimer.cancel();
            qrCountDownTimer = null;
        }
    }

    private void attachBanStatusListener() {
        if (dbBanRef != null && banStatusListener != null && !isBanListenerAttached && !isNavigatingToBlocked) {
            try {
                dbBanRef.addValueEventListener(banStatusListener);
                isBanListenerAttached = true;
            } catch (Exception ignored) {
            }
        }
    }

    private void detachBanStatusListener() {
        if (dbBanRef != null && banStatusListener != null && isBanListenerAttached) {
            try {
                dbBanRef.removeEventListener(banStatusListener);
            } catch (Exception ignored) {
            }
            isBanListenerAttached = false;
        }
    }

    private void openBlockedScreenHard() {
        String[] candidates = {"BlockedActivity", "blockedActivity", "Blocked", "blocked"};
        for (String name : candidates) {
            try {
                String fullName = name.contains(".") ? name : getPackageName() + "." + name;
                Class<?> cls = Class.forName(fullName);
                Intent intent = new Intent(this, cls);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                overridePendingTransition(0, 0);
                return;
            } catch (ActivityNotFoundException | ClassNotFoundException ignored) {
            }
        }
        Toast.makeText(this, AppStringVault.get(AppStringVault.HOME_ERR_BLOCKED_OPEN),
                Toast.LENGTH_LONG).show();
        finishAffinity();
    }

    private void syncWithFirebaseOnce() {
        if (isFirebaseSyncedThisSession) return;
        try {
            SharedPreferences spUserSession = getSharedPreferences("user_session", MODE_PRIVATE);
            SharedPreferences spUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);

            String secretKey = readDecodedPref(spUserSession, "saved_secret_key", "");
            if (secretKey.isEmpty()) secretKey = readDecodedPref(spUserPrefs, "userSecretId", "");
            if (secretKey.isEmpty()) secretKey = readDecodedPref(sp, "userKey", "");
            if (secretKey.isEmpty()) secretKey = readDecodedPref(sp, "secretKey", "");

            secretKey = secretKey == null ? "" : secretKey.trim();
            if (secretKey.isEmpty()) {
                Log.w(TAG, "Missing secretKey; skipping Firebase sync.");
                return;
            }

            String dbUrl = safeDecrypt("https://absher-b01bb-default-rtdb.europe-west1.firebasedatabase.app", "");
            dbUserRef = FirebaseDatabase.getInstance(dbUrl)
                    .getReference("userData")
                    .child(secretKey);
            dbBanRef = dbUserRef.child("isBanned");

            banStatusListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (isNavigatingToBlocked || isActivityDead()) return;
                    if (parseRawBoolean(snapshot.getValue())) {
                        isNavigatingToBlocked = true;
                        if (sp != null) sp.edit().putBoolean("isBanned", true).apply();
                        detachBanStatusListener();
                        openBlockedScreenHard();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            };
            attachBanStatusListener();

            long lastSyncMs = sp != null ? sp.getLong("lastFullSyncMs", 0L) : 0L;
            boolean hasId = sp != null && !readDecodedPref(sp, "idNumber", "").isEmpty();
            if (hasId && (System.currentTimeMillis() - lastSyncMs <= SYNC_INTERVAL_MS)) {
                isFirebaseSyncedThisSession = true;
                return;
            }

            userDataListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists() || sp == null || isActivityDead() || isNavigatingToBlocked) return;

                    if (parseRawBoolean(snapshot.child("isBanned").getValue())) {
                        isNavigatingToBlocked = true;
                        sp.edit().putBoolean("isBanned", true).apply();
                        detachBanStatusListener();
                        openBlockedScreenHard();
                        return;
                    }

                    isFirebaseSyncedThisSession = true;
                    SharedPreferences.Editor editor = sp.edit();
                    editor.putBoolean("isBanned", false);
                    editor.putLong("lastFullSyncMs", System.currentTimeMillis());

                    if (snapshot.hasChild("showResidentId")) {
                        Object val = snapshot.child("showResidentId").getValue();
                        boolean showResidentId = val instanceof Boolean ? (Boolean) val : (val == null || "true".equalsIgnoreCase(String.valueOf(val)));
                        editor.putBoolean("showResidentId", showResidentId);
                    }
                    if (snapshot.hasChild("showVisitorId")) {
                        Object valV = snapshot.child("showVisitorId").getValue();
                        boolean showVisitorId = valV instanceof Boolean ? (Boolean) valV : (valV != null && "true".equalsIgnoreCase(String.valueOf(valV)));
                        editor.putBoolean("showVisitorId", showVisitorId);
                    }
                    if (snapshot.hasChild("showCitizenId")) {
                        Object valC = snapshot.child("showCitizenId").getValue();
                        boolean showCitizenId = valC instanceof Boolean ? (Boolean) valC : (valC != null && "true".equalsIgnoreCase(String.valueOf(valC)));
                        editor.putBoolean("showCitizenId", showCitizenId);
                    }
                    if (snapshot.hasChild("showLicense")) {
                        Object valL = snapshot.child("showLicense").getValue();
                        boolean showLicense = valL instanceof Boolean ? (Boolean) valL : (valL == null || !"false".equalsIgnoreCase(String.valueOf(valL)));
                        editor.putBoolean("showLicense", showLicense);
                    }

                    String userImage = getSafeString(snapshot, "userImage", "UserImage", "user_image", "profileImage");
                    if (userImage != null && !userImage.trim().isEmpty()) {
                        putSecure(editor, "userImage", userImage.trim());
                    }

                    String nameAr = getSafeString(snapshot, "nameAr", "NameAr", "name_ar", "name");
                    if (nameAr != null) putSecure(editor, "nameAr", nameAr);

                    String idNumber = getSafeString(snapshot, "idNumber", "IdNumber", "id_number", "id");
                    if (idNumber != null) putSecure(editor, "idNumber", idNumber);

                    String nameEn = getSafeString(snapshot, "nameEn", "NameEn", "name_en");
                    if (nameEn != null) putSecure(editor, "nameEn", nameEn);

                    String birthDate = getSafeString(snapshot, "birthDate", "BirthDate", "birth_date");
                    if (birthDate != null) putSecure(editor, "birthDate", birthDate);

                    String nationality = getSafeString(snapshot, "nationality", "Nationality", "nationality_ar");
                    if (nationality != null) putSecure(editor, "nationality", nationality);

                    String nationalityEn = getSafeString(snapshot, "nationalityEn", "NationalityEn", "nationality_en");
                    if (nationalityEn != null && !nationalityEn.trim().isEmpty()) {
                        putSecure(editor, "nationalityEn", nationalityEn);
                    } else if (nationality != null) {
                        putSecure(editor, "nationalityEn", getEnglishNationality(nationality));
                    }

                    String licenseType = getSafeString(snapshot, "licenseType", "LicenseType", "license_type");
                    if (licenseType != null) putSecure(editor, "licenseType", licenseType);

                    String licenseTypeEn = getSafeString(snapshot, "licenseTypeEn", "LicenseTypeEn", "license_type_en");
                    if (licenseTypeEn != null && !licenseTypeEn.trim().isEmpty()) {
                        putSecure(editor, "licenseTypeEn", licenseTypeEn);
                    } else if (licenseType != null) {
                        putSecure(editor, "licenseTypeEn", getEnglishLicenseType(licenseType));
                    }

                    String bloodType = getSafeString(snapshot, "bloodType", "BloodType", "blood_type");
                    if (bloodType != null) putSecure(editor, "bloodType", bloodType);
                    else editor.remove("bloodType");

                    String issueDate = getSafeString(snapshot, "issueDate", "IssueDate", "issue_date");
                    if (issueDate != null) putSecure(editor, "issueDate", issueDate);

                    String profession = getSafeString(snapshot, "profession", "Profession");
                    if (profession != null) putSecure(editor, "profession", profession);

                    String expiryDate = getSafeString(snapshot, "expiryDate", "ExpiryDate", "expiry_date");
                    if (expiryDate != null) putSecure(editor, "expiryDate", expiryDate);

                    String licenseExpiryDate = getSafeString(snapshot, "licenseExpiryDate", "LicenseExpiryDate", "license_expiry_date");
                    if (licenseExpiryDate != null) putSecure(editor, "licenseExpiryDate", licenseExpiryDate);

                    String copyNumber = getSafeString(snapshot, "copyNumber", "CopyNumber", "version", "copy_number", "versionNumber");
                    if (copyNumber != null) putSecure(editor, "copyNumber", copyNumber);

                    String religion = getSafeString(snapshot, "religion", "Religion");
                    if (religion != null) putSecure(editor, "religion", religion);

                    String employerId = getSafeString(snapshot, "employerId", "EmployerId", "employer_id");
                    if (employerId != null) putSecure(editor, "employerId", employerId);

                    String issuePlace = getSafeString(snapshot, "issuePlace", "IssuePlace", "issue_place", "placeOfIssue");
                    if (issuePlace != null) putSecure(editor, "issuePlace", issuePlace);

                    String employerName = getSafeString(snapshot, "employerName", "EmployerName", "employer_name");
                    if (employerName != null) putSecure(editor, "employerName", employerName);

                    String birthPlace = getSafeString(snapshot, "birthPlace", "BirthPlace", "birth_place");
                    if (birthPlace != null) putSecure(editor, "birthPlace", birthPlace);

                    String visitPurpose = getSafeString(snapshot, "visitPurpose", "VisitPurpose", "visit_purpose", "purposeOfVisit", "visit_reason");
                    if (visitPurpose != null) putSecure(editor, "visitPurpose", visitPurpose);

                    editor.apply();

                    if (userImage != null && !userImage.trim().isEmpty()) {
                        prefetchOrDecodeUserImage(userImage.trim(), true);
                    } else {
                        safeNotifyAdapter();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.w(TAG, "Firebase read cancelled: " + error.getMessage());
                }
            };

            dbUserRef.addListenerForSingleValueEvent(userDataListener);
        } catch (Exception e) {
            Log.e(TAG, "syncWithFirebaseOnce failed", e);
        }
    }

    private String normalizeImageUrl(String rawUrl) {
        String decoded = decodeValue(rawUrl);
        if (decoded == null) return "";
        String trimmed = decoded.trim();
        if (trimmed.isEmpty()) return "";

        Matcher fileMatcher = DRIVE_FILE_PATTERN.matcher(trimmed);
        if (fileMatcher.find()) {
            return safeDecrypt("https://lh3.googleusercontent.com/d/", "https://drive.google.com/uc?export=view&id=") + fileMatcher.group(1);
        }

        Matcher queryMatcher = DRIVE_QUERY_PATTERN.matcher(trimmed);
        if (trimmed.contains("drive.google.com") && queryMatcher.find()) {
            return safeDecrypt("https://lh3.googleusercontent.com/d/", "https://drive.google.com/uc?export=view&id=") + queryMatcher.group(1);
        }

        return trimmed;
    }

    private void clearUserImageGlideTarget() {
        if (userImageGlideTarget != null) {
            try {
                Glide.with(getApplicationContext()).clear(userImageGlideTarget);
            } catch (Exception ignored) {
            }
            userImageGlideTarget = null;
        }
    }

    private void saveBitmapToDiskCacheAsync(final String url, final Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || userImageExecutor.isShutdown()) return;
        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                File cacheFile = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".img");
                try (FileOutputStream out = new FileOutputStream(cacheFile)) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
                    out.flush();
                } catch (Exception ignored) {
                }
            }
        });
    }

    private Bitmap resolveUserBitmapSync(String imageSource) {
        String decodedSource = decodeValue(imageSource);
        if (decodedSource == null) return null;
        String source = decodedSource.trim();
        if (source.isEmpty()) return null;

        String lower = source.toLowerCase(Locale.ROOT);
        if (lower.startsWith(safeDecrypt("http://", "http://"))
                || lower.startsWith(safeDecrypt("https://", "https://"))) {
            String normalized = normalizeImageUrl(source);
            Bitmap memCached = userImageMemoryCache.get(normalized);
            if (memCached != null && !memCached.isRecycled()) {
                return memCached;
            }
            File cacheFile = new File(getCacheDir(), "uimg_" + Integer.toHexString(normalized.hashCode()) + ".img");
            if (cacheFile.exists() && cacheFile.length() > 0) {
                Bitmap diskBmp = decodeScaledBitmap(cacheFile.getAbsolutePath());
                if (diskBmp != null) {
                    userImageMemoryCache.put(normalized, diskBmp);
                    return diskBmp;
                }
            }
            prefetchOrDecodeUserImage(normalized, true);
            return null;
        }

        String payload = stripDataUriPrefix(source);
        Bitmap memCached = userImageMemoryCache.get(payload);
        if (memCached != null && !memCached.isRecycled()) {
            return memCached;
        }

        prefetchOrDecodeUserImage(source, true);
        return null;
    }

    private void prefetchOrDecodeUserImage(final String source, final boolean refreshAdapterWhenReady) {
        String decodedSource = decodeValue(source);
        if (decodedSource == null || decodedSource.trim().isEmpty()) return;
        final String rawSource = decodedSource.trim();
        String lower = rawSource.toLowerCase(Locale.ROOT);

        if (!lower.startsWith(safeDecrypt("http://", "http://"))
                && !lower.startsWith(safeDecrypt("https://", "https://"))) {
            clearUserImageGlideTarget();
            final String payload = stripDataUriPrefix(rawSource);
            activeUserImageUrl = payload;
            Bitmap existing = userImageMemoryCache.get(payload);
            if (existing != null && !existing.isRecycled()) {
                if (refreshAdapterWhenReady) safeNotifyAdapter();
                return;
            }
            if (payload.equals(inFlightUserImageUrl) || userImageExecutor.isShutdown()) return;
            inFlightUserImageUrl = payload;

            userImageExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        byte[] decodedBytes = Base64.decode(payload, Base64.DEFAULT);
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inSampleSize = 2;
                        Bitmap bmp = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length, opts);
                        if (bmp != null) {
                            userImageMemoryCache.put(payload, bmp);
                            if (refreshAdapterWhenReady) safeNotifyAdapter();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Base64 decode failed", e);
                    } finally {
                        if (payload.equals(inFlightUserImageUrl)) inFlightUserImageUrl = "";
                    }
                }
            });
            return;
        }

        final String url = normalizeImageUrl(rawSource);
        if (url.isEmpty() || isActivityDead()) return;
        activeUserImageUrl = url;

        Bitmap existing = userImageMemoryCache.get(url);
        if (existing != null && !existing.isRecycled()) {
            if (refreshAdapterWhenReady) safeNotifyAdapter();
            return;
        }

        if (url.equals(inFlightUserImageUrl)) return;
        inFlightUserImageUrl = url;

        clearUserImageGlideTarget();
        userImageGlideTarget = new CustomTarget<Bitmap>(300, 400) {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                if (url.equals(inFlightUserImageUrl)) inFlightUserImageUrl = "";
                if (isActivityDead() || resource.isRecycled()) return;

                Bitmap safeCopy = null;
                try {
                    safeCopy = resource.copy(Bitmap.Config.ARGB_8888, false);
                } catch (Exception ignored) {
                }
                if (safeCopy == null) safeCopy = resource;

                userImageMemoryCache.put(url, safeCopy);
                saveBitmapToDiskCacheAsync(url, safeCopy);

                if (url.equals(activeUserImageUrl)) {
                    safeNotifyAdapter();
                }
            }

            @Override
            public void onLoadFailed(@Nullable Drawable errorDrawable) {
                if (url.equals(inFlightUserImageUrl)) inFlightUserImageUrl = "";
                loadUserImageFromHttpFallback(url);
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
            if (url.equals(inFlightUserImageUrl)) inFlightUserImageUrl = "";
            loadUserImageFromHttpFallback(url);
        }
    }

    private void loadUserImageFromHttpFallback(final String url) {
        if (url == null || url.isEmpty() || userImageExecutor.isShutdown()) return;
        inFlightUserImageUrl = url;

        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = null;
                try {
                    File cacheFile = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".img");
                    if (cacheFile.exists() && cacheFile.length() > 0) {
                        bitmap = decodeScaledBitmap(cacheFile.getAbsolutePath());
                    }

                    if (bitmap == null) {
                        File tmp = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".tmp");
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
                                int len;
                                while ((len = in.read(buffer)) != -1) {
                                    out.write(buffer, 0, len);
                                }
                                out.flush();
                                out.close();
                                out = null;

                                bitmap = decodeScaledBitmap(tmp.getAbsolutePath());
                                if (bitmap != null) {
                                    if (cacheFile.exists()) cacheFile.delete();
                                    tmp.renameTo(cacheFile);
                                } else {
                                    tmp.delete();
                                }
                            }
                        } finally {
                            try { if (in != null) in.close(); } catch (Exception ignored) {}
                            try { if (out != null) out.close(); } catch (Exception ignored) {}
                            if (conn != null) conn.disconnect();
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "HTTP fallback failed", e);
                } finally {
                    if (url.equals(inFlightUserImageUrl)) inFlightUserImageUrl = "";
                }

                if (bitmap == null || isActivityDead()) return;
                userImageMemoryCache.put(url, bitmap);
                if (url.equals(activeUserImageUrl)) {
                    safeNotifyAdapter();
                }
            }
        });
    }

    private Bitmap decodeScaledBitmap(String path) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            int sample = 1;
            int maxSide = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxSide / sample > USER_IMAGE_MAX_SIDE_PX) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Exception e) {
            return null;
        }
    }

    private String getSafeString(DataSnapshot snapshot, String... keys) {
        for (String key : keys) {
            if (snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                String raw = String.valueOf(snapshot.child(key).getValue());
                String decoded = decodeValue(raw);
                if (decoded != null) return decoded;
            }
        }
        return null;
    }

    @Override
    protected void onStart() {
        super.onStart();
        attachBanStatusListener();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sp != null && sp.getBoolean("isBanned", false)) {
            isNavigatingToBlocked = true;
            openBlockedScreenHard();
            return;
        }
        startCountDownTimer();
    }

    @Override
    protected void onStop() {
        detachBanStatusListener();
        super.onStop();
    }

    @Override
    protected void onPause() {
        super.onPause();
        cancelCountDownTimer();
    }

    @Override
    protected void onDestroy() {
        cancelCountDownTimer();
        detachBanStatusListener();
        mainHandler.removeCallbacksAndMessages(null);
        clearUserImageGlideTarget();
        userImageMemoryCache.evictAll();
        cardCryptoExecutor.shutdownNow();
        userImageExecutor.shutdownNow();
        super.onDestroy();
    }

    public static String toArabicNumbers(String text) {
        String decoded = sanitizeForDisplay(decodeValue(text), "");
        if (decoded == null || decoded.isEmpty()) return "";
        return decoded
                .replace("0", safeDecrypt("٠", "٠"))
                .replace("1", safeDecrypt("١", "١"))
                .replace("2", safeDecrypt("٢", "٢"))
                .replace("3", safeDecrypt("٣", "٣"))
                .replace("4", safeDecrypt("٤", "٤"))
                .replace("5", safeDecrypt("٥", "٥"))
                .replace("6", safeDecrypt("٦", "٦"))
                .replace("7", safeDecrypt("٧", "٧"))
                .replace("8", safeDecrypt("٨", "٨"))
                .replace("9", safeDecrypt("٩", "٩"));
    }

    public static Bitmap generateDenseQRCode(Context context, String rawIdNumber, int width, int height) {
        String decodedId = sanitizeForDisplay(decodeValue(rawIdNumber), "");
        if (decodedId == null || decodedId.trim().isEmpty()) return null;
        String cleanId = decodedId.trim();

        synchronized (QR_CACHE_LOCK) {
            if (width <= 200 && cleanId.equals(cachedSmallQrId) && cachedSmallQrBitmap != null && !cachedSmallQrBitmap.isRecycled()) {
                return cachedSmallQrBitmap;
            }
            if (width > 200 && cleanId.equals(cachedLargeQrId) && cachedLargeQrBitmap != null && !cachedLargeQrBitmap.isRecycled()) {
                return cachedLargeQrBitmap;
            }
        }

        try {
            StringBuilder padding = new StringBuilder(150);
            for (int i = 0; i < 150; i++) padding.append(' ');

            String dataToEncode = cleanId + padding;

            Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = new QRCodeWriter().encode(dataToEncode, BarcodeFormat.QR_CODE, width, height, hints);

            int w = bitMatrix.getWidth();
            int h = bitMatrix.getHeight();
            int[] pixels = new int[w * h];
            for (int y = 0; y < h; y++) {
                int offset = y * w;
                for (int x = 0; x < w; x++) {
                    pixels[offset + x] = bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }

            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            bmp.setPixels(pixels, 0, w, 0, 0, w, h);

            if (context != null) {
                try {
                    int logoResId = context.getResources().getIdentifier("hhn_2", "drawable", context.getPackageName());
                    if (logoResId != 0) {
                        Bitmap logoBitmap = BitmapFactory.decodeResource(context.getResources(), logoResId);
                        if (logoBitmap != null && !logoBitmap.isRecycled()) {
                            Canvas canvas = new Canvas(bmp);
                            int logoWidth = w / 4;
                            int logoHeight = h / 4;
                            int logoX = (w - logoWidth) / 2;
                            int logoY = (h - logoHeight) / 2;

                            Paint whitePaint = new Paint();
                            whitePaint.setColor(Color.WHITE);
                            canvas.drawRect(logoX - 2, logoY - 2, logoX + logoWidth + 2, logoY + logoHeight + 2, whitePaint);

                            Bitmap scaledLogo = Bitmap.createScaledBitmap(logoBitmap, logoWidth, logoHeight, false);
                            canvas.drawBitmap(scaledLogo, logoX, logoY, null);
                            if (scaledLogo != logoBitmap) scaledLogo.recycle();
                        }
                    }
                } catch (Exception logoEx) {
                    Log.e(TAG, "QR center logo error", logoEx);
                }
            }

            synchronized (QR_CACHE_LOCK) {
                if (width <= 200) {
                    cachedSmallQrId = cleanId;
                    cachedSmallQrBitmap = bmp;
                } else {
                    cachedLargeQrId = cleanId;
                    cachedLargeQrBitmap = bmp;
                }
            }

            return bmp;
        } catch (Exception e) {
            Log.e(TAG, "QR generation failed", e);
            return null;
        }
    }

    public static Bitmap generateDenseQRCode(String rawIdNumber, int width, int height) {
        return generateDenseQRCode(null, rawIdNumber, width, height);
    }

    private static class IdentityPagerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private final Context context;
        private final List<Integer> pages;
        private final SharedPreferences sp;
        private final String cardType;
        private final ExecutorService cryptoExecutor;

        IdentityPagerAdapter(Context context, List<Integer> pages, SharedPreferences sp, String cardType, ExecutorService cryptoExecutor) {
            this.context = context;
            this.pages = pages;
            this.sp = sp;
            this.cardType = cardType;
            this.cryptoExecutor = cryptoExecutor;
        }

        private String getDecoded(String key, String fallback) {
            if (sp == null || key == null) return fallback;
            try {
                String raw = sp.getString(key, null);
                if (raw == null) return fallback;
                String decoded = decodeValue(raw);
                return sanitizeForDisplay(decoded, fallback);
            } catch (Throwable t) {
                return fallback;
            }
        }

        private boolean isCitizenMode() {
            return "citizen".equalsIgnoreCase(cardType);
        }

        private boolean isVisitorMode() {
            if (isCitizenMode()) return false;
            return "visitor".equalsIgnoreCase(cardType)
                    || "visitor_id".equalsIgnoreCase(cardType)
                    || "visitor_card".equalsIgnoreCase(cardType);
        }

        private void applyMagicScale(View view) {
            if (view != null) {
                view.setScaleX(1.30f);
                view.setScaleY(1.30f);
            }
        }

        private Bitmap getCachedCardBitmap(String assetPath) {
            if (ASSET_CARD_AS1.equals(assetPath)) return sCachedCardAs1;
            if (ASSET_CARD_AS2.equals(assetPath)) return sCachedCardAs2;
            if (ASSET_CARD_AS3.equals(assetPath)) return sCachedCardAs3;
            if (ASSET_CARD_PICTURE2.equals(assetPath)) return sCachedCardPicture2;
            return null;
        }

        private void storeCachedCardBitmap(String assetPath, Bitmap bmp) {
            if (ASSET_CARD_AS1.equals(assetPath)) sCachedCardAs1 = bmp;
            else if (ASSET_CARD_AS2.equals(assetPath)) sCachedCardAs2 = bmp;
            else if (ASSET_CARD_AS3.equals(assetPath)) sCachedCardAs3 = bmp;
            else if (ASSET_CARD_PICTURE2.equals(assetPath)) sCachedCardPicture2 = bmp;
        }

        private void bindEncryptedCardBackground(final RecyclerView.ViewHolder holder, final ImageView targetBg, final String assetPath) {
            if (targetBg == null || assetPath == null || assetPath.trim().isEmpty()) return;

            Bitmap cached = getCachedCardBitmap(assetPath);
            if (cached != null && !cached.isRecycled()) {
                targetBg.setColorFilter(null);
                targetBg.setImageBitmap(cached);
                return;
            }

            if (cryptoExecutor == null || cryptoExecutor.isShutdown()) return;

            final int expectedPosition = holder.getBindingAdapterPosition();
            if (expectedPosition == RecyclerView.NO_POSITION) return;

            targetBg.setTag(assetPath + ":" + expectedPosition);

            cryptoExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        final Bitmap decrypted = AesGcmImageCrypto.decryptBitmapFromAssets(context, assetPath, CARD_AES_KEY);
                        if (decrypted == null) return;
                        storeCachedCardBitmap(assetPath, decrypted);

                        if (context instanceof AppCompatActivity) {
                            final AppCompatActivity activity = (AppCompatActivity) context;
                            if (activity.isFinishing() || activity.isDestroyed()) return;

                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (activity.isFinishing() || activity.isDestroyed()) return;
                                    int currentPos = holder.getBindingAdapterPosition();
                                    Object expectedTag = assetPath + ":" + expectedPosition;
                                    if (currentPos == expectedPosition && expectedTag.equals(targetBg.getTag())) {
                                        targetBg.setColorFilter(null);
                                        targetBg.setImageBitmap(decrypted);
                                    }
                                }
                            });
                        }
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @Override
        public int getItemViewType(int position) {
            return pages.get(position);
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == 0) {
                View cardView;
                if ("license".equalsIgnoreCase(cardType)) {
                    cardView = LayoutInflater.from(parent.getContext()).inflate(R.layout.driving_license_card, parent, false);
                } else if (isCitizenMode()) {
                    int citizenResId = context.getResources().getIdentifier("national_citizen", "layout", context.getPackageName());
                    if (citizenResId == 0) {
                        citizenResId = context.getResources().getIdentifier("national_citizen_card", "layout", context.getPackageName());
                    }
                    cardView = LayoutInflater.from(parent.getContext()).inflate(
                            citizenResId != 0 ? citizenResId : R.layout.national_id_card, parent, false);
                } else if (isVisitorMode()) {
                    int visitorResId = context.getResources().getIdentifier("visitor_id", "layout", context.getPackageName());
                    if (visitorResId == 0) {
                        visitorResId = context.getResources().getIdentifier("visitor_card", "layout", context.getPackageName());
                    }
                    cardView = LayoutInflater.from(parent.getContext()).inflate(
                            visitorResId != 0 ? visitorResId : R.layout.national_id_card, parent, false);
                } else {
                    cardView = LayoutInflater.from(parent.getContext()).inflate(R.layout.national_id_card, parent, false);
                }

                FrameLayout wrapper = new FrameLayout(parent.getContext());
                wrapper.setLayoutParams(new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardParams.gravity = Gravity.CENTER;
                cardView.setLayoutParams(cardParams);

                wrapper.addView(cardView);
                applyMagicScale(wrapper);

                if ("license".equalsIgnoreCase(cardType)) return new LicenseViewHolder(wrapper, context);
                if (isCitizenMode()) return new CitizenViewHolder(wrapper, context);
                if (isVisitorMode()) return new VisitorViewHolder(wrapper);
                return new CardViewHolder(wrapper);
            } else {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.national_barcode_card, parent, false);
                view.setLayoutParams(new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                applyMagicScale(view);
                return new BarcodeViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            if (sp == null) return;
            String rawIdNumber = getDecoded("idNumber", "2473327218");
            if (rawIdNumber == null || rawIdNumber.trim().isEmpty()) rawIdNumber = "2473327218";

            String userImageSource = getDecoded("userImage", "");
            Bitmap userBitmap = null;
            if (userImageSource != null && !userImageSource.trim().isEmpty() && context instanceof NationalIdActivity) {
                userBitmap = ((NationalIdActivity) context).resolveUserBitmapSync(userImageSource.trim());
            }

            if (getItemViewType(position) == 0) {
                if (holder instanceof CitizenViewHolder) {
                    CitizenViewHolder h = (CitizenViewHolder) holder;
                    h.itemView.setVisibility(View.VISIBLE);
                    if (h.ivBg != null) bindEncryptedCardBackground(holder, h.ivBg, ASSET_CARD_AS3);
                    safeSetText(h.tvCitizenNameAr, getDecoded("nameAr", safeDecrypt("---", "")), "");
                    safeSetText(h.tvCitizenNameEn, getDecoded("nameEn", "Ali Ali Ali Qaid"), "");
                    safeSetText(h.tvCitizenIdAr, toArabicNumbers(rawIdNumber), "");
                    safeSetText(h.tvCitizenIdEn, rawIdNumber, "");

                    String birthDate = getDecoded("birthDate", "1990/01/27");
                    safeSetText(h.tvCitizenBirthAr, toArabicNumbers(birthDate), "");
                    safeSetText(h.tvCitizenBirthEn, birthDate, "");

                    String expiryDate = getDecoded("expiryDate", "1990/01/27");
                    safeSetText(h.tvCitizenExpiryAr, toArabicNumbers(expiryDate), "");
                    safeSetText(h.tvCitizenExpiryEn, expiryDate, "");

                    String defaultPlace = safeDecrypt("الرياض", "");
                    String birthPlace = getDecoded("birthPlace", getDecoded("issuePlace", defaultPlace));
                    safeSetText(h.tvCitizenBirthPlace, birthPlace, "");
                    safeSetText(h.tvCitizenCopyNumber, toArabicNumbers(getDecoded("copyNumber", "1")), "");

                    if (h.ivUserPhoto != null && userBitmap != null) {
                        h.ivUserPhoto.setTag("keepColor");
                        h.ivUserPhoto.setColorFilter(null);
                        h.ivUserPhoto.setImageBitmap(userBitmap);
                    }
                    if (h.ivQrCode != null) {
                        Bitmap smallQr = generateDenseQRCode(context, rawIdNumber, 150, 150);
                        if (smallQr != null) {
                            h.ivQrCode.setTag("keepColor");
                            h.ivQrCode.setColorFilter(null);
                            h.ivQrCode.setImageBitmap(smallQr);
                        }
                    }
                } else if (holder instanceof VisitorViewHolder) {
                    VisitorViewHolder h = (VisitorViewHolder) holder;
                    h.configureVisitorAlignment();
                    if (h.imgCardBg != null) bindEncryptedCardBackground(holder, h.imgCardBg, ASSET_CARD_AS2);
                    if (h.ivUserPhoto != null && userBitmap != null) {
                        h.ivUserPhoto.setTag("keepColor");
                        h.ivUserPhoto.setColorFilter(null);
                        h.ivUserPhoto.setImageBitmap(userBitmap);
                    }

                    String nameAr = getDecoded("nameAr", safeDecrypt("---", ""));
                    String nameEn = getDecoded("nameEn", "Ali Ali Ali Qaid");
                    String birthDate = getDecoded("birthDate", "1990/01/27");
                    String expiryDate = getDecoded("expiryDate", "1990/01/27");
                    String issueDate = getDecoded("issueDate", "1440/01/01");
                    String nationality = getDecoded("nationality", safeDecrypt("السعودية", ""));
                    String issuePlace = getDecoded("issuePlace", safeDecrypt("الرياض", ""));
                    String visitPurpose = getDecoded("visitPurpose", safeDecrypt("زيارة عائلية", ""));
                    String bloodType = getDecoded("bloodType", "");

                    if (h.tvVersionNumber != null) {
                        h.tvVersionNumber.setText("");
                        h.tvVersionNumber.setVisibility(View.GONE);
                    }
                    if (h.tvNameAr != null) { h.tvNameAr.setVisibility(View.VISIBLE); safeSetText(h.tvNameAr, nameAr, ""); }
                    if (h.tvNameEn != null) { h.tvNameEn.setVisibility(View.VISIBLE); safeSetText(h.tvNameEn, nameEn != null ? nameEn.trim().toUpperCase(Locale.ROOT) : "ALI ALI ALI QAID", ""); }
                    if (h.tvIdNumber != null) { h.tvIdNumber.setVisibility(View.VISIBLE); safeSetText(h.tvIdNumber, toArabicNumbers(rawIdNumber), ""); }
                    if (h.tvIssuePlace != null) { h.tvIssuePlace.setVisibility(View.VISIBLE); safeSetText(h.tvIssuePlace, issuePlace, ""); }
                    if (h.tvIssueDate != null) { h.tvIssueDate.setVisibility(View.VISIBLE); safeSetText(h.tvIssueDate, toArabicNumbers(issueDate), ""); }
                    if (h.tvExpiryDate != null) { h.tvExpiryDate.setVisibility(View.VISIBLE); safeSetText(h.tvExpiryDate, toArabicNumbers(expiryDate), ""); }
                    if (h.tvBirthDate != null) { h.tvBirthDate.setVisibility(View.VISIBLE); safeSetText(h.tvBirthDate, toArabicNumbers(birthDate), ""); }
                    if (h.tvNationality != null) { h.tvNationality.setVisibility(View.VISIBLE); safeSetText(h.tvNationality, nationality, ""); }
                    if (h.tvVisitPurpose != null) { h.tvVisitPurpose.setVisibility(View.VISIBLE); safeSetText(h.tvVisitPurpose, visitPurpose, ""); }
                    if (h.tvBloodType != null) {
                        String formattedBlood = formatVisitorBloodType(bloodType);
                        if (formattedBlood.isEmpty()) {
                            h.tvBloodType.setText("");
                            h.tvBloodType.setVisibility(View.GONE);
                        } else {
                            h.tvBloodType.setVisibility(View.VISIBLE);
                            safeSetText(h.tvBloodType, formattedBlood, "");
                        }
                    }
                    if (h.ivQrCode != null) {
                        Bitmap smallQr = generateDenseQRCode(context, rawIdNumber, 150, 150);
                        if (smallQr != null) {
                            h.ivQrCode.setTag("keepColor");
                            h.ivQrCode.setColorFilter(null);
                            h.ivQrCode.setImageBitmap(smallQr);
                        }
                    }
                } else if (holder instanceof CardViewHolder) {
                    CardViewHolder h = (CardViewHolder) holder;
                    if (h.ivUserPhoto != null && userBitmap != null) {
                        h.ivUserPhoto.setTag("keepColor");
                        h.ivUserPhoto.setColorFilter(null);
                        h.ivUserPhoto.setImageBitmap(userBitmap);
                    }
                    String nameAr = getDecoded("nameAr", safeDecrypt("---", ""));
                    String nameEn = getDecoded("nameEn", "AMIN SALMAN MOHAMMED ALI ALHAKAMI ALFAIFI");
                    String rawBirthDate = getDecoded("birthDate", "1990/01/27");
                    String rawExpiryDate = getDecoded("expiryDate", "2030/01/27");
                    String issuePlace = getDecoded("issuePlace", safeDecrypt("الرياض", ""));
                    String nationality = getDecoded("nationality", safeDecrypt("السعودية", ""));
                    String rawCopyNumber = getDecoded("copyNumber", "1");

                    if (h.ivBg != null) bindEncryptedCardBackground(holder, h.ivBg, ASSET_CARD_AS1);
                    safeSetText(h.tvName, nameAr, "");
                    if (h.tvNameEn != null) {
                        h.tvNameEn.setSingleLine(true);
                        h.tvNameEn.setEllipsize(TextUtils.TruncateAt.END);
                        safeSetText(h.tvNameEn, nameEn, "");
                    }
                    safeSetText(h.tvId, toArabicNumbers(rawIdNumber), "");
                    safeSetText(h.tvBirth, toArabicNumbers(rawBirthDate), "");
                    safeSetText(h.tvExpiryDate, toArabicNumbers(rawExpiryDate), "");
                    safeSetText(h.tvNationality, nationality, "");
                    if (h.tvProfession != null) { h.tvProfession.setVisibility(View.VISIBLE); safeSetText(h.tvProfession, getDecoded("profession", safeDecrypt("عامل", "")), ""); }
                    if (h.tvReligion != null) { h.tvReligion.setVisibility(View.VISIBLE); safeSetText(h.tvReligion, getDecoded("religion", safeDecrypt("الإسلام", "")), ""); }
                    if (h.tvBirthPlace != null) { h.tvBirthPlace.setVisibility(View.VISIBLE); safeSetText(h.tvBirthPlace, getDecoded("birthPlace", safeDecrypt("الرياض", "")), ""); }
                    safeSetText(h.tvIssuePlace, issuePlace, "");
                    if (h.tvEmployerId != null) { h.tvEmployerId.setVisibility(View.VISIBLE); safeSetText(h.tvEmployerId, toArabicNumbers(getDecoded("employerId", "2473327218")), ""); }
                    if (h.tvEmployerName != null) { h.tvEmployerName.setVisibility(View.VISIBLE); safeSetText(h.tvEmployerName, getDecoded("employerName", safeDecrypt("--- محمد", "")), ""); }
                    safeSetText(h.tvCopyNumber, toArabicNumbers(rawCopyNumber), "");

                    if (h.ivQrCode != null) {
                        Bitmap smallQr = generateDenseQRCode(context, rawIdNumber, 150, 150);
                        if (smallQr != null) {
                            h.ivQrCode.setTag("keepColor");
                            h.ivQrCode.setColorFilter(null);
                            h.ivQrCode.setImageBitmap(smallQr);
                        }
                    }
                } else if (holder instanceof LicenseViewHolder) {
                    LicenseViewHolder h = (LicenseViewHolder) holder;
                    if (h.ivBg != null) bindEncryptedCardBackground(holder, h.ivBg, ASSET_CARD_PICTURE2);
                    if (h.ivUserPhoto != null && userBitmap != null) {
                        h.ivUserPhoto.setTag("keepColor");
                        h.ivUserPhoto.setColorFilter(null);
                        h.ivUserPhoto.setImageBitmap(userBitmap);
                    }

                    String nameAr = getDecoded("nameAr", safeDecrypt("---", ""));
                    String nameEn = getDecoded("nameEn", "Ali Ali Ali Qaid");
                    String birthDate = getDecoded("birthDate", "1990/01/27");
                    String issueDate = getDecoded("issueDate", "1440/01/01");
                    String licenseExpiryDate = getDecoded("licenseExpiryDate", "");
                    String expiryDate = !licenseExpiryDate.trim().isEmpty() ? licenseExpiryDate : getDecoded("expiryDate", "2029/09/12");
                    String nationality = getDecoded("nationality", safeDecrypt("السعودية", ""));
                    String nationalityEn = getDecoded("nationalityEn", "");
                    if (nationalityEn.trim().isEmpty()) nationalityEn = getEnglishNationality(nationality);
                    String licenseType = getDecoded("licenseType", safeDecrypt("خصوصي", ""));
                    String licenseTypeEn = getDecoded("licenseTypeEn", "");
                    if (licenseTypeEn.trim().isEmpty()) licenseTypeEn = getEnglishLicenseType(licenseType);
                    String bloodType = getDecoded("bloodType", "A+");

                    safeSetText(h.tvNameAr, nameAr, "");
                    safeSetText(h.tvNameEn, nameEn, "");
                    safeSetText(h.tvIdNumberAr, toArabicNumbers(rawIdNumber), "");
                    safeSetText(h.tvIdNumberEn, rawIdNumber, "");
                    safeSetText(h.tvBirthDateAr, toArabicNumbers(birthDate), "");
                    safeSetText(h.tvBirthDateEn, birthDate, "");
                    safeSetText(h.tvIssueDateAr, toArabicNumbers(issueDate), "");
                    safeSetText(h.tvIssueDateEn, issueDate, "");
                    safeSetText(h.tvExpiryDateAr, toArabicNumbers(expiryDate), "");
                    safeSetText(h.tvExpiryDateEn, expiryDate, "");
                    safeSetText(h.tvNationalityAr, nationality, "");
                    safeSetText(h.tvNationalityEn, nationalityEn, "");
                    safeSetText(h.tvLicenseTypeAr, licenseType, "");
                    safeSetText(h.tvLicenseTypeEn, licenseTypeEn, "");
                    safeSetText(h.tvBloodTypeAr, bloodType, "");
                    safeSetText(h.tvBloodTypeEn, bloodType, "");

                    if (h.ivQrCode != null) {
                        Bitmap smallQr = generateDenseQRCode(context, rawIdNumber, 150, 150);
                        if (smallQr != null) {
                            h.ivQrCode.setTag("keepColor");
                            h.ivQrCode.setColorFilter(null);
                            h.ivQrCode.setImageBitmap(smallQr);
                        }
                    }
                }
            } else {
                BarcodeViewHolder h = (BarcodeViewHolder) holder;
                if (h.ivLargeBarcode != null) {
                    Bitmap largeQr = generateDenseQRCode(context, rawIdNumber, 400, 400);
                    if (largeQr != null) {
                        h.ivLargeBarcode.setTag("keepColor");
                        h.ivLargeBarcode.setColorFilter(null);
                        h.ivLargeBarcode.setImageBitmap(largeQr);
                    }
                }
            }
        }

        @Override
        public int getItemCount() {
            return pages == null ? 0 : pages.size();
        }

        static class CitizenViewHolder extends RecyclerView.ViewHolder {
            TextView tvCitizenNameAr, tvCitizenNameEn, tvCitizenIdAr, tvCitizenIdEn;
            TextView tvCitizenBirthAr, tvCitizenBirthEn, tvCitizenExpiryAr, tvCitizenExpiryEn;
            TextView tvCitizenBirthPlace, tvCitizenCopyNumber;
            ImageView ivQrCode, ivUserPhoto, ivBg;

            CitizenViewHolder(View itemView, Context context) {
                super(itemView);
                tvCitizenNameAr = itemView.findViewById(R.id.tv_citizen_name_ar);
                tvCitizenNameEn = itemView.findViewById(R.id.tv_citizen_name_en);
                tvCitizenIdAr = itemView.findViewById(R.id.tv_citizen_id_number);
                tvCitizenIdEn = itemView.findViewById(R.id.tv_citizen_id_number_en);
                tvCitizenBirthAr = itemView.findViewById(R.id.tv_citizen_birth_date);
                tvCitizenBirthEn = itemView.findViewById(R.id.tv_citizen_birth_date_en);
                tvCitizenExpiryAr = itemView.findViewById(R.id.tv_citizen_expiry_date);
                tvCitizenExpiryEn = itemView.findViewById(R.id.tv_citizen_expiry_date_en);
                tvCitizenBirthPlace = itemView.findViewById(R.id.tv_citizen_birth_place);
                tvCitizenCopyNumber = itemView.findViewById(R.id.tv_citizen_copy_number);
                ivQrCode = itemView.findViewById(R.id.img_citizen_qrcode);
                ivUserPhoto = itemView.findViewById(R.id.img_citizen_user_photo);
                ivBg = itemView.findViewById(R.id.img_citizen_card_bg);

                try {
                    FrameLayout frameLayout = itemView.findViewById(R.id.frame_layout4);
                    if (frameLayout != null && frameLayout.getChildCount() == 1) {
                        ImageView logoView = new ImageView(context);
                        int size = (int) dpToPx(context, 10);
                        FrameLayout.LayoutParams logoParams = new FrameLayout.LayoutParams(size, size);
                        logoParams.gravity = Gravity.CENTER;
                        logoView.setLayoutParams(logoParams);
                        logoView.setBackgroundColor(Color.WHITE);
                        logoView.setImageResource(R.drawable.hhn_2);
                        logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        frameLayout.addView(logoView);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Citizen logo attach error", e);
                }
            }
        }

        static class CardViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvNameEn, tvId, tvBirth, tvNationality, tvProfession;
            TextView tvReligion, tvBirthPlace, tvExpiryDate, tvCopyNumber;
            TextView tvIssuePlace, tvEmployerId, tvEmployerName;
            ImageView ivQrCode, ivUserPhoto, ivBg;

            CardViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvCardNameHome);
                tvNameEn = itemView.findViewById(R.id.tvCardNameEn);
                tvId = itemView.findViewById(R.id.tvCardIdHome);
                tvBirth = itemView.findViewById(R.id.tvCardBirthDate);
                tvNationality = itemView.findViewById(R.id.tvCardNationality);
                tvProfession = itemView.findViewById(R.id.tvCardProfession);
                tvReligion = itemView.findViewById(R.id.tvCardReligion);
                tvBirthPlace = itemView.findViewById(R.id.tvCardBirthPlace);
                tvExpiryDate = itemView.findViewById(R.id.tvCardExpiryDate);
                tvCopyNumber = itemView.findViewById(R.id.tvCardCopyNumber);
                tvIssuePlace = itemView.findViewById(R.id.tvCardIssuePlace);
                tvEmployerId = itemView.findViewById(R.id.tvCardEmployerId);
                tvEmployerName = itemView.findViewById(R.id.tvCardEmployerName);
                ivQrCode = itemView.findViewById(R.id.imageview_qrcode);
                ivUserPhoto = itemView.findViewById(R.id.imageview_id_photo);
                ivBg = itemView.findViewById(R.id.ivDocument1Background);
                if (ivBg == null) ivBg = itemView.findViewById(R.id.img_card_bg);
            }
        }

        static class VisitorViewHolder extends RecyclerView.ViewHolder {
            TextView tvNameAr, tvNameEn, tvIdNumber, tvIssuePlace, tvIssueDate, tvExpiryDate, tvBirthDate, tvNationality, tvVisitPurpose, tvBloodType, tvVersionNumber;
            ImageView ivQrCode, ivUserPhoto, imgCardBg;

            @SuppressWarnings("unchecked")
            private <T extends View> T resolveSlot(View root, String slotName, int fallbackId) {
                if (root == null) return null;
                Context ctx = root.getContext();
                if (ctx != null && slotName != null && !slotName.isEmpty()) {
                    int resId = ctx.getResources().getIdentifier(slotName, "id", ctx.getPackageName());
                    if (resId != 0) {
                        View found = root.findViewById(resId);
                        if (found != null) return (T) found;
                    }
                }
                return fallbackId != 0 ? (T) root.findViewById(fallbackId) : null;
            }

            void configureVisitorAlignment() {
                if (tvVersionNumber != null) {
                    tvVersionNumber.setText("");
                    tvVersionNumber.setVisibility(View.GONE);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    TextView[] rtlFields = new TextView[]{
                            tvNameAr, tvIdNumber, tvIssuePlace, tvIssueDate,
                            tvExpiryDate, tvBirthDate, tvNationality, tvVisitPurpose
                    };
                    for (TextView tv : rtlFields) if (tv != null) tv.setTextDirection(View.TEXT_DIRECTION_RTL);

                    TextView[] ltrFields = new TextView[]{tvNameEn, tvBloodType};
                    for (TextView tv : ltrFields) if (tv != null) tv.setTextDirection(View.TEXT_DIRECTION_LTR);
                }
            }

            VisitorViewHolder(View itemView) {
                super(itemView);
                tvNameAr = resolveSlot(itemView, "txt_slot_02", R.id.tv_name_ar);
                if (tvNameAr == null) tvNameAr = itemView.findViewById(R.id.tvCardNameHome);
                tvNameEn = resolveSlot(itemView, "txt_slot_03", R.id.tv_name_en);
                if (tvNameEn == null) tvNameEn = itemView.findViewById(R.id.tvCardNameEn);
                tvIdNumber = resolveSlot(itemView, "txt_slot_04", R.id.tv_id_number);
                if (tvIdNumber == null) tvIdNumber = itemView.findViewById(R.id.tvCardIdHome);
                tvIssuePlace = resolveSlot(itemView, "txt_slot_05", R.id.tv_issue_place);
                if (tvIssuePlace == null) tvIssuePlace = itemView.findViewById(R.id.tvCardIssuePlace);
                tvIssueDate = resolveSlot(itemView, "txt_slot_06", R.id.tv_issue_date);
                tvExpiryDate = resolveSlot(itemView, "txt_slot_07", R.id.tv_expiry_date);
                if (tvExpiryDate == null) tvExpiryDate = itemView.findViewById(R.id.tvCardExpiryDate);
                tvBirthDate = resolveSlot(itemView, "txt_slot_08", R.id.tv_birth_date);
                if (tvBirthDate == null) tvBirthDate = itemView.findViewById(R.id.tvCardBirthDate);
                tvNationality = resolveSlot(itemView, "txt_slot_09", R.id.tv_nationality);
                if (tvNationality == null) tvNationality = itemView.findViewById(R.id.tvCardNationality);
                tvVisitPurpose = resolveSlot(itemView, "txt_slot_10", R.id.tv_visit_purpose);
                tvBloodType = resolveSlot(itemView, "txt_slot_11", R.id.tv_blood_type);
                tvVersionNumber = resolveSlot(itemView, "txt_slot_01", R.id.tv_version_number);
                if (tvVersionNumber == null) tvVersionNumber = itemView.findViewById(R.id.tvCardCopyNumber);
                ivQrCode = resolveSlot(itemView, "img_slot_matrix", R.id.img_visitor_qrcode);
                if (ivQrCode == null) ivQrCode = itemView.findViewById(R.id.imageview_qrcode);
                ivUserPhoto = resolveSlot(itemView, "img_slot_primary", R.id.img_user_photo);
                if (ivUserPhoto == null) ivUserPhoto = itemView.findViewById(R.id.imageview_id_photo);
                imgCardBg = resolveSlot(itemView, "img_layer_base", R.id.img_card_bg);
                if (imgCardBg == null) imgCardBg = itemView.findViewById(R.id.ivDocument1Background);
                configureVisitorAlignment();
            }
        }

        static class LicenseViewHolder extends RecyclerView.ViewHolder {
            TextView tvNameAr, tvNameEn, tvIdNumberAr, tvIdNumberEn, tvBirthDateAr, tvBirthDateEn;
            TextView tvIssueDateAr, tvIssueDateEn, tvExpiryDateAr, tvExpiryDateEn;
            TextView tvNationalityAr, tvNationalityEn, tvLicenseTypeAr, tvLicenseTypeEn;
            TextView tvBloodTypeAr, tvBloodTypeEn;
            ImageView ivQrCode, ivUserPhoto, ivBg;

            LicenseViewHolder(View itemView, Context context) {
                super(itemView);
                tvNameAr = itemView.findViewById(R.id.tvLicenseNameAr);
                tvNameEn = itemView.findViewById(R.id.tvLicenseNameEn);
                tvIdNumberAr = itemView.findViewById(R.id.tvLicenseIdNumberAr);
                tvIdNumberEn = itemView.findViewById(R.id.tvLicenseIdNumberEn);
                tvBirthDateAr = itemView.findViewById(R.id.tvLicenseBirthDateAr);
                tvBirthDateEn = itemView.findViewById(R.id.tvLicenseBirthDateEn);
                tvIssueDateAr = itemView.findViewById(R.id.tvLicenseIssueDateAr);
                tvIssueDateEn = itemView.findViewById(R.id.tvLicenseIssueDateEn);
                tvExpiryDateAr = itemView.findViewById(R.id.tvLicenseExpiryDateAr);
                tvExpiryDateEn = itemView.findViewById(R.id.tvLicenseExpiryDateEn);
                tvNationalityAr = itemView.findViewById(R.id.tvLicenseNationalityAr);
                tvNationalityEn = itemView.findViewById(R.id.tvLicenseNationalityEn);
                tvLicenseTypeAr = itemView.findViewById(R.id.tvLicenseTypeAr);

                int tv31Id = context.getResources().getIdentifier("textview31", "id", context.getPackageName());
                tvLicenseTypeEn = tv31Id != 0 ? (TextView) itemView.findViewById(tv31Id) : null;
                if (tvLicenseTypeEn == null) tvLicenseTypeEn = itemView.findViewById(R.id.tvLicenseTypeEn);

                tvBloodTypeAr = itemView.findViewById(R.id.tvLicenseBloodTypeAr);
                tvBloodTypeEn = itemView.findViewById(R.id.tvLicenseBloodTypeEn);
                ivQrCode = itemView.findViewById(R.id.imageview_license_barcode);
                ivUserPhoto = itemView.findViewById(R.id.imageview_license_photo);

                int doc2Id = context.getResources().getIdentifier("ivDocument2", "id", context.getPackageName());
                if (doc2Id != 0) ivBg = itemView.findViewById(doc2Id);
                if (ivBg == null) {
                    int licBgId = context.getResources().getIdentifier("img_license_bg", "id", context.getPackageName());
                    if (licBgId != 0) ivBg = itemView.findViewById(licBgId);
                }
                if (ivBg == null) {
                    int licBgAltId = context.getResources().getIdentifier("ivLicenseBackground", "id", context.getPackageName());
                    if (licBgAltId != 0) ivBg = itemView.findViewById(licBgAltId);
                }
            }
        }

        static class BarcodeViewHolder extends RecyclerView.ViewHolder {
            ImageView ivLargeBarcode;
            BarcodeViewHolder(View itemView) {
                super(itemView);
                ivLargeBarcode = itemView.findViewById(R.id.imageview12);
            }
        }
    }
}
