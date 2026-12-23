package com.mhd.absher;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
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
import android.view.Gravity;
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
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.droidsonroids.gif.GifDrawable;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private static final int MAX_DECRYPT_DEPTH = 3;
    private static final int USER_IMAGE_MAX_SIDE_PX = 800;
    private static final long MAX_IMAGE_DOWNLOAD_BYTES = 8L * 1024L * 1024L;
    private static final long PASSPORT_NAV_DELAY_MS = 3500L;
    private static final long SYNC_INTERVAL_MS = 10 * 60 * 1000L;

    private static final String SP_USER_DATA = "userData";
    private static final String SP_USER_SESSION = "user_session";
    private static final String SP_USER_PREFS = "USER_PREFS";
    private static final String SP_USER_DATA_PREFS = "UserDataPrefs";

    private static final String ENC_COPY_SUCCESS = "fGoTcGeJdzVTtBZI:VvICK2VwshE4Hlxcn5uvtDcxpYRLqPVijoDYPPm0VUzaaYIARWZ8RfUGYJ+HKkWklyqkilCLppMMKA==";
    private static final String ENC_COPY_EMPTY = "AVZ8XXiqmfD4Kfkt:kdBjY0NnREQ6pFavMr0ByImb+EJ/2cs9nmvfjdEBRUlkxLZUXGw9bQBHgUgW";
    private static final String ENC_DRIVE_FILE = "HEiSUMB80zE0sLU1:Vx6ItEkzUx1rkCCV2kFCcLGmEy5qG7qWYekeiZzN+GbP9B+Cb0PhI6N+3Wf0SJG3LN6nQw==";
    private static final String ENC_DRIVE_QUERY = "MGSD92I7cr61LOJq:9QNP5ZqtiAb6dHwuaCId4Hwcuiqk7GWct5RvtTbh631MlkNY8DKHXmFZjuD0UeUiGUsodQ==";
    private static final String ENC_SCHEME_HTTP = "+t7zd1PcXcHwhNry:ZcuqHZFr1Lf+sKIyUisE2rDTPyUtAJg=";
    private static final String ENC_SCHEME_HTTPS = "vYuu2vWThkv2nkwl:fw0VZ0sC/X1B94070eufQ3SVJceBNjmP";
    private static final String ENC_DEFAULT_NAME = "PD6w/d6KbJ8+vPW6:3ODhKG1E1dzkdAAIxKGpqfVYJMUP7HFBUSIiJkH+ogA2CyGxuVRWVK/NZyJ9";
    private static final String ENC_DEFAULT_ID = "yILUWBf6kZsUFnKa:K1QHM7T5ECSONJD1cGXZU1WaFTKIkW/t5a/eS54vPselWA==";
    private static final String ENC_STATUS_CITIZEN = "nOxVHDYrALYXuDeQ:2aN2uzZixxcSbGCNqzN6iLNQpmjM5C/Ah0nx+BcZMmywdHHU625PBu/5ydfRVYh1aWE+bxpBEvI=";
    private static final String ENC_STATUS_RESIDENT = "qplmxXhdkgZEhR0q:/MxFSWTxyxj3/eMd5lR3IZpMIeUgxRhHELpPYuK7chVVGsfRBvEzCjuXWx2k4oXr";
    private static final String ENC_STATUS_VISITOR = "8dMrzdCZdP7295aH:wpo1MGcy84Ef0GDPQlu9Tnw/Ob0hjhUnaTwh5Wg0AslG1OMR/6sGI+FmwTbr0nZ+";
    private static final String ENC_STATUS_NONE = "J/rO8fnUArSuU2FN:K/DevPnLV/OPk4yG9XnHTPuAwNZGA2w3pI2ucrFgp347xItsV+vVEyBU16iQlr0Z";
    private static final String ENC_FIREBASE_URL = "vuxwXn8xuP7EfAU7:WNaJrzCnwrCDtGmN9ou36VYJGErwFgI/w5HylcY/P9Hu5GLkrj31/J9MGgG3sh++xIBA56aQwsr/wzifZDp2uSAB9qkDhL/9mGzcjSmByuptHSc=";

    private static final String[] IMAGE_PREF_KEYS = {"userImage", "user_image", "profileImage", "photo"};
    private static final String[] IMAGE_SNAPSHOT_ALIASES = {
            "userImage", "UserImage", "user_image", "profileImage", "photo", "image", "personalPhoto", "picture"
    };

    private static final Pattern DRIVE_FILE_PATTERN =
            Pattern.compile("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)");
    private static final Pattern DRIVE_QUERY_PATTERN =
            Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)");

    private static final Map<String, String> SD_CACHE = new ConcurrentHashMap<String, String>();

    private SharedPreferences sp;
    private DatabaseReference dbUserRef;
    private DatabaseReference dbBanRef;
    private ValueEventListener banStatusListener;
    private boolean isBanListenerAttached = false;
    private boolean isNavigatingToBlocked = false;
    private volatile boolean isFullSyncInFlight = false;
    private String activeSecretKey = "";

    private TextView tvUserNameProfile;
    private TextView tvUserIdProfile;
    private ImageView imgProfileUser;

    private LinearLayout linear98;
    private LinearLayout rowDrivingLicense;
    private LinearLayout rowFamilyRecord;
    private View view101;
    private LinearLayout cardMyNationalId;
    private LinearLayout cardMyPassport;
    private View visitorLeftSpacerSlot;
    private TextView textview206;

    private LinearLayout linear100;
    private View space99;
    private View space102;
    private View space103;
    private View space104;
    private View bottomNavProfile;
    private View scrollProfile;
    private RelativeLayout relativelayout12;
    private ImageView imgTravelHistory;
    private LinearLayout rowRecruitmentRequests;

    private Boolean lastAppliedVisitorOnly = null;
    private Boolean lastAppliedShowAnyId = null;

    private final Handler mainUiHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingPassportNavigationRunnable = null;
    private GifDrawable activePassportGifDrawable = null;
    private FrameLayout passportLoadingOverlay = null;
    private volatile boolean isPassportLoadingActive = false;

    private final ExecutorService userImageExecutor = Executors.newSingleThreadExecutor();
    private final LruCache<String, Bitmap> userImageMemoryCache = new LruCache<String, Bitmap>(
            Math.max(2 * 1024, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16))) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            if (value == null || value.isRecycled()) return 0;
            return value.getByteCount() / 1024;
        }
    };
    private CustomTarget<Bitmap> userImageGlideTarget = null;
    private final AtomicReference<String> currentUserImageRequest = new AtomicReference<String>("");

    private boolean isDead() {
        return isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed());
    }

    private void runOnUiSafe(final Runnable action) {
        if (isDead()) return;
        final WeakReference<ProfileActivity> ref = new WeakReference<ProfileActivity>(this);
        mainUiHandler.post(new Runnable() {
            @Override
            public void run() {
                ProfileActivity act = ref.get();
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

    private static String sd(String enc, String fallback) {
        String cached = SD_CACHE.get(enc);
        if (cached != null) return cached;
        String out = null;
        try {
            out = SharedAesGcmHelper.decrypt(enc);
        } catch (Throwable t) {
            Log.w(TAG, "Constant decrypt failed");
        }
        if (out == null || out.isEmpty() || out.equals(enc) || looksEncrypted(out)) out = fallback;
        SD_CACHE.put(enc, out);
        return out;
    }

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

    private static boolean looksEncrypted(String s) {
        if (s == null) return false;
        String trimmed = s.trim();
        if (trimmed.length() < 37) return false;

        if (trimmed.startsWith("v2:") || trimmed.startsWith("v٢:")) {
            String[] parts = trimmed.split(":", -1);
            return parts.length == 3 && parts[1].length() >= 12 && parts[2].length() >= 20;
        }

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
                android.util.Log.e("ProfileActivity",
                        "Encryption failed; existing value preserved for key: " + key);
            }
        } catch (Throwable t) {
            android.util.Log.e("ProfileActivity",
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

    private static boolean isValidFirebaseKey(String k) {
        if (k == null || k.isEmpty() || k.length() > 700) return false;
        for (int i = 0; i < k.length(); i++) {
            char c = k.charAt(i);
            if (c == '.' || c == '#' || c == '$' || c == '[' || c == ']') return false;
        }
        return true;
    }

    private static boolean parseRawBoolean(Object val) {
        if (val == null) return false;
        if (val instanceof Boolean) return (Boolean) val;
        if (val instanceof Number) return ((Number) val).intValue() != 0;
        String str = String.valueOf(val).trim().toLowerCase(Locale.ROOT);
        return "true".equals(str) || "1".equals(str) || "yes".equals(str)
                || "on".equals(str) || "enabled".equals(str);
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    private int findIdByName(String name) {
        try {
            return getResources().getIdentifier(name, "id", getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private void setupBackCallback() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isPassportLoadingActive) {
                    hidePassportLoadingSafely();
                    return;
                }
                finish();
            }
        });
    }

    private void bindBottomNavigation() {
        bindNavDestination("navHome", ActivityHomeActivity.class, true);
        bindNavDestination("navMyServices", MyServicesActivity.class, false);
        bindNavDestination("navFamily", FamilyActivity.class, false);
        bindNavDestination("navWorkers", WorkersActivity.class, false);
        bindNavDestination("navOther", OtherServicesActivity.class, false);
    }

    private void bindNavDestination(String viewIdName, final Class<?> targetActivity, final boolean clearTop) {
        int resId = findIdByName(viewIdName);
        if (resId == 0) return;
        View navView = findViewById(resId);
        if (navView == null) return;
        navView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, targetActivity);
                if (clearTop) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(intent);
                if (!clearTop) {
                    finish();
                }
            }
        });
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

    private void stopAndClearPassportGif() {
        if (activePassportGifDrawable != null) {
            try {
                activePassportGifDrawable.stop();
                activePassportGifDrawable.recycle();
            } catch (Throwable ignored) {
            }
            activePassportGifDrawable = null;
        }
    }

    private ViewGroup resolvePassportOverlayParent() {
        View content = findViewById(android.R.id.content);
        if (content instanceof ViewGroup) {
            return (ViewGroup) content;
        }
        View decor = getWindow() != null ? getWindow().getDecorView() : null;
        return decor instanceof ViewGroup ? (ViewGroup) decor : null;
    }

    private void onPassportCardClicked() {
        if (isPassportLoadingActive || isDead()) return;

        ViewGroup parent = resolvePassportOverlayParent();
        if (parent == null) {
            startActivity(new Intent(ProfileActivity.this, PassportDetailsActivity.class));
            return;
        }

        isPassportLoadingActive = true;
        if (cardMyPassport != null) cardMyPassport.setEnabled(false);

        hidePassportLoadingSafely();

        boolean isDarkMode = isDarkThemeActive();
        int overlayBgColor = isDarkMode ? Color.parseColor("#0F1112") : Color.WHITE;
        int gifResId = isDarkMode ? R.drawable.loading2 : R.drawable.loading;

        FrameLayout overlay = new FrameLayout(this);
        overlay.setTag("keepColor");
        overlay.setBackgroundColor(overlayBgColor);
        overlay.setClickable(true);
        overlay.setFocusable(true);

        ImageView gifImageView = new ImageView(this);
        gifImageView.setTag("keepColor");
        gifImageView.setBackgroundColor(overlayBgColor);
        gifImageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        gifImageView.clearColorFilter();

        FrameLayout.LayoutParams gifLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
        gifLp.gravity = Gravity.CENTER;
        overlay.addView(gifImageView, gifLp);

        try {
            GifDrawable gifDrawable = new GifDrawable(getResources(), gifResId);
            gifDrawable.setLoopCount(0);
            gifDrawable.start();
            activePassportGifDrawable = gifDrawable;
            gifImageView.setImageDrawable(gifDrawable);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to load GifDrawable for passport loading", t);
            gifImageView.setImageResource(gifResId);
        }

        overlay.setAlpha(0f);
        parent.addView(overlay, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.bringToFront();
        passportLoadingOverlay = overlay;
        overlay.animate().alpha(1f).setDuration(180L).start();

        if (pendingPassportNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingPassportNavigationRunnable);
        }

        pendingPassportNavigationRunnable = new Runnable() {
            @Override
            public void run() {
                if (isDead()) return;
                try {
                    startActivity(new Intent(ProfileActivity.this, PassportDetailsActivity.class));
                } catch (Throwable e) {
                    Log.e(TAG, "Failed to open PassportDetailsActivity", e);
                    hidePassportLoadingSafely();
                }
            }
        };
        mainUiHandler.postDelayed(pendingPassportNavigationRunnable, PASSPORT_NAV_DELAY_MS);
    }

    private void hidePassportLoadingSafely() {
        if (pendingPassportNavigationRunnable != null) {
            mainUiHandler.removeCallbacks(pendingPassportNavigationRunnable);
            pendingPassportNavigationRunnable = null;
        }
        stopAndClearPassportGif();

        if (passportLoadingOverlay != null) {
            try {
                passportLoadingOverlay.animate().cancel();
                for (int i = 0; i < passportLoadingOverlay.getChildCount(); i++) {
                    View child = passportLoadingOverlay.getChildAt(i);
                    if (child instanceof ImageView) {
                        ((ImageView) child).setImageDrawable(null);
                    }
                }
                if (passportLoadingOverlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) passportLoadingOverlay.getParent()).removeView(passportLoadingOverlay);
                }
            } catch (Throwable ignored) {
            }
            passportLoadingOverlay = null;
        }

        isPassportLoadingActive = false;
        if (cardMyPassport != null) cardMyPassport.setEnabled(true);
    }

    private boolean isVisitorOnlyMode(boolean showCitizenId, boolean showResidentId, boolean showVisitorId, boolean showLicense) {
        if (!showVisitorId) return false;
        return !showCitizenId && !showResidentId && !showLicense;
    }

    private void ensureVisitorSpacerSlot() {
        if (visitorLeftSpacerSlot == null) {
            visitorLeftSpacerSlot = new View(this);
            LinearLayout.LayoutParams spacerLp = new LinearLayout.LayoutParams(
                    0,
                    dpToPx(140),
                    1f
            );
            spacerLp.setMarginStart(dpToPx(10));
            visitorLeftSpacerSlot.setLayoutParams(spacerLp);
            visitorLeftSpacerSlot.setVisibility(View.GONE);
        }
    }

    private void applyCardsRowLayout(boolean visitorOnly, boolean showAnyIdCard) {
        if (linear98 == null) return;

        ensureVisitorSpacerSlot();

        boolean stateUnchanged = (lastAppliedVisitorOnly != null && lastAppliedVisitorOnly == visitorOnly)
                && (lastAppliedShowAnyId != null && lastAppliedShowAnyId == showAnyIdCard)
                && linear98.getChildCount() > 0;

        boolean passportAlone = visitorOnly || !showAnyIdCard;

        linear98.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        linear98.setTextDirection(View.TEXT_DIRECTION_RTL);
        linear98.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        linear98.setWeightSum(2f);
        linear98.setPadding(dpToPx(16), 0, dpToPx(16), 0);

        LinearLayout.LayoutParams nationalLp = new LinearLayout.LayoutParams(0, dpToPx(140), 1f);
        nationalLp.leftMargin = dpToPx(10);

        LinearLayout.LayoutParams passportLp = new LinearLayout.LayoutParams(0, dpToPx(140), 1f);
        if (passportAlone) {
            passportLp.leftMargin = dpToPx(10);
        } else {
            passportLp.rightMargin = dpToPx(10);
        }

        LinearLayout.LayoutParams spacerLp = new LinearLayout.LayoutParams(0, dpToPx(140), 1f);
        spacerLp.rightMargin = dpToPx(10);

        if (cardMyNationalId != null) {
            cardMyNationalId.setLayoutParams(nationalLp);
            cardMyNationalId.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cardMyNationalId.setVisibility(passportAlone ? View.GONE : View.VISIBLE);
        }

        if (cardMyPassport != null) {
            cardMyPassport.setLayoutParams(passportLp);
            cardMyPassport.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cardMyPassport.setVisibility(View.VISIBLE);
        }

        if (visitorLeftSpacerSlot != null) {
            visitorLeftSpacerSlot.setLayoutParams(spacerLp);
            visitorLeftSpacerSlot.setVisibility(passportAlone ? View.INVISIBLE : View.GONE);
        }

        if (!stateUnchanged) {
            linear98.removeAllViews();

            if (passportAlone) {
                if (cardMyNationalId != null) linear98.addView(cardMyNationalId);
                if (visitorLeftSpacerSlot != null) linear98.addView(visitorLeftSpacerSlot);
                if (cardMyPassport != null) linear98.addView(cardMyPassport);
            } else {
                if (cardMyPassport != null) linear98.addView(cardMyPassport);
                if (cardMyNationalId != null) linear98.addView(cardMyNationalId);
                if (visitorLeftSpacerSlot != null) linear98.addView(visitorLeftSpacerSlot);
            }

            lastAppliedVisitorOnly = visitorOnly;
            lastAppliedShowAnyId = showAnyIdCard;
        }

        linear98.setVisibility(View.VISIBLE);
        linear98.requestLayout();
    }

    private void applyVisitorProfileMode(boolean visitorOnly, boolean showCitizenId, boolean showResidentId, boolean showVisitorId, boolean showLicense) {
        if (bottomNavProfile != null) {
            bottomNavProfile.setVisibility(visitorOnly ? View.GONE : View.VISIBLE);
        }

        if (scrollProfile != null && scrollProfile.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams scrollLp = (RelativeLayout.LayoutParams) scrollProfile.getLayoutParams();
            if (visitorOnly) {
                scrollLp.removeRule(RelativeLayout.ABOVE);
                scrollLp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
            } else {
                scrollLp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                scrollLp.addRule(RelativeLayout.ABOVE, R.id.bottomNavProfile);
            }
            scrollProfile.setLayoutParams(scrollLp);
        }

        boolean anyIdActive = showCitizenId || showResidentId || showVisitorId;
        applyCardsRowLayout(visitorOnly, anyIdActive);

        if (visitorOnly) {
            if (space99 != null) space99.setVisibility(View.GONE);
            if (linear100 != null) linear100.setVisibility(View.GONE);
            if (rowFamilyRecord != null) rowFamilyRecord.setVisibility(View.GONE);
            if (view101 != null) view101.setVisibility(View.GONE);
            if (rowDrivingLicense != null) rowDrivingLicense.setVisibility(View.GONE);
            if (space102 != null) space102.setVisibility(View.GONE);
            if (relativelayout12 != null) relativelayout12.setVisibility(View.GONE);
            if (space103 != null) space103.setVisibility(View.GONE);
            if (rowRecruitmentRequests != null) rowRecruitmentRequests.setVisibility(View.GONE);
            if (space104 != null) space104.setVisibility(View.GONE);
            return;
        }

        if (space99 != null) space99.setVisibility(View.VISIBLE);
        if (linear100 != null) linear100.setVisibility(View.VISIBLE);
        if (rowFamilyRecord != null) rowFamilyRecord.setVisibility(View.VISIBLE);

        if (rowDrivingLicense != null) {
            rowDrivingLicense.setVisibility(showLicense ? View.VISIBLE : View.GONE);
        }
        if (view101 != null) {
            view101.setVisibility(showLicense ? View.VISIBLE : View.GONE);
        }

        if (space102 != null) space102.setVisibility(View.VISIBLE);
        if (relativelayout12 != null) relativelayout12.setVisibility(View.VISIBLE);
        if (space103 != null) space103.setVisibility(View.VISIBLE);
        if (rowRecruitmentRequests != null) rowRecruitmentRequests.setVisibility(View.VISIBLE);
        if (space104 != null) space104.setVisibility(View.VISIBLE);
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences spUserData = getSharedPreferences(SP_USER_DATA, MODE_PRIVATE);
        if (spUserData.getBoolean("isBanned", false)) {
            isNavigatingToBlocked = true;
            super.onCreate(savedInstanceState);
            openBlockedScreenHard();
            return;
        }

        int tm = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                tm == 1 ? AppCompatDelegate.MODE_NIGHT_NO :
                tm == 2 ? AppCompatDelegate.MODE_NIGHT_YES :
                          AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && getWindow() != null) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        setupBackCallback();
        sp = spUserData;

        tvUserNameProfile = findViewById(R.id.tvUserNameProfile);
        tvUserIdProfile = findViewById(R.id.tvUserIdProfile);
        imgProfileUser = findViewById(R.id.ivUserPhotoProfile);

        linear98 = findViewById(R.id.linear98);
        rowFamilyRecord = findViewById(R.id.rowFamilyRecord);
        rowDrivingLicense = findViewById(R.id.rowDrivingLicense);
        view101 = findViewById(R.id.view101);
        cardMyNationalId = findViewById(R.id.cardMyNationalId);
        cardMyPassport = findViewById(R.id.cardMyPassport);
        textview206 = findViewById(R.id.textview206);

        linear100 = findViewById(R.id.linear100);
        space99 = findViewById(R.id.space99);
        space102 = findViewById(R.id.space102);
        space103 = findViewById(R.id.space103);
        space104 = findViewById(R.id.space104);
        bottomNavProfile = findViewById(R.id.bottomNavProfile);
        scrollProfile = findViewById(R.id.scrollProfile);
        relativelayout12 = findViewById(R.id.relativelayout12);
        imgTravelHistory = findViewById(R.id.imgTravelHistory);
        rowRecruitmentRequests = findViewById(R.id.rowRecruitmentRequests);

        ensureVisitorSpacerSlot();
        try {
            ThemeEngine.apply(this);
        } catch (Throwable ignored) {
        }
        updateUI();

        ImageView imageview205 = findViewById(R.id.imageview205);
        if (imageview205 != null) {
            imageview205.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (tvUserIdProfile != null) {
                        String textToCopy = sanitizeForDisplay(tvUserIdProfile.getText().toString(), "");
                        if (!textToCopy.isEmpty()) {
                            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                            if (clipboard != null) {
                                ClipData clip = ClipData.newPlainText("Copied ID", textToCopy);
                                clipboard.setPrimaryClip(clip);
                                Toast.makeText(ProfileActivity.this, sd(ENC_COPY_SUCCESS, ""), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(ProfileActivity.this, sd(ENC_COPY_EMPTY, ""), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        }

        LinearLayout layoutProfileCard = findViewById(R.id.layoutProfileCard);
        if (layoutProfileCard != null) {
            layoutProfileCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ProfileActivity.this, PersonalInfoActivity.class);
                    if (tvUserNameProfile != null) {
                        intent.putExtra("USER_NAME", sanitizeForDisplay(tvUserNameProfile.getText().toString(), ""));
                    }
                    startActivity(intent);
                }
            });
        }

        if (cardMyPassport != null) {
            cardMyPassport.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onPassportCardClicked();
                }
            });
        }

        ImageView btnBackProfile = findViewById(R.id.btnBackProfile);
        if (btnBackProfile != null) {
            btnBackProfile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        if (cardMyNationalId != null) {
            cardMyNationalId.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(ProfileActivity.this, NationalIdDetailsActivity.class));
                }
            });
        }

        if (rowDrivingLicense != null) {
            rowDrivingLicense.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(ProfileActivity.this, DrivingLicenseActivity.class));
                }
            });
        }

        View.OnClickListener travelHistoryClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, TravelHistoryActivity.class));
            }
        };

        if (relativelayout12 != null) {
            relativelayout12.setOnClickListener(travelHistoryClickListener);
        }
        if (imgTravelHistory != null) {
            imgTravelHistory.setOnClickListener(travelHistoryClickListener);
        }

        if (rowRecruitmentRequests != null) {
            rowRecruitmentRequests.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(ProfileActivity.this, RecruitmentRequestsActivity.class));
                }
            });
        }

        bindBottomNavigation();
        syncWithFirebase();
    }

    @Override
    protected void onStart() {
        super.onStart();
        attachBanStatusListener();
        syncWithFirebase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sp != null && sp.getBoolean("isBanned", false)) {
            isNavigatingToBlocked = true;
            openBlockedScreenHard();
            return;
        }
        hidePassportLoadingSafely();
        try {
            ThemeEngine.apply(this);
        } catch (Throwable ignored) {
        }
        updateUI();
    }

    @Override
    protected void onStop() {
        detachBanStatusListener();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        hidePassportLoadingSafely();
        detachBanStatusListener();
        clearUserImageGlideTarget();
        mainUiHandler.removeCallbacksAndMessages(null);
        userImageExecutor.shutdownNow();
        userImageMemoryCache.evictAll();
        super.onDestroy();
    }

    private void attachBanStatusListener() {
        if (dbBanRef != null && banStatusListener != null && !isBanListenerAttached && !isNavigatingToBlocked) {
            try {
                dbBanRef.addValueEventListener(banStatusListener);
                isBanListenerAttached = true;
            } catch (Throwable ignored) {
            }
        }
    }

    private void detachBanStatusListener() {
        if (dbBanRef != null && banStatusListener != null && isBanListenerAttached) {
            try {
                dbBanRef.removeEventListener(banStatusListener);
            } catch (Throwable ignored) {
            }
            isBanListenerAttached = false;
        }
    }

    public static Bitmap decodeBase64ToBitmap(String base64Str) {
        String decodedStr = decodeValue(base64Str);
        if (decodedStr == null || decodedStr.trim().isEmpty()) return null;
        try {
            String cleanBase64 = decodedStr.trim();
            if (cleanBase64.contains(",")) {
                cleanBase64 = cleanBase64.substring(cleanBase64.indexOf(",") + 1);
            }
            cleanBase64 = cleanBase64.replaceAll("\\s+", "");
            byte[] decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            try {
                byte[] decodedBytes = Base64.decode(decodedStr.trim(), Base64.NO_WRAP);
                return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            } catch (Exception e2) {
                Log.e(TAG, "Base64 decode failed", e2);
            }
        }
        return null;
    }

    private String normalizeImageUrl(String rawUrl) {
        String decoded = decodeValue(rawUrl);
        if (decoded == null) return "";
        String trimmed = decoded.trim();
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

    private void updateUserImageUI(final String imageSource) {
        String decodedSource = decodeValue(imageSource);
        if (decodedSource == null || decodedSource.trim().isEmpty()) return;

        final String source = decodedSource.trim();
        String lower = source.toLowerCase(Locale.ROOT);

        if (lower.startsWith(sd(ENC_SCHEME_HTTP, "http://"))
                || lower.startsWith(sd(ENC_SCHEME_HTTPS, "https://"))) {
            loadUserImageFromUrl(normalizeImageUrl(source));
            return;
        }

        final String requestKey = "b64:" + source.length() + ":" + source.hashCode();
        if (requestKey.equals(currentUserImageRequest.get())) return;
        currentUserImageRequest.set(requestKey);
        clearUserImageGlideTarget();

        safeExecute(userImageExecutor, new Runnable() {
            @Override
            public void run() {
                final Bitmap bitmap = decodeBase64ToBitmap(source);
                if (bitmap == null || bitmap.isRecycled()) {
                    currentUserImageRequest.compareAndSet(requestKey, "");
                    return;
                }
                runOnUiSafe(new Runnable() {
                    @Override
                    public void run() {
                        if (requestKey.equals(currentUserImageRequest.get())) {
                            applyUserBitmapToProfileView(bitmap);
                        }
                    }
                });
            }
        });
    }

    private void applyUserBitmapToProfileView(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || isDead()) return;
        if (imgProfileUser == null) {
            imgProfileUser = findViewById(R.id.ivUserPhotoProfile);
        }
        if (imgProfileUser != null) {
            imgProfileUser.setTag("keepColor");
            imgProfileUser.setColorFilter(null);
            imgProfileUser.setImageBitmap(bitmap);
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

    private File cacheFileFor(String url, String ext) {
        return new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ext);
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
                    } catch (Exception ignored) {
                    }
                }
            }
        });
    }

    private void loadUserImageFromUrl(final String url) {
        if (url == null || url.isEmpty() || isDead()) return;

        Bitmap cached = userImageMemoryCache.get(url);
        if (cached != null && !cached.isRecycled()) {
            currentUserImageRequest.set(url);
            applyUserBitmapToProfileView(cached);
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
                    if (diskBmp != null && !diskBmp.isRecycled()) {
                        userImageMemoryCache.put(url, diskBmp);
                        runOnUiSafe(new Runnable() {
                            @Override
                            public void run() {
                                if (url.equals(currentUserImageRequest.get())) {
                                    applyUserBitmapToProfileView(diskBmp);
                                }
                            }
                        });
                    }
                }
            });
        }

        clearUserImageGlideTarget();
        userImageGlideTarget = new CustomTarget<Bitmap>(300, 400) {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                if (isDead() || resource.isRecycled()) return;

                Bitmap safeCopy = null;
                try {
                    safeCopy = resource.copy(Bitmap.Config.ARGB_8888, false);
                } catch (Exception ignored) {
                }
                if (safeCopy == null) safeCopy = resource;

                userImageMemoryCache.put(url, safeCopy);
                if (url.equals(currentUserImageRequest.get())) {
                    applyUserBitmapToProfileView(safeCopy);
                }
                saveBitmapToDiskCacheAsync(url, safeCopy);
            }

            @Override
            public void onLoadFailed(@Nullable Drawable errorDrawable) {
                Log.e(TAG, "Glide load failed for: " + url + ", fallback HTTP cache");
                currentUserImageRequest.compareAndSet(url, "");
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
            Log.e(TAG, "Glide start error: " + e.getMessage());
            currentUserImageRequest.compareAndSet(url, "");
            loadUserImageFromHttpFallback(url);
        }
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
                            try { if (in != null) in.close(); } catch (Exception ignored) { }
                            try { if (out != null) out.close(); } catch (Exception ignored) { }
                            if (conn != null) conn.disconnect();
                            if (tmp.exists()) tmp.delete();
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "HTTP fallback image load failed", e);
                }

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
                            applyUserBitmapToProfileView(finalBitmap);
                        }
                    }
                });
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
            opts.inJustDecodeBounds = false;
            opts.inSampleSize = Math.max(1, sample);
            return BitmapFactory.decodeFile(path, opts);
        } catch (Exception e) {
            Log.e(TAG, "Error decoding scaled bitmap", e);
            return null;
        }
    }

    private void updateUI() {
        if (sp == null || isDead()) return;

        String defaultName = sd(ENC_DEFAULT_NAME, "");
        String defaultId = sd(ENC_DEFAULT_ID, "");

        String savedName = readDecodedPref(sp, "nameAr", defaultName);
        String savedId = readDecodedPref(sp, "idNumber", defaultId);

        boolean showCitizenId = readBool(sp, "showCitizenId", true);
        boolean showResidentId = readBool(sp, "showResidentId", true);
        boolean showVisitorId = readBool(sp, "showVisitorId", false);
        boolean showLicense = readBool(sp, "showLicense", true);

        String userImageSource = "";
        for (String key : IMAGE_PREF_KEYS) {
            userImageSource = readDecodedPref(sp, key, "");
            if (!userImageSource.isEmpty()) break;
        }

        if (tvUserNameProfile != null) {
            tvUserNameProfile.setMaxLines(1);
            tvUserNameProfile.setEllipsize(TextUtils.TruncateAt.END);
            safeSetText(tvUserNameProfile, savedName, defaultName);
        }
        if (tvUserIdProfile != null) {
            tvUserIdProfile.setMaxLines(1);
            tvUserIdProfile.setEllipsize(TextUtils.TruncateAt.END);
            safeSetText(tvUserIdProfile, savedId, defaultId);
        }

        if (textview206 != null) {
            if (showCitizenId) {
                safeSetText(textview206, sd(ENC_STATUS_CITIZEN, ""), "");
            } else if (showResidentId) {
                safeSetText(textview206, sd(ENC_STATUS_RESIDENT, ""), "");
            } else if (showVisitorId) {
                safeSetText(textview206, sd(ENC_STATUS_VISITOR, ""), "");
            } else {
                safeSetText(textview206, sd(ENC_STATUS_NONE, ""), "");
            }
        }

        boolean visitorOnly = isVisitorOnlyMode(showCitizenId, showResidentId, showVisitorId, showLicense);
        applyVisitorProfileMode(visitorOnly, showCitizenId, showResidentId, showVisitorId, showLicense);

        if (imgProfileUser == null) {
            imgProfileUser = findViewById(R.id.ivUserPhotoProfile);
        }

        if (!userImageSource.trim().isEmpty()) {
            updateUserImageUI(userImageSource);
        }
    }

    private static boolean readBool(SharedPreferences prefs, String key, boolean def) {
        try {
            return prefs.getBoolean(key, def);
        } catch (ClassCastException e) {
            return def;
        }
    }

    private String resolveSecretKey() {
        String k = readDecodedPref(getSharedPreferences(SP_USER_SESSION, MODE_PRIVATE), "saved_secret_key", "");
        if (k.isEmpty()) k = readDecodedPref(getSharedPreferences(SP_USER_PREFS, MODE_PRIVATE), "userSecretId", "");
        if (k.isEmpty()) k = readDecodedPref(sp, "userKey", "");
        if (k.isEmpty()) k = readDecodedPref(getSharedPreferences(SP_USER_DATA_PREFS, MODE_PRIVATE), "secretKey", "");
        if (k.isEmpty()) k = readDecodedPref(sp, "secretKey", "");
        return k.trim();
    }

    private void syncWithFirebase() {
        if (isDead() || isNavigatingToBlocked) return;
        try {
            String secretKey = resolveSecretKey();
            if (!isValidFirebaseKey(secretKey)) return;

            String url = sd(ENC_FIREBASE_URL, "");
            if (!url.startsWith("https://")) return;

            if (!secretKey.equals(activeSecretKey) || dbBanRef == null) {
                detachBanStatusListener();
                activeSecretKey = secretKey;
                dbUserRef = FirebaseDatabase.getInstance(url)
                        .getReference("userData")
                        .child(secretKey);
                dbBanRef = dbUserRef.child("isBanned");
                banStatusListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (isNavigatingToBlocked || isDead()) return;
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
            }
            attachBanStatusListener();

            long lastSyncMs = sp != null ? sp.getLong("lastFullSyncMs", 0L) : 0L;
            boolean hasCachedId = sp != null && !readDecodedPref(sp, "idNumber", "").isEmpty();
            if (hasCachedId && (System.currentTimeMillis() - lastSyncMs <= SYNC_INTERVAL_MS)) {
                return;
            }
            if (isFullSyncInFlight) return;
            isFullSyncInFlight = true;

            dbUserRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    isFullSyncInFlight = false;
                    if (!snapshot.exists() || sp == null || isDead() || isNavigatingToBlocked) return;

                    if (parseRawBoolean(snapshot.child("isBanned").getValue())) {
                        isNavigatingToBlocked = true;
                        sp.edit().putBoolean("isBanned", true).apply();
                        detachBanStatusListener();
                        openBlockedScreenHard();
                        return;
                    }

                    SharedPreferences.Editor editor = sp.edit();
                    editor.putBoolean("isBanned", false);
                    editor.putLong("lastFullSyncMs", System.currentTimeMillis());

                    String nameAr = getSafeString(snapshot, "nameAr", "NameAr");
                    if (nameAr != null) putSecure(editor, "nameAr", nameAr);

                    String idNumber = getSafeString(snapshot, "idNumber", "IdNumber");
                    if (idNumber != null) putSecure(editor, "idNumber", idNumber);

                    boolean showCitizenId = parseBoolean(snapshot, "showCitizenId", readBool(sp, "showCitizenId", true));
                    boolean showResidentId = parseBoolean(snapshot, "showResidentId", readBool(sp, "showResidentId", true));
                    boolean showVisitorId;
                    if (snapshot.hasChild("showVisitorId")) {
                        showVisitorId = parseBoolean(snapshot, "showVisitorId", false);
                    } else if (snapshot.hasChild("showVisitorCard")) {
                        showVisitorId = parseBoolean(snapshot, "showVisitorCard", false);
                    } else {
                        showVisitorId = readBool(sp, "showVisitorId", false);
                    }
                    boolean showLicense = parseBoolean(snapshot, "showLicense", readBool(sp, "showLicense", true));

                    editor.putBoolean("showCitizenId", showCitizenId);
                    editor.putBoolean("showResidentId", showResidentId);
                    editor.putBoolean("showVisitorId", showVisitorId);
                    editor.putBoolean("showLicense", showLicense);

                    String userImage = getSafeString(snapshot, IMAGE_SNAPSHOT_ALIASES);
                    if (userImage != null && !userImage.trim().isEmpty()) {
                        for (String key : IMAGE_PREF_KEYS) {
                            putSecure(editor, key, userImage.trim());
                        }
                    }

                    editor.apply();
                    runOnUiSafe(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                ThemeEngine.apply(ProfileActivity.this);
                            } catch (Throwable ignored) {
                            }
                            updateUI();
                        }
                    });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    isFullSyncInFlight = false;
                    Log.w(TAG, "Firebase sync cancelled: " + error.getMessage());
                }
            });
        } catch (Exception e) {
            isFullSyncInFlight = false;
            Log.e(TAG, "Error syncing with Firebase", e);
        }
    }

    private boolean parseBoolean(DataSnapshot snapshot, String key, boolean defaultValue) {
        if (snapshot.hasChild(key)) {
            return parseRawBoolean(snapshot.child(key).getValue());
        }
        return defaultValue;
    }

    private String getSafeString(DataSnapshot snapshot, String... keys) {
        for (String key : keys) {
            if (snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                String raw = String.valueOf(snapshot.child(key).getValue());
                String decoded = decodeValue(raw);
                if (decoded != null) {
                    return decoded;
                }
            }
        }
        return null;
    }
}
