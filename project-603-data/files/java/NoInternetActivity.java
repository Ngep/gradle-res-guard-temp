package com.mhd.absher;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class NoInternetActivity extends AppCompatActivity {

    private static final long RECONNECT_POLL_INTERVAL_MS = 1500L;
    private static final long CARD_ANIM_DURATION_MS = 220L;

    // ألوان الوضع النهاري (واضحة ومريحة للعين)
    private static final int LIGHT_ROOT_BG = Color.parseColor("#F7F9FA");
    private static final int LIGHT_CARD_BG = Color.parseColor("#FFFFFF");
    private static final int LIGHT_CARD_STROKE = Color.parseColor("#E1E6EA");
    private static final int LIGHT_TITLE_COLOR = Color.parseColor("#111827");
    private static final int LIGHT_DESC_COLOR = Color.parseColor("#4B5563");
    private static final int LIGHT_BTN_TEXT = Color.parseColor("#0C7A4A");
    private static final int LIGHT_BTN_STROKE = Color.parseColor("#0C7A4A");

    // ألوان الوضع الليلي (متوافقة مع ThemeEngine)
    private static final int DARK_ROOT_BG = Color.parseColor("#080A0B");
    private static final int DARK_CARD_BG = ThemeEngine.DARK_CARD_BG;
    private static final int DARK_CARD_STROKE = ThemeEngine.FRAME_COLOR_DARK;
    private static final int DARK_TITLE_COLOR = Color.parseColor("#F1F3F4");
    private static final int DARK_DESC_COLOR = Color.parseColor("#B8C0C6");
    private static final int DARK_BTN_TEXT = Color.parseColor("#E6ECE8");
    private static final int DARK_BTN_STROKE = ThemeEngine.FRAME_COLOR_DARK;

    private final Handler networkHandler = new Handler(Looper.getMainLooper());
    private Runnable reconnectPollRunnable;

    private View rootNoInternet;
    private View cardNoInternet;
    private TextView tvTitle;
    private TextView tvMessage;
    private TextView btnOkNoInternet;
    private ImageView ivWarningNoInternet;

    private boolean finishingDueToReconnect = false;
    private boolean cardAnimatedIn = false;
    private int lastUiNightMask = Configuration.UI_MODE_NIGHT_UNDEFINED;

    private boolean isScreenAlive() {
        return !isFinishing() && !isDestroyed();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyAppThemeModeSafely();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.no_internet);

        lastUiNightMask = getCurrentUiNightMask();

        applyRtlLayoutDirection();
        bindViews();
        ensureWarningIcon();
        applyAdaptiveTheme();
        bindControls();
        registerWithGuardSafely();

        syncNetworkState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isScreenAlive() || finishingDueToReconnect) return;

        applyAppThemeModeSafely();
        applyRtlLayoutDirection();
        registerWithGuardSafely();
        ensureWarningIcon();
        applyAdaptiveTheme();
        lastUiNightMask = getCurrentUiNightMask();

        syncNetworkState();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (!isScreenAlive()) return;

        int newNightMask = (newConfig != null)
                ? (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                : getCurrentUiNightMask();

        applyRtlLayoutDirection();
        if (newNightMask != lastUiNightMask) {
            lastUiNightMask = newNightMask;
            applyAppThemeModeSafely();
            ensureWarningIcon();
        }
        applyAdaptiveTheme();
    }

    @Override
    protected void onPause() {
        stopReconnectPoll();
        super.onPause();
    }

    @Override
    protected void onStop() {
        stopReconnectPoll();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        unregisterFromGuardSafely();
        stopReconnectPoll();
        networkHandler.removeCallbacksAndMessages(null);
        cancelCardAnimation();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        returnToOriginScreen();
    }

    public void onNetworkRestoredFromGuard() {
        if (!isScreenAlive() || finishingDueToReconnect) return;
        networkHandler.post(new Runnable() {
            @Override
            public void run() {
                if (isScreenAlive() && !finishingDueToReconnect) {
                    dismissOnReconnect();
                }
            }
        });
    }

    private int getCurrentUiNightMask() {
        try {
            return getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        } catch (Throwable ignored) {
            return Configuration.UI_MODE_NIGHT_UNDEFINED;
        }
    }

    private void syncNetworkState() {
        if (!isScreenAlive() || finishingDueToReconnect) return;
        if (isNetworkConnected()) {
            dismissOnReconnect();
        } else {
            showNoInternetCardSmoothly();
            startReconnectPoll();
        }
    }

    private void applyRtlLayoutDirection() {
        try {
            if (getWindow() != null && getWindow().getDecorView() != null) {
                getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            }
        } catch (Throwable ignored) {
        }
    }

    private void bindViews() {
        rootNoInternet = findViewById(R.id.rootNoInternet);
        cardNoInternet = findViewById(R.id.cardNoInternet);
        tvTitle = findViewById(R.id.textview79);
        tvMessage = findViewById(R.id.textview80);
        btnOkNoInternet = findViewById(R.id.btnOkNoInternet);
        ivWarningNoInternet = findViewById(R.id.ivWarningNoInternet);
    }

    private void applyAppThemeModeSafely() {
        try {
            int themeMode = ThemeEngine.getMode(this);
            int targetNightMode;
            if (themeMode == ThemeEngine.MODE_LIGHT) {
                targetNightMode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (themeMode == ThemeEngine.MODE_DARK) {
                targetNightMode = AppCompatDelegate.MODE_NIGHT_YES;
            } else {
                targetNightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            }
            if (AppCompatDelegate.getDefaultNightMode() != targetNightMode) {
                AppCompatDelegate.setDefaultNightMode(targetNightMode);
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean isDarkThemeActive() {
        try {
            return ThemeEngine.isDark(this);
        } catch (Throwable ignored) {
            int nightMask = getCurrentUiNightMask();
            return nightMask == Configuration.UI_MODE_NIGHT_YES;
        }
    }

    private void applyAdaptiveTheme() {
        if (!isScreenAlive()) return;
        boolean dark = isDarkThemeActive();

        protectViews(
                rootNoInternet,
                cardNoInternet,
                ivWarningNoInternet,
                tvTitle,
                tvMessage,
                btnOkNoInternet
        );

        if (rootNoInternet != null) {
            rootNoInternet.setBackgroundColor(dark ? DARK_ROOT_BG : LIGHT_ROOT_BG);
        }

        if (cardNoInternet != null) {
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setShape(GradientDrawable.RECTANGLE);
            cardBg.setCornerRadius(dpToPx(20f));
            cardBg.setColor(dark ? DARK_CARD_BG : LIGHT_CARD_BG);
            cardBg.setStroke(dpToPx(1f), dark ? DARK_CARD_STROKE : LIGHT_CARD_STROKE);
            cardNoInternet.setBackground(cardBg);
        }

        if (tvTitle != null) {
            tvTitle.setTextColor(dark ? DARK_TITLE_COLOR : LIGHT_TITLE_COLOR);
        }

        if (tvMessage != null) {
            tvMessage.setTextColor(dark ? DARK_DESC_COLOR : LIGHT_DESC_COLOR);
        }

        if (btnOkNoInternet != null) {
            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setShape(GradientDrawable.RECTANGLE);
            btnBg.setCornerRadius(dpToPx(12f));
            btnBg.setColor(Color.TRANSPARENT);
            btnBg.setStroke(dpToPx(1.5f), dark ? DARK_BTN_STROKE : LIGHT_BTN_STROKE);
            btnOkNoInternet.setBackground(btnBg);
            btnOkNoInternet.setTextColor(dark ? DARK_BTN_TEXT : LIGHT_BTN_TEXT);
        }

        try {
            ThemeEngine.apply(this);
        } catch (Throwable ignored) {
        }
    }

    private int dpToPx(float dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(dp * density));
    }

    private void protectViews(View... views) {
        if (views == null) return;
        for (View v : views) {
            if (v != null && v.getTag() == null) {
                v.setTag("keepColor");
            }
        }
    }

    private void showNoInternetCardSmoothly() {
        if (!isScreenAlive() || finishingDueToReconnect) return;

        if (rootNoInternet != null) {
            rootNoInternet.setVisibility(View.VISIBLE);
            rootNoInternet.setClickable(true);
            rootNoInternet.setFocusable(true);
        }

        if (cardNoInternet == null) return;

        if (cardNoInternet.getVisibility() != View.VISIBLE) {
            cardNoInternet.setVisibility(View.VISIBLE);
        }

        if (!cardAnimatedIn) {
            cardAnimatedIn = true;
            cancelCardAnimation();
            cardNoInternet.setAlpha(0f);
            cardNoInternet.setScaleX(0.95f);
            cardNoInternet.setScaleY(0.95f);
            cardNoInternet.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(CARD_ANIM_DURATION_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        } else {
            cardNoInternet.setAlpha(1f);
            cardNoInternet.setScaleX(1f);
            cardNoInternet.setScaleY(1f);
        }
    }

    private void cancelCardAnimation() {
        if (cardNoInternet != null) {
            cardNoInternet.animate().cancel();
        }
    }

    private void startReconnectPoll() {
        if (!isScreenAlive() || finishingDueToReconnect) return;
        stopReconnectPoll();

        reconnectPollRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isScreenAlive() || finishingDueToReconnect) return;
                if (isNetworkConnected()) {
                    dismissOnReconnect();
                } else {
                    networkHandler.postDelayed(this, RECONNECT_POLL_INTERVAL_MS);
                }
            }
        };
        networkHandler.postDelayed(reconnectPollRunnable, RECONNECT_POLL_INTERVAL_MS);
    }

    private void stopReconnectPoll() {
        if (reconnectPollRunnable != null) {
            networkHandler.removeCallbacks(reconnectPollRunnable);
            reconnectPollRunnable = null;
        }
    }

    private void dismissOnReconnect() {
        if (finishingDueToReconnect || !isScreenAlive()) return;
        finishingDueToReconnect = true;
        stopReconnectPoll();
        cancelCardAnimation();
        finish();
    }

    private void returnToOriginScreen() {
        stopReconnectPoll();
        cancelCardAnimation();
        if (isScreenAlive()) {
            finish();
        }
    }

    private void ensureWarningIcon() {
        if (ivWarningNoInternet != null) {
            ivWarningNoInternet.setTag("keepColor");
            ivWarningNoInternet.clearColorFilter();
            try {
                ivWarningNoInternet.setImageResource(R.drawable.ic_warning_triangle);
            } catch (Throwable ignored) {
            }
        }
    }

    private void bindControls() {
        if (btnOkNoInternet != null) {
            btnOkNoInternet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (isNetworkConnected()) {
                        dismissOnReconnect();
                    } else {
                        returnToOriginScreen();
                    }
                }
            });
        }
    }

    private boolean isNetworkConnected() {
        try {
            NetworkGuard guard = NetworkGuard.getInstance();
            if (guard != null && guard.checkCurrentNetworkState()) {
                return true;
            }
        } catch (Throwable ignored) {
        }

        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network activeNetwork = cm.getActiveNetwork();
            if (activeNetwork == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(activeNetwork);
            if (caps == null) return false;
            boolean hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
            return hasTransport && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } else {
            NetworkInfo activeInfo = cm.getActiveNetworkInfo();
            return activeInfo != null && activeInfo.isConnected();
        }
    }

    private void registerWithGuardSafely() {
        try {
            NetworkGuard guard = NetworkGuard.getInstance();
            if (guard != null) {
                guard.registerNoInternetActivity(this);
            }
        } catch (Throwable ignored) {
        }
    }

    private void unregisterFromGuardSafely() {
        try {
            NetworkGuard guard = NetworkGuard.getInstance();
            if (guard != null) {
                guard.unregisterNoInternetActivity(this);
            }
        } catch (Throwable ignored) {
        }
    }
}
