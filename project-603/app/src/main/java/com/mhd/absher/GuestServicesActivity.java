package com.mhd.absher;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Arrays;

import pl.droidsonroids.gif.GifDrawable;

public class GuestServicesActivity extends AppCompatActivity {

    private static final String TAG = "GuestServices";

    // التحصين (المرحلة الثالثة): لا روابط صريحة في المصدر — تُفك من حمولة معماة (SecretUrls)
    private static final String PREFS_NAME = "guest_prefs";
    private static final String KEY_ID = "secret_id";
    private static final String ID_REGEX = "[^.#$\\[\\]/\\s]{1,128}";

    // التحصين: أُزيل من المصدر كل سر ثابت كان هنا:
    //   VAULT_SALT (ملح الخزنة)، PIN_SALT، EXPECTED_PIN_HASH (هاش الرمز 123456).
    // مفتاح الخزنة أصبح عشوائياً لكل تثبيت (VaultKeyProvider)، ورمز الحماية
    // ينشئه المستخدم ويُخزَّن بـ PBKDF2 + ملح عشوائي داخل مخزن مشفر (PinManager).

    private static final int PIN_LENGTH = 6;

    private static final long REQUEST_TIMEOUT_MS = 15000L;
    private static final long NAV_DELAY_MS = 2500L;
    private static final long CLICK_DEBOUNCE_MS = 500L;

    private static final String MSG_CHECKING = "...";
    private static final String MSG_CONFIRM_DEFAULT = "OK";

    private static final int OK = 0;
    private static final int DENIED = 1;
    private static final int NETWORK = 2;
    private static final int NOT_FOUND = 3;

    private static final int LIGHT_SCREEN_BG = Color.parseColor("#FFFFFF");
    private static final int LIGHT_AUTH_BG = Color.parseColor("#F0F2F5");
    private static final int LIGHT_AUTH_CARD = Color.parseColor("#FFFFFF");
    private static final int LIGHT_INPUT_BG = Color.parseColor("#F8F9FA");
    private static final int LIGHT_CARD_BG = Color.parseColor("#F5F7F8");
    private static final int LIGHT_STROKE = Color.parseColor("#E3E8EC");
    private static final int LIGHT_NAFATH_STROKE = Color.parseColor("#D1D5DB");
    private static final int LIGHT_TEXT = Color.parseColor("#111827");
    private static final int LIGHT_TEXT_2 = Color.parseColor("#4B5563");
    private static final int LIGHT_MUTED = Color.parseColor("#888888");
    private static final int LIGHT_HINT = Color.parseColor("#999999");
    private static final int LIGHT_ACCENT = Color.parseColor("#0C7A4A");
    private static final int LIGHT_BTN_BLUE = Color.parseColor("#0080FF");

    private static final int DARK_SCREEN_BG = Color.parseColor("#0F1112");
    private static final int DARK_AUTH_BG = Color.parseColor("#14171A");
    private static final int DARK_AUTH_CARD = Color.parseColor("#24292E");
    private static final int DARK_INPUT_BG = Color.parseColor("#1B1F24");
    private static final int DARK_CARD_BG = Color.parseColor("#282B2D");
    private static final int DARK_STROKE = Color.parseColor("#383D40");
    private static final int DARK_NAFATH_BG = Color.parseColor("#2A2A2A");
    private static final int DARK_NAFATH_TEXT = Color.parseColor("#D5D5D5");
    private static final int DARK_LOGIN_BG = Color.parseColor("#D7F5E6");
    private static final int DARK_LOGIN_TEXT = Color.parseColor("#0B3D2E");
    private static final int DARK_TEXT = Color.parseColor("#F1F3F4");
    private static final int DARK_TEXT_2 = Color.parseColor("#B8C0C6");
    private static final int DARK_TEXT_MUTED = Color.parseColor("#9AA2AA");
    private static final int DARK_ACCENT = Color.parseColor("#25A266");
    private static final int DARK_BTN_BLUE = Color.parseColor("#1D8CF8");

    private final Handler mUi = new Handler(Looper.getMainLooper());

    private FirebaseAuth mAuth;
    private DatabaseReference mRoot;
    private SharedPreferences mPrefs;
    private SharedPreferences mSpUserData;
    private SharedPreferences mSpUserPrefs;
    private SharedPreferences mSpUserSession;

    private boolean mDark;
    private boolean mReady;
    private boolean mBusy;
    private boolean mSilent;
    private boolean mGate;
    private boolean mInlineAuthVerify;
    private boolean mVaultReady;
    private int mReq;
    private long mLastClickMs;
    private String mAuthBtnDefaultText = MSG_CONFIRM_DEFAULT;

    private Runnable mTimeout;
    private DatabaseReference mBanRef;
    private ValueEventListener mBanListener;
    private String mWatchedBanId = "";

    private View mLoading;
    private View mAuthOverlay;
    private EditText mAuthInput;
    private Button mAuthButton;

    private Dialog mPinDialog;
    private EditText mPinInput;
    private TextView mPinTitleView;
    private int mPinSetupStage = 0;      // 0 = إدخال جديد، 1 = تأكيد
    private String mPinSetupFirst = null;
    private final View[] mPinDots = new View[PIN_LENGTH];
    private GifDrawable mGif;
    private boolean mShowAllExpanded;
    private LinearLayout mExpandedServicesList;

