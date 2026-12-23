package com.mhd.absher;

import android.animation.ObjectAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

public class BorderNumberInquiryActivity extends AppCompatActivity {

    public static final String EXTRA_ID_TYPE = "extra_border_inquiry_id_type";
    public static final String TYPE_PILGRIM = "PILGRIM";
    public static final String TYPE_GCC = "GCC";
    public static final String TYPE_NON_GCC = "NON_GCC";

    private static final int LIGHT_SCREEN_BG = Color.parseColor("#F5F6F5");
    private static final int LIGHT_SURFACE = Color.WHITE;
    private static final int LIGHT_TEXT_PRIMARY = Color.parseColor("#1C1C1C");
    private static final int LIGHT_TEXT_SECONDARY = Color.parseColor("#6E6E6E");
    private static final int LIGHT_TEXT_HINT = Color.parseColor("#4A4A4A");
    private static final int LIGHT_DIVIDER = Color.parseColor("#EFEFEF");
    private static final int LIGHT_DOT_INACTIVE = Color.parseColor("#D6DBD8");
    private static final int LIGHT_DISABLED_GREEN = Color.parseColor("#84B19B");

    private static final int PRIMARY_GREEN = Color.parseColor("#0C7A4A");
    private static final int DARK_ACCENT_GREEN = Color.parseColor("#18A563");
    private static final int DARK_DISABLED_GREEN = Color.parseColor("#355947");
    private static final int DARK_TEXT_PRIMARY = Color.WHITE;
    private static final int DARK_TEXT_SECONDARY = Color.parseColor("#C8CED4");
    private static final int DARK_DIVIDER = Color.parseColor("#32383E");
    private static final int DARK_DOT_INACTIVE = Color.parseColor("#475058");

    private String selectedIdType = null;

