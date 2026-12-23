package com.mhd.absher;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

public class ThemeEngine {

    public static final int MODE_SYSTEM = 0, MODE_LIGHT = 1, MODE_DARK = 2;
    private static final String PREF = "theme_prefs";
    private static final String KEY = "mode";

    public static final int DARK_SCREEN_BG = Color.parseColor("#14171A");
    public static final int DARK_CARD_BG = Color.parseColor("#24292E");
    public static final int DARK_CARD_STROKE = Color.parseColor("#32383E");
    public static final int DARK_HEADER_GREEN = Color.parseColor("#0D6E3F");

    public static final int FRAME_COLOR_LIGHT = Color.WHITE;
    public static final int FRAME_COLOR_DARK = Color.parseColor("#0E7A46");

    public static int getMode(Context c) {
        if (c == null) return MODE_SYSTEM;
        try {
            SharedPreferences sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
            return sp.getInt(KEY, MODE_SYSTEM);
        } catch (Throwable ignored) {
            return MODE_SYSTEM;
        }
    }

    public static void setMode(Activity a, int mode) {
        if (a == null) return;
        int validMode = (mode == MODE_LIGHT || mode == MODE_DARK || mode == MODE_SYSTEM)
                ? mode
                : MODE_SYSTEM;
        try {
            a.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY, validMode).apply();
            if (!a.isFinishing() && !a.isDestroyed()) {
                a.recreate();
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isDark(Context c) {
        if (c == null) return false;
        int mode = getMode(c);
        if (mode == MODE_DARK) return true;
        if (mode == MODE_LIGHT) return false;
        try {
            Configuration cfg = c.getResources().getConfiguration();
            int nightMask = cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return nightMask == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int dpToPx(Context c, float dp) {
        if (c == null) return 1;
        try {
            return Math.max(1, Math.round(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, dp, c.getResources().getDisplayMetrics())));
        } catch (Throwable ignored) {
            return 1;
        }
    }

    private static int mapBg(int color) {
        if (Color.alpha(color) == 0) return color;
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (hsv[1] < 0.18f) {
            if (hsv[2] > 0.94f) return DARK_SCREEN_BG;
            if (hsv[2] > 0.72f) return DARK_CARD_BG;
        }
        return color;
    }

    private static int mapText(int color) {
        if (Color.alpha(color) == 0) return color;
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (hsv[1] < 0.18f) {
            if (hsv[2] < 0.28f) return Color.WHITE;
            if (hsv[2] < 0.58f) return Color.parseColor("#C8CED4");
        }
        return color;
    }

    public static void apply(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        boolean dark = isDark(a);
        try {
            if (!dark) {
                Drawable currentBg = a.getWindow().getDecorView().getBackground();
                if (!(currentBg instanceof ColorDrawable)) {
                    a.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
                }
                return;
            }
            View root = a.getWindow().getDecorView();
            a.getWindow().setBackgroundDrawable(new ColorDrawable(DARK_SCREEN_BG));
            walk(root, false, true);
        } catch (Throwable ignored) {
        }
    }

    public static void apply(View root) {
        if (root == null) return;
        try {
            if (!isDark(root.getContext())) return;
            walk(root, false, true);
        } catch (Throwable ignored) {
        }
    }

    public static void applyThemeBorder(View target, float strokeDp, float cornerRadiusPx) {
        if (target == null) return;
        try {
            Context ctx = target.getContext();
            boolean dark = isDark(ctx);
            int strokeColor = dark ? FRAME_COLOR_DARK : FRAME_COLOR_LIGHT;
            int strokePx = dpToPx(ctx, strokeDp);

            Drawable bg = target.getBackground();
            if (bg instanceof GradientDrawable) {
                GradientDrawable g = (GradientDrawable) bg.mutate();
                g.setStroke(strokePx, strokeColor);
                if (dark) {
                    g.setColor(DARK_CARD_BG);
                }
                return;
            }

            GradientDrawable borderDrawable = new GradientDrawable();
            borderDrawable.setShape(GradientDrawable.RECTANGLE);
            borderDrawable.setColor(dark ? DARK_CARD_BG : Color.TRANSPARENT);
            borderDrawable.setCornerRadius(cornerRadiusPx);
            borderDrawable.setStroke(strokePx, strokeColor);
            target.setBackground(borderDrawable);
        } catch (Throwable ignored) {
        }
    }

    private static void walk(View v, boolean insideProtectedContainer, boolean isDarkMode) {
        if (v == null) return;

        Object tag = v.getTag();
        String tagStr = tag != null ? tag.toString() : "";

        boolean isProtectedSelf = "keepColor".equals(tagStr) || "keepAll".equals(tagStr);
        boolean protectedSubtree = insideProtectedContainer || isProtectedSelf;

        if (protectedSubtree) {
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    walk(g.getChildAt(i), true, isDarkMode);
                }
            }
            return;
        }

        boolean isCardSurface = "darkCard".equals(tagStr);
        int activeStrokeColor = isDarkMode ? FRAME_COLOR_DARK : FRAME_COLOR_LIGHT;
        int strokeWidthPx = dpToPx(v.getContext(), 1f);

        Drawable bg = v.getBackground();
        if (bg instanceof ColorDrawable) {
            int c = ((ColorDrawable) bg).getColor();
            if (isCardSurface && Color.alpha(c) > 0) {
                v.setBackgroundColor(DARK_CARD_BG);
            } else {
                int n = mapBg(c);
                if (n != c) v.setBackgroundColor(n);
            }
        } else if (bg instanceof GradientDrawable) {
            try {
                GradientDrawable g = (GradientDrawable) bg.mutate();
                if (isCardSurface) {
                    g.setColor(DARK_CARD_BG);
                    g.setStroke(strokeWidthPx, activeStrokeColor);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    ColorStateList cs = g.getColor();
                    if (cs != null) {
                        int current = cs.getDefaultColor();
                        int n = mapBg(current);
                        if (n != current) {
                            g.setColor(n);
                            if (n == DARK_CARD_BG) {
                                g.setStroke(strokeWidthPx, activeStrokeColor);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        } else if (isCardSurface) {
            GradientDrawable cardDrawable = new GradientDrawable();
            cardDrawable.setColor(DARK_CARD_BG);
            cardDrawable.setCornerRadius(dpToPx(v.getContext(), 9f));
            cardDrawable.setStroke(strokeWidthPx, activeStrokeColor);
            v.setBackground(cardDrawable);
        }

        if (v instanceof TextView) {
            TextView t = (TextView) v;
            int curColor = t.getCurrentTextColor();
            int mappedColor = mapText(curColor);
            if (mappedColor != curColor) t.setTextColor(mappedColor);
            if (v instanceof EditText) t.setHintTextColor(Color.parseColor("#8E969E"));
        }

        if (v instanceof ImageView) {
            if ("icon".equals(tagStr)) {
                ((ImageView) v).setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
            }
        }

        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                walk(g.getChildAt(i), false, isDarkMode);
            }
        }
    }
}
