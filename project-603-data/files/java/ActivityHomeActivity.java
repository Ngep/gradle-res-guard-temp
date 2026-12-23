package com.mhd.absher;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.widget.ImageViewCompat;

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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.droidsonroids.gif.GifDrawable;

public class ActivityHomeActivity extends AppCompatActivity {

    private static final String TAG = "ActivityHomeActivity";

    private static final String FIREBASE_DB_URL = safeDecrypt(
            "95GvAdPj3ORcmEGQ:e45kr84BMZx2DRnza0G8Eu26TQzTTf9NIYaM826R416gLW1BQlKTH0QmlTG6ZQSjlOFHqbl14T3ZhzkXFmDxHSpTpTVvMtW/bk3dECbI0VtLFQk=",
            "");

    private static final int COLOR_HEADER_GREEN_NIGHT = Color.parseColor("#0A6839");
    private static final int COLOR_HEADER_GREEN_DAY = Color.parseColor("#0C7A4A");
    private static final int COLOR_QUICK_BG_DAY = Color.parseColor("#E9F7F0");
    private static final int COLOR_DARK_SCREEN_BG = Color.parseColor("#14171A");
    private static final int COLOR_DARK_TEXT_PRIMARY = Color.WHITE;
    private static final int COLOR_DARK_TEXT_SECONDARY = Color.parseColor("#C8CED4");
    private static final int COLOR_LIGHT_TEXT_PRIMARY = Color.parseColor("#111111");
    private static final int COLOR_LIGHT_TEXT_SECONDARY = Color.parseColor("#555555");
    private static final int COLOR_LIGHT_TEXT_MUTED = Color.parseColor("#777777");

    private static final long DOCS_NAV_DELAY_MS = 3000L;
    private static final long CARD_NAV_DELAY_MS = 3500L;
    private static final int USER_IMAGE_MAX_SIDE_PX = 800;
    private static final int REQ_LOCATION_ACTIVATION_SITES = 9041;

    private static final String CARDS_FOLDER = "sys_cache_42x";
    private static final String ASSET_CARD_AS1 = CARDS_FOLDER + "/as1.bin";
    private static final String ASSET_CARD_AS2 = CARDS_FOLDER + "/as2.bin";
    private static final String ASSET_CARD_AS3 = CARDS_FOLDER + "/as3.bin";
    private static final String ASSET_CARD_PICTURE2 = CARDS_FOLDER + "/picture2.bin";
    private static final byte[] CARD_AES_KEY = new byte[]{
            0x12, 0x34, 0x56, 0x78, (byte) 0x9A, (byte) 0xBC, (byte) 0xDE, (byte) 0xF0,
            0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, (byte) 0x88,
            0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08,
            0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10
    };

