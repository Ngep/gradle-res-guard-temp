package com.mhd.absher;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.CompoundButtonCompat;

public class AiConsentActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "absher_ai_prefs";
    public static final String KEY_AI_CONSENT = "ai_consent_accepted";
    public static final String EXTRA_FORCE_SHOW = "force_show_consent";

    private static final int COLOR_LIGHT_GREEN = Color.parseColor("#0C7A4A");
    private static final int COLOR_DARK_GREEN = Color.parseColor("#0E7A46");
    private static final int COLOR_DARK_LINK_GREEN = Color.parseColor("#1DB96C");
    private static final int COLOR_LIGHT_UNCHECKED_BORDER = Color.parseColor("#9AA5A0");
    private static final int COLOR_DARK_UNCHECKED_BORDER = Color.parseColor("#6E7781");
    private static final long CLICK_DEBOUNCE_MS = 600L;

    private static final String[] CANDIDATE_LAYOUTS = {
            "ai_consent",
            "activity_ai_consent",
            "ai_consent_sheet",
            "consent"
    };

    private static final String[] CANDIDATE_CHAT_ACTIVITIES = {
            "com.mhd.absher.AiChatActivity",
            "com.mhd.absher.ChatActivity"
    };

    private CheckBox cbAcceptTerms;
    private Button btnStartChat;
    private View btnCloseConsent;
    private TextView tvTermsLabel;
    private long lastActionTimestamp = 0L;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean forceShow = getIntent() != null && getIntent().getBooleanExtra(EXTRA_FORCE_SHOW, false);
        if (!forceShow && isConsentAccepted()) {
            Class<?> chatActivityClass = resolveChatActivityClass();
            if (chatActivityClass != null) {
                startActivity(new Intent(AiConsentActivity.this, chatActivityClass));
                finish();
                return;
            }
        }

        int layoutResId = resolveConsentLayoutId();
        if (layoutResId == 0) {
            Toast.makeText(this, "تعذر العثور على ملف واجهة الموافقة XML", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(layoutResId);

        initViews();
        applyAdaptiveTheme();
        configureSpannableTerms();
        bindListeners();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        applyAdaptiveTheme();
        configureSpannableTerms();
    }

    private void applyAdaptiveTheme() {
        ThemeEngine.apply(this);
        boolean dark = ThemeEngine.isDark(this);
        if (!dark) {
            configureSystemBars();
        }
        styleTermsCheckBox(cbAcceptTerms != null && cbAcceptTerms.isChecked());
        syncStartButtonState();
    }

    private void configureSystemBars() {
        Window window = getWindow();
        if (window == null) return;

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.WHITE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            if (decor != null) {
                int flags = decor.getSystemUiVisibility();
                decor.setSystemUiVisibility(flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
    }

    private int resolveConsentLayoutId() {
        for (String name : CANDIDATE_LAYOUTS) {
            int id = getResources().getIdentifier(name, "layout", getPackageName());
            if (id != 0) {
                return id;
            }
        }
        return 0;
    }

    private void initViews() {
        btnCloseConsent = findViewById(findId("btnCloseConsent"));
        cbAcceptTerms = findViewById(findId("cbAcceptTerms"));
        btnStartChat = findViewById(findId("btnStartChat"));
        tvTermsLabel = findViewById(findId("tvTermsLabel"));

        if (cbAcceptTerms != null) {
            CompoundButtonCompat.setButtonTintList(cbAcceptTerms, null);
            cbAcceptTerms.setBackground(null);
            if (isConsentAccepted()) {
                cbAcceptTerms.setChecked(true);
            }
        }

        styleTermsCheckBox(cbAcceptTerms != null && cbAcceptTerms.isChecked());
        syncStartButtonState();
    }

    private void styleTermsCheckBox(boolean checked) {
        if (cbAcceptTerms == null) return;

        CompoundButtonCompat.setButtonTintList(cbAcceptTerms, null);

        int sizePx = dpToPx(20f);
        int cornerPx = dpToPx(4f);
        int strokePx = dpToPx(1.75f);
        boolean dark = ThemeEngine.isDark(this);

        int activeGreen = dark ? COLOR_DARK_GREEN : COLOR_LIGHT_GREEN;
        int checkMarkColor = Color.WHITE;
        int uncheckedBorder = dark ? COLOR_DARK_UNCHECKED_BORDER : COLOR_LIGHT_UNCHECKED_BORDER;
        int uncheckedFill = dark ? ThemeEngine.DARK_CARD_BG : Color.TRANSPARENT;

        GradientDrawable baseBox = new GradientDrawable();
        baseBox.setShape(GradientDrawable.RECTANGLE);
        baseBox.setSize(sizePx, sizePx);
        baseBox.setCornerRadius(cornerPx);

        if (checked) {
            baseBox.setColor(activeGreen);
            baseBox.setStroke(strokePx, activeGreen);
        } else {
            baseBox.setColor(uncheckedFill);
            baseBox.setStroke(strokePx, uncheckedBorder);
        }

        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        baseBox.setBounds(0, 0, sizePx, sizePx);
        baseBox.draw(canvas);

        if (checked) {
            Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            checkPaint.setColor(checkMarkColor);
            checkPaint.setStyle(Paint.Style.STROKE);
            checkPaint.setStrokeCap(Paint.Cap.ROUND);
            checkPaint.setStrokeJoin(Paint.Join.ROUND);
            checkPaint.setStrokeWidth(dpToPx(2.1f));

            Path checkPath = new Path();
            checkPath.moveTo(sizePx * 0.24f, sizePx * 0.52f);
            checkPath.lineTo(sizePx * 0.43f, sizePx * 0.72f);
            checkPath.lineTo(sizePx * 0.78f, sizePx * 0.32f);
            canvas.drawPath(checkPath, checkPaint);
        }

        Drawable boxDrawable = new BitmapDrawable(getResources(), bitmap);
        cbAcceptTerms.setButtonDrawable(boxDrawable);
    }

    private void syncStartButtonState() {
        if (btnStartChat != null) {
            boolean checked = cbAcceptTerms != null && cbAcceptTerms.isChecked();
            btnStartChat.setEnabled(checked);
            btnStartChat.setAlpha(checked ? 1.0f : 0.55f);
        }
    }

    private int findId(String idName) {
        return getResources().getIdentifier(idName, "id", getPackageName());
    }

    private void configureSpannableTerms() {
        if (tvTermsLabel == null) return;

        CharSequence rawText = tvTermsLabel.getText();
        String fullText = (rawText != null && rawText.length() > 0)
                ? rawText.toString()
                : "يرجى قراءة الشروط والأحكام الخاصة في أبشر والموافقة عليها";

        String clickablePhrase = "الشروط والأحكام";
        int startIndex = fullText.indexOf(clickablePhrase);

        if (startIndex < 0) {
            tvTermsLabel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleCheckBox();
                }
            });
            return;
        }

        int endIndex = startIndex + clickablePhrase.length();
        final int linkColor = ThemeEngine.isDark(this) ? COLOR_DARK_LINK_GREEN : COLOR_LIGHT_GREEN;
        SpannableString spannable = new SpannableString(fullText);

        spannable.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                if (isRapidClick()) return;
                showTermsAndConditionsDialog();
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(linkColor);
                ds.setUnderlineText(false);
                ds.setFakeBoldText(true);
            }
        }, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvTermsLabel.setText(spannable);
        tvTermsLabel.setMovementMethod(LinkMovementMethod.getInstance());
        tvTermsLabel.setHighlightColor(Color.TRANSPARENT);
    }

    private void bindListeners() {
        if (btnCloseConsent != null) {
            btnCloseConsent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (isRapidClick()) return;
                    finish();
                }
            });
        }

        if (cbAcceptTerms != null) {
            cbAcceptTerms.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    styleTermsCheckBox(isChecked);
                    syncStartButtonState();
                }
            });
        }

        if (btnStartChat != null) {
            btnStartChat.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (isRapidClick()) return;

                    if (cbAcceptTerms != null && !cbAcceptTerms.isChecked()) {
                        Toast.makeText(AiConsentActivity.this, "يرجى الموافقة على الشروط والأحكام أولاً", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    saveConsentAccepted(true);
                    navigateToChatAndFinish();
                }
            });
        }
    }

    private void toggleCheckBox() {
        if (cbAcceptTerms != null) {
            cbAcceptTerms.setChecked(!cbAcceptTerms.isChecked());
        }
    }

    private boolean isRapidClick() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastActionTimestamp < CLICK_DEBOUNCE_MS) {
            return true;
        }
        lastActionTimestamp = now;
        return false;
    }

    private boolean isConsentAccepted() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs != null && prefs.getBoolean(KEY_AI_CONSENT, false);
    }

    private void saveConsentAccepted(boolean accepted) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_AI_CONSENT, accepted).apply();
        }
    }

    private void showTermsAndConditionsDialog() {
        if (isFinishing() || isDestroyed()) return;

        new AlertDialog.Builder(this)
                .setTitle("الشروط والأحكام")
                .setMessage(
                        "تتم مشاركة معلوماتك الأساسية مع الأنظمة التقنية المدعومة بالذكاء الاصطناعي فقط بعد موافقتك الصريحة لتخصيص تجربتك وتقديم خدمات استباقية لك ولأسرتك. هذه الخدمة اختيارية بالكامل ويمكنك إلغاء الموافقة وحذف البيانات في أي وقت."
                )
                .setPositiveButton("موافق", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (cbAcceptTerms != null && !cbAcceptTerms.isChecked()) {
                            cbAcceptTerms.setChecked(true);
                        }
                    }
                })
                .setNegativeButton("إغلاق", null)
                .show();
    }

    private void navigateToChatAndFinish() {
        Class<?> chatActivityClass = resolveChatActivityClass();
        if (chatActivityClass != null) {
            Intent intent = new Intent(AiConsentActivity.this, chatActivityClass);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "تم تفعيل المساعد الذكي بنجاح", Toast.LENGTH_SHORT).show();
        }
    }

    @Nullable
    private Class<?> resolveChatActivityClass() {
        for (String className : CANDIDATE_CHAT_ACTIVITIES) {
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException ignored) {
            }
        }
        return null;
    }

    private int dpToPx(float dp) {
        return Math.max(1, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        )));
    }
}
