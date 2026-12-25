package com.mhd.absher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.LruCache;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.widget.CompoundButtonCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SettingsActivity extends AppCompatActivity {

    // التحصين (المرحلة الثالثة): لا روابط صريحة في المصدر — تُفك من حمولة معماة (SecretUrls)
    private static final String DEFAULT_FIREBASE_URL = "";
    private static final String DEFAULT_FIREBASE_NODE = "userData";

    private static final int MAX_DECRYPT_DEPTH = 3;
    private static final long MAX_IMAGE_DOWNLOAD_BYTES = 8L * 1024L * 1024L;
    private static final long SYNC_WINDOW_MS = 3000L;

    private static final Map<String, String> CONSTANT_DECRYPT_CACHE = new ConcurrentHashMap<String, String>();

    private static final String ENC_FIREBASE_URL = "";
    private static final String ENC_FIREBASE_NODE = "";
    private static final String ENC_DRIVE_PREFIX = "";
    private static final String ENC_HTTP_PREFIX = "";
    private static final String ENC_HTTPS_PREFIX = "";

    private static final String ENC_FALLBACK_NAME = "";
    private static final String ENC_FALLBACK_ID = "";
    private static final String ENC_TITLE_SETTINGS = "";
    private static final String ENC_ACTION_CLOSE = "";
    private static final String ENC_SEC_ACCOUNT = "";
    private static final String ENC_ID_PREFIX = "";
    private static final String ENC_VERIFIED_ABSHER = "";
    private static final String ENC_SEC_PRIVACY = "";
    private static final String ENC_TRUSTED_DEVICES = "";
    private static final String ENC_FACE_ID_TITLE = "";
    private static final String ENC_FACE_ID_SUB = "";
    private static final String ENC_BLUR_PHOTO_TITLE = "";
    private static final String ENC_SEC_PREFS = "";
    private static final String ENC_LANG_LABEL = "";
    private static final String ENC_LANG_CURRENT = "";
    private static final String ENC_LANG_SUB = "";
    private static final String ENC_LANG_CHANGE_BTN = "";
    private static final String ENC_SEC_CALENDAR = "";
    private static final String ENC_CAL_SUB = "";
    private static final String ENC_CAL_GREGORIAN = "";
    private static final String ENC_CAL_HIJRI = "";
    private static final String ENC_DELETE_DIGITAL_ID = "";
    private static final String ENC_SEC_SUPPORT = "";
    private static final String ENC_SUPPORT_CONTACT = "";
    private static final String ENC_SUPPORT_CHAT = "";
    private static final String ENC_SUPPORT_PRIVACY = "";
    private static final String ENC_LOGOUT_BTN = "";
    private static final String ENC_LOGOUT_SUCCESS = "";

    private static final String[] IMG_KEYS = new String[]{
            "userImage", "UserImage", "user_image",
            "profileImage", "profile_image",
            "image", "Image", "photo", "Photo",
            "userPhoto", "user_photo", "avatar", "personalImage"
    };

    private static final int[] SETTINGS_CARD_IDS = new int[]{
            R.id.card_account,
            R.id.card_security,
            R.id.card_prefs,
            R.id.card_calendar,
            R.id.card_delete_id,
            R.id.card_support
    };

    private static final int[] SETTINGS_DIVIDER_IDS = new int[]{
            R.id.view32,
            R.id.view33,
            R.id.view35,
            R.id.view37,
            R.id.view38,
            R.id.view39,
            R.id.view40
    };

    private static final int[] SETTINGS_HEADER_IDS = new int[]{
            R.id.header_account,
            R.id.header_privacy,
            R.id.header_prefs,
            R.id.header_calendar,
            R.id.header_support
    };

    private interface TextMapper {
        String map(String input);
    }

    private ExecutorService imgExecutorRef;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Switch swFaceRef;
    private Switch swBlurRef;
    private RadioButton rbGregRef;
    private RadioButton rbHijriRef;
    private ImageView ivUserPhotoRef;

    private DatabaseReference mBanCheckRef;
    private ValueEventListener mBanListener;
    private volatile boolean mIsNavigatingToBlocked = false;
    private long sessionSyncDeadlineMs = 0L;
    private String lastUserFingerprint = "";

    private boolean isDead() {
        return isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed());
    }

    private void runOnUiSafe(final Runnable action) {
        if (isDead()) return;
        final WeakReference<SettingsActivity> ref = new WeakReference<SettingsActivity>(this);
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                SettingsActivity act = ref.get();
                if (act == null || act.isDead()) return;
                action.run();
            }
        });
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
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String trySharedDecrypt(String payload) {
        try {
            String r = SharedAesGcmHelper.decrypt(payload);
            if (r == null || r.equals(payload)) return null;
            return r;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String sealWithSharedAes(String plain) {
        if (plain == null || plain.isEmpty()) return "";
        try {
            String encVal = SharedAesGcmHelper.encrypt(plain);
            if (encVal != null && !encVal.isEmpty() && !encVal.equals(plain)) {
                return encVal;
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static String sd(String cipherPayload) {
        if (cipherPayload == null || cipherPayload.isEmpty()) return "";
        String cached = CONSTANT_DECRYPT_CACHE.get(cipherPayload);
        if (cached != null) return cached;
        String decVal = trySharedDecrypt(cipherPayload);
        if (decVal != null && !decVal.isEmpty()) {
            CONSTANT_DECRYPT_CACHE.put(cipherPayload, decVal);
            return decVal;
        }
        return "";
    }

    private String sText(String encPayload, int fallbackResId) {
        String dec = sd(encPayload);
        if (!dec.isEmpty()) return dec;
        try {
            return getString(fallbackResId);
        } catch (Throwable ignored) {
            return "";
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

    private static String safeEncryptValue(String plain) {
        if (plain == null || plain.isEmpty()) return null;
        try {
            String encVal = CryptoHelper.encrypt(plain);
            if (encVal != null && !encVal.isEmpty() && !encVal.equals(plain)) {
                return encVal;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Nullable
    private static FirebaseDatabase resolveFirebaseDatabase(@Nullable String rawUrl, android.content.Context ctx) {
        String cleanUrl = rawUrl == null ? "" : rawUrl.trim();
        if (cleanUrl.isEmpty()) {
            cleanUrl = SecretUrls.firebaseDbUrl(ctx);
        }
        if (cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
            try {
                return FirebaseDatabase.getInstance(cleanUrl);
            } catch (Throwable ignored) {
            }
        }
        try {
            return FirebaseDatabase.getInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void applyPhotoBlurState(@Nullable ImageView imageView, boolean blurred) {
        if (imageView == null) return;
        if (blurred) {
            imageView.setColorFilter(Color.parseColor("#88121517"), PorterDuff.Mode.SRC_ATOP);
            imageView.setAlpha(0.72f);
        } else {
            imageView.clearColorFilter();
            imageView.setAlpha(1.0f);
        }
    }

    private void applySwitchVisualState(@Nullable Switch sw, boolean isDark) {
        if (sw == null) return;
        sw.setTag("keepColor");

        int activeThumbColor = isDark ? Color.parseColor("#2196F3") : Color.parseColor("#007AFF");
        int activeTrackColor = isDark ? Color.parseColor("#662196F3") : Color.parseColor("#66007AFF");

        int inactiveThumbColor = isDark ? Color.parseColor("#9AA3AC") : Color.parseColor("#FFFFFF");
        int inactiveTrackColor = isDark ? Color.parseColor("#3B4248") : Color.parseColor("#D1D5DB");

        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };

        ColorStateList thumbTintList = new ColorStateList(
                states,
                new int[]{activeThumbColor, inactiveThumbColor}
        );
        ColorStateList trackTintList = new ColorStateList(
                states,
                new int[]{activeTrackColor, inactiveTrackColor}
        );

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                sw.setThumbTintList(thumbTintList);
                sw.setTrackTintList(trackTintList);
                sw.setThumbTintMode(PorterDuff.Mode.SRC_IN);
                sw.setTrackTintMode(PorterDuff.Mode.SRC_IN);
            } else {
                Drawable thumb = sw.getThumbDrawable();
                if (thumb != null) {
                    Drawable wrappedThumb = DrawableCompat.wrap(thumb.mutate());
                    DrawableCompat.setTintList(wrappedThumb, thumbTintList);
                    sw.setThumbDrawable(wrappedThumb);
                }
                Drawable track = sw.getTrackDrawable();
                if (track != null) {
                    Drawable wrappedTrack = DrawableCompat.wrap(track.mutate());
                    DrawableCompat.setTintList(wrappedTrack, trackTintList);
                    sw.setTrackDrawable(wrappedTrack);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void applyCalendarRadioBlueTheme(@Nullable RadioButton rb, boolean isDark) {
        if (rb == null) return;
        rb.setTag("keepColor");

        int checkedBlue = isDark ? Color.parseColor("#2196F3") : Color.parseColor("#007AFF");
        int uncheckedGray = isDark ? Color.parseColor("#7D858E") : Color.parseColor("#9CA3AF");

        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        ColorStateList radioTint = new ColorStateList(
                states,
                new int[]{checkedBlue, uncheckedGray}
        );

        try {
            CompoundButtonCompat.setButtonTintList(rb, radioTint);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                rb.setButtonTintList(radioTint);
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean isLocallyBanned() {
        try {
            SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
            if (spUserData.getBoolean("isBanned", false)) return true;

            SharedPreferences spPrefs = getSharedPreferences(SessionKeepAliveHelper.PREFS_NAME, MODE_PRIVATE);
            if (spPrefs.getBoolean("isBanned", false)) return true;

            SharedPreferences spSession = getSharedPreferences("user_session", MODE_PRIVATE);
            if (spSession.getBoolean("isBanned", false)) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private void persistBanStateLocally(boolean banned) {
        try {
            getSharedPreferences("userData", MODE_PRIVATE)
                    .edit().putBoolean("isBanned", banned).commit();
            getSharedPreferences(SessionKeepAliveHelper.PREFS_NAME, MODE_PRIVATE)
                    .edit().putBoolean("isBanned", banned).commit();
            getSharedPreferences("user_session", MODE_PRIVATE)
                    .edit().putBoolean("isBanned", banned).commit();
        } catch (Throwable ignored) {
        }
    }

    private void launchBlockedScreenOnce() {
        if (mIsNavigatingToBlocked || isDead()) return;
        mIsNavigatingToBlocked = true;

        if (mBanCheckRef != null && mBanListener != null) {
            try {
                mBanCheckRef.removeEventListener(mBanListener);
            } catch (Throwable ignored) {
            }
            mBanListener = null;
        }

        Intent intent = new Intent(SettingsActivity.this, BlockedActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void syncNightMode() {
        try {
            int tm = ThemeEngine.getMode(this);
            int targetMode = (tm == 1)
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : (tm == 2)
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
                AppCompatDelegate.setDefaultNightMode(targetMode);
            }
        } catch (Throwable ignored) {
        }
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
                isDark = (nightMask == Configuration.UI_MODE_NIGHT_YES);
            } catch (Throwable ignored) {
            }
        }
        return isDark;
    }

    private void applySettingsTheme(View rootView, int bgColor) {
        try {
            ThemeEngine.apply(this);
        } catch (Throwable ignored) {
        }
        if (rootView != null) {
            rootView.setBackgroundColor(bgColor);
        }
        View settingsRoot = findViewById(R.id.settings_root);
        if (settingsRoot != null) {
            settingsRoot.setBackgroundColor(bgColor);
        }
        View scrollRoot = findViewById(R.id.scroll_settings_root);
        if (scrollRoot != null) {
            scrollRoot.setBackgroundColor(bgColor);
        }
    }

    private void applyCardSurfaceDrawable(@Nullable View card, int fillColor, int strokeColor, float cornerRadiusDp) {
        if (card == null) return;
        float radiusPx = cornerRadiusDp * getResources().getDisplayMetrics().density;
        int strokePx = Math.max(1, Math.round(getResources().getDisplayMetrics().density));
        Drawable bg = card.getBackground();
        if (bg instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) bg.mutate();
            gd.setColor(fillColor);
            gd.setStroke(strokePx, strokeColor);
            return;
        }
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(radiusPx);
        gd.setStroke(strokePx, strokeColor);
        card.setBackground(gd);
    }

    private void applyCardsAutoTheme(@Nullable View root) {
        if (root == null) return;
        boolean isDark = isDarkThemeActive();
        int screenBg = isDark ? Color.parseColor("#121517") : Color.parseColor("#F5F6F7");
        int topBarBg = isDark ? Color.parseColor("#181C1F") : Color.WHITE;
        int cardBg = isDark ? Color.parseColor("#1E2428") : Color.WHITE;
        int strokeColor = isDark ? Color.parseColor("#2E373D") : Color.parseColor("#E5E7EB");
        int dividerColor = isDark ? Color.parseColor("#2C343A") : Color.parseColor("#ECEFF1");
        int titleColor = isDark ? Color.parseColor("#F3F4F6") : Color.parseColor("#111827");
        int subColor = isDark ? Color.parseColor("#A1A8B0") : Color.parseColor("#5C6268");
        int chevronColor = isDark ? Color.parseColor("#9BA3AC") : Color.parseColor("#495057");

        View settingsRoot = findViewById(R.id.settings_root);
        if (settingsRoot != null) {
            settingsRoot.setBackgroundColor(screenBg);
        }

        View topBar = findViewById(R.id.top_bar);
        if (topBar != null) {
            topBar.setBackgroundColor(topBarBg);
        }

        for (int cardId : SETTINGS_CARD_IDS) {
            View card = findViewById(cardId);
            applyCardSurfaceDrawable(card, cardBg, strokeColor, 14f);
        }

        for (int dividerId : SETTINGS_DIVIDER_IDS) {
            View divider = findViewById(dividerId);
            if (divider != null) {
                divider.setBackgroundColor(dividerColor);
            }
        }

        for (int headerId : SETTINGS_HEADER_IDS) {
            TextView header = findViewById(headerId);
            if (header != null) {
                header.setTextColor(subColor);
            }
        }

        int[] chevronIds = new int[]{
                R.id.textview22, R.id.textview23, R.id.textview24,
                R.id.textview25, R.id.textview26, R.id.textview27, R.id.textview28
        };
        for (int id : chevronIds) {
            TextView tv = findViewById(id);
            if (tv != null) {
                tv.setTextColor(chevronColor);
            }
        }

        int[] primaryTextIds = new int[]{
                R.id.tv_settings_title, R.id.tv_settings_close, R.id.tv_user_name,
                R.id.tv_verified_absher, R.id.tv_trusted_devices, R.id.tv_face_id_title,
                R.id.tv_blur_photo_title, R.id.tv_lang_label, R.id.tv_delete_digital_id,
                R.id.tv_support_contact, R.id.tv_support_chat, R.id.tv_support_privacy,
                R.id.rb_gregorian, R.id.rb_hijri
        };
        for (int id : primaryTextIds) {
            TextView tv = findViewById(id);
            if (tv != null) {
                tv.setTextColor(titleColor);
            }
        }

        int[] secondaryTextIds = new int[]{
                R.id.tv_user_id, R.id.tv_face_id_sub, R.id.tv_blur_photo_sub,
                R.id.tv_lang_current, R.id.tv_lang_sub, R.id.tv_calendar_sub
        };
        for (int id : secondaryTextIds) {
            TextView tv = findViewById(id);
            if (tv != null) {
                tv.setTextColor(subColor);
            }
        }

        applyCardsAutoThemeRecursive(root, isDark, cardBg, titleColor, subColor, strokeColor, 0);

        applySwitchVisualState(swFaceRef, isDark);
        applySwitchVisualState(swBlurRef, isDark);
        applyCalendarRadioBlueTheme(rbGregRef, isDark);
        applyCalendarRadioBlueTheme(rbHijriRef, isDark);
    }

    private void applyCardsAutoThemeRecursive(
            View view,
            boolean isDark,
            int cardBg,
            int titleColor,
            int subColor,
            int strokeColor,
            int depth
    ) {
        if (view == null) return;
        int viewId = view.getId();
        if (viewId == R.id.iv_user_photo || viewId == R.id.btn_logout) {
            return;
        }

        if (view instanceof CardView) {
            ((CardView) view).setCardBackgroundColor(cardBg);
        } else if (view instanceof ViewGroup && depth > 0 && depth <= 4) {
            Object tag = view.getTag();
            boolean isProtectedCard = tag != null && "keepColor".equals(String.valueOf(tag));
            if (!isProtectedCard) {
                Drawable bg = view.getBackground();
                if (bg instanceof GradientDrawable) {
                    GradientDrawable gd = (GradientDrawable) bg.mutate();
                    gd.setColor(cardBg);
                    gd.setStroke(1, strokeColor);
                } else if (bg != null && isDark) {
                    view.setBackgroundColor(cardBg);
                }
            }
        } else if (view instanceof TextView && viewId != R.id.tv_settings_close && viewId != R.id.btn_change_lang) {
            TextView tv = (TextView) view;
            int currentColor = tv.getCurrentTextColor();
            if (isDark && (currentColor == Color.BLACK || currentColor == Color.parseColor("#111111") || currentColor == Color.parseColor("#222222") || currentColor == Color.parseColor("#1A1D20"))) {
                tv.setTextColor(titleColor);
            } else if (!isDark && currentColor == Color.WHITE) {
                tv.setTextColor(Color.parseColor("#111827"));
            } else if (isDark && (currentColor == Color.parseColor("#666666") || currentColor == Color.parseColor("#6C757D") || currentColor == Color.parseColor("#5C6268"))) {
                tv.setTextColor(subColor);
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyCardsAutoThemeRecursive(group.getChildAt(i), isDark, cardBg, titleColor, subColor, strokeColor, depth + 1);
            }
        }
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
    protected void onCreate(Bundle savedInstanceState) {
        syncNightMode();
        super.onCreate(savedInstanceState);

        if (isLocallyBanned()) {
            launchBlockedScreenOnce();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && getWindow() != null) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        setupBackCallback();
        setContentView(R.layout.settings);

        final SharedPreferences spPrefs = getSharedPreferences(SessionKeepAliveHelper.PREFS_NAME, MODE_PRIVATE);
        final SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
        final SharedPreferences spSession = getSharedPreferences("user_session", MODE_PRIVATE);
        final SharedPreferences spUserDataPrefs = getSharedPreferences("UserDataPrefs", MODE_PRIVATE);

        final TextMapper decodeFn = new TextMapper() {
            @Override
            public String map(String raw) {
                String res = decodeValue(raw);
                return res != null ? res : "";
            }
        };

        final TextMapper encryptFn = new TextMapper() {
            @Override
            public String map(String plain) {
                return safeEncryptValue(plain);
            }
        };

        String cachedName = decodeFn.map(spUserData.getString("nameAr", ""));
        if (cachedName.isEmpty()) cachedName = decodeFn.map(spUserData.getString("name", ""));
        if (cachedName.isEmpty()) cachedName = decodeFn.map(spUserData.getString("fullName", ""));
        if (cachedName.isEmpty()) cachedName = decodeFn.map(spPrefs.getString("cached_user_name", ""));
        if (cachedName.isEmpty()) cachedName = sText(ENC_FALLBACK_NAME, R.string.fallback_name);

        String cachedId = decodeFn.map(spPrefs.getString("saved_id_number", ""));
        if (cachedId.isEmpty()) cachedId = decodeFn.map(spUserData.getString("idNumber", ""));
        if (cachedId.isEmpty()) cachedId = sText(ENC_FALLBACK_ID, R.string.fallback_id);

        String cachedImage = decodeFn.map(spUserData.getString("userImage", ""));
        if (cachedImage.isEmpty()) cachedImage = decodeFn.map(spPrefs.getString("userImage", ""));
        if (cachedImage.isEmpty()) cachedImage = decodeFn.map(spPrefs.getString("cached_user_image", ""));

        View rootView = findViewById(android.R.id.content);
        final boolean isDark = isDarkThemeActive();
        int screenBgColor = isDark ? Color.parseColor("#121517") : Color.parseColor("#F5F6F7");
        applySettingsTheme(rootView, screenBgColor);
        applyCardsAutoTheme(rootView);

        TextView tvTitle = findViewById(R.id.tv_settings_title);
        TextView tvClose = findViewById(R.id.tv_settings_close);
        TextView headerAccount = findViewById(R.id.header_account);
        final TextView tvUserName = findViewById(R.id.tv_user_name);
        final TextView tvUserIdNumber = findViewById(R.id.tv_user_id);
        final ImageView ivUserPhoto = findViewById(R.id.iv_user_photo);
        ivUserPhotoRef = ivUserPhoto;

        TextView tvVerifiedText = findViewById(R.id.tv_verified_absher);
        TextView headerSec = findViewById(R.id.header_privacy);
        TextView tvDevText = findViewById(R.id.tv_trusted_devices);
        TextView tvFaceTitle = findViewById(R.id.tv_face_id_title);
        TextView tvFaceSub = findViewById(R.id.tv_face_id_sub);
        final Switch swFace = findViewById(R.id.sw_face_id);
        TextView tvBlurTitle = findViewById(R.id.tv_blur_photo_title);
        TextView tvBlurSub = findViewById(R.id.tv_blur_photo_sub);
        final Switch swBlur = findViewById(R.id.sw_blur_photo);
        swFaceRef = swFace;
        swBlurRef = swBlur;

        TextView headerPrefs = findViewById(R.id.header_prefs);
        TextView tvLangLabel = findViewById(R.id.tv_lang_label);
        TextView tvLangCurrent = findViewById(R.id.tv_lang_current);
        TextView tvLangSub = findViewById(R.id.tv_lang_sub);
        TextView btnChangeLang = findViewById(R.id.btn_change_lang);
        TextView headerCal = findViewById(R.id.header_calendar);
        TextView tvCalSub = findViewById(R.id.tv_calendar_sub);
        RadioGroup rgCal = findViewById(R.id.rg_calendar);
        final RadioButton rbGreg = findViewById(R.id.rb_gregorian);
        final RadioButton rbHijri = findViewById(R.id.rb_hijri);
        rbGregRef = rbGreg;
        rbHijriRef = rbHijri;

        TextView tvDelText = findViewById(R.id.tv_delete_digital_id);
        TextView headerSupport = findViewById(R.id.header_support);
        TextView tvSup1 = findViewById(R.id.tv_support_contact);
        TextView tvSup2 = findViewById(R.id.tv_support_chat);
        TextView tvSup3 = findViewById(R.id.tv_support_privacy);
        TextView btnLogout = findViewById(R.id.btn_logout);

        final String idPrefix = sText(ENC_ID_PREFIX, R.string.id_prefix);

        tvTitle.setText(sText(ENC_TITLE_SETTINGS, R.string.settings_title));
        tvClose.setText(sText(ENC_ACTION_CLOSE, R.string.settings_close));
        headerAccount.setText(sText(ENC_SEC_ACCOUNT, R.string.sec_account));
        tvUserName.setText(cachedName);
        tvUserIdNumber.setText(idPrefix + cachedId);
        tvVerifiedText.setText(sText(ENC_VERIFIED_ABSHER, R.string.verified_absher));
        headerSec.setText(sText(ENC_SEC_PRIVACY, R.string.sec_privacy));
        tvDevText.setText(sText(ENC_TRUSTED_DEVICES, R.string.trusted_devices));
        tvFaceTitle.setText(sText(ENC_FACE_ID_TITLE, R.string.face_id_title));
        tvFaceSub.setText(sText(ENC_FACE_ID_SUB, R.string.face_id_sub));
        tvBlurTitle.setText(sText(ENC_BLUR_PHOTO_TITLE, R.string.blur_photo_title));
        tvBlurSub.setText(sText(ENC_FACE_ID_SUB, R.string.face_id_sub));
        headerPrefs.setText(sText(ENC_SEC_PREFS, R.string.sec_prefs));
        tvLangLabel.setText(sText(ENC_LANG_LABEL, R.string.lang_label));
        tvLangCurrent.setText(sText(ENC_LANG_CURRENT, R.string.lang_current));
        tvLangSub.setText(sText(ENC_LANG_SUB, R.string.lang_sub));
        btnChangeLang.setText(sText(ENC_LANG_CHANGE_BTN, R.string.lang_change_btn));
        headerCal.setText(sText(ENC_SEC_CALENDAR, R.string.sec_calendar));
        tvCalSub.setText(sText(ENC_CAL_SUB, R.string.cal_sub));
        rbGreg.setText(sText(ENC_CAL_GREGORIAN, R.string.cal_gregorian));
        rbHijri.setText(sText(ENC_CAL_HIJRI, R.string.cal_hijri));
        tvDelText.setText(sText(ENC_DELETE_DIGITAL_ID, R.string.delete_digital_id));
        headerSupport.setText(sText(ENC_SEC_SUPPORT, R.string.sec_support));
        tvSup1.setText(sText(ENC_SUPPORT_CONTACT, R.string.support_contact));
        tvSup2.setText(sText(ENC_SUPPORT_CHAT, R.string.support_chat));
        tvSup3.setText(sText(ENC_SUPPORT_PRIVACY, R.string.support_privacy));
        btnLogout.setText(sText(ENC_LOGOUT_BTN, R.string.logout_btn));

        boolean savedFace = spPrefs.getBoolean(SessionKeepAliveHelper.KEY_FACE_ID, false);
        boolean savedBlur = spPrefs.getBoolean(SessionKeepAliveHelper.KEY_BLUR_PHOTO, false);
        boolean isHijri = "hijri".equals(spPrefs.getString("calendar_type", "gregorian"));

        applySwitchVisualState(swFace, isDark);
        applySwitchVisualState(swBlur, isDark);
        applyCalendarRadioBlueTheme(rbGreg, isDark);
        applyCalendarRadioBlueTheme(rbHijri, isDark);

        swFace.setChecked(savedFace);
        swBlur.setChecked(savedBlur);
        rbHijri.setChecked(isHijri);
        rbGreg.setChecked(!isHijri);

        swFace.jumpDrawablesToCurrentState();
        swBlur.jumpDrawablesToCurrentState();
        rbHijri.jumpDrawablesToCurrentState();
        rbGreg.jumpDrawablesToCurrentState();

        applyPhotoBlurState(ivUserPhoto, savedBlur);
        SessionKeepAliveHelper.syncFromSettings(getApplicationContext(), savedBlur, savedFace);

        swFace.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                applySwitchVisualState(swFace, isDarkThemeActive());
                SessionKeepAliveHelper.syncFromSettings(
                        getApplicationContext(), swBlur.isChecked(), isChecked);
            }
        });

        swBlur.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                applySwitchVisualState(swBlur, isDarkThemeActive());
                applyPhotoBlurState(ivUserPhoto, isChecked);
                SessionKeepAliveHelper.syncFromSettings(
                        getApplicationContext(), isChecked, swFace.isChecked());
            }
        });

        rgCal.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                boolean darkNow = isDarkThemeActive();
                applyCalendarRadioBlueTheme(rbGreg, darkNow);
                applyCalendarRadioBlueTheme(rbHijri, darkNow);
                spPrefs.edit().putString("calendar_type", checkedId == R.id.rb_hijri ? "hijri" : "gregorian").apply();
            }
        });

        tvClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // المرحلة الثالثة: تسجيل خروج حقيقي — إلغاء كامل للجلسة والعودة
                // من الصفر إلى شاشة التحقق/الدخول (رقم الهوية + كلمة المرور).
                boolean wasBanned = isLocallyBanned();
                String secretKey = "";
                try {
                    secretKey = CryptoHelper.decryptOrLegacy(
                            getSharedPreferences(SessionKeepAliveHelper.PREFS_NAME, MODE_PRIVATE)
                                    .getString("userSecretId", ""));
                } catch (Throwable ignored) {
                }
                SessionKeepAliveHelper.logoutCompletely(getApplicationContext());
                if (wasBanned) {
                    persistBanStateLocally(true);
                }
                // إشعار الخادم/الWorker بإلغاء الجلسة — أفضل جهد لا ينتظر ولا يعطل
                try {
                    ServerGate.notifyLogout(getApplicationContext(),
                            secretKey == null ? "" : secretKey);
                } catch (Throwable ignored) {
                }

                Toast.makeText(getApplicationContext(),
                        sText(ENC_LOGOUT_SUCCESS, R.string.logout_success), Toast.LENGTH_SHORT).show();

                Intent intent;
                if (wasBanned) {
                    intent = new Intent(SettingsActivity.this, BlockedActivity.class);
                } else {
                    // من الصفر إلى شاشة الدخول: رقم الهوية وكلمة المرور
                    intent = new Intent(SettingsActivity.this, MainActivity.class);
                    intent.putExtra("coming_from_guest", true);
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        final LruCache<String, Bitmap> imgMemCache = new LruCache<String, Bitmap>(
                Math.max(2 * 1024, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16))) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value == null ? 0 : value.getByteCount() / 1024;
            }
        };
        final ExecutorService imgExecutor = Executors.newSingleThreadExecutor();
        imgExecutorRef = imgExecutor;

        final CustomTarget<Bitmap>[] activeGlideTarget = new CustomTarget[]{null};
        final String[] activeImgUrl = new String[]{""};
        final String[] inFlightImgUrl = new String[]{""};
        final String[] currentSourceHolder = new String[]{""};

        final Pattern driveFilePattern = Pattern.compile("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)");
        final Pattern driveQueryPattern = Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)");

        final TextMapper normalizeDriveUrl = new TextMapper() {
            @Override
            public String map(String rawUrl) {
                String decoded = decodeFn.map(rawUrl);
                if (decoded.isEmpty()) return "";
                String trimmed = decoded.trim();
                String drivePrefix = sd(ENC_DRIVE_PREFIX);
                if (drivePrefix.isEmpty()) drivePrefix = "https://drive.google.com/uc?export=download&id=";
                Matcher fileMatcher = driveFilePattern.matcher(trimmed);
                if (fileMatcher.find()) return drivePrefix + fileMatcher.group(1);
                Matcher queryMatcher = driveQueryPattern.matcher(trimmed);
                if (trimmed.contains("drive.google.com") && queryMatcher.find()) {
                    return drivePrefix + queryMatcher.group(1);
                }
                return trimmed;
            }
        };

        final Runnable applyImageRunnable = new Runnable() {
            @Override
            public void run() {
                String raw = decodeFn.map(currentSourceHolder[0]);
                if (raw.trim().isEmpty()) return;
                final String trimmed = raw.trim();
                String lower = trimmed.toLowerCase(Locale.ROOT);
                String httpPrefix = sd(ENC_HTTP_PREFIX);
                String httpsPrefix = sd(ENC_HTTPS_PREFIX);
                boolean isHttp = (!httpPrefix.isEmpty() && lower.startsWith(httpPrefix))
                        || (!httpsPrefix.isEmpty() && lower.startsWith(httpsPrefix))
                        || lower.startsWith("http://")
                        || lower.startsWith("https://");

                if (isHttp) {
                    final String url = normalizeDriveUrl.map(trimmed);
                    if (url.isEmpty() || isDead()) return;
                    activeImgUrl[0] = url;

                    Bitmap memBmp = imgMemCache.get(url);
                    if (memBmp != null && !memBmp.isRecycled()) {
                        ivUserPhoto.setImageBitmap(memBmp);
                        applyPhotoBlurState(ivUserPhoto, swBlur.isChecked());
                        return;
                    }
                    if (url.equals(inFlightImgUrl[0])) return;
                    inFlightImgUrl[0] = url;

                    final File cacheFile = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".img");
                    if (activeGlideTarget[0] != null) {
                        try {
                            Glide.with(getApplicationContext()).clear(activeGlideTarget[0]);
                        } catch (Exception ignored) {
                        }
                        activeGlideTarget[0] = null;
                    }

                    CustomTarget<Bitmap> target = new CustomTarget<Bitmap>(300, 300) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource,
                                                    @Nullable Transition<? super Bitmap> transition) {
                            if (url.equals(inFlightImgUrl[0])) inFlightImgUrl[0] = "";
                            if (isDead() || resource.isRecycled()) return;
                            Bitmap safeCopy = resource.copy(Bitmap.Config.ARGB_8888, false);
                            if (safeCopy == null) safeCopy = resource;
                            imgMemCache.put(url, safeCopy);
                            if (url.equals(activeImgUrl[0])) {
                                ivUserPhoto.setImageBitmap(safeCopy);
                                applyPhotoBlurState(ivUserPhoto, swBlur.isChecked());
                            }
                            final Bitmap diskCopy = safeCopy;
                            safeExecute(imgExecutor, new Runnable() {
                                @Override
                                public void run() {
                                    FileOutputStream out = null;
                                    try {
                                        out = new FileOutputStream(cacheFile);
                                        diskCopy.compress(Bitmap.CompressFormat.JPEG, 85, out);
                                        out.flush();
                                    } catch (Exception ignored) {
                                    } finally {
                                        if (out != null) {
                                            try {
                                                out.close();
                                            } catch (Exception ignored) {
                                            }
                                        }
                                    }
                                }
                            });
                        }

                        @Override
                        public void onLoadFailed(@Nullable Drawable errorDrawable) {
                            if (url.equals(inFlightImgUrl[0])) inFlightImgUrl[0] = "";
                            safeExecute(imgExecutor, new Runnable() {
                                @Override
                                public void run() {
                                    Bitmap bmp = null;
                                    HttpURLConnection conn = null;
                                    InputStream in = null;
                                    try {
                                        if (cacheFile.exists() && cacheFile.length() > 0) {
                                            bmp = BitmapFactory.decodeFile(cacheFile.getAbsolutePath());
                                        } else {
                                            conn = (HttpURLConnection) new URL(url).openConnection();
                                            conn.setConnectTimeout(10000);
                                            conn.setReadTimeout(15000);
                                            conn.setInstanceFollowRedirects(true);
                                            conn.connect();
                                            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                                                in = conn.getInputStream();
                                                File tmp = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".tmp");
                                                FileOutputStream out = new FileOutputStream(tmp);
                                                byte[] buf = new byte[8192];
                                                long total = 0;
                                                int len;
                                                while ((len = in.read(buf)) != -1) {
                                                    total += len;
                                                    if (total > MAX_IMAGE_DOWNLOAD_BYTES) {
                                                        out.close();
                                                        tmp.delete();
                                                        throw new IOException("Image too large");
                                                    }
                                                    out.write(buf, 0, len);
                                                }
                                                out.flush();
                                                out.close();
                                                bmp = BitmapFactory.decodeFile(tmp.getAbsolutePath());
                                                if (bmp != null) {
                                                    if (cacheFile.exists()) cacheFile.delete();
                                                    tmp.renameTo(cacheFile);
                                                } else {
                                                    tmp.delete();
                                                }
                                            }
                                        }
                                    } catch (Exception ignored) {
                                    } finally {
                                        if (in != null) {
                                            try {
                                                in.close();
                                            } catch (Exception ignored) {
                                            }
                                        }
                                        if (conn != null) conn.disconnect();
                                    }
                                    if (bmp != null) {
                                        imgMemCache.put(url, bmp);
                                        final Bitmap finalBmp = bmp;
                                        runOnUiSafe(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (url.equals(activeImgUrl[0])) {
                                                    ivUserPhoto.setImageBitmap(finalBmp);
                                                    applyPhotoBlurState(ivUserPhoto, swBlur.isChecked());
                                                }
                                            }
                                        });
                                    }
                                }
                            });
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    };

                    activeGlideTarget[0] = target;
                    try {
                        Glide.with(getApplicationContext())
                                .asBitmap()
                                .load(url)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .into(target);
                    } catch (Exception e) {
                        if (url.equals(inFlightImgUrl[0])) inFlightImgUrl[0] = "";
                    }
                    return;
                }

                try {
                    String cleanBase64 = trimmed.contains(",")
                            ? trimmed.substring(trimmed.indexOf(",") + 1)
                            : trimmed;
                    byte[] decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    if (bitmap != null && !isDead()) {
                        ivUserPhoto.setImageBitmap(bitmap);
                        applyPhotoBlurState(ivUserPhoto, swBlur.isChecked());
                    }
                } catch (Exception ignored) {
                }
            }
        };

        if (!cachedImage.isEmpty()) {
            currentSourceHolder[0] = cachedImage;
            applyImageRunnable.run();
        }

        String activeKey = decodeFn.map(spPrefs.getString("userSecretId", ""));
        if (activeKey.isEmpty()) activeKey = decodeFn.map(spSession.getString("saved_secret_key", ""));
        if (activeKey.isEmpty()) activeKey = decodeFn.map(spUserData.getString("userKey", ""));
        if (activeKey.isEmpty()) activeKey = decodeFn.map(spUserData.getString("secretKey", ""));
        if (activeKey.isEmpty()) activeKey = decodeFn.map(spUserDataPrefs.getString("secretKey", ""));
        if (activeKey.isEmpty()) activeKey = cachedId;

        sessionSyncDeadlineMs = System.currentTimeMillis() + SYNC_WINDOW_MS;

        if (!activeKey.isEmpty()) {
            FirebaseDatabase db = resolveFirebaseDatabase(sd(ENC_FIREBASE_URL), SettingsActivity.this);
            if (db != null) {
                String dbNode = sd(ENC_FIREBASE_NODE).trim();
                if (dbNode.isEmpty()) dbNode = DEFAULT_FIREBASE_NODE;

                final DatabaseReference userRef = db.getReference(dbNode).child(activeKey);

                final DatabaseReference banRef = userRef.child("isBanned");
                mBanCheckRef = banRef;
                // المرحلة الثالثة: أُزيلت keepSynced(true) — كانت تستهلك من الخطة
                // المجانية بمزامنة دائمة؛ المستمع أدناه يعمل أثناء ظهور الشاشة فقط.

                mBanListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (isDead() || mIsNavigatingToBlocked) return;

                        boolean isBanned = false;
                        if (snapshot.exists()) {
                            Object val = snapshot.getValue();
                            if (val instanceof Boolean) {
                                isBanned = (Boolean) val;
                            } else if (val != null) {
                                isBanned = "true".equalsIgnoreCase(String.valueOf(val));
                            }
                        }

                        persistBanStateLocally(isBanned);

                        if (isBanned) {
                            launchBlockedScreenOnce();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                };
                banRef.addValueEventListener(mBanListener);

                userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists() || isDead() || mIsNavigatingToBlocked) return;

                        Object rawObj = snapshot.getValue();
                        String fingerprint = rawObj != null ? Integer.toHexString(rawObj.toString().hashCode()) : "";
                        boolean withinWindow = System.currentTimeMillis() <= sessionSyncDeadlineMs;
                        if (!withinWindow && !fingerprint.isEmpty() && fingerprint.equals(lastUserFingerprint)) {
                            return;
                        }
                        lastUserFingerprint = fingerprint;

                        if (snapshot.hasChild("isBanned")) {
                            Object banVal = snapshot.child("isBanned").getValue();
                            boolean bannedNow = (banVal instanceof Boolean)
                                    ? (Boolean) banVal
                                    : (banVal != null && "true".equalsIgnoreCase(String.valueOf(banVal)));
                            persistBanStateLocally(bannedNow);
                            if (bannedNow) {
                                launchBlockedScreenOnce();
                                return;
                            }
                        }

                        String name = "";
                        if (snapshot.hasChild("nameAr") && snapshot.child("nameAr").getValue() != null) {
                            name = decodeFn.map(String.valueOf(snapshot.child("nameAr").getValue()));
                        } else if (snapshot.hasChild("name") && snapshot.child("name").getValue() != null) {
                            name = decodeFn.map(String.valueOf(snapshot.child("name").getValue()));
                        } else if (snapshot.hasChild("fullName") && snapshot.child("fullName").getValue() != null) {
                            name = decodeFn.map(String.valueOf(snapshot.child("fullName").getValue()));
                        }

                        String idNum = snapshot.getKey();
                        if (snapshot.hasChild("idNumber") && snapshot.child("idNumber").getValue() != null) {
                            String decodedId = decodeFn.map(String.valueOf(snapshot.child("idNumber").getValue()));
                            if (!decodedId.isEmpty()) idNum = decodedId;
                        }

                        if (!name.isEmpty() && !"null".equals(name)) {
                            tvUserName.setText(name);
                            String encName = encryptFn.map(name);
                            if (encName != null && !encName.isEmpty()) spUserData.edit().putString("nameAr", encName).apply();
                        }
                        if (idNum != null && !idNum.isEmpty() && !"---".equals(idNum) && !"null".equals(idNum)) {
                            tvUserIdNumber.setText(idPrefix + idNum);
                            String encId = encryptFn.map(idNum);
                            if (encId != null && !encId.isEmpty()) spUserData.edit().putString("idNumber", encId).apply();
                        }

                        String imgSource = "";
                        for (String k : IMG_KEYS) {
                            if (snapshot.hasChild(k) && snapshot.child(k).getValue() != null) {
                                String candidate = decodeFn.map(String.valueOf(snapshot.child(k).getValue()).trim());
                                if (!candidate.isEmpty() && !"null".equals(candidate)) {
                                    imgSource = candidate;
                                    break;
                                }
                            }
                        }

                        if (!imgSource.isEmpty()) {
                            String encImg = encryptFn.map(imgSource);
                            if (encImg != null && !encImg.isEmpty()) spUserData.edit().putString("userImage", encImg).apply();
                            currentSourceHolder[0] = imgSource;
                            applyImageRunnable.run();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isLocallyBanned()) {
            launchBlockedScreenOnce();
            return;
        }
        syncNightMode();
        boolean isDark = isDarkThemeActive();
        View rootView = findViewById(android.R.id.content);
        applySettingsTheme(rootView,
                isDark ? Color.parseColor("#121517") : Color.parseColor("#F5F6F7"));
        applyCardsAutoTheme(rootView);
        applySwitchVisualState(swFaceRef, isDark);
        applySwitchVisualState(swBlurRef, isDark);
        applyCalendarRadioBlueTheme(rbGregRef, isDark);
        applyCalendarRadioBlueTheme(rbHijriRef, isDark);
        if (swBlurRef != null) {
            applyPhotoBlurState(ivUserPhotoRef, swBlurRef.isChecked());
            SessionKeepAliveHelper.syncFromSettings(
                    getApplicationContext(),
                    swBlurRef.isChecked(),
                    swFaceRef != null && swFaceRef.isChecked()
            );
        }
    }

    @Override
    protected void onStop() {
        SessionKeepAliveHelper.markBackgroundLeave(getApplicationContext());
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        if (mBanCheckRef != null && mBanListener != null) {
            try {
                mBanCheckRef.removeEventListener(mBanListener);
            } catch (Throwable ignored) {
            }
            mBanListener = null;
        }
        if (imgExecutorRef != null && !imgExecutorRef.isShutdown()) {
            imgExecutorRef.shutdownNow();
        }
        super.onDestroy();
    }
}