    private static final Pattern DRIVE_FILE_PATTERN =
            Pattern.compile("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)");
    private static final Pattern DRIVE_QUERY_PATTERN =
            Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)");

    private static final String[] ARABIC_DIGITS = new String[10];

    static {
        ARABIC_DIGITS[0] = safeDecrypt("jYp1RYwYMBHGQBkN:WnNgrmXw8ip+4iS/eA8T1b+T", "٠");
        ARABIC_DIGITS[1] = safeDecrypt("7DNutlOZJcFZMOYb:QfP/ddBgOikqhoN/vuF77HPw", "١");
        ARABIC_DIGITS[2] = safeDecrypt("Vb3d+lRf78AVP5Dd:wDDPFkbuaXXn3dMnu60lIZEz", "٢");
        ARABIC_DIGITS[3] = safeDecrypt("KLfePW64gTrNCLLx:yKIiIBoVsCe7JYACK0KzJ1AO", "٣");
        ARABIC_DIGITS[4] = safeDecrypt("Y7zPiNYXfy/DbH+T:rXOwA71KaEsZhDd38oAn8wmG", "٤");
        ARABIC_DIGITS[5] = safeDecrypt("hNzLbY8ZbHF/mqTg:kUqBT7j68uqPWSAb2IF95jud", "٥");
        ARABIC_DIGITS[6] = safeDecrypt("CkM+15gzLzfJQL4D:LzrlKfLP55jLcHYkRWnMtj6T", "٦");
        ARABIC_DIGITS[7] = safeDecrypt("IVNNE/1VbKDlGhlP:VdpmFVyWR2Clr+eVIECBAJsz", "٧");
        ARABIC_DIGITS[8] = safeDecrypt("sgZrvEtr0pf1WpTb:C6UhiVuIRvEwoM7FQ7i5FguF", "٨");
        ARABIC_DIGITS[9] = safeDecrypt("7jVb6wuHwT7O8Exu:lrxr+6rSVZWwDjys9LZ2JKrm", "٩");
    }

    private DatabaseReference dbRef;
    private ValueEventListener userDataListener;
    private boolean isListenerAttached = false;
    private boolean isNavigatingToBlocked = false;
    private boolean isFirstResume = true;

    private volatile boolean mShowCitizenId = false;
    private volatile boolean mShowResidentId = false;
    private volatile boolean mShowVisitorId = false;
    private volatile boolean mShowLicense = false;
    private volatile boolean mVisitorNotifDismissed = false;

    private final Handler mainUiHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingDocsNavigationRunnable = null;
    private GifDrawable activeLoadingGifDrawable = null;
    private View resolvedLoadingOverlay = null;

    private Runnable pendingCardNavigationRunnable = null;
    private GifDrawable activeCardLoadingGifDrawable = null;
    private FrameLayout inlineCardLoadingContainer = null;
    private volatile boolean isCardLoadingActive = false;

    private final ExecutorService cardCryptoExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService qrGeneratorExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService userImageExecutor = Executors.newSingleThreadExecutor();

    private volatile boolean isCard1EncryptedLoaded = false;
    private volatile boolean isCardVisitorEncryptedLoaded = false;
    private volatile boolean isCard3EncryptedLoaded = false;
    private volatile boolean isCard2EncryptedLoaded = false;

    private volatile String lastGeneratedQrId = "";
    private volatile Bitmap cachedQrBitmap = null;

    private final Object cacheLock = new Object();
    private final Map<String, String> lastRawFirebaseCache = new HashMap<>();
    private final Map<String, String> decryptedFieldCache = new HashMap<>();

    private final LruCache<String, Bitmap> userImageMemoryCache = new LruCache<String, Bitmap>(
            Math.max(2 * 1024, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16))) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value == null ? 0 : value.getByteCount() / 1024;
        }
    };
    private CustomTarget<Bitmap> userImageGlideTarget = null;
    private final AtomicReference<String> currentUserImageRequest = new AtomicReference<String>("");

    private static final class UserUiModel {
        final String nameAr, nameEn, idNumber, birthDate, nationality, nationalityEn;
        final String profession, expiryDate, effectiveLicenseExpiry, copyNumber, religion;
        final String employerId, issuePlace, employerName, birthPlace;
        final String licenseType, licenseTypeEn, bloodType, issueDate, userImage, visitPurpose;
        final CardFlags flags;

        UserUiModel(String nameAr, String nameEn, String idNumber, String birthDate,
                    String nationality, String nationalityEn, String profession, String expiryDate,
                    String effectiveLicenseExpiry, String copyNumber, String religion,
                    String employerId, String issuePlace, String employerName, String birthPlace,
                    String licenseType, String licenseTypeEn, String bloodType, String issueDate,
                    String userImage, String visitPurpose, CardFlags flags) {
            this.nameAr = nameAr;
            this.nameEn = nameEn;
            this.idNumber = idNumber;
            this.birthDate = birthDate;
            this.nationality = nationality;
            this.nationalityEn = nationalityEn;
            this.profession = profession;
            this.expiryDate = expiryDate;
            this.effectiveLicenseExpiry = effectiveLicenseExpiry;
            this.copyNumber = copyNumber;
            this.religion = religion;
            this.employerId = employerId;
            this.issuePlace = issuePlace;
            this.employerName = employerName;
            this.birthPlace = birthPlace;
            this.licenseType = licenseType;
            this.licenseTypeEn = licenseTypeEn;
            this.bloodType = bloodType;
            this.issueDate = issueDate;
            this.userImage = userImage;
            this.visitPurpose = visitPurpose;
            this.flags = flags;
        }
    }

    private static String safeDecrypt(String payload, String fallback) {
        try {
            String decrypted = SharedAesGcmHelper.decrypt(payload);
            return decrypted != null ? decrypted : fallback;
        } catch (Throwable t) {
            Log.w(TAG, "safeDecrypt failed", t);
            return fallback;
        }
    }

    private boolean isActivityDead() {
        return isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed());
    }

    private void putSecure(SharedPreferences.Editor editor, String key, String value) {
        if (editor == null || key == null) return;

        if (value == null) {
            editor.remove(key);
            synchronized (cacheLock) {
                decryptedFieldCache.remove(key);
            }
            return;
        }

        try {
            String encrypted = CryptoHelper.encrypt(value);

            if (encrypted != null && !encrypted.isEmpty()
                    && !encrypted.equals(value)) {
                editor.putString(key, encrypted);

                synchronized (cacheLock) {
                    decryptedFieldCache.put(key, value);
                }
            } else {
                Log.e(TAG, "Encryption failed; value not stored for key: " + key);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Encryption failed; value not stored for key: " + key, t);
        }
    }

    private String getSecure(SharedPreferences sp, String key, String defaultValue) {
        if (sp == null || key == null) return defaultValue;
        String raw = sp.getString(key, null);
        if (raw == null) return defaultValue;

        String cacheKey = key + ":" + raw.hashCode();
        synchronized (cacheLock) {
            String cached = decryptedFieldCache.get(cacheKey);
            if (cached != null) return cached;
        }

        try {
            String decrypted = CryptoHelper.decrypt(raw);
            String resolved = decrypted != null ? decrypted : defaultValue;
            synchronized (cacheLock) {
                decryptedFieldCache.put(cacheKey, resolved);
            }
            return resolved;
        } catch (Exception e) {
            Log.w(TAG, "Decrypt failed for key: " + key, e);
            return raw;
        }
    }

    private boolean persistIfChanged(SharedPreferences.Editor editor, String prefKey, String newValue) {
        if (newValue == null) return false;
        synchronized (cacheLock) {
            String prev = lastRawFirebaseCache.get(prefKey);
            if (newValue.equals(prev)) {
                return false;
            }
            lastRawFirebaseCache.put(prefKey, newValue);
        }
        putSecure(editor, prefKey, newValue);
        return true;
    }

    private static boolean parseControlFlag(DataSnapshot snapshot, boolean defaultValue, String... keys) {
        if (snapshot == null || keys == null) return defaultValue;
        for (String key : keys) {
            if (key != null && snapshot.hasChild(key)) {
                Object val = snapshot.child(key).getValue();
                if (val == null) return false;
                if (val instanceof Boolean) return (Boolean) val;
                if (val instanceof Number) return ((Number) val).intValue() != 0;
                String str = String.valueOf(val).trim().toLowerCase(Locale.ROOT);
                return "true".equals(str) || "1".equals(str) || "yes".equals(str)
                        || "on".equals(str) || "enabled".equals(str);
            }
        }
        return defaultValue;
    }

    private String getSafeString(DataSnapshot snapshot, String... keys) {
        for (String key : keys) {
            if (snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                return String.valueOf(snapshot.child(key).getValue());
            }
        }
        return null;
    }

    private static final class CardFlags {
        final boolean citizen;
        final boolean resident;
        final boolean visitor;
        final boolean license;

        CardFlags(boolean citizen, boolean resident, boolean visitor, boolean license) {
            this.citizen = citizen;
            this.resident = resident;
            this.visitor = visitor;
            this.license = license;
        }

        static CardFlags fromCardType(String rawType) {
            String t = rawType == null ? "" : rawType.trim().toLowerCase(Locale.ROOT);
            return new CardFlags(
                    "citizen".equals(t) || "as3".equals(t),
                    "resident".equals(t) || "id".equals(t) || "as1".equals(t),
                    "visitor".equals(t) || "as2".equals(t),
                    "license".equals(t) || "picture2".equals(t));
        }
    }

    private CardFlags readStoredCardFlags(SharedPreferences sp) {
        boolean hasSavedPrefs = sp.contains("showCitizenId")
                || sp.contains("showResidentId")
                || sp.contains("showVisitorId")
                || sp.contains("showLicense");
        if (hasSavedPrefs) {
            return new CardFlags(
                    sp.getBoolean("showCitizenId", false),
                    sp.getBoolean("showResidentId", false),
                    sp.getBoolean("showVisitorId", false),
                    sp.getBoolean("showLicense", false));
        }
        return CardFlags.fromCardType(getSecure(sp, "cardType", ""));
    }

    private boolean isVisitorOnlyModeActive(boolean citizen, boolean resident, boolean visitor, boolean license) {
        return visitor && !citizen && !resident && !license;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            int tm = ThemeEngine.getMode(this);
            AppCompatDelegate.setDefaultNightMode(
                    tm == 1 ? AppCompatDelegate.MODE_NIGHT_NO :
                            tm == 2 ? AppCompatDelegate.MODE_NIGHT_YES :
                                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        } catch (Throwable ignored) {
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1
                && getWindow() != null && getWindow().getDecorView() != null) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        setupBackNavigation();
        SessionKeepAliveHelper.markForegroundHome(getApplicationContext());

        applyInstantSavedCardsVisibility();
        protectOfficialCardsAndHeader();
        initEncryptedCardBackgrounds();
        configureVisitorCardLayoutAlignment();
        setupSharedPreferencesAndUIAsync();
        checkNetworkAndSyncData();
        setupClickListeners();
        checkAndApplyDocsOnlyMode();
        applyHomeThemeSafe();
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isCardLoadingActive) {
                    hideInlineCardLoadingSafely(true);
                    return;
                }
                if (getIntent() != null && getIntent().getBooleanExtra("SHOW_DOCS_ONLY", false)) {
                    finish();
                } else {
                    Intent intentBack = new Intent(ActivityHomeActivity.this, OtpActivity.class);
                    intentBack.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intentBack);
                    finish();
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        attachFirebaseListener();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessionKeepAliveHelper.markForegroundHome(getApplicationContext());
        hideLoadingOverlaySafely();
        hideInlineCardLoadingSafely(false);

        if (isFirstResume) {
            isFirstResume = false;
            applyHomeThemeSafe();
            return;
        }

        protectOfficialCardsAndHeader();
        initEncryptedCardBackgrounds();
        configureVisitorCardLayoutAlignment();
        applyHomeThemeSafe();
    }

    @Override
    protected void onStop() {
        detachFirebaseListener();
        cancelPendingNavigationRunnables();
        hideLoadingOverlaySafely();
        hideInlineCardLoadingSafely(false);
        SessionKeepAliveHelper.markBackgroundLeave(getApplicationContext());
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        detachFirebaseListener();
        cancelPendingNavigationRunnables();
        hideLoadingOverlaySafely();
        hideInlineCardLoadingSafely(false);
        mainUiHandler.removeCallbacksAndMessages(null);
        clearUserImageGlideTarget();

        synchronized (cacheLock) {
            cachedQrBitmap = null;
            lastGeneratedQrId = "";
            userImageMemoryCache.evictAll();
            decryptedFieldCache.clear();
        }

        cardCryptoExecutor.shutdownNow();
        userImageExecutor.shutdownNow();
        qrGeneratorExecutor.shutdownNow();
        super.onDestroy();
    }

    private void cancelPendingNavigationRunnables() {
        if (pendingDocsNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingDocsNavigationRunnable);
            pendingDocsNavigationRunnable = null;
        }
        if (pendingCardNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingCardNavigationRunnable);
            pendingCardNavigationRunnable = null;
        }
    }

    private void attachFirebaseListener() {
        if (dbRef != null && userDataListener != null && !isListenerAttached && !isNavigatingToBlocked) {
            try {
                dbRef.addValueEventListener(userDataListener);
                isListenerAttached = true;
            } catch (Exception e) {
                Log.e(TAG, "Failed to attach Firebase listener", e);
            }
        }
    }

    private void detachFirebaseListener() {
        if (dbRef != null && userDataListener != null && isListenerAttached) {
            try {
                dbRef.removeEventListener(userDataListener);
            } catch (Exception e) {
                Log.w(TAG, "Failed to detach Firebase listener", e);
            }
            isListenerAttached = false;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_LOCATION_ACTIVATION_SITES) return;

        boolean fineGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            openAbsherActivationSitesScreen(fineGranted);
        } else {
            boolean permanentlyDenied = !ActivityCompat.shouldShowRequestPermissionRationale(
                    this, Manifest.permission.ACCESS_FINE_LOCATION);
            toast(permanentlyDenied
                    ? "يرجى تفعيل صلاحية الموقع من إعدادات الجهاز لعرض المواقع القريبة"
                    : "لم يتم منح إذن الموقع الجغرافي");
        }
    }

    private void handleAbsherActivationSitesClick() {
        if (isActivityDead()) return;

        boolean fineGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            openAbsherActivationSitesScreen(fineGranted);
            return;
        }

        ActivityCompat.requestPermissions(
                this,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                REQ_LOCATION_ACTIVATION_SITES
        );
    }

    private void openAbsherActivationSitesScreen(boolean highAccuracy) {
        String[] candidates = new String[]{
                "AbsherActivationSitesActivity",
                "absher_activation_sitesActivity",
                "ServicesActivity"
        };
        for (String name : candidates) {
            Class<?> cls = resolveActivityClass(name);
            if (cls == null) continue;
            try {
                Intent intent = new Intent(this, cls);
                intent.putExtra("high_accuracy", highAccuracy);
                startActivity(intent);
                return;
            } catch (ActivityNotFoundException e) {
                Log.w(TAG, "Activity not declared in manifest: " + cls.getName());
            }
        }
        toast("مواقع تفعيل أبشر");
    }

    private void applyInstantSavedCardsVisibility() {
        SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);
        CardFlags f = readStoredCardFlags(sp);
        applyCardsVisibilityImmediate(f.citizen, f.resident, f.visitor, f.license);
    }

    private void refreshHeaderIconsAppearance(boolean isVisitorMode, boolean isDark) {
        ImageView ivBell = findViewById(R.id.ivBell);
        ImageView ivSettings = findViewById(R.id.ivSettings);
        ImageView ivVisitorSearch = findViewById(R.id.ivVisitorSearch);

        int iconTintColor = isDark ? Color.WHITE : COLOR_HEADER_GREEN_DAY;
        ColorStateList tintList = ColorStateList.valueOf(iconTintColor);

        if (ivBell != null) {
            ivBell.setTag("keepColor");
            ivBell.setVisibility(isVisitorMode ? View.GONE : View.VISIBLE);
            if (!isVisitorMode) {
                ivBell.setAlpha(1.0f);
                ivBell.clearColorFilter();
                ImageViewCompat.setImageTintList(ivBell, tintList);
            }
        }

        if (ivSettings != null) {
            ivSettings.setTag("keepColor");
            ivSettings.setVisibility(View.VISIBLE);
            ivSettings.setAlpha(1.0f);
            ivSettings.clearColorFilter();
            ImageViewCompat.setImageTintList(ivSettings, tintList);

            ViewGroup.LayoutParams raw = ivSettings.getLayoutParams();
            if (raw instanceof RelativeLayout.LayoutParams) {
                RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) raw;
                if (isVisitorMode) {
                    removeStartEndRule(lp, RelativeLayout.RIGHT_OF);
                    removeStartEndRule(lp, RelativeLayout.END_OF);
                    lp.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
                    lp.leftMargin = dpToPx(16);
                } else {
                    removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_LEFT);
                    removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_START);
                    lp.addRule(RelativeLayout.RIGHT_OF, R.id.ivBell);
                    lp.leftMargin = dpToPx(6);
                }
                ivSettings.setLayoutParams(lp);
            }
            ivSettings.bringToFront();
        }

        if (ivVisitorSearch != null) {
            ivVisitorSearch.setTag("keepColor");
            ivVisitorSearch.setVisibility(isVisitorMode ? View.VISIBLE : View.GONE);
            if (isVisitorMode) {
                ivVisitorSearch.setAlpha(1.0f);
                ivVisitorSearch.clearColorFilter();
                ImageViewCompat.setImageTintList(ivVisitorSearch, tintList);

                ViewGroup.LayoutParams raw = ivVisitorSearch.getLayoutParams();
                if (raw instanceof RelativeLayout.LayoutParams) {
                    RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) raw;
                    removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_LEFT);
                    removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_START);
                    removeStartEndRule(lp, RelativeLayout.END_OF);
                    lp.addRule(RelativeLayout.RIGHT_OF, R.id.ivSettings);
                    lp.leftMargin = dpToPx(8);
                    ivVisitorSearch.setLayoutParams(lp);
                }
                ivVisitorSearch.bringToFront();
            }
        }
    }

    private static void removeStartEndRule(RelativeLayout.LayoutParams lp, int rule) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            lp.removeRule(rule);
        }
    }

    private void applyVisitorMode(boolean isVisitorMode) {
        if (isActivityDead()) return;
        if (getIntent() != null && getIntent().getBooleanExtra("SHOW_DOCS_ONLY", false)) return;

        refreshHeaderIconsAppearance(isVisitorMode, isDarkThemeActive());

        setVisibility(R.id.surveyCard, !isVisitorMode);
        setVisibility(R.id.visitorNotificationCard, isVisitorMode && !mVisitorNotifDismissed);
        setVisibility(R.id.searchBox, !isVisitorMode);
        setVisibility(R.id.tvShowAllDocs, !isVisitorMode);
        setVisibility(R.id.linear28, !isVisitorMode);
        setVisibility(R.id.bottomNav, !isVisitorMode);
        setVisibility(R.id.quickSection, !isVisitorMode);
        setVisibility(R.id.linear22, !isVisitorMode);
        setVisibility(R.id.visitorServicesSection, isVisitorMode);

        View scrollHome = findViewById(R.id.scrollHome);
        if (scrollHome != null && scrollHome.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) scrollHome.getLayoutParams();
            if (isVisitorMode) {
                removeStartEndRule(lp, RelativeLayout.ABOVE);
                lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
            } else {
                removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_BOTTOM);
                lp.addRule(RelativeLayout.ABOVE, R.id.bottomNav);
            }
            scrollHome.setLayoutParams(lp);
        }

        View scrollContent = findViewById(R.id.linear18);
        if (scrollContent != null) {
            scrollContent.setPadding(
                    scrollContent.getPaddingLeft(),
                    scrollContent.getPaddingTop(),
                    scrollContent.getPaddingRight(),
                    dpToPx(isVisitorMode ? 88 : 18));
        }

        View btnChat = findViewById(R.id.btnChat);
        if (btnChat != null && btnChat.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) btnChat.getLayoutParams();
            if (isVisitorMode) {
                removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_RIGHT);
                removeStartEndRule(lp, RelativeLayout.ABOVE);
                removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_END);
                lp.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
                lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                lp.leftMargin = dpToPx(16);
                lp.rightMargin = 0;
                lp.bottomMargin = dpToPx(20);
            } else {
                removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_LEFT);
                removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_BOTTOM);
                removeStartEndRule(lp, RelativeLayout.ALIGN_PARENT_START);
                lp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
                lp.addRule(RelativeLayout.ABOVE, R.id.bottomNav);
                lp.rightMargin = dpToPx(14);
                lp.leftMargin = 0;
                lp.bottomMargin = dpToPx(12);
            }
            btnChat.setLayoutParams(lp);
            btnChat.bringToFront();
        }
    }

    private void setVisibility(int viewId, boolean visible) {
        View v = findViewById(viewId);
        if (v != null) v.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    private void applyCardsVisibilityImmediate(boolean citizen, boolean resident, boolean visitor, boolean license) {
        mShowCitizenId = citizen;
        mShowResidentId = resident;
        mShowVisitorId = visitor;
        mShowLicense = license;

        if (!isCardLoadingActive) {
            setVisibility(R.id.documentCardCitizen, citizen);
            setVisibility(R.id.documentCard1, resident);
            setVisibility(R.id.documentCardVisitor, visitor);
            setVisibility(R.id.documentCard2, license);
        }

        if (visitor) configureVisitorCardLayoutAlignment();

        applyVisitorMode(isVisitorOnlyModeActive(citizen, resident, visitor, license));

        if (getWindow() != null && getWindow().getDecorView() != null) {
            View decor = getWindow().getDecorView();
            setTaggedVisibility(decor, "DOCS_TITLE_CARD_CITIZEN", citizen);
            setTaggedVisibility(decor, "DOCS_TITLE_CARD1", resident);
            setTaggedVisibility(decor, "DOCS_TITLE_CARD_VISITOR", visitor);
            setTaggedVisibility(decor, "DOCS_TITLE_CARD2", license);
        }
    }

    private void setTaggedVisibility(View root, String tag, boolean visible) {
        View v = root.findViewWithTag(tag);
        if (v instanceof TextView) v.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    private boolean isDarkThemeActive() {
        boolean isDark = false;
        try {
            isDark = ThemeEngine.isDark(this);
        } catch (Throwable ignored) {
        }
        if (!isDark) {
            try {
                int nightMask = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                isDark = nightMask == Configuration.UI_MODE_NIGHT_YES;
            } catch (Throwable ignored) {
            }
        }
        return isDark;
    }

    private int resolveHeaderOverlayColor(boolean isDark) {
        if (!isDark) return Color.WHITE;
        try {
            int nightColor = ContextCompat.getColor(this, R.color.header_home_overlay_bg);
            return nightColor != 0 ? nightColor : COLOR_HEADER_GREEN_NIGHT;
        } catch (Throwable ignored) {
            return COLOR_HEADER_GREEN_NIGHT;
        }
    }

    private int resolveStatusBarColor(boolean isDark) {
        return isDark ? COLOR_HEADER_GREEN_NIGHT : Color.WHITE;
    }

    private void configureVisitorCardLayoutAlignment() {
        View visitorCard = findViewById(R.id.documentCardVisitor);
        if (visitorCard == null) return;

        TextView tvVisitorCopy = visitorCard.findViewById(R.id.txt_slot_01);
        if (tvVisitorCopy != null) {
            tvVisitorCopy.setText("");
            tvVisitorCopy.setVisibility(View.GONE);
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1) return;

        int[] rtlSlots = {
                R.id.txt_slot_02, R.id.txt_slot_04, R.id.txt_slot_05, R.id.txt_slot_06,
                R.id.txt_slot_07, R.id.txt_slot_08, R.id.txt_slot_09, R.id.txt_slot_10
        };
        for (int id : rtlSlots) {
            TextView tv = visitorCard.findViewById(id);
            if (tv != null) tv.setTextDirection(View.TEXT_DIRECTION_RTL);
        }

        int[] ltrSlots = {R.id.txt_slot_03, R.id.txt_slot_11};
        for (int id : ltrSlots) {
            TextView tv = visitorCard.findViewById(id);
            if (tv != null) tv.setTextDirection(View.TEXT_DIRECTION_LTR);
        }
    }

    private void bindVisitorCardData(
            String nameAr, String nameEn, String idNumber, String issuePlace,
            String issueDate, String expiryDate, String birthDate, String nationality,
            String visitPurpose, String bloodType) {

        View visitorCard = findViewById(R.id.documentCardVisitor);
        if (visitorCard == null) return;

        TextView tvVisitorCopy = visitorCard.findViewById(R.id.txt_slot_01);
        if (tvVisitorCopy != null) {
            tvVisitorCopy.setText("");
            tvVisitorCopy.setVisibility(View.GONE);
        }

        applyVisitorField(visitorCard, R.id.txt_slot_02, nameAr);
        applyVisitorField(visitorCard, R.id.txt_slot_03,
                isBlank(nameEn) ? null : nameEn.trim().toUpperCase(Locale.ROOT));
        applyVisitorField(visitorCard, R.id.txt_slot_04, isBlank(idNumber) ? null : toArabicNumbers(idNumber.trim()));
        applyVisitorField(visitorCard, R.id.txt_slot_05, issuePlace);
        applyVisitorField(visitorCard, R.id.txt_slot_06, isBlank(issueDate) ? null : toArabicNumbers(issueDate.trim()));
        applyVisitorField(visitorCard, R.id.txt_slot_07, isBlank(expiryDate) ? null : toArabicNumbers(expiryDate.trim()));
        applyVisitorField(visitorCard, R.id.txt_slot_08, isBlank(birthDate) ? null : toArabicNumbers(birthDate.trim()));
        applyVisitorField(visitorCard, R.id.txt_slot_09, nationality);
        applyVisitorField(visitorCard, R.id.txt_slot_10, visitPurpose);
        applyVisitorField(visitorCard, R.id.txt_slot_11, isBlank(bloodType) ? null : formatVisitorBloodType(bloodType));
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private void applyVisitorField(View container, int viewId, String value) {
        if (container == null) return;
        TextView tv = container.findViewById(viewId);
        if (tv == null) return;
        if (isBlank(value)) {
            tv.setText("");
            tv.setVisibility(View.GONE);
            return;
        }
        tv.setVisibility(View.VISIBLE);
        tv.setText(value.trim());
    }

    private String formatVisitorBloodType(String rawBlood) {
        if (isBlank(rawBlood)) return "";
        String clean = rawBlood.trim().toUpperCase(Locale.ROOT);
        if (clean.length() > 1 && (clean.endsWith("+") || clean.endsWith("-"))) {
            return clean.charAt(clean.length() - 1) + clean.substring(0, clean.length() - 1);
        }
        return clean;
    }

    private void protectOfficialCardsAndHeader() {
        boolean isDark = isDarkThemeActive();
        int headerBgColor = resolveHeaderOverlayColor(isDark);

        View headerBg = findViewById(R.id.headerBg);
        if (headerBg != null) {
            headerBg.setTag("keepColor");
            headerBg.setAlpha(1.0f);
            headerBg.setBackgroundColor(headerBgColor);
        }

        protectViews(
                R.id.ivAbsherLogo, R.id.ivInterior, R.id.ivBell, R.id.ivSettings,
                R.id.ivVisitorSearch, R.id.ivSearch, R.id.btnChat, R.id.ivChatIcon,
                R.id.documentCardCitizen, R.id.documentCard1, R.id.documentCardVisitor, R.id.documentCard2,
                R.id.ivDocument1Background, R.id.img_layer_base, R.id.img_citizen_card_bg, R.id.ivDocument2,
                R.id.ivUserPhoto, R.id.imageview_id_photo, R.id.img_citizen_user_photo,
                R.id.imageview_license_photo, R.id.img_slot_primary,
                R.id.imageview_qrcode, R.id.img_citizen_qrcode, R.id.img_slot_matrix,
                R.id.imageview_license_barcode);

        if (isDark) {
            markViews("darkCard",
                    R.id.profileCard, R.id.visitorNotificationCard, R.id.cardUpdateVisitorPhoto,
                    R.id.cardAbsherActivationSites, R.id.cardBorderNumberInquiry, R.id.cardVehicles,
                    R.id.cardVerification, R.id.cardDocumentsDelivery, R.id.cardAbsherTravel,
                    R.id.cardTrafficFines, R.id.surveyCard, R.id.searchBox, R.id.linear28, R.id.bottomNav);
        }
    }

    private void protectViews(int... ids) {
        markViews("keepColor", ids);
    }

    private void markViews(String tag, int... ids) {
        for (int id : ids) {
            View v = findViewById(id);
            if (v != null) v.setTag(tag);
        }
    }

    private void applyQuickSectionAndTextTheme(boolean isDark) {
        View quickSection = findViewById(R.id.quickSection);
        if (quickSection != null) {
            quickSection.setBackgroundColor(isDark ? COLOR_DARK_SCREEN_BG : COLOR_QUICK_BG_DAY);
        }

        View linear23 = findViewById(R.id.linear23);
        if (linear23 != null) {
            if (isDark) {
                linear23.setBackgroundColor(Color.TRANSPARENT);
            } else {
                try {
                    linear23.setBackgroundResource(R.drawable.kingongif3);
                } catch (Throwable ignored) {
                    linear23.setBackgroundColor(Color.TRANSPARENT);
                }
            }
        }

        int primaryText = isDark ? COLOR_DARK_TEXT_PRIMARY : COLOR_LIGHT_TEXT_PRIMARY;
        int secondaryText = isDark ? COLOR_DARK_TEXT_SECONDARY : COLOR_LIGHT_TEXT_SECONDARY;
        int mutedText = isDark ? COLOR_DARK_TEXT_SECONDARY : COLOR_LIGHT_TEXT_MUTED;

        int[] primaryIds = {
                R.id.textview19, R.id.textview20, R.id.textview21, R.id.textview22,
                R.id.textview23, R.id.textview24, R.id.textview17, R.id.tvVisitorServicesTitle
        };
        for (int id : primaryIds) {
            TextView tv = findViewById(id);
            if (tv != null) tv.setTextColor(primaryText);
        }

        int[] secondaryIds = {
                R.id.textview18, R.id.textview25
        };
        for (int id : secondaryIds) {
            TextView tv = findViewById(id);
            if (tv != null) tv.setTextColor(secondaryText);
        }

        TextView tvVehiclesDesc = findViewById(R.id.textVehiclesDescription);
        if (tvVehiclesDesc != null) tvVehiclesDesc.setTextColor(mutedText);
    }

    private void applyHeaderAndStatusBarTheme() {
        boolean isDark = isDarkThemeActive();
        int headerBgColor = resolveHeaderOverlayColor(isDark);

        View headerBg = findViewById(R.id.headerBg);
        if (headerBg != null) {
            headerBg.setAlpha(1.0f);
            Drawable bg = headerBg.getBackground();
            if (bg instanceof GradientDrawable) {
                ((GradientDrawable) bg.mutate()).setColor(headerBgColor);
            } else {
                headerBg.setBackgroundColor(headerBgColor);
            }
        }

        boolean isVisitorMode = isVisitorOnlyModeActive(mShowCitizenId, mShowResidentId, mShowVisitorId, mShowLicense);
        refreshHeaderIconsAppearance(isVisitorMode, isDark);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && getWindow() != null) {
            getWindow().setStatusBarColor(resolveStatusBarColor(isDark));
            View decor = getWindow().getDecorView();
            if (decor != null) {
                WindowInsetsControllerCompat controller =
                        new WindowInsetsControllerCompat(getWindow(), decor);
                controller.setAppearanceLightStatusBars(!isDark);
            }
        }
    }

    private void applyHomeThemeSafe() {
        boolean isDark = isDarkThemeActive();
        protectOfficialCardsAndHeader();
        ThemeEngine.apply(this);
        applyQuickSectionAndTextTheme(isDark);
        applyHeaderAndStatusBarTheme();
        applyCardsVisibilityImmediate(mShowCitizenId, mShowResidentId, mShowVisitorId, mShowLicense);
    }

    private void initEncryptedCardBackgrounds() {
        if (!isCard1EncryptedLoaded) loadEncryptedAssetToImageView(R.id.ivDocument1Background, ASSET_CARD_AS1);
        if (!isCardVisitorEncryptedLoaded) loadEncryptedAssetToImageView(R.id.img_layer_base, ASSET_CARD_AS2);
        if (!isCard3EncryptedLoaded) loadEncryptedAssetToImageView(R.id.img_citizen_card_bg, ASSET_CARD_AS3);
        if (!isCard2EncryptedLoaded) loadEncryptedAssetToImageView(R.id.ivDocument2, ASSET_CARD_PICTURE2);
    }

    private void loadEncryptedAssetToImageView(final int targetViewId, final String assetPath) {
        if (findViewById(targetViewId) == null || cardCryptoExecutor.isShutdown()) return;

        cardCryptoExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Bitmap decrypted = AesGcmImageCrypto.decryptBitmapFromAssets(
                            ActivityHomeActivity.this, assetPath, CARD_AES_KEY);
                    if (decrypted == null || isActivityDead()) return;

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (isActivityDead()) return;
                            ImageView view = findViewById(targetViewId);
                            if (view == null || decrypted.isRecycled()) return;

                            view.setTag("keepColor");
                            view.setColorFilter(null);
                            view.setImageBitmap(decrypted);
                            markCardLoaded(targetViewId);
                            applyCardsVisibilityImmediate(mShowCitizenId, mShowResidentId, mShowVisitorId, mShowLicense);
                        }
                    });
                } catch (Throwable e) {
                    Log.e(TAG, "Encrypted card asset error: " + assetPath, e);
                }
            }
        });
    }

    private void markCardLoaded(int viewId) {
        if (viewId == R.id.ivDocument1Background) isCard1EncryptedLoaded = true;
        else if (viewId == R.id.img_layer_base) isCardVisitorEncryptedLoaded = true;
        else if (viewId == R.id.img_citizen_card_bg) isCard3EncryptedLoaded = true;
        else if (viewId == R.id.ivDocument2) isCard2EncryptedLoaded = true;
    }

    private void checkAndApplyDocsOnlyMode() {
        if (getIntent() == null || !getIntent().getBooleanExtra("SHOW_DOCS_ONLY", false)) return;

        View root = findViewById(android.R.id.content);
        if (root instanceof ViewGroup) {
            hideOldTitleViews(root);
            hideAllExceptDocsContainer((ViewGroup) root);
        }

        setupDigitalDocumentsHeaderAndSectionTitles();
        applyHomeThemeSafe();
    }

    private void hideOldTitleViews(View view) {
        if (view == null) return;
        if (view.getId() == R.id.tvShowAllDocs) {
            view.setVisibility(View.GONE);
        }
        if (view instanceof TextView) {
            CharSequence txt = ((TextView) view).getText();
            if (txt != null && txt.toString().contains(
                    safeDecrypt("e9oWaP3E/LY75qRu:wWXLHL1bj4Ak8VZSWxV4vxMtokGSNG5hrbEL7dVFxvb2jC4ilS7gDJLqdA==", ""))) {
                view.setVisibility(View.GONE);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                hideOldTitleViews(group.getChildAt(i));
            }
        }
    }

    private void setupDigitalDocumentsHeaderAndSectionTitles() {
        View cardCitizen = findViewById(R.id.documentCardCitizen);
        View card1 = findViewById(R.id.documentCard1);
        View cardVisitor = findViewById(R.id.documentCardVisitor);
        View card2 = findViewById(R.id.documentCard2);

        ViewGroup parentLayout = null;
        for (View candidate : new View[]{cardCitizen, card1, cardVisitor, card2}) {
            if (candidate != null && candidate.getParent() instanceof ViewGroup) {
                parentLayout = (ViewGroup) candidate.getParent();
                break;
            }
        }
        if (parentLayout == null || parentLayout.findViewWithTag("DOCS_HEADER_ADDED") != null) return;

        parentLayout.addView(buildDocsHeader(), 0);

        SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);
        CardFlags f = readStoredCardFlags(sp);

        insertSectionTitle(parentLayout, cardCitizen,
                safeDecrypt("Ckw660FaDFYI9ZB6:5qJ40sfw1fccbhPi+8VXPrNvr96FNuCrXTofOB3BNnd9Jco=", ""),
                "DOCS_TITLE_CARD_CITIZEN", f.citizen);
        insertSectionTitle(parentLayout, card1,
                safeDecrypt("6Tf/hEylThdRECBo:OGfKgt7tYHo5Y7aSvGBEuXl/ewPrCG+LMCQB8/OnOJwo", ""),
                "DOCS_TITLE_CARD1", f.resident);
        insertSectionTitle(parentLayout, cardVisitor,
                safeDecrypt("PVFXb0zYaU7MoCmH:G/m8jYmT0+CNRdUNcD42nHG57dFUb5YgW/2Pn/uvrqBH", ""),
                "DOCS_TITLE_CARD_VISITOR", f.visitor);
        insertSectionTitle(parentLayout, card2,
                safeDecrypt("eypZTmdm7esPwCyN:dmF4fOKC0qaG1z/kFNvsADqFidNry/7EE0EimbvLjikZZ0w=", ""),
                "DOCS_TITLE_CARD2", f.license);
    }

    private void insertSectionTitle(ViewGroup parent, View anchor, String title, String tag, boolean visible) {
        if (anchor == null) return;
        int index = parent.indexOfChild(anchor);
        if (index < 0) return;
        TextView tv = createSectionTitle(title);
        tv.setTag(tag);
        tv.setVisibility(visible ? View.VISIBLE : View.GONE);
        parent.addView(tv, index);
    }

    private LinearLayout buildDocsHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setTag("DOCS_HEADER_ADDED");
        header.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dpToPx(16), dpToPx(20), dpToPx(16), dpToPx(12));
        header.setLayoutParams(lp);

        TextView title = new TextView(this);
        title.setText(safeDecrypt("dsH7LWTkj0qrQwxG:c2ufSkDpSMou10XhZfk36VB0Iz8DJdLkJMDoy8eIxshbetPb+5QMTI/ZdQvy", ""));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.parseColor("#111111"));
        title.setGravity(Gravity.RIGHT);

        Locale arLocale = Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
                ? Locale.forLanguageTag("ar") : new Locale("ar");
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE d MMMM yyyy h:mm a", arLocale);
        TextView lastUpdate = new TextView(this);
        lastUpdate.setText(safeDecrypt("Jzody/3U0b5r7sRc:KYuagbLgqwQ38aQVPBjb0MuJJGqbYbXBKgpSnh77+PsnTsv/3G7C2o3BRaY=", "")
                + toArabicNumbers(sdf.format(new Date())));
        lastUpdate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        lastUpdate.setTextColor(Color.parseColor("#777777"));
        lastUpdate.setGravity(Gravity.RIGHT);
        lastUpdate.setPadding(0, dpToPx(6), 0, dpToPx(2));

        TextView pullHint = new TextView(this);
        pullHint.setText(safeDecrypt("NLSuMQormcrKqdEb:gAsWVEaD59mrSukR6iY49I0GOaqu8tFLnxITU75jXJVqZmM1o6OS", ""));
        pullHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        pullHint.setTextColor(Color.parseColor("#999999"));
        pullHint.setGravity(Gravity.RIGHT);

        header.addView(title);
        header.addView(lastUpdate);
        header.addView(pullHint);
        return header;
    }

    private TextView createSectionTitle(String title) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(Color.parseColor("#1A1A1A"));
        tv.setGravity(Gravity.RIGHT);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(8));
        tv.setLayoutParams(params);
        return tv;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    private boolean hideAllExceptDocsContainer(ViewGroup parent) {
        boolean containsDocs = false;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (isDocsViewOrContainsDocs(child)) {
                int id = child.getId();
                if (id == R.id.documentCardCitizen) child.setVisibility(mShowCitizenId ? View.VISIBLE : View.GONE);
                else if (id == R.id.documentCard1) child.setVisibility(mShowResidentId ? View.VISIBLE : View.GONE);
                else if (id == R.id.documentCardVisitor) child.setVisibility(mShowVisitorId ? View.VISIBLE : View.GONE);
                else if (id == R.id.documentCard2) child.setVisibility(mShowLicense ? View.VISIBLE : View.GONE);
                else child.setVisibility(View.VISIBLE);

                containsDocs = true;
                if (child instanceof ViewGroup && !isDocCardId(id)) {
                    hideAllExceptDocsContainer((ViewGroup) child);
                }
            } else {
                child.setVisibility(View.GONE);
            }
        }
        return containsDocs;
    }

    private static boolean isDocCardId(int id) {
        return id == R.id.documentCardCitizen || id == R.id.documentCard1
                || id == R.id.documentCardVisitor || id == R.id.documentCard2;
    }

    private boolean isDocsViewOrContainsDocs(View view) {
        if (view == null) return false;
        if (isDocCardId(view.getId())) return true;

        Object tag = view.getTag();
        if (tag != null) {
            String s = String.valueOf(tag);
            if (s.contains("DOCS_HEADER") || s.contains("DOCS_TITLE")) return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (isDocsViewOrContainsDocs(group.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private void checkNetworkAndSyncData() {
        if (!isNetworkConnected()) {
            Toast.makeText(this, safeDecrypt(
                    "BTAmNUZ40SPSUc3y:EYAE09SjHa0fSFRU3I7iGoamFVbXl3D/n6q3PlMHfwxcl92yH3wrbd15sfJVsEmuegEnxgOZMH6YZjFOzxPCymDC+7WRjAnLNGvkV9YC+ZaF3ZB/xJq+2AJypbs4sXVuQwh0r5KIdwKXygkfYzo6", ""),
                    Toast.LENGTH_LONG).show();
            if (!openScreen("NoInternetActivity", "noInternetActivity", "NoInternet")) {
                finish();
            }
            return;
        }

        if (isBlank(FIREBASE_DB_URL)) {
            Log.e(TAG, "Firebase DB URL could not be decrypted; sync skipped");
            return;
        }

        try {
            final SharedPreferences spUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            final SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
            final SharedPreferences spUserSession = getSharedPreferences("user_session", MODE_PRIVATE);
            final SharedPreferences spPrefs = getSharedPreferences("UserDataPrefs", MODE_PRIVATE);

            String secretKey = getSecure(spUserSession, "saved_secret_key", "");
            if (secretKey.isEmpty()) secretKey = getSecure(spUserPrefs, "userSecretId", "");
            if (secretKey.isEmpty()) secretKey = getSecure(spUserData, "userKey", "");
            if (secretKey.isEmpty()) {
                secretKey = getSecure(spPrefs, "secretKey", getSecure(spUserData, "secretKey", ""));
            }
            if (secretKey.isEmpty()) {
                Toast.makeText(this, safeDecrypt(
                        "1bC0dXNZSaKFnRk9:1Fg0DQ7/DEpArmJDufWqX42MCMMk7iJbxgjCCgM/v8LfVQdyWfPkKksJzT+qTU6M4ZOsMGzpPgkuiysGM2Ba4MjeINqnBp5hQlZaZ6OyCifrV3sgnLa1+zoHg57bJUfTjThJW510TXCvrFCxP/I9xbCwa1+SCQ==", ""),
                        Toast.LENGTH_SHORT).show();
                return;
            }

            dbRef = FirebaseDatabase.getInstance(FIREBASE_DB_URL)
                    .getReference("userData").child(secretKey);

            userDataListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists() || isNavigatingToBlocked || isActivityDead()) return;

                    if (parseControlFlag(snapshot, false, "isBanned")) {
                        isNavigatingToBlocked = true;
                        spUserData.edit().putBoolean("isBanned", true).apply();
                        detachFirebaseListener();
                        openBlockedScreen();
                        return;
                    }

                    SharedPreferences.Editor editor = spUserData.edit();
                    editor.putBoolean("isBanned", false);

                    boolean anyChanged = false;

                    String serverCardType = "";
                    if (snapshot.hasChild("cardType") && snapshot.child("cardType").getValue() != null) {
                        serverCardType = String.valueOf(snapshot.child("cardType").getValue()).trim().toLowerCase(Locale.ROOT);
                        if (!serverCardType.isEmpty() && persistIfChanged(editor, "cardType", serverCardType)) {
                            anyChanged = true;
                        }
                    }

                    boolean hasExplicitToggles = snapshot.hasChild("showCitizenId")
                            || snapshot.hasChild("showResidentId")
                            || snapshot.hasChild("showVisitorId")
                            || snapshot.hasChild("showLicense");

                    CardFlags f;
                    if (hasExplicitToggles) {
                        f = new CardFlags(
                                parseControlFlag(snapshot, false, "showCitizenId", "show_citizen_id"),
                                parseControlFlag(snapshot, false, "showResidentId", "show_resident_id"),
                                parseControlFlag(snapshot, false, "showVisitorId", "show_visitor_id"),
                                parseControlFlag(snapshot, false, "showLicense", "show_license"));
                    } else if (!serverCardType.isEmpty()) {
                        f = CardFlags.fromCardType(serverCardType);
                    } else {
                        f = new CardFlags(false, false, false, false);
                    }

                    boolean flagsChanged =
                            spUserData.getBoolean("showCitizenId", false) != f.citizen
                                    || spUserData.getBoolean("showResidentId", false) != f.resident
                                    || spUserData.getBoolean("showVisitorId", false) != f.visitor
                                    || spUserData.getBoolean("showLicense", false) != f.license;

                    if (flagsChanged) {
                        editor.putBoolean("showCitizenId", f.citizen);
                        editor.putBoolean("showResidentId", f.resident);
                        editor.putBoolean("showVisitorId", f.visitor);
                        editor.putBoolean("showLicense", f.license);
                        anyChanged = true;
                    }

                    String userImage = getSafeString(snapshot, "userImage", "UserImage", "user_image", "profileImage");
                    if (!isBlank(userImage) && persistIfChanged(editor, "userImage", userImage)) {
                        anyChanged = true;
                    }

                    anyChanged |= persistFieldIfChanged(editor, snapshot, "nameAr", new String[]{"nameAr", "NameAr", "name_ar", "name"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "nameEn", new String[]{"nameEn", "NameEn", "name_en"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "idNumber", new String[]{"idNumber", "IdNumber", "id_number", "id"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "birthDate", new String[]{"birthDate", "BirthDate", "birth_date"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "nationality", new String[]{"nationality", "Nationality", "nationality_ar"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "nationalityEn", new String[]{"nationalityEn", "NationalityEn", "nationality_en"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "licenseType", new String[]{"licenseType", "LicenseType", "license_type"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "licenseTypeEn", new String[]{"licenseTypeEn", "LicenseTypeEn", "license_type_en"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "bloodType", new String[]{"bloodType", "BloodType", "blood_type"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "issueDate", new String[]{"issueDate", "IssueDate", "issue_date"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "profession", new String[]{"profession", "Profession"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "expiryDate", new String[]{"expiryDate", "ExpiryDate", "expiry_date"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "licenseExpiryDate", new String[]{"licenseExpiryDate", "LicenseExpiryDate", "license_expiry_date"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "copyNumber", new String[]{"copyNumber", "CopyNumber", "version", "copy_number", "versionNumber"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "religion", new String[]{"religion", "Religion"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "employerId", new String[]{"employerId", "EmployerId", "employer_id"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "issuePlace", new String[]{"issuePlace", "IssuePlace", "issue_place", "placeOfIssue"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "employerName", new String[]{"employerName", "EmployerName", "employer_name"});
                    anyChanged |= persistFieldIfChanged(editor, snapshot, "birthPlace", new String[]{"birthPlace", "BirthPlace", "birth_place"});

                    String visitPurpose = getSafeString(snapshot, "visitPurpose", "VisitPurpose", "visit_purpose", "purposeOfVisit", "visit_reason");
                    if (isBlank(visitPurpose)) {
                        visitPurpose = safeDecrypt("vAtZyqQ3bQ0BRpfE:saj+qnKmOeiHMf0EhK0tY0ETzTE4ByMeQQkG860UFiTb/E+pJiXg", "");
                    }
                    if (persistIfChanged(editor, "visitPurpose", visitPurpose)) {
                        anyChanged = true;
                    }

                    if (anyChanged) {
                        editor.apply();
                        setupSharedPreferencesAndUIAsync();
                        applyHomeThemeSafe();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Firebase listener cancelled: " + error.getMessage());
                }
            };

            attachFirebaseListener();
        } catch (Exception e) {
            Log.e(TAG, "Database sync setup error", e);
            Toast.makeText(this, safeDecrypt(
                    "K1pVKQ5fy5ICvrMj:pMjwMjiBxrxMfI3ewCw1dSHNtOEI+eJES9zYi+YZdY23p+cwxKabHR6OcaNle2ojomLn4mUJj2kcltmJE8NprJOXBBG5kSdA", ""),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private boolean persistFieldIfChanged(SharedPreferences.Editor editor, DataSnapshot snapshot,
                                         String prefKey, String[] firebaseKeys) {
        String value = getSafeString(snapshot, firebaseKeys);
        return value != null && persistIfChanged(editor, prefKey, value);
    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network active = cm.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            return caps != null && (
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                            || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                            || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                            || caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN));
        }
        @SuppressWarnings("deprecation")
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    private void openBlockedScreen() {
        if (openScreen("BlockedActivity", "blockedActivity", "Blocked", "blocked")) {
            finish();
        } else {
            Toast.makeText(this, safeDecrypt(
                    "3fExsI0QYSnd7/c2:TrferY1oOFvICnKw257ewRMrrxbNt7cdHwXUwSqIcGDjx5ZHEd5yeujPeh0KRkL5xnh7Wg==", ""),
                    Toast.LENGTH_LONG).show();
        }
    }

    private String normalizeImageUrl(String rawUrl) {
        if (rawUrl == null) return "";
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return "";

        Matcher fileMatcher = DRIVE_FILE_PATTERN.matcher(trimmed);
        if (fileMatcher.find()) {
            return safeDecrypt("cvTurq8ndu+I3YOk:Pwn2Xb1RKjHr98gR74eFftrmkn0hB7I6f5tDMeKY3p5VzKsNO+Vyit+hLAWxVfNcbN3g7w==", "")
                    + fileMatcher.group(1);
        }
        Matcher queryMatcher = DRIVE_QUERY_PATTERN.matcher(trimmed);
        if (trimmed.contains("drive.google.com") && queryMatcher.find()) {
            return safeDecrypt("No3cYV2hrADZsGUz:MW5xz0Unt/XK3YmhYJO4g6iXprSroj9loq2/018yrXBnL1rtFPAtlj9N2x6uSOnTw/mYtw==", "")
                    + queryMatcher.group(1);
        }
        return trimmed;
    }

    private void updateUserImageUI(final String imageSource) {
        if (isBlank(imageSource)) return;

        final String source = imageSource.trim();
        String lower = source.toLowerCase(Locale.ROOT);

        if (lower.startsWith(safeDecrypt("kYE759GVWAkjKXpq:jFNZrDGCtGcT0YOJ9WNoyB41X5NRFz8=", "http://"))
                || lower.startsWith(safeDecrypt("ctMHUSojt0TYnE//:y4HkrPQ5J/SQfd8gjwtKPqcH9K9PKJSv", "https://"))) {
            loadUserImageFromUrl(normalizeImageUrl(source));
            return;
        }

        final String requestKey = "base64:" + source.hashCode();
        if (requestKey.equals(currentUserImageRequest.get())) return;
        currentUserImageRequest.set(requestKey);
        clearUserImageGlideTarget();

        if (userImageExecutor.isShutdown()) return;
        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    byte[] bytes = Base64.decode(source, Base64.DEFAULT);
                    final Bitmap bitmap = decodeScaledBitmapFromBytes(bytes);
                    if (bitmap == null) return;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isActivityDead() && requestKey.equals(currentUserImageRequest.get())) {
                                applyUserBitmapToViews(bitmap);
                            }
                        }
                    });
                } catch (Throwable e) {
                    Log.e(TAG, "Base64 decode error", e);
                }
            }
        });
    }

    private void applyUserBitmapToViews(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return;
        int[] photoViewIds = {
                R.id.ivUserPhoto, R.id.imageview_id_photo, R.id.img_citizen_user_photo,
                R.id.imageview_license_photo, R.id.img_slot_primary
        };
        for (int id : photoViewIds) {
            ImageView iv = findViewById(id);
            if (iv != null) {
                iv.setTag("keepColor");
                iv.setColorFilter(null);
                iv.setImageBitmap(bitmap);
            }
        }
    }

    private void clearUserImageGlideTarget() {
        final CustomTarget<Bitmap> target = userImageGlideTarget;
        userImageGlideTarget = null;
        if (target == null) return;

        Runnable clearTask = new Runnable() {
            @Override
            public void run() {
                try {
                    Glide.with(getApplicationContext()).clear(target);
                } catch (Exception ignored) {
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            clearTask.run();
        } else {
            mainUiHandler.post(clearTask);
        }
    }

    private void loadUserImageFromUrl(final String url) {
        if (isBlank(url) || isActivityDead()) return;

        Bitmap cached;
        synchronized (cacheLock) {
            cached = userImageMemoryCache.get(url);
        }
        if (cached != null && !cached.isRecycled()) {
            currentUserImageRequest.set(url);
            applyUserBitmapToViews(cached);
            return;
        }
        if (url.equals(currentUserImageRequest.get())) return;
        currentUserImageRequest.set(url);

        final File cacheFile = userImageCacheFile(url);
        if (cacheFile.exists() && cacheFile.length() > 0 && !userImageExecutor.isShutdown()) {
            userImageExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    final Bitmap diskBmp = decodeScaledBitmapFromFile(cacheFile.getAbsolutePath());
                    if (diskBmp == null) return;
                    synchronized (cacheLock) {
                        userImageMemoryCache.put(url, diskBmp);
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isActivityDead() && url.equals(currentUserImageRequest.get())) {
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
                if (isActivityDead() || resource.isRecycled()) return;
                if (!url.equals(currentUserImageRequest.get())) return;

                Bitmap safeCopy;
                try {
                    safeCopy = resource.copy(Bitmap.Config.ARGB_8888, false);
                } catch (Throwable e) {
                    safeCopy = resource;
                }
                synchronized (cacheLock) {
                    userImageMemoryCache.put(url, safeCopy);
                }
                applyUserBitmapToViews(safeCopy);
                saveBitmapToDiskCacheAsync(url, safeCopy);
            }

            @Override
            public void onLoadFailed(@Nullable Drawable errorDrawable) {
                Log.e(TAG, "Glide load failed for: " + url + ", falling back to HTTP");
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
            Log.e(TAG, "Glide start error: " + e.getMessage());
            loadUserImageFromHttpFallback(url);
        }
    }

    private File userImageCacheFile(String url) {
        return new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".img");
    }

    private void saveBitmapToDiskCacheAsync(final String url, final Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || userImageExecutor.isShutdown()) return;
        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try (FileOutputStream out = new FileOutputStream(userImageCacheFile(url))) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
                    out.flush();
                } catch (Exception e) {
                    Log.w(TAG, "Disk cache write failed", e);
                }
            }
        });
    }

    private void loadUserImageFromHttpFallback(final String url) {
        if (isBlank(url) || userImageExecutor.isShutdown()) return;
        currentUserImageRequest.set(url);

        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = null;
                File cacheFile = userImageCacheFile(url);
                try {
                    if (cacheFile.exists() && cacheFile.length() > 0) {
                        bitmap = decodeScaledBitmapFromFile(cacheFile.getAbsolutePath());
                    }
                    if (bitmap == null) {
                        bitmap = downloadToCache(url, cacheFile);
                    }
                } catch (Throwable e) {
                    Log.e(TAG, "User image HTTP fallback error: " + url, e);
                }

                if (bitmap == null) {
                    currentUserImageRequest.compareAndSet(url, "");
                    return;
                }

                synchronized (cacheLock) {
                    userImageMemoryCache.put(url, bitmap);
                }
                final Bitmap finalBitmap = bitmap;
                if (isActivityDead()) return;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!isActivityDead() && url.equals(currentUserImageRequest.get())) {
                            applyUserBitmapToViews(finalBitmap);
                        }
                    }
                });
            }
        });
    }

    private Bitmap downloadToCache(String url, File cacheFile) throws Exception {
        File tmp = new File(getCacheDir(), cacheFile.getName() + ".tmp");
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

            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;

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

            Bitmap bitmap = decodeScaledBitmapFromFile(tmp.getAbsolutePath());
            if (bitmap != null) {
                if (cacheFile.exists()) cacheFile.delete();
                tmp.renameTo(cacheFile);
            } else {
                tmp.delete();
            }
            return bitmap;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
            if (conn != null) conn.disconnect();
        }
    }

    private static void closeQuietly(java.io.Closeable c) {
        if (c == null) return;
        try {
            c.close();
        } catch (Exception ignored) {
        }
    }

    private static int computeSampleSize(int width, int height) {
        if (width <= 0 || height <= 0) return 1;
        int maxSide = Math.max(width, height);
        int sample = 1;
        while (maxSide / sample > USER_IMAGE_MAX_SIDE_PX) {
            sample *= 2;
        }
        return Math.max(1, sample);
    }

    private Bitmap decodeScaledBitmapFromFile(String path) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight);
            return BitmapFactory.decodeFile(path, opts);
        } catch (Throwable e) {
            Log.e(TAG, "Bitmap decode error: " + path, e);
            return null;
        }
    }

    private Bitmap decodeScaledBitmapFromBytes(byte[] data) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight);
            return BitmapFactory.decodeByteArray(data, 0, data.length, opts);
        } catch (Throwable e) {
            Log.e(TAG, "Base64 bitmap decode error", e);
            return null;
        }
    }

    private void setupSharedPreferencesAndUIAsync() {
        if (userImageExecutor.isShutdown()) return;

        final String defaultVisitPurpose = safeDecrypt(
                "qgJPY4FeKBX6u79d:qJ9dXq+32JtSNGi66BErJ+o8yLHFFGhyiLf7w6Xn/LSL2m6DrsGT", "");

        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);

                String nameAr = getSecure(sp, "nameAr", "");
                String nameEn = getSecure(sp, "nameEn", "");
                String idNumber = getSecure(sp, "idNumber", "");
                String birthDate = getSecure(sp, "birthDate", "");
                String nationality = getSecure(sp, "nationality", "");
                String nationalityEn = getSecure(sp, "nationalityEn", "");
                String profession = getSecure(sp, "profession", "");
                String expiryDate = getSecure(sp, "expiryDate", "");
                String licenseExpiryDate = getSecure(sp, "licenseExpiryDate", "");
                String effectiveLicenseExpiry = isBlank(licenseExpiryDate) ? expiryDate : licenseExpiryDate;
                String copyNumber = getSecure(sp, "copyNumber", "");
                String religion = getSecure(sp, "religion", "");
                String employerId = getSecure(sp, "employerId", "");
                String issuePlace = getSecure(sp, "issuePlace", "");
                String employerName = getSecure(sp, "employerName", "");
                String birthPlace = getSecure(sp, "birthPlace", "");
                String licenseType = getSecure(sp, "licenseType", "");
                String licenseTypeEn = getSecure(sp, "licenseTypeEn", "");
                String bloodType = getSecure(sp, "bloodType", "");
                String issueDate = getSecure(sp, "issueDate", "");
                String userImage = getSecure(sp, "userImage", "");
                String visitPurpose = getSecure(sp, "visitPurpose", defaultVisitPurpose);
                CardFlags f = readStoredCardFlags(sp);

                final UserUiModel model = new UserUiModel(
                        nameAr, nameEn, idNumber, birthDate, nationality, nationalityEn,
                        profession, expiryDate, effectiveLicenseExpiry, copyNumber, religion,
                        employerId, issuePlace, employerName, birthPlace, licenseType,
                        licenseTypeEn, bloodType, issueDate, userImage, visitPurpose, f);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!isActivityDead()) {
                            applyUserUiModel(model);
                        }
                    }
                });
            }
        });
    }

    private void applyUserUiModel(UserUiModel m) {
        applyCardsVisibilityImmediate(m.flags.citizen, m.flags.resident, m.flags.visitor, m.flags.license);

        if (!isBlank(m.userImage)) {
            updateUserImageUI(m.userImage);
        }

        setTextIfNotNull(R.id.tvUserName, m.nameAr);
        setTextIfNotNull(R.id.tvUserId, m.idNumber);

        setTextIfNotNull(R.id.tvCardNameHome, m.nameAr);
        setTextIfNotNull(R.id.tvCardNameEn, m.nameEn);
        setTextIfNotNull(R.id.tvCardIdHome, toArabicNumbers(m.idNumber));
        setTextIfNotNull(R.id.tvCardBirthDate, toArabicNumbers(m.birthDate));
        setTextIfNotNull(R.id.tvCardNationality, m.nationality);
        setTextIfNotNull(R.id.tvCardProfession, m.profession);
        setTextIfNotNull(R.id.tvCardExpiryDate, toArabicNumbers(m.expiryDate));
        setTextIfNotNull(R.id.tvCardCopyNumber, toArabicNumbers(m.copyNumber));
        setTextIfNotNull(R.id.tvCardReligion, m.religion);
        setTextIfNotNull(R.id.tvCardEmployerId, toArabicNumbers(m.employerId));
        setTextIfNotNull(R.id.tvCardIssuePlace, m.issuePlace);
        setTextIfNotNull(R.id.tvCardEmployerName, m.employerName);
        setTextIfNotNull(R.id.tvCardBirthPlace, m.birthPlace);

        setTextIfNotNull(R.id.tv_citizen_name_ar, m.nameAr);
        setTextByName("tv_citizen_name_en", m.nameEn);
        setTextByName("tvCitizenNameEn", m.nameEn);
        setTextByName("tv_citizen_name_english", m.nameEn);
        setTextIfNotNull(R.id.tv_citizen_id_number, toArabicNumbers(m.idNumber));
        setTextByName("tv_citizen_id_number_en", m.idNumber);
        setTextIfNotNull(R.id.tv_citizen_birth_date, toArabicNumbers(m.birthDate));
        setTextByName("tv_citizen_birth_date_en", toEnglishNumbers(m.birthDate));
        setTextByName("tvCitizenBirthDateEn", toEnglishNumbers(m.birthDate));
        setTextIfNotNull(R.id.tv_citizen_expiry_date, toArabicNumbers(m.expiryDate));
        setTextByName("tv_citizen_expiry_date_en", toEnglishNumbers(m.expiryDate));
        setTextByName("tvCitizenExpiryDateEn", toEnglishNumbers(m.expiryDate));
        setTextIfNotNull(R.id.tv_citizen_birth_place, isBlank(m.birthPlace) ? m.issuePlace : m.birthPlace);
        setTextIfNotNull(R.id.tv_citizen_copy_number, toArabicNumbers(isBlank(m.copyNumber) ? "1" : m.copyNumber));

        bindVisitorCardData(
                m.nameAr, m.nameEn, m.idNumber, m.issuePlace, m.issueDate, m.expiryDate,
                m.birthDate, m.nationality, m.visitPurpose, m.bloodType);

        setTextIfNotNull(R.id.tvLicenseNameAr, m.nameAr);
        setTextIfNotNull(R.id.tvLicenseNameEn, m.nameEn);
        setTextIfNotNull(R.id.tvLicenseIdNumberAr, toArabicNumbers(m.idNumber));
        setTextIfNotNull(R.id.tvLicenseIdNumberEn, m.idNumber);
        setTextIfNotNull(R.id.tvLicenseBirthDateAr, toArabicNumbers(m.birthDate));
        setTextIfNotNull(R.id.tvLicenseBirthDateEn, toEnglishNumbers(m.birthDate));
        setTextIfNotNull(R.id.tvLicenseNationalityAr, m.nationality);

        setTextIfNotNull(R.id.textview32, m.nationalityEn);
        TextView tv32 = findViewById(R.id.textview32);
        if (tv32 != null) tv32.setGravity(Gravity.RIGHT);

        setTextIfNotNull(R.id.tvLicenseTypeAr, m.licenseType);
        setTextIfNotNull(R.id.textview31, m.licenseTypeEn);
        setTextIfNotNull(R.id.tvLicenseBloodTypeAr, m.bloodType);
        setTextIfNotNull(R.id.tvLicenseBloodTypeEn, m.bloodType);
        setTextIfNotNull(R.id.tvLicenseIssueDateAr, toArabicNumbers(m.issueDate));
        setTextIfNotNull(R.id.tvLicenseIssueDateEn, toEnglishNumbers(m.issueDate));
        setTextIfNotNull(R.id.tvLicenseExpiryDateAr, toArabicNumbers(m.effectiveLicenseExpiry));
        setTextIfNotNull(R.id.tvLicenseExpiryDateEn, toEnglishNumbers(m.effectiveLicenseExpiry));

        updateQRCodes(m.idNumber);
    }

    private void setTextIfNotNull(int viewId, String text) {
        if (isBlank(text)) return;
        TextView tv = findViewById(viewId);
        if (tv != null) tv.setText(text);
    }

    private void setTextByName(String idName, String text) {
        if (isBlank(text)) return;
        int resId = getResources().getIdentifier(idName, "id", getPackageName());
        if (resId == 0) return;
        TextView tv = findViewById(resId);
        if (tv != null) tv.setText(text);
    }

    private String toArabicNumbers(String text) {
        if (text == null) return "";
        String out = text;
        for (int i = 0; i < 10; i++) {
            out = out.replace(String.valueOf(i), ARABIC_DIGITS[i]);
        }
        return out;
    }

    private String toEnglishNumbers(String text) {
        if (text == null) return "";
        String out = text;
        for (int i = 0; i < 10; i++) {
            out = out.replace(ARABIC_DIGITS[i], String.valueOf(i));
        }
        return out;
    }

    private Bitmap buildDenseQRCodeBitmap(String rawIdNumber) {
        if (isBlank(rawIdNumber)) return null;
        try {
            StringBuilder padding = new StringBuilder(150);
            for (int i = 0; i < 150; i++) padding.append(' ');
            String payload = rawIdNumber.trim() + padding;

            Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix matrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 200, 200, hints);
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
            drawCenterLogo(bmp);
            return bmp;
        } catch (Throwable e) {
            Log.e(TAG, "QR generation error", e);
            return null;
        }
    }

    private void drawCenterLogo(Bitmap bmp) {
        Bitmap logo = null;
        Bitmap scaledLogo = null;
        try {
            int logoResId = getResources().getIdentifier("hhn_2", "drawable", getPackageName());
            if (logoResId == 0) return;
            logo = BitmapFactory.decodeResource(getResources(), logoResId);
            if (logo == null) return;

            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int logoW = w / 4;
            int logoH = h / 4;
            int x = (w - logoW) / 2;
            int y = (h - logoH) / 2;

            Canvas canvas = new Canvas(bmp);
            Paint white = new Paint();
            white.setColor(Color.WHITE);
            canvas.drawRect(x - 2, y - 2, x + logoW + 2, y + logoH + 2, white);
            scaledLogo = Bitmap.createScaledBitmap(logo, logoW, logoH, false);
            canvas.drawBitmap(scaledLogo, x, y, null);
        } catch (Throwable e) {
            Log.e(TAG, "QR center logo error", e);
        } finally {
            if (scaledLogo != null && scaledLogo != logo && !scaledLogo.isRecycled()) {
                scaledLogo.recycle();
            }
            if (logo != null && !logo.isRecycled()) {
                logo.recycle();
            }
        }
    }

    private void applyQrBitmapToAllCards(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return;
        int[] qrViewIds = {
                R.id.imageview_qrcode, R.id.img_citizen_qrcode,
                R.id.img_slot_matrix, R.id.imageview_license_barcode
        };
        for (int id : qrViewIds) {
            ImageView iv = findViewById(id);
            if (iv != null) {
                iv.setTag("keepColor");
                iv.setColorFilter(null);
                iv.setImageBitmap(bmp);
            }
        }
    }

    private void updateQRCodes(String idNumber) {
        if (isBlank(idNumber)) return;
        final String targetId = idNumber.trim();

        Bitmap existing;
        synchronized (cacheLock) {
            existing = targetId.equals(lastGeneratedQrId) ? cachedQrBitmap : null;
        }
        if (existing != null && !existing.isRecycled()) {
            applyQrBitmapToAllCards(existing);
            return;
        }
        if (qrGeneratorExecutor.isShutdown()) return;

        qrGeneratorExecutor.execute(new Runnable() {
            @Override
            public void run() {
                final Bitmap generated = buildDenseQRCodeBitmap(targetId);
                if (generated == null || isActivityDead()) return;

                synchronized (cacheLock) {
                    lastGeneratedQrId = targetId;
                    cachedQrBitmap = generated;
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!isActivityDead()) applyQrBitmapToAllCards(generated);
                    }
                });
            }
        });
    }

    private void stopAndClearLoadingGif() {
        View overlay = findViewById(R.id.layoutLoadingOverlay);
        if (overlay == null) overlay = resolvedLoadingOverlay;
        if (overlay != null) {
            View gif = overlay.findViewById(R.id.gifLoadingAnimation);
            if (gif instanceof ImageView) {
                ((ImageView) gif).setImageDrawable(null);
            }
        }
        if (activeLoadingGifDrawable != null) {
            try {
                activeLoadingGifDrawable.stop();
                activeLoadingGifDrawable.recycle();
            } catch (Throwable ignored) {
            }
            activeLoadingGifDrawable = null;
        }
    }

    private ViewGroup getRootOverlayParent() {
        View root = findViewById(R.id.rootContainer);
        if (root instanceof ViewGroup) return (ViewGroup) root;

        View content = findViewById(android.R.id.content);
        if (content instanceof ViewGroup) {
            ViewGroup cg = (ViewGroup) content;
            if (cg.getChildCount() > 0 && cg.getChildAt(0) instanceof ViewGroup) {
                return (ViewGroup) cg.getChildAt(0);
            }
            return cg;
        }
        return null;
    }

    private void applyLoadingOverlayTheme(View overlay, int bgColor) {
        if (overlay == null) return;
        overlay.setTag("keepColor");
        overlay.setBackgroundColor(bgColor);

        View gif = overlay.findViewById(R.id.gifLoadingAnimation);
        if (gif != null) {
            gif.setTag("keepColor");
            gif.setBackgroundColor(bgColor);
            if (gif instanceof ImageView) {
                ((ImageView) gif).setScaleType(ImageView.ScaleType.FIT_CENTER);
                ((ImageView) gif).clearColorFilter();
            }
        }
    }

    private View ensureLoadingOverlayView(int bgColor) {
        View existing = findViewById(R.id.layoutLoadingOverlay);
        if (existing == null) existing = resolvedLoadingOverlay;
        if (existing != null) {
            resolvedLoadingOverlay = existing;
            applyLoadingOverlayTheme(existing, bgColor);
            return existing;
        }

        ViewGroup parent = getRootOverlayParent();
        if (parent == null) return null;

        try {
            View inflated = LayoutInflater.from(this).inflate(R.layout.layout_loading_overlay, parent, false);
            parent.addView(inflated, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            resolvedLoadingOverlay = inflated;
            applyLoadingOverlayTheme(inflated, bgColor);
            return inflated;
        } catch (Throwable inflateError) {
            Log.w(TAG, "Loading overlay layout missing; using fallback", inflateError);
            RelativeLayout fallback = new RelativeLayout(this);
            fallback.setTag("keepColor");
            fallback.setBackgroundColor(bgColor);
            fallback.setClickable(true);
            fallback.setFocusable(true);

            ImageView iv = new ImageView(this);
            iv.setId(R.id.gifLoadingAnimation);
            iv.setTag("keepColor");
            iv.setBackgroundColor(bgColor);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            RelativeLayout.LayoutParams ivLp = new RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
            ivLp.addRule(RelativeLayout.CENTER_IN_PARENT);
            fallback.addView(iv, ivLp);

            parent.addView(fallback, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            resolvedLoadingOverlay = fallback;
            return fallback;
        }
    }

    private void hideLoadingOverlaySafely() {
        if (pendingDocsNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingDocsNavigationRunnable);
            pendingDocsNavigationRunnable = null;
        }
        stopAndClearLoadingGif();

        View overlay = findViewById(R.id.layoutLoadingOverlay);
        if (overlay == null) overlay = resolvedLoadingOverlay;
        if (overlay != null) {
            overlay.setVisibility(View.GONE);
        }

        View tvShowAllDocs = findViewById(R.id.tvShowAllDocs);
        if (tvShowAllDocs != null) tvShowAllDocs.setEnabled(true);
    }

    private void stopAndClearCardLoadingGif() {
        if (inlineCardLoadingContainer != null) {
            for (int i = 0; i < inlineCardLoadingContainer.getChildCount(); i++) {
                View child = inlineCardLoadingContainer.getChildAt(i);
                if (child instanceof ImageView) {
                    ((ImageView) child).setImageDrawable(null);
                }
            }
        }
        if (activeCardLoadingGifDrawable != null) {
            try {
                activeCardLoadingGifDrawable.stop();
                activeCardLoadingGifDrawable.recycle();
            } catch (Throwable ignored) {
            }
            activeCardLoadingGifDrawable = null;
        }
    }

    private void onDocumentCardClicked(final int cardViewId, final String cardType) {
        if (isCardLoadingActive || isActivityDead()) return;

        final View clickedCard = findViewById(cardViewId);
        if (clickedCard == null || !(clickedCard.getParent() instanceof ViewGroup)) {
            openScreenWithCardType(cardType, "NationalIdActivity", "national_idActivity");
            return;
        }

        isCardLoadingActive = true;

        final ViewGroup cardsParent = (ViewGroup) clickedCard.getParent();
        final boolean isDarkMode = isDarkThemeActive();
        final int gifResId = isDarkMode ? R.drawable.loading3 : R.drawable.loading4;

        int cardHeight = clickedCard.getHeight();
        if (cardHeight <= 0) {
            cardHeight = dpToPx(215);
        }

        int insertIndex = cardsParent.indexOfChild(clickedCard);
        if (insertIndex < 0) insertIndex = 0;

        if (inlineCardLoadingContainer != null && inlineCardLoadingContainer.getParent() instanceof ViewGroup) {
            ((ViewGroup) inlineCardLoadingContainer.getParent()).removeView(inlineCardLoadingContainer);
        }
        stopAndClearCardLoadingGif();

        FrameLayout container = new FrameLayout(this);
        container.setTag("keepColor");
        container.setBackgroundColor(Color.TRANSPARENT);
        container.setClickable(true);
        container.setFocusable(true);

        ViewGroup.MarginLayoutParams containerLp;
        ViewGroup.LayoutParams rawCardLp = clickedCard.getLayoutParams();
        if (rawCardLp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams orig = (ViewGroup.MarginLayoutParams) rawCardLp;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, cardHeight);
            lp.setMargins(orig.leftMargin, orig.topMargin, orig.rightMargin, orig.bottomMargin);
            containerLp = lp;
        } else {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, cardHeight);
            lp.setMargins(dpToPx(16), dpToPx(6), dpToPx(16), dpToPx(10));
            containerLp = lp;
        }
        container.setLayoutParams(containerLp);

        ImageView gifImageView = new ImageView(this);
        gifImageView.setTag("keepColor");
        gifImageView.setBackgroundColor(Color.TRANSPARENT);
        gifImageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        gifImageView.setAdjustViewBounds(true);
        gifImageView.clearColorFilter();

        FrameLayout.LayoutParams gifLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
        gifLp.gravity = Gravity.CENTER;
        container.addView(gifImageView, gifLp);

        try {
            GifDrawable gifDrawable = new GifDrawable(getResources(), gifResId);
            gifDrawable.setLoopCount(0);
            gifDrawable.start();
            activeCardLoadingGifDrawable = gifDrawable;
            gifImageView.setImageDrawable(gifDrawable);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to load GifDrawable for card loading, falling back to resource", t);
            gifImageView.setImageResource(gifResId);
        }

        setVisibility(R.id.documentCardCitizen, false);
        setVisibility(R.id.documentCard1, false);
        setVisibility(R.id.documentCardVisitor, false);
        setVisibility(R.id.documentCard2, false);

        container.setAlpha(0f);
        cardsParent.addView(container, insertIndex);
        inlineCardLoadingContainer = container;
        container.animate().alpha(1f).setDuration(180L).start();

        if (pendingCardNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingCardNavigationRunnable);
        }

        pendingCardNavigationRunnable = new Runnable() {
            @Override
            public void run() {
                if (isActivityDead()) return;
                boolean opened = openScreenWithCardType(cardType, "NationalIdActivity", "national_idActivity");
                if (!opened) {
                    hideInlineCardLoadingSafely(true);
                }
            }
        };
        mainUiHandler.postDelayed(pendingCardNavigationRunnable, CARD_NAV_DELAY_MS);
    }

    private void hideInlineCardLoadingSafely(boolean restoreCardsVisibility) {
        if (pendingCardNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingCardNavigationRunnable);
            pendingCardNavigationRunnable = null;
        }
        stopAndClearCardLoadingGif();

        if (inlineCardLoadingContainer != null) {
            try {
                inlineCardLoadingContainer.animate().cancel();
                if (inlineCardLoadingContainer.getParent() instanceof ViewGroup) {
                    ((ViewGroup) inlineCardLoadingContainer.getParent()).removeView(inlineCardLoadingContainer);
                }
            } catch (Throwable ignored) {
            }
            inlineCardLoadingContainer = null;
        }

        isCardLoadingActive = false;

        if (restoreCardsVisibility) {
            applyCardsVisibilityImmediate(mShowCitizenId, mShowResidentId, mShowVisitorId, mShowLicense);
        }
    }

    private void openNotificationSettingsSafe() {
        try {
            Intent intent = new Intent();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                intent.setAction(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            } else {
                intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
            }
            startActivity(intent);
        } catch (Throwable e) {
            Log.e(TAG, "Cannot open notification settings", e);
            Toast.makeText(this, "تعذّر فتح إعدادات الإشعارات", Toast.LENGTH_SHORT).show();
        }
    }

    private void bindChatTriggerClick() {
        final Runnable openConsentAction = new Runnable() {
            @Override
            public void run() {
                if (isActivityDead()) return;
                if (!openScreen("AiConsentActivity")) {
                    toast("تعذر فتح واجهة الموافقة");
                }
            }
        };

        View btnChat = findViewById(R.id.btnChat);
        if (btnChat != null) {
            btnChat.setClickable(true);
            btnChat.setFocusable(true);
            btnChat.bringToFront();
            btnChat.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openConsentAction.run();
                }
            });
        }

        View ivChatIcon = findViewById(R.id.ivChatIcon);
        if (ivChatIcon != null) {
            ivChatIcon.setClickable(true);
            ivChatIcon.setFocusable(true);
            ivChatIcon.bringToFront();
            ivChatIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openConsentAction.run();
                }
            });
        }
    }

    private void setupClickListeners() {
        bindChatTriggerClick();
        setClick(R.id.profileCard, new Runnable() {
            @Override public void run() { openScreen("ProfileActivity", "profileActivity"); }
        });
        setClick(R.id.ivSettings, new Runnable() {
            @Override public void run() { openScreen("SettingsActivity", "settingsActivity"); }
        });
        setClick(R.id.ivVisitorSearch, new Runnable() {
            @Override public void run() {
                if (!openScreen("SearchActivity", "searchActivity", "ServicesActivity", "servicesActivity")) {
                    toast("البحث عن خدمة");
                }
            }
        });
        setClick(R.id.btnDismissVisitorNotif, new Runnable() {
            @Override public void run() {
                mVisitorNotifDismissed = true;
                setVisibility(R.id.visitorNotificationCard, false);
            }
        });
        setClick(R.id.tvEnableVisitorNotif, new Runnable() {
            @Override public void run() { openNotificationSettingsSafe(); }
        });
        setClick(R.id.cardUpdateVisitorPhoto, new Runnable() {
            @Override public void run() {
                if (!openScreen("UpdateVisitorPhotoActivity", "update_visitor_photoActivity", "ServicesActivity")) {
                    toast("تحديث صورة الزائر");
                }
            }
        });
        setClick(R.id.cardAbsherActivationSites, new Runnable() {
            @Override public void run() {
                handleAbsherActivationSitesClick();
            }
        });
        setClick(R.id.cardBorderNumberInquiry, new Runnable() {
            @Override public void run() {
                if (!openScreen("BorderNumberInquiryActivity", "border_number_inquiryActivity", "ServicesActivity")) {
                    toast("الاستعلام عن رقم الحدود");
                }
            }
        });

        TextView tvShowAllDocs = findViewById(R.id.tvShowAllDocs);
        if (tvShowAllDocs != null) {
            tvShowAllDocs.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onShowAllDocsClicked(v);
                }
            });
        }

        setClick(R.id.documentCardCitizen, new Runnable() {
            @Override public void run() { onDocumentCardClicked(R.id.documentCardCitizen, "citizen"); }
        });
        setClick(R.id.documentCard1, new Runnable() {
            @Override public void run() { onDocumentCardClicked(R.id.documentCard1, "id"); }
        });
        setClick(R.id.documentCardVisitor, new Runnable() {
            @Override public void run() { onDocumentCardClicked(R.id.documentCardVisitor, "visitor"); }
        });
        setClick(R.id.documentCard2, new Runnable() {
            @Override public void run() { onDocumentCardClicked(R.id.documentCard2, "license"); }
        });
        setClick(R.id.cardVehicles, new Runnable() {
            @Override public void run() { openScreen("VehiclesActivity", "vehiclesActivity"); }
        });
        setClick(R.id.cardVerification, new Runnable() {
            @Override public void run() { openScreen("VerificationRequestsActivity", "verification_requestsActivity"); }
        });
        setClick(R.id.cardDocumentsDelivery, new Runnable() {
            @Override public void run() { openScreen("AccidentRegistrationActivity", "accident_registrationActivity"); }
        });
        setClick(R.id.cardAbsherTravel, new Runnable() {
            @Override public void run() { openScreen("AbsherTravelActivity", "absher_travelActivity"); }
        });
        setClick(R.id.cardTrafficFines, new Runnable() {
            @Override public void run() { openScreen("TrafficFinesActivity", "traffic_finesActivity"); }
        });

        setupBottomNavView(R.id.navHome, "ActivityHomeActivity", "HomeActivity", "homeActivity", "MainActivity");
        setupBottomNavView(R.id.navServices, "ServicesActivity", "servicesActivity", "MyServicesActivity", "Services");
        setupBottomNavView(R.id.navFamily, "FamilyActivity", "familyActivity", "FamilyMembersActivity", "Family");
        setupBottomNavView(R.id.navWorkers, "WorkersActivity", "workersActivity", "LabourActivity", "Workers");
        setupBottomNavView(R.id.navOther, "OtherActivity", "otherActivity", "OthersActivity",
                "moreActivity", "MoreActivity", "OtherServicesActivity", "MenuActivity", "SettingsActivity");
    }

    private void setClick(int viewId, final Runnable action) {
        View v = findViewById(viewId);
        if (v == null) return;
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                action.run();
            }
        });
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void onShowAllDocsClicked(final View clickedView) {
        if (isCardLoadingActive) return;
        clickedView.setEnabled(false);

        boolean isDarkMode = isDarkThemeActive();
        int overlayBgColor = isDarkMode ? Color.parseColor("#0F1112") : Color.WHITE;
        int gifResId = isDarkMode ? R.drawable.loading2 : R.drawable.loading;

        View overlay = ensureLoadingOverlayView(overlayBgColor);
        View gifView = overlay != null
                ? overlay.findViewById(R.id.gifLoadingAnimation)
                : findViewById(R.id.gifLoadingAnimation);

        if (overlay != null) {
            applyLoadingOverlayTheme(overlay, overlayBgColor);
            overlay.setVisibility(View.VISIBLE);
            overlay.setClickable(true);
            overlay.setFocusable(true);
            overlay.bringToFront();
        }

        stopAndClearLoadingGif();

        if (gifView != null) {
            gifView.setTag("keepColor");
            gifView.setBackgroundColor(overlayBgColor);
            gifView.setVisibility(View.VISIBLE);
            if (gifView instanceof ImageView) {
                ImageView gifIv = (ImageView) gifView;
                gifIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                gifIv.clearColorFilter();
                try {
                    GifDrawable gif = new GifDrawable(getResources(), gifResId);
                    gif.setLoopCount(0);
                    gif.start();
                    activeLoadingGifDrawable = gif;
                    gifIv.setImageDrawable(gif);
                } catch (Throwable ignored) {
                    gifIv.setImageResource(gifResId);
                }
            }
        }

        if (pendingDocsNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingDocsNavigationRunnable);
        }
        pendingDocsNavigationRunnable = new Runnable() {
            @Override
            public void run() {
                if (isActivityDead()) return;
                clickedView.setEnabled(true);
                openScreen("DigitalDocumentsActivity", "digital_documentsActivity");
            }
        };
        mainUiHandler.postDelayed(pendingDocsNavigationRunnable, DOCS_NAV_DELAY_MS);
    }

    private void setupBottomNavView(int viewId, final String... possibleClassNames) {
        View view = findViewById(viewId);
        if (view == null) return;
        view.setClickable(true);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openScreen(possibleClassNames);
            }
        });
    }

    private boolean openScreen(String... possibleClassNames) {
        for (String name : possibleClassNames) {
            Class<?> cls = resolveActivityClass(name);
            if (cls == null) continue;

            if (cls.equals(getClass())) return true;

            try {
                startActivity(new Intent(this, cls));
                return true;
            } catch (ActivityNotFoundException e) {
                Log.w(TAG, "Activity not declared in manifest: " + cls.getName());
            }
        }
        return false;
    }

    private boolean openScreenWithCardType(String cardType, String... possibleClassNames) {
        for (String name : possibleClassNames) {
            Class<?> cls = resolveActivityClass(name);
            if (cls == null) continue;
            try {
                Intent intent = new Intent(this, cls);
                intent.putExtra("card_type", cardType);
                startActivity(intent);
                return true;
            } catch (ActivityNotFoundException e) {
                Log.w(TAG, "Activity not declared in manifest: " + cls.getName());
            }
        }
        return false;
    }

    private Class<?> resolveActivityClass(String name) {
        if (isBlank(name)) return null;
        String fullName = name.contains(".") ? name : getPackageName() + "." + name;
        try {
            return Class.forName(fullName);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }
}