    private RelativeLayout rootInquiry;
    private RelativeLayout topBarInquiry;
    private FrameLayout btnContinueContainer;
    private LinearLayout stepPill;
    private TextView tvStepText;
    private View dotStep1;
    private View dotStep2;
    private TextView tvInquiryTitle;
    private ImageView btnCloseInquiry;
    private TextView tvSelectIdTypeHint;
    private CardView cardServiceInfo;
    private CardView cardIdTypes;
    private TextView tvCardIdHeader;
    private TextView tvServiceInfoText;
    private ImageView ivServiceInfoIcon;
    private View optionPilgrim;
    private View optionGccCitizen;
    private View optionNonGcc;
    private ImageView radioPilgrim;
    private ImageView radioGccCitizen;
    private ImageView radioNonGcc;
    private View btnContinueInquiry;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int layoutId = getResources().getIdentifier("border_number_inquiry", "layout", getPackageName());
        if (layoutId != 0) {
            setContentView(layoutId);
        }
        bindViews();
        enforceExactAlignmentRules();
        bindEvents();
        applyThemeState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        enforceExactAlignmentRules();
        applyThemeState();
    }

    private void bindViews() {
        rootInquiry = findViewById(R.id.rootInquiry);
        topBarInquiry = findViewById(R.id.topBarInquiry);
        btnContinueContainer = findViewById(R.id.btnContinueContainer);
        stepPill = findViewById(R.id.stepPill);
        tvStepText = findViewById(R.id.tvStepText);
        dotStep1 = findViewById(R.id.dotStep1);
        dotStep2 = findViewById(R.id.dotStep2);
        tvInquiryTitle = findViewById(R.id.tvInquiryTitle);
        btnCloseInquiry = findViewById(R.id.btnCloseInquiry);
        tvSelectIdTypeHint = findViewById(R.id.tvSelectIdTypeHint);
        cardServiceInfo = findViewById(R.id.cardServiceInfo);
        cardIdTypes = findViewById(R.id.cardIdTypes);
        tvCardIdHeader = findViewById(R.id.tvCardIdHeader);
        tvServiceInfoText = findViewById(R.id.tvServiceInfoText);
        ivServiceInfoIcon = findViewById(R.id.ivServiceInfoIcon);
        optionPilgrim = findViewById(R.id.optionPilgrim);
        optionGccCitizen = findViewById(R.id.optionGccCitizen);
        optionNonGcc = findViewById(R.id.optionNonGcc);
        radioPilgrim = findViewById(R.id.radioPilgrim);
        radioGccCitizen = findViewById(R.id.radioGccCitizen);
        radioNonGcc = findViewById(R.id.radioNonGcc);
        btnContinueInquiry = findViewById(R.id.btnContinueInquiry);

        if (cardServiceInfo != null) cardServiceInfo.setTag("darkCard");
        if (cardIdTypes != null) cardIdTypes.setTag("darkCard");
        if (stepPill != null) stepPill.setTag("darkCard");
        if (btnContinueInquiry != null) {
            btnContinueInquiry.setTag("keepColor");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                btnContinueInquiry.setBackgroundTintList(null);
                btnContinueInquiry.setStateListAnimator(null);
                btnContinueInquiry.setElevation(0f);
            }
        }
    }

    private void enforceExactAlignmentRules() {
        if (btnCloseInquiry != null && btnCloseInquiry.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams p = (RelativeLayout.LayoutParams) btnCloseInquiry.getLayoutParams();
            p.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
            p.addRule(RelativeLayout.ALIGN_PARENT_LEFT, 0);
            p.addRule(RelativeLayout.ALIGN_PARENT_START, 0);
            p.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            btnCloseInquiry.setLayoutParams(p);
        }

        if (tvInquiryTitle != null && btnCloseInquiry != null && tvInquiryTitle.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams p = (RelativeLayout.LayoutParams) tvInquiryTitle.getLayoutParams();
            p.addRule(RelativeLayout.LEFT_OF, btnCloseInquiry.getId());
            p.addRule(RelativeLayout.END_OF, 0);
            p.addRule(RelativeLayout.ALIGN_PARENT_END, 0);
            p.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            p.rightMargin = dp(12);
            tvInquiryTitle.setLayoutParams(p);
        }

        alignRadioLeft(radioPilgrim);
        alignRadioLeft(radioGccCitizen);
        alignRadioLeft(radioNonGcc);
    }

    private void alignRadioLeft(ImageView radio) {
        if (radio != null && radio.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams p = (RelativeLayout.LayoutParams) radio.getLayoutParams();
            p.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
            p.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, 0);
            p.addRule(RelativeLayout.ALIGN_PARENT_START, 0);
            p.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            radio.setLayoutParams(p);
        }
    }

    private void bindEvents() {
        if (btnCloseInquiry != null) {
            btnCloseInquiry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        if (cardServiceInfo != null) {
            cardServiceInfo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            BorderNumberInquiryActivity.this,
                            "خدمة الاستعلام عن رقم الحدود للحجاج ومواطني دول مجلس التعاون والزوار.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        View.OnClickListener optionClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                if (id == R.id.optionPilgrim) {
                    selectedIdType = TYPE_PILGRIM;
                } else if (id == R.id.optionGccCitizen) {
                    selectedIdType = TYPE_GCC;
                } else if (id == R.id.optionNonGcc) {
                    selectedIdType = TYPE_NON_GCC;
                }
                updateSelectionUi();
                ObjectAnimator.ofFloat(v, "alpha", 0.85f, 1f).setDuration(140).start();
            }
        };

        if (optionPilgrim != null) optionPilgrim.setOnClickListener(optionClickListener);
        if (optionGccCitizen != null) optionGccCitizen.setOnClickListener(optionClickListener);
        if (optionNonGcc != null) optionNonGcc.setOnClickListener(optionClickListener);

        if (btnContinueInquiry != null) {
            btnContinueInquiry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selectedIdType == null) return;
                    Toast.makeText(
                            BorderNumberInquiryActivity.this,
                            "تم اختيار نوع الهوية: " + selectedIdType,
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }
    }

    private void applyThemeState() {
        boolean isDark = ThemeEngine.isDark(this);
        ThemeEngine.apply(this);

        int pageBg = isDark ? ThemeEngine.DARK_SCREEN_BG : LIGHT_SCREEN_BG;
        int cardBg = isDark ? ThemeEngine.DARK_CARD_BG : LIGHT_SURFACE;
        int primaryText = isDark ? DARK_TEXT_PRIMARY : LIGHT_TEXT_PRIMARY;
        int secondaryText = isDark ? DARK_TEXT_SECONDARY : LIGHT_TEXT_SECONDARY;
        int hintText = isDark ? DARK_TEXT_SECONDARY : LIGHT_TEXT_HINT;
        int accentGreen = isDark ? DARK_ACCENT_GREEN : PRIMARY_GREEN;
        int dividerColor = isDark ? DARK_DIVIDER : LIGHT_DIVIDER;

        Window w = getWindow();
        if (w != null) {
            w.setStatusBarColor(pageBg);
            w.setNavigationBarColor(pageBg);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decor = w.getDecorView();
                int flags = decor.getSystemUiVisibility();
                if (isDark) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        }

        if (rootInquiry != null) rootInquiry.setBackgroundColor(pageBg);
        if (topBarInquiry != null) topBarInquiry.setBackgroundColor(pageBg);
        if (btnContinueContainer != null) btnContinueContainer.setBackgroundColor(pageBg);

        if (tvInquiryTitle != null) tvInquiryTitle.setTextColor(primaryText);
        if (btnCloseInquiry != null) btnCloseInquiry.setColorFilter(accentGreen, PorterDuff.Mode.SRC_IN);

        if (stepPill != null) {
            stepPill.setBackground(createRoundedRectDrawable(
                    cardBg,
                    dp(17),
                    isDark ? dp(1) : 0,
                    isDark ? ThemeEngine.DARK_CARD_STROKE : Color.TRANSPARENT
            ));
        }
        if (tvStepText != null) tvStepText.setTextColor(primaryText);
        if (dotStep1 != null) dotStep1.setBackground(createCircleDrawable(accentGreen));
        if (dotStep2 != null) dotStep2.setBackground(createCircleDrawable(isDark ? DARK_DOT_INACTIVE : LIGHT_DOT_INACTIVE));

        if (tvSelectIdTypeHint != null) tvSelectIdTypeHint.setTextColor(hintText);

        if (cardServiceInfo != null) cardServiceInfo.setCardBackgroundColor(cardBg);
        if (cardIdTypes != null) cardIdTypes.setCardBackgroundColor(cardBg);
        if (tvCardIdHeader != null) tvCardIdHeader.setTextColor(primaryText);
        if (tvServiceInfoText != null) tvServiceInfoText.setTextColor(accentGreen);

        if (ivServiceInfoIcon != null) {
            int resId = getResources().getIdentifier("ic_service_info_border", "drawable", getPackageName());
            Drawable resDrawable = resId != 0 ? ContextCompat.getDrawable(this, resId) : null;
            if (resDrawable != null) {
                Drawable wrapped = DrawableCompat.wrap(resDrawable.mutate());
                DrawableCompat.setTint(wrapped, accentGreen);
                ivServiceInfoIcon.setImageDrawable(wrapped);
            } else {
                ivServiceInfoIcon.setImageDrawable(createExactInfoBadgeDrawable(accentGreen));
            }
        }

        applySubtreeColors(rootInquiry, primaryText, secondaryText, dividerColor);
        updateSelectionUi();
    }

    private void applySubtreeColors(View v, int primaryText, int secondaryText, int dividerColor) {
        if (v == null) return;
        int id = v.getId();
        if (id == R.id.tvOptionPilgrimTitle || id == R.id.tvOptionGccTitle || id == R.id.tvOptionNonGccTitle) {
            if (v instanceof TextView) ((TextView) v).setTextColor(primaryText);
        } else if (id == R.id.tvOptionGccSub || id == R.id.tvOptionNonGccSub) {
            if (v instanceof TextView) ((TextView) v).setTextColor(secondaryText);
        } else if (id == R.id.view10 || id == R.id.view11 || id == R.id.view13) {
            v.setBackgroundColor(dividerColor);
        }

        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                applySubtreeColors(g.getChildAt(i), primaryText, secondaryText, dividerColor);
            }
        }
    }

    private void updateSelectionUi() {
        boolean isDark = ThemeEngine.isDark(this);
        int accentGreen = isDark ? DARK_ACCENT_GREEN : PRIMARY_GREEN;
        int disabledGreen = isDark ? DARK_DISABLED_GREEN : LIGHT_DISABLED_GREEN;
        int surfaceColor = isDark ? ThemeEngine.DARK_CARD_BG : LIGHT_SURFACE;
        int ringUnselected = isDark ? DARK_TEXT_SECONDARY : LIGHT_TEXT_SECONDARY;

        if (radioPilgrim != null) {
            radioPilgrim.setImageDrawable(createOfficialRadioDrawable(
                    TYPE_PILGRIM.equals(selectedIdType),
                    accentGreen,
                    ringUnselected,
                    surfaceColor
            ));
        }
        if (radioGccCitizen != null) {
            radioGccCitizen.setImageDrawable(createOfficialRadioDrawable(
                    TYPE_GCC.equals(selectedIdType),
                    accentGreen,
                    ringUnselected,
                    surfaceColor
            ));
        }
        if (radioNonGcc != null) {
            radioNonGcc.setImageDrawable(createOfficialRadioDrawable(
                    TYPE_NON_GCC.equals(selectedIdType),
                    accentGreen,
                    ringUnselected,
                    surfaceColor
            ));
        }

        boolean hasSelection = selectedIdType != null;
        if (btnContinueInquiry != null) {
            btnContinueInquiry.setEnabled(hasSelection);
            btnContinueInquiry.setClickable(hasSelection);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                btnContinueInquiry.setBackgroundTintList(null);
            }
            btnContinueInquiry.setBackground(createRoundedRectDrawable(
                    hasSelection ? accentGreen : disabledGreen,
                    dp(10),
                    0,
                    Color.TRANSPARENT
            ));
            if (btnContinueInquiry instanceof TextView) {
                ((TextView) btnContinueInquiry).setTextColor(Color.WHITE);
            }
        }
    }

    // رسم دائرة اختيار احترافية: حلقة خارجية ملونة + نقطة داخلية عند التحديد
    private Drawable createOfficialRadioDrawable(
            final boolean checked,
            final int activeColor,
            final int inactiveColor,
            final int innerGapColor
    ) {
        return new Drawable() {
            private final Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint gapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint innerDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            {
                outerPaint.setStyle(Paint.Style.STROKE);
                gapPaint.setStyle(Paint.Style.FILL);
                gapPaint.setColor(innerGapColor);
                innerDotPaint.setStyle(Paint.Style.FILL);
                innerDotPaint.setColor(activeColor);
            }

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                if (b.isEmpty()) return;

                float size = Math.min(b.width(), b.height());
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float strokeWidth = Math.max(dp(2f), size * 0.088f);
                float radius = (size * 0.5f) - (strokeWidth * 0.5f);

                outerPaint.setColor(checked ? activeColor : inactiveColor);
                outerPaint.setStrokeWidth(strokeWidth);

                canvas.drawCircle(cx, cy, radius - strokeWidth * 0.35f, gapPaint);
                canvas.drawCircle(cx, cy, radius, outerPaint);

                if (checked) {
                    float dotRadius = Math.max(dp(4.5f), size * 0.23f);
                    canvas.drawCircle(cx, cy, dotRadius, innerDotPaint);
                }
            }

            @Override
            public void setAlpha(int alpha) {
                outerPaint.setAlpha(alpha);
                gapPaint.setAlpha(alpha);
                innerDotPaint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(@Nullable ColorFilter colorFilter) {
                outerPaint.setColorFilter(colorFilter);
                gapPaint.setColorFilter(colorFilter);
                innerDotPaint.setColorFilter(colorFilter);
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    private GradientDrawable createCircleDrawable(int fillColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fillColor);
        return d;
    }

    private GradientDrawable createRoundedRectDrawable(int fillColor, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fillColor);
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            d.setStroke(strokeWidthPx, strokeColor);
        }
        return d;
    }

    private Drawable createExactInfoBadgeDrawable(final int color) {
        return new Drawable() {
            private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            {
                fillPaint.setColor(color);
                fillPaint.setStyle(Paint.Style.FILL);
                ringPaint.setColor(color);
                ringPaint.setStyle(Paint.Style.STROKE);
            }

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                if (b.isEmpty()) return;

                float size = Math.min(b.width(), b.height());
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float scale = size / 28f;

                float outerR = 11.666f * scale;
                float innerR = 9.917f * scale;
                ringPaint.setStrokeWidth(Math.max(1f, outerR - innerR));
                canvas.drawCircle(cx, cy, (outerR + innerR) * 0.5f, ringPaint);

                canvas.drawCircle(
                        cx + ((13.708f - 14f) * scale),
                        cy + ((8.971f - 14f) * scale),
                        1.458f * scale,
                        fillPaint
                );

                canvas.drawRoundRect(
                        new RectF(
                                cx + ((13.125f - 14f) * scale),
                                cy + ((11.742f - 14f) * scale),
                                cx + ((14.875f - 14f) * scale),
                                cy + ((18.742f - 14f) * scale)
                        ),
                        0.875f * scale,
                        0.875f * scale,
                        fillPaint
                );

                canvas.drawRoundRect(
                        new RectF(
                                cx + ((11.667f - 14f) * scale),
                                cy + ((11.742f - 14f) * scale),
                                cx + ((14.875f - 14f) * scale),
                                cy + ((13.492f - 14f) * scale)
                        ),
                        0.875f * scale,
                        0.875f * scale,
                        fillPaint
                );

                canvas.drawRoundRect(
                        new RectF(
                                cx + ((10.792f - 14f) * scale),
                                cy + ((18.742f - 14f) * scale),
                                cx + ((17.208f - 14f) * scale),
                                cy + ((20.492f - 14f) * scale)
                        ),
                        0.875f * scale,
                        0.875f * scale,
                        fillPaint
                );
            }

            @Override
            public void setAlpha(int alpha) {
                fillPaint.setAlpha(alpha);
                ringPaint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(@Nullable ColorFilter colorFilter) {
                fillPaint.setColorFilter(colorFilter);
                ringPaint.setColorFilter(colorFilter);
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }
}