    private final View.OnClickListener mClick = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            int id = v.getId();
            if (id == R.id.btnLoginNow || id == R.id.btnNafathLogin) {
                if (!isDebounced()) onLogin();
            } else if (id == R.id.tile2 || id == R.id.icon2) {
                if (!isDebounced()) onDocs();
            } else if (id == R.id.ivSettings) {
                if (!isDebounced()) {
                    startActivity(new Intent(GuestServicesActivity.this, GuestSettingsActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP));
                }
            } else if (id == R.id.ivBell) {
                onBell();
            }
        }
    };

    private final Runnable mNavigate = new Runnable() {
        @Override
        public void run() {
            if (!isAlive()) return;
            if (BanGuard.isBanned(GuestServicesActivity.this)) {
                goBlocked(msgBanned());
                return;
            }
            Intent intent = new Intent(GuestServicesActivity.this, MainActivity.class);
            intent.putExtra("coming_from_guest", true);
            intent.putExtra("read_only_mode", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            initVault();

            // المرحلة الثالثة: أُزيلت حماية لقطة الشاشة (FLAG_SECURE) عن هذه الشاشة
            // لأنها شاشة خدمات عامة اعتيادية — الحماية باقية في الشاشات الحساسة
            // (شاشة القفل أدناه، الدخول في MainActivity، ورمز التحقق في OtpActivity).

            mPrefs = SecurePrefs.get(this, PREFS_NAME);
            mSpUserData = getSharedPreferences("userData", MODE_PRIVATE);
            mSpUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            mSpUserSession = getSharedPreferences("user_session", MODE_PRIVATE);

            if (BanGuard.isBanned(this)) {
                goBlocked(null);
                return;
            }

            setupBackCallback();
            setContentView(R.layout.guest_services);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && getWindow() != null) {
                getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            }

            mAuth = FirebaseAuth.getInstance();
            mRoot = FirebaseDatabase.getInstance(SecretUrls.firebaseDbUrl(this)).getReference();

            mLoading = ensureOverlay(R.id.layoutLoadingOverlay, R.layout.layout_loading_overlay);
            mAuthOverlay = ensureOverlay(R.id.layoutAuthOverlay, R.layout.layout_auth_overlay);
            if (mAuthOverlay != null) {
                mAuthInput = mAuthOverlay.findViewById(R.id.etAuthSecretId);
                mAuthButton = mAuthOverlay.findViewById(R.id.btnAuthConfirm);
                if (mAuthButton != null && mAuthButton.getText() != null
                        && !mAuthButton.getText().toString().trim().isEmpty()) {
                    mAuthBtnDefaultText = mAuthButton.getText().toString();
                }
            }

            applyTheme();
            bindActions();
            setupServicesRail();
            setLoading(false);
            mReady = true;
        } catch (Throwable t) {
            Log.e(TAG, "onCreate fatal error", t);
            toast(vaultText("err_network", EncryptedStrings.ERR_NETWORK));
            finish();
        }
    }

    private void initVault() {
        if (mVaultReady) return;
        char[] pass = null;
        try {
            pass = VaultKeyProvider.getPassChars(this);
            if (pass == null || pass.length == 0) {
                mVaultReady = false;
                return;
            }
            SecureStringVault.init(pass);   // مفتاح عشوائي لكل تثبيت — لا ملح/سر ثابتين
            mVaultReady = true;
        } catch (Throwable t) {
            Log.w(TAG, "vault init failed", t);
            mVaultReady = false;
        } finally {
            if (pass != null) {
                Arrays.fill(pass, '\0');
            }
        }
    }

    private String vaultText(String keyId, String cipherB64) {
        initVault();
        try {
            String plain = SecureStringVault.decrypt(keyId, cipherB64);
            if (plain != null && plain.length() > 0) {
                return plain;
            }
        } catch (Throwable ignored) {
        }
        // بعد التحصين: الحمولات في EncryptedStrings نصوص عربية صريحة؛ إن تعذر فك
        // حمولة مشفرة قديمة نعرض النص نفسه (لا مفتاحاً خاماً مثل "err_network").
        if (cipherB64 != null && !cipherB64.isEmpty()
                && !SharedAesGcmHelper.looksEncrypted(cipherB64)) {
            return cipherB64;
        }
        return keyId;
    }

    private String msgBanned() {
        return vaultText("err_denied", EncryptedStrings.ERR_DENIED);
    }

    private void setupBackCallback() {
        try {
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    if (mPinDialog != null && mPinDialog.isShowing()) {
                        dismissPinDialog();
                        return;
                    }
                    finish();
                }
            });
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!mReady || !isAlive()) return;
        initVault();
        applyTheme();

        if (BanGuard.isBanned(this)) {
            gateBanned();
            return;
        }
        resumeNormal();
    }

    private void resumeNormal() {
        // المرحلة الثالثة: فحص الإنترنت قبل أي نداء — عند عدم توفره تُفتح شاشة
        // عدم الإنترنت مباشرة، بلا أخطاء خادم وبلا إرجاع لشاشة المعرف السري
        // وبلا أي استهلاك لخطة Firebase المجانية.
        if (!isOnline()) {
            showAuthOverlay(false);
            openNoInternet();
            return;
        }
        String id = savedId();
        if (id.isEmpty()) {
            showAuthOverlay(true);
        } else {
            showAuthOverlay(false);
            verifyReadOnly(id, null, true, false);
        }
    }

    @Override
    protected void onStop() {
        if (mReady) {
            mUi.removeCallbacks(mNavigate);
            mReq++;
            cancelTimeout();
            stopBanWatch();
            release();
            dismissPinDialog();
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        mUi.removeCallbacksAndMessages(null);
        stopBanWatch();
        dismissPinDialog();
        stopGif();
        mReady = false;
        super.onDestroy();
    }

    private void bindActions() {
        int[] clickable = {
                R.id.btnLoginNow, R.id.btnNafathLogin,
                R.id.tile2, R.id.icon2,
                R.id.ivSettings, R.id.ivBell
        };
        for (int id : clickable) {
            View v = findViewById(id);
            if (v != null) {
                v.setClickable(true);
                v.setOnClickListener(mClick);
            }
        }

        int[] inactive = {
                R.id.tile1, R.id.tile3, R.id.tile4, R.id.tile5, R.id.tile6,
                R.id.tile7, R.id.tile8, R.id.tile9, R.id.icon1, R.id.icon3, R.id.icon4, R.id.icon5,
                R.id.icon6, R.id.icon7, R.id.icon8, R.id.icon9
        };
        for (int id : inactive) {
            View v = findViewById(id);
            if (v != null) {
                v.setClickable(false);
                v.setFocusable(false);
                v.setOnClickListener(null);
            }
        }

        if (mAuthButton != null) {
            mAuthButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isDebounced()) onConfirm();
                }
            });
        }
        if (mAuthOverlay != null) {
            mAuthOverlay.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    return true;
                }
            });
        }
        if (mLoading != null) {
            mLoading.setClickable(true);
            mLoading.setFocusable(true);
            mLoading.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    return true;
                }
            });
        }

        sizeView(R.id.icon1, 56);
        sizeView(R.id.icon2, 56);
        sizeView(R.id.icon3, 56);
        sizeView(R.id.icon4, 56);
        sizeView(R.id.icon5, 56);
        sizeView(R.id.icon6, 56);
        sizeView(R.id.icon7, 56);
        sizeView(R.id.icon8, 56);
        sizeView(R.id.icon9, 56);
        sizeView(R.id.ivBell, 42);
        sizeView(R.id.ivSettings, 42);
        sizeView(R.id.ivAbsherLogo, 64);
        sizeView(R.id.ivEmblem, 64);
        sizeView(R.id.ivFooterIcon, 22);
    }

    // ============================================================================
    // المرحلة الثالثة: حركة بطاقات "الخدمات العامة" + "عرض الكل"
    // ============================================================================

    private static final String[] SERVICE_TITLES = {
            "إدارة الهوية الرقمية",
            "خدمات التوثق",
            "أبشر سفر للزوار",
            "عرض الوثائق الرقمية",
            "وثيقة الزائر الرقمية",
            "مواعيد الأحوال المدنية",
            "مواعيد الجوازات",
            "مواقع تفعيل أبشر",
            "موثق أبشر"
    };

    private static final int[] SERVICE_ICONS = {
            R.drawable.ic_user_green,
            R.drawable.vgv_1,
            R.drawable.pp66_27,
            R.drawable.ic_qr_green,
            R.drawable.ic_card1,
            R.drawable.timeprogress,
            R.drawable.timeprogress,
            R.drawable.absherlocation,
            R.drawable.apsherverify
    };

    /**
     * ضبط حركة البطاقات (طلب المستخدم): تبقى ثابتة عند التمرير من اليمين لليسار
     * وتتحرك من اليسار لليمين. التنفيذ: ميكانيكا تمرير حتمية (LTR) مع تثبيت
     * المرساة عند الحافة اليمنى (بداية المحتوى في RTL): السحب من اليمين لليسار
     * يصطدم بالمرساة فتبقى البطاقات ثابتة، والسحب من اليسار لليمين يحركها.
     * لا اعتماد على سلوك RTL المتقلب بين إصدارات أندرويد.
     */
    private void setupServicesRail() {
        View railView = findViewById(R.id.hsServices);
        if (railView instanceof HorizontalScrollView) {
            final HorizontalScrollView rail = (HorizontalScrollView) railView;
            rail.setOverScrollMode(View.OVER_SCROLL_NEVER);
            rail.setHorizontalScrollBarEnabled(false);
            rail.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            View container = findViewById(R.id.servicesContainer);
            if (container != null) {
                container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            }
            rail.post(new Runnable() {
                @Override
                public void run() {
                    anchorServicesRail(rail);
                }
            });
            rail.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    anchorServicesRail(rail);
                }
            });
        }
        View showAll = findViewById(R.id.tvShowAll);
        if (showAll != null) {
            showAll.setClickable(true);
            showAll.setFocusable(true);
            showAll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isDebounced()) toggleShowAllServices();
                }
            });
        }
    }

    /** تثبيت المرساة: أقصى تمرير = الحافة اليمنى = بداية المحتوى. */
    private void anchorServicesRail(HorizontalScrollView rail) {
        if (rail == null) return;
        View child = rail.getChildAt(0);
        if (child == null) return;
        int target = child.getWidth() - rail.getWidth();
        if (target < 0) target = 0;
        rail.scrollTo(target, 0);
    }

    /** "عرض الكل": إظهار البطاقات التسع كاملة في قائمة رأسية (والطي بـ"عرض أقل"). */
    private void toggleShowAllServices() {
        View railView = findViewById(R.id.hsServices);
        TextView toggle = findViewById(R.id.tvShowAll);
        if (railView == null) return;
        if (!mShowAllExpanded) {
            ViewGroup parent = (ViewGroup) railView.getParent();
            if (parent == null) return;
            if (mExpandedServicesList != null) {
                try {
                    parent.removeView(mExpandedServicesList);
                } catch (Throwable ignored) {
                }
                mExpandedServicesList = null;
            }
            mExpandedServicesList = buildExpandedServicesList();
            int index = parent.indexOfChild(railView);
            parent.addView(mExpandedServicesList, index + 1);
            railView.setVisibility(View.GONE);
            if (toggle != null) toggle.setText(R.string.show_less);
            mShowAllExpanded = true;
        } else {
            if (mExpandedServicesList != null) {
                mExpandedServicesList.setVisibility(View.GONE);
            }
            railView.setVisibility(View.VISIBLE);
            if (railView instanceof HorizontalScrollView) {
                final HorizontalScrollView rail = (HorizontalScrollView) railView;
                rail.post(new Runnable() {
                    @Override
                    public void run() {
                        anchorServicesRail(rail);
                    }
                });
            }
            if (toggle != null) toggle.setText(R.string.show_all);
            mShowAllExpanded = false;
        }
    }

    private LinearLayout buildExpandedServicesList() {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        list.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        list.setPadding(dp(16), 0, dp(16), dp(10));
        for (int i = 0; i < SERVICE_TITLES.length; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(64));
            rowLp.bottomMargin = dp(10);
            row.setLayoutParams(rowLp);
            row.setPadding(dp(14), 0, dp(14), 0);
            setRounded(row, pick(LIGHT_CARD_BG, DARK_CARD_BG), pick(LIGHT_STROKE, DARK_STROKE), 12);

            ImageView icon = new ImageView(this);
            icon.setImageResource(SERVICE_ICONS[i]);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(40), dp(40));
            iconLp.setMargins(dp(14), 0, 0, 0);
            icon.setLayoutParams(iconLp);

            TextView label = new TextView(this);
            label.setText(SERVICE_TITLES[i]);
            label.setTextSize(15);
            label.setTextColor(pick(LIGHT_TEXT, DARK_TEXT));
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            label.setLayoutParams(labelLp);

            row.addView(icon);
            row.addView(label);
            list.addView(row);
        }
        return list;
    }

    private void onLogin() {
        if (BanGuard.isBanned(this)) {
            goBlocked(msgBanned());
            return;
        }
        final String id = savedId();
        if (id.isEmpty()) {
            showAuthOverlay(true);
            return;
        }
        verifyReadOnly(id, new Runnable() {
            @Override
            public void run() {
                scheduleNavigation();
            }
        }, false, false);
    }

    private void onConfirm() {
        if (mAuthInput == null || mBusy) return;
        if (BanGuard.isBanned(this)) {
            goBlocked(msgBanned());
            return;
        }
        final String id = normalizeId(mAuthInput.getText().toString());
        if (id.isEmpty()) {
            toast(vaultText("err_no_id", EncryptedStrings.ERR_NO_ID));
            return;
        }
        if (!id.matches(ID_REGEX)) {
            toast(vaultText("err_bad_id", EncryptedStrings.ERR_BAD_ID));
            return;
        }
        verifyReadOnly(id, new Runnable() {
            @Override
            public void run() {
                if (mPrefs != null) {
                    mPrefs.edit().putString(KEY_ID, id).apply();
                }
                syncCompatibilityPrefs(id);
                hideKeyboard();
                if (mAuthInput != null) mAuthInput.setText("");
                showAuthOverlay(false);
            }
        }, false, true);
    }

    private void setAuthVerifying(boolean verifying) {
        if (mAuthInput != null) mAuthInput.setEnabled(!verifying);
        if (mAuthButton != null) {
            mAuthButton.setEnabled(!verifying);
            mAuthButton.setAlpha(verifying ? 0.65f : 1.0f);
            mAuthButton.setText(verifying ? MSG_CHECKING : mAuthBtnDefaultText);
        }
    }

    private void onDocs() {
        if (BanGuard.isBanned(this)) {
            goBlocked(msgBanned());
            return;
        }
        String activeId = savedId();
        if (activeId.isEmpty()) {
            showAuthOverlay(true);
            toast(vaultText("err_no_id", EncryptedStrings.ERR_NO_ID));
            return;
        }
        if (!isOnline()) {
            openNoInternet();
            return;
        }
        showPinDialog();
    }

    private void onBell() {
        if (isDebounced()) return;
        if (!isOnline()) {
            openNoInternet();
            return;
        }
        try {
            new AlertDialog.Builder(this)
                    .setTitle(vaultText("notif_title", EncryptedStrings.NOTIF_TITLE))
                    .setMessage(vaultText("notif_empty", EncryptedStrings.NOTIF_EMPTY))
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    private void scheduleNavigation() {
        mUi.removeCallbacks(mNavigate);
        showAuthOverlay(false);
        setLoading(true);
        mUi.postDelayed(mNavigate, NAV_DELAY_MS);
    }

    private void openNoInternet() {
        release();
        NetworkGuard guard = NetworkGuard.getInstance();
        if (guard != null) {
            guard.showNoInternetFrom(this);
            return;
        }
        try {
            startActivity(new Intent(this, NoInternetActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP));
        } catch (Throwable ignored) {
        }
    }

    private void openDocs() {
        if (BanGuard.isBanned(this)) {
            goBlocked(msgBanned());
            return;
        }
        String id = savedId();
        if (!id.isEmpty()) {
            syncCompatibilityPrefs(id);
        }
        Intent intent = new Intent(this, ActivityHomeActivity.class);
        intent.putExtra("SHOW_DOCS_ONLY", true);
        intent.putExtra("read_only_mode", true);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    private void syncCompatibilityPrefs(String id) {
        try {
            String enc = CryptoHelper.encrypt(id);
            if (enc == null || enc.isEmpty() || enc.equals(id)) return;
            if (mSpUserPrefs != null) {
                mSpUserPrefs.edit()
                        .putString("userSecretId", enc)
                        .putBoolean("guest_profile_synced", true)
                        .apply();
            }
            if (mSpUserSession != null) {
                mSpUserSession.edit().putString("saved_secret_key", enc).apply();
            }
            if (mSpUserData != null) {
                mSpUserData.edit()
                        .putString("userKey", enc)
                        .putString("secretKey", enc)
                        .apply();
            }
        } catch (Throwable t) {
            Log.w(TAG, "encryption failed during sync", t);
        }
    }

    private void gateBanned() {
        String banned = BanGuard.bannedId(this);
        final String id = !banned.isEmpty() ? banned : savedId();
        if (id.isEmpty() || !isOnline()) {
            goBlocked(null);
            return;
        }
        if (mBusy && mGate) return;
        mBusy = true;
        mGate = true;
        mSilent = true;
        mInlineAuthVerify = false;
        final int req = ++mReq;
        startTimeout(req);
        showAuthOverlay(false);
        setLoading(true);

        ensureSignedIn(req, new ReadyCallback() {
            @Override
            public void onReady() {
                checkUserAndBanReadOnly(req, id, new ReadyCallback() {
                    @Override
                    public void onReady() {
                        settle(req, OK, id, new Runnable() {
                            @Override
                            public void run() {
                                BanGuard.clear(GuestServicesActivity.this);
                                resumeNormal();
                            }
                        });
                    }
                });
            }
        });
    }

    private void verifyReadOnly(final String id, final Runnable onOk, boolean silent, boolean inlineAuth) {
        if (mBusy && silent) return;
        if (!isOnline()) {
            if (!silent) openNoInternet();
            return;
        }
        mBusy = true;
        mGate = false;
        mSilent = silent;
        mInlineAuthVerify = inlineAuth;
        final int req = ++mReq;

        // الوضع الخادمي (قواعد صارمة): قبل الدخول لا يملك العميل صلاحية قراءة
        // userData مباشرة — التحقق من وجود المعرف وحالته يتم عبر الخادم/Worker.
        if (ServerGate.isConfigured(this) && !hasServerSessionFor(id)) {
            if (inlineAuth) {
                setAuthVerifying(true);
            } else if (!silent) {
                showAuthOverlay(false);
                setLoading(true);
            }
            ServerGate.checkId(this, id, new ServerGate.IdCallback() {
                @Override
                public void onResult(boolean exists, boolean banned, boolean available) {
                    if (!isCurrent(req)) return;
                    release();
                    if (!available) {
                        if (!silent) {
                            if (!inlineAuth) showAuthOverlay(true);
                            toast(vaultText("err_network", EncryptedStrings.ERR_NETWORK));
                        }
                        return;
                    }
                    if (banned) {
                        lockOut(id, true);
                        return;
                    }
                    if (!exists) {
                        if (!silent) showAuthOverlay(true);
                        toast(vaultText("err_not_found", EncryptedStrings.ERR_NOT_FOUND));
                        return;
                    }
                    if (onOk != null) onOk.run();
                }
            });
            return;
        }

        startTimeout(req);

        if (inlineAuth) {
            setAuthVerifying(true);
        } else if (!silent) {
            showAuthOverlay(false);
            setLoading(true);
        }

        ensureSignedIn(req, new ReadyCallback() {
            @Override
            public void onReady() {
                if (mRoot == null) {
                    settle(req, NETWORK, id, null);
                    return;
                }
                mRoot.child("userData").child(id)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (!isCurrent(req)) return;
                                if (!snapshot.exists()) {
                                    settle(req, NOT_FOUND, id, null);
                                    return;
                                }
                                if (isTrue(snapshot.child("isBanned").getValue())) {
                                    lockOut(id, true);
                                    return;
                                }
                                watchBan(req, id, onOk);
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                if (!isCurrent(req)) return;
                                Log.w(TAG, "read check failed: " + error.getCode());
                                if (codeFor(error) == NETWORK || mGate) {
                                    settle(req, NETWORK, id, null);
                                } else {
                                    settle(req, DENIED, id, null);
                                }
                            }
                        });
            }
        });
    }

    /** هل توجد جلسة Firebase موثقة لهذا المعرف (توكن الخادم)؟ */
    private boolean hasServerSessionFor(String id) {
        try {
            FirebaseUser current = mAuth != null ? mAuth.getCurrentUser() : null;
            return current != null && id != null && id.equals(current.getUid());
        } catch (Throwable t) {
            return false;
        }
    }

    private interface ReadyCallback {
        void onReady();
    }

    private void ensureSignedIn(final int req, final ReadyCallback next) {
        if (mAuth == null) {
            settle(req, NETWORK, null, null);
            return;
        }
        FirebaseUser current = mAuth.getCurrentUser();
        if (current != null) {
            next.onReady();
            return;
        }
        mAuth.signInAnonymously().addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (!isCurrent(req)) return;
                if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                    next.onReady();
                } else {
                    Log.w(TAG, "anonymous sign-in failed", task.getException());
                    settle(req, NETWORK, null, null);
                }
            }
        });
    }

    private void checkUserAndBanReadOnly(final int req, final String id, final ReadyCallback onClear) {
        if (mRoot == null) {
            settle(req, NETWORK, id, null);
            return;
        }
        mRoot.child("userData").child(id)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!isCurrent(req)) return;
                        if (!snapshot.exists()) {
                            settle(req, NOT_FOUND, id, null);
                            return;
                        }
                        if (isTrue(snapshot.child("isBanned").getValue())) {
                            lockOut(id, true);
                            return;
                        }
                        onClear.onReady();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (!isCurrent(req)) return;
                        if (codeFor(error) == NETWORK || mGate) {
                            settle(req, NETWORK, id, null);
                        } else {
                            settle(req, DENIED, id, null);
                        }
                    }
                });
    }

    private void watchBan(final int req, final String id, final Runnable onOk) {
        if (mRoot == null) {
            settle(req, NETWORK, id, null);
            return;
        }
        if (id.equals(mWatchedBanId) && mBanRef != null && mBanListener != null) {
            settle(req, OK, id, onOk);
            return;
        }
        stopBanWatch();
        mWatchedBanId = id;
        mBanRef = mRoot.child("userData").child(id).child("isBanned");
        mBanListener = new ValueEventListener() {
            private boolean mFirst = true;

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isTrue(snapshot.getValue())) {
                    lockOut(id, true);
                    return;
                }
                if (mFirst) {
                    mFirst = false;
                    settle(req, OK, id, onOk);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.w(TAG, "ban watch cancelled: " + error.getCode());
                if (mFirst) {
                    mFirst = false;
                    settle(req, codeFor(error), id, null);
                } else {
                    stopBanWatch();
                }
            }
        };
        mBanRef.addValueEventListener(mBanListener);
    }

    private void stopBanWatch() {
        if (mBanRef != null && mBanListener != null) {
            try {
                mBanRef.removeEventListener(mBanListener);
            } catch (Exception ignored) {
            }
        }
        mBanRef = null;
        mBanListener = null;
        mWatchedBanId = "";
    }

    private void lockOut(String id, boolean ownsThisDevice) {
        if (ownsThisDevice) {
            BanGuard.markBanned(this, id);
            goBlocked(msgBanned());
        } else {
            release();
            stopBanWatch();
            toast(msgBanned());
        }
    }

    private void goBlocked(String message) {
        stopBanWatch();
        cancelTimeout();
        mUi.removeCallbacks(mNavigate);
        mBusy = false;
        mGate = false;
        mInlineAuthVerify = false;
        if (mReady) {
            setAuthVerifying(false);
            setLoading(false);
            dismissPinDialog();
        }
        if (isFinishing()) return;
        if (message != null) toast(message);
        Intent intent = new Intent(this, BlockedActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void settle(int req, int code, String id, Runnable onOk) {
        if (!isCurrent(req)) return;
        boolean gate = mGate;
        boolean inlineAuth = mInlineAuthVerify;
        release();
        if (gate) {
            if (code == OK && onOk != null) {
                onOk.run();
            } else {
                goBlocked(null);
            }
            return;
        }
        if (code == OK) {
            if (onOk != null) onOk.run();
            return;
        }
        if (code == NOT_FOUND) {
            if (!mSilent) showAuthOverlay(true);
            toast(vaultText("err_not_found", EncryptedStrings.ERR_NOT_FOUND));
        } else if (code == DENIED) {
            if (!mSilent) showAuthOverlay(true);
            toast(vaultText("err_denied", EncryptedStrings.ERR_DENIED));
        } else if (!mSilent) {
            if (!inlineAuth) showAuthOverlay(true);
            toast(vaultText("err_network", EncryptedStrings.ERR_NETWORK));
        }
    }

    private int codeFor(DatabaseError error) {
        if (error == null) return OK;
        int c = error.getCode();
        if (c == DatabaseError.NETWORK_ERROR
                || c == DatabaseError.UNAVAILABLE
                || c == DatabaseError.DISCONNECTED) {
            return NETWORK;
        }
        return DENIED;
    }

    private void startTimeout(final int req) {
        cancelTimeout();
        mTimeout = new Runnable() {
            @Override
            public void run() {
                if (req != mReq) return;
                mReq++;
                mTimeout = null;
                boolean gate = mGate;
                boolean inlineAuth = mInlineAuthVerify;
                release();
                if (gate) {
                    goBlocked(null);
                } else if (!mSilent) {
                    if (!inlineAuth) showAuthOverlay(true);
                    toast(vaultText("err_network", EncryptedStrings.ERR_NETWORK));
                }
            }
        };
        mUi.postDelayed(mTimeout, REQUEST_TIMEOUT_MS);
    }

    private void cancelTimeout() {
        if (mTimeout != null) {
            mUi.removeCallbacks(mTimeout);
            mTimeout = null;
        }
    }

    private void release() {
        cancelTimeout();
        mBusy = false;
        mGate = false;
        mInlineAuthVerify = false;
        setAuthVerifying(false);
        setLoading(false);
    }

    private boolean isCurrent(int req) {
        return req == mReq && isAlive();
    }

    private void showPinDialog() {
        if (mPinDialog != null && mPinDialog.isShowing()) return;

        if (PinManager.lockRemainingMs(this) > 0) {
            toast(vaultText("err_pin_locked", EncryptedStrings.ERR_PIN_LOCKED));
            return;
        }
        mPinSetupStage = 0;
        mPinSetupFirst = null;

        final Dialog dialog = new Dialog(this, android.R.style.Theme_NoTitleBar_Fullscreen);
        mPinDialog = dialog;
        if (dialog.getWindow() != null) {
            dialog.getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
            );
        }
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                if (mPinDialog == dialog) mPinDialog = null;
                mPinInput = null;
            }
        });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        root.setBackgroundColor(pick(LIGHT_SCREEN_BG, DARK_SCREEN_BG));
        root.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), 0, dp(16), 0);
        header.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));

        TextView title = new TextView(this);
        mPinTitleView = title;
        // المرحلة الثالثة: تثبيت النص المطلوب "إدخال كلمة مرور شاشة القفل" مع
        // الإبقاء على شكل الدوائر الست كما هو
        title.setText(PinManager.hasPin(this)
                ? getString(R.string.lock_screen_title)
                : getString(R.string.pin_create_title));
        title.setTextSize(17);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(pick(LIGHT_TEXT, DARK_TEXT));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_left_arrow2);
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        back.setColorFilter(pick(LIGHT_ACCENT, DARK_ACCENT), PorterDuff.Mode.SRC_IN);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(24), dp(24)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissPinDialog();
            }
        });

        header.addView(title);
        header.addView(back);
        root.addView(header);

        LinearLayout dots = new LinearLayout(this);
        dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dotsLp.topMargin = dp(50);
        dots.setLayoutParams(dotsLp);
        for (int i = 0; i < PIN_LENGTH; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(16), dp(16));
            lp.setMargins(dp(10), 0, dp(10), 0);
            dot.setLayoutParams(lp);
            mPinDots[i] = dot;
            dots.addView(dot);
        }
        renderDots(0);
        root.addView(dots);

        mPinInput = new EditText(this);
        mPinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        mPinInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(PIN_LENGTH)});
        mPinInput.setBackgroundColor(Color.TRANSPARENT);
        mPinInput.setTextColor(Color.TRANSPARENT);
        mPinInput.setCursorVisible(false);
        mPinInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
        mPinInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s == null ? 0 : s.length();
                renderDots(len);
                if (len == PIN_LENGTH) {
                    checkPin(normalizeId(s.toString()));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        root.addView(mPinInput);

        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showKeyboard(mPinInput);
            }
        });

        dialog.setContentView(root);
        dialog.show();

        mUi.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isAlive() && dialog.isShowing() && mPinInput != null) {
                    mPinInput.requestFocus();
                    showKeyboard(mPinInput);
                }
            }
        }, 250L);
    }

    private void checkPin(final String entered) {
        final String id = savedId();
        if (id.isEmpty()) {
            dismissPinDialog();
            showAuthOverlay(true);
            return;
        }

        final String cleanEntered = normalizeId(entered);

        // لا رمز بعد → تدفق إنشاء رمز جديد يحميه المستخدم نفسه (لا رمز 123456 ملتزم)
        if (!PinManager.hasPin(this)) {
            handlePinSetup(cleanEntered);
            return;
        }

        int result = PinManager.verify(this, cleanEntered);
        if (result == PinManager.RESULT_OK) {
            if (ServerGate.isConfigured(this)) {
                // تحقق خادمي إضافي عند تهيئة عنوان الدوال (الحد الحقيقي يُفرض بالقواعد على أي حال)
                setLoading(true);
                ServerGate.verifyGuestPin(this, id, cleanEntered, new ServerGate.Callback() {
                    @Override
                    public void onResult(boolean ok, boolean available) {
                        if (!isAlive()) return;
                        setLoading(false);
                        if (ok || !available) {
                            dismissPinDialog();
                            openDocs();
                        } else {
                            toast(vaultText("err_denied", EncryptedStrings.ERR_DENIED));
                            if (mPinInput != null) mPinInput.setText("");
                        }
                    }
                });
            } else {
                dismissPinDialog();
                openDocs();
            }
        } else if (result == PinManager.RESULT_LOCKED) {
            dismissPinDialog();
            toast(vaultText("err_pin_locked", EncryptedStrings.ERR_PIN_LOCKED));
        } else if (result == PinManager.RESULT_NOT_SET) {
            handlePinSetup(cleanEntered);
        } else if (result == PinManager.RESULT_TAMPERED) {
            // رصد عبث في مخزن الرمز: يُمسح ويُطلب إنشاء رمز جديد
            toast(getString(R.string.pin_tampered));
            if (mPinInput != null) mPinInput.setText("");
        } else {
            toast(vaultText("err_denied", EncryptedStrings.ERR_DENIED));
            if (mPinInput != null) mPinInput.setText("");
        }
    }

    /** إنشاء رمز جديد على مرحلتين (إدخال + تأكيد) مع رفض الرموز الضعيفة. */
    private void handlePinSetup(String entered) {
        if (!PinManager.isAcceptableFormat(entered)) {
            toast("رمز ضعيف أو غير صالح: اختر 6 أرقام غير متكررة أو متسلسلة");
            if (mPinInput != null) mPinInput.setText("");
            mPinSetupStage = 0;
            mPinSetupFirst = null;
            return;
        }
        if (mPinSetupStage == 0) {
            mPinSetupFirst = entered;
            mPinSetupStage = 1;
            if (mPinTitleView != null) mPinTitleView.setText(getString(R.string.pin_confirm_title));
            if (mPinInput != null) mPinInput.setText("");
            return;
        }
        if (entered.equals(mPinSetupFirst) && PinManager.setPin(this, entered)) {
            mPinSetupStage = 0;
            mPinSetupFirst = null;
            dismissPinDialog();
            toast("تم حفظ رمز الحماية");
            openDocs();
        } else {
            toast("الرمزان غير متطابقين، حاول من جديد");
            mPinSetupStage = 0;
            mPinSetupFirst = null;
            if (mPinTitleView != null) mPinTitleView.setText(getString(R.string.pin_create_title));
            if (mPinInput != null) mPinInput.setText("");
        }
    }

    // التحصين: حُذفت sha256Hex/recordFailedPin/constantTimeEquals من هنا —
    // التحقق والعدّاد والقفل كلها الآن في PinManager (مخزن مشفر، PBKDF2 بملح عشوائي).

    private void renderDots(int filled) {
        int on = pick(LIGHT_TEXT, Color.WHITE);
        int off = pick(LIGHT_MUTED, DARK_TEXT_2);
        for (int i = 0; i < PIN_LENGTH; i++) {
            if (mPinDots[i] == null) continue;
            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            if (i < filled) {
                d.setColor(on);
                d.setStroke(dp(2), on);
            } else {
                d.setColor(Color.TRANSPARENT);
                d.setStroke(dp(2), off);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                mPinDots[i].setBackground(d);
            } else {
                mPinDots[i].setBackgroundDrawable(d);
            }
        }
    }

    private void dismissPinDialog() {
        if (mPinDialog != null) {
            try {
                if (mPinDialog.isShowing()) mPinDialog.dismiss();
            } catch (Exception ignored) {
            }
            mPinDialog = null;
        }
        mPinInput = null;
    }

    private String savedId() {
        return mPrefs == null ? "" : mPrefs.getString(KEY_ID, "");
    }

    private View ensureOverlay(int id, int layoutRes) {
        View existing = findViewById(id);
        if (existing != null) return existing;
        ViewGroup root = findViewById(android.R.id.content);
        if (root == null) return null;
        View inflated = LayoutInflater.from(this).inflate(layoutRes, root, false);
        root.addView(inflated);
        return inflated;
    }

    private void showAuthOverlay(boolean show) {
        if (mAuthOverlay == null) return;
        if (show) {
            setLoading(false);
            setAuthVerifying(false);
            mAuthOverlay.setVisibility(View.VISIBLE);
            mAuthOverlay.bringToFront();
        } else {
            mAuthOverlay.setVisibility(View.GONE);
        }
    }

    private void setLoading(boolean show) {
        if (!mReady && show) return;
        setLoginEnabled(!show);
        if (mLoading == null) return;
        if (show) {
            if (mAuthOverlay != null && mAuthOverlay.getVisibility() == View.VISIBLE) {
                mAuthOverlay.setVisibility(View.GONE);
            }
            mLoading.setVisibility(View.VISIBLE);
            mLoading.bringToFront();
            startGif();
        } else {
            stopGif();
            mLoading.setVisibility(View.GONE);
        }
    }

    private void setLoginEnabled(boolean enabled) {
        View login = findViewById(R.id.btnLoginNow);
        if (login != null) login.setEnabled(enabled);
        View nafath = findViewById(R.id.btnNafathLogin);
        if (nafath != null) nafath.setEnabled(enabled);
    }

    private void startGif() {
        if (mLoading == null) return;
        View v = mLoading.findViewById(R.id.gifLoadingAnimation);
        if (!(v instanceof ImageView)) return;
        ImageView iv = (ImageView) v;
        int res = pick(R.drawable.loading, R.drawable.loading2);
        stopGif();
        try {
            GifDrawable gif = new GifDrawable(getResources(), res);
            gif.setLoopCount(0);
            gif.start();
            mGif = gif;
            iv.setImageDrawable(gif);
        } catch (Exception e) {
            iv.setImageResource(res);
        }
    }

    private void stopGif() {
        if (mGif != null) {
            try {
                mGif.stop();
                mGif.recycle();
            } catch (Exception ignored) {
            }
            mGif = null;
        }
        if (mLoading != null) {
            View v = mLoading.findViewById(R.id.gifLoadingAnimation);
            if (v instanceof ImageView) ((ImageView) v).setImageDrawable(null);
        }
    }

    private void applyTheme() {
        mDark = isDarkMode();

        int screen = pick(LIGHT_SCREEN_BG, DARK_SCREEN_BG);
        int text = pick(LIGHT_TEXT, DARK_TEXT);
        int text2 = pick(LIGHT_TEXT_2, DARK_TEXT_2);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(screen));
            if (Build.VERSION.SDK_INT >= 21) {
                getWindow().setStatusBarColor(screen);
                getWindow().setNavigationBarColor(screen);
            }
        }

        int[] surfaces = {
                R.id.scrollGuest, R.id.linear36, R.id.publicTitleRow, R.id.hsServices,
                R.id.servicesContainer, R.id.rowTop, R.id.rowBottom, R.id.footerGuest
        };
        for (int id : surfaces) {
            View v = findViewById(id);
            if (v != null) v.setBackgroundColor(screen);
        }

        int[] tiles = {
                R.id.tile1, R.id.tile2, R.id.tile3, R.id.tile4,
                R.id.tile5, R.id.tile6, R.id.tile7, R.id.tile8, R.id.tile9
        };
        for (int id : tiles) {
            setRounded(findViewById(id), pick(LIGHT_CARD_BG, DARK_CARD_BG), pick(LIGHT_STROKE, DARK_STROKE), 12);
        }

        int[] primary = {
                R.id.tvPublicServices, R.id.text1, R.id.text2, R.id.text3, R.id.text4,
                R.id.text5, R.id.text6, R.id.text7, R.id.text8, R.id.text9
        };
        for (int id : primary) setTextColorById(id, text);
        setTextColorById(R.id.tvShowAll, text2);
        setTextColorById(R.id.tvFooterText, text2);

        setTintById(R.id.ivBell, pick(LIGHT_ACCENT, DARK_ACCENT));
        setTintById(R.id.ivSettings, pick(LIGHT_ACCENT, DARK_ACCENT));

        setRounded(findViewById(R.id.btnNafathLogin),
                mDark ? DARK_NAFATH_BG : LIGHT_SCREEN_BG,
                mDark ? DARK_STROKE : LIGHT_NAFATH_STROKE, 14);
        setTextColorById(R.id.tvNafathLogin, pick(LIGHT_TEXT, DARK_NAFATH_TEXT));

        setRounded(findViewById(R.id.btnLoginNow), pick(LIGHT_ACCENT, DARK_LOGIN_BG), 0, 14);
        setTextColorById(R.id.tvLoginNow, pick(Color.WHITE, DARK_LOGIN_TEXT));

        if (mLoading != null) {
            mLoading.setBackgroundColor(screen);
            View gif = mLoading.findViewById(R.id.gifLoadingAnimation);
            if (gif != null) gif.setBackgroundColor(screen);
        }

        if (mAuthOverlay != null) {
            mAuthOverlay.setBackgroundColor(pick(LIGHT_AUTH_BG, DARK_AUTH_BG));
            View card = mAuthOverlay.findViewById(R.id.cardview4);
            if (card instanceof CardView) {
                ((CardView) card).setCardBackgroundColor(pick(LIGHT_AUTH_CARD, DARK_AUTH_CARD));
            }
            setTextColorIn(mAuthOverlay, R.id.textview64, text);
            setTextColorIn(mAuthOverlay, R.id.textview65, text2);
            setTextColorIn(mAuthOverlay, R.id.textview66, pick(LIGHT_MUTED, DARK_TEXT_MUTED));
        }
        if (mAuthInput != null) {
            setRounded(mAuthInput, pick(LIGHT_INPUT_BG, DARK_INPUT_BG), pick(LIGHT_STROKE, DARK_STROKE), 10);
            mAuthInput.setTextColor(text);
            mAuthInput.setHintTextColor(pick(LIGHT_HINT, DARK_TEXT_MUTED));
        }
        if (mAuthButton != null) {
            setRounded(mAuthButton, pick(LIGHT_BTN_BLUE, DARK_BTN_BLUE), 0, 10);
            mAuthButton.setTextColor(Color.WHITE);
            mAuthButton.setAlpha(mBusy && mInlineAuthVerify ? 0.65f : 1f);
        }
    }

    private void setRounded(View v, int fill, int strokeColor, int radiusDp) {
        if (v == null) return;
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(radiusDp));
        g.setColor(fill);
        if (strokeColor != 0) g.setStroke(dp(1), strokeColor);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            v.setBackground(g);
        } else {
            v.setBackgroundDrawable(g);
        }
    }

    private void setTextColorById(int id, int color) {
        View v = findViewById(id);
        if (v instanceof TextView) ((TextView) v).setTextColor(color);
    }

    private void setTextColorIn(View root, int id, int color) {
        if (root == null) return;
        View v = root.findViewById(id);
        if (v instanceof TextView) ((TextView) v).setTextColor(color);
    }

    private void setTintById(int id, int color) {
        View v = findViewById(id);
        if (v instanceof ImageView) {
            ImageView iv = (ImageView) v;
            iv.clearColorFilter();
            iv.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        }
    }

    private void sizeView(int id, int dpSize) {
        View v = findViewById(id);
        if (v == null) return;
        int px = dp(dpSize);
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp != null) {
            lp.width = px;
            lp.height = px;
            v.setLayoutParams(lp);
        }
        if (v instanceof ImageView) {
            ((ImageView) v).setScaleType(ImageView.ScaleType.FIT_CENTER);
        }
    }

    private boolean isDarkMode() {
        try {
            return ThemeEngine.isDark(this);
        } catch (Throwable t) {
            int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }
    }

    private int pick(int light, int dark) {
        return mDark ? dark : light;
    }

    private boolean isAlive() {
        if (isFinishing()) return false;
        if (Build.VERSION.SDK_INT >= 17) return !isDestroyed();
        return true;
    }

    private boolean isDebounced() {
        long now = System.currentTimeMillis();
        if (now - mLastClickMs < CLICK_DEBOUNCE_MS) return true;
        mLastClickMs = now;
        return false;
    }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(network);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        }
        @SuppressWarnings("deprecation")
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    private static String normalizeId(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '\u0660' && c <= '\u0669') {
                c = (char) ('0' + (c - '\u0660'));
            } else if (c >= '\u06F0' && c <= '\u06F9') {
                c = (char) ('0' + (c - '\u06F0'));
            }
            if (!Character.isWhitespace(c)) sb.append(c);
        }
        return sb.toString();
    }

    private static boolean isTrue(Object value) {
        return Boolean.TRUE.equals(value) || "true".equals(String.valueOf(value));
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private void toast(String msg) {
        if (isAlive() && msg != null) {
            Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }

    private void showKeyboard(View target) {
        if (target == null) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT);
    }

    private void hideKeyboard() {
        if (mAuthInput == null) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(mAuthInput.getWindowToken(), 0);
    }
}
