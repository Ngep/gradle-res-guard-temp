package com.mhd.absher;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class EmptyPageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        int layoutId = getResources().getIdentifier("activity_empty_page", "layout", getPackageName());
        if (layoutId == 0) {
            layoutId = getResources().getIdentifier("empty_page", "layout", getPackageName());
        }
        if (layoutId != 0) {
            setContentView(layoutId);
        } else {
            finish();
            return;
        }

        applyThemeSafely();

        ImageView btnBack = findViewById(getResId("btnBackEmpty"));
        TextView tvTitle = findViewById(getResId("tvTitleEmpty"));
        ImageView ivIcon = findViewById(getResId("ivEmptyIcon"));
        TextView tvMain = findViewById(getResId("tvMainMessage"));
        TextView tvSub = findViewById(getResId("tvSubMessage"));

        String title = "";
        int iconRes = 0;
        if (getIntent() != null) {
            String extraTitle = getIntent().getStringExtra("title");
            if (extraTitle != null) {
                title = extraTitle;
            }
            iconRes = getIntent().getIntExtra("iconRes", 0);
        }

        if (tvTitle != null) {
            tvTitle.setText(title);
        }
        if (ivIcon != null && iconRes != 0) {
            ivIcon.setImageResource(iconRes);
        }
        if (tvMain != null) {
            tvMain.setText(SharedAesGcmHelper.decrypt("E2cAwnY1DpPe7qo8:FWjG4Z6tesuGuhWJFKyeiVgf/P5jQp4nJExqMUBaoj7MWLOADAmDTQMwl6/193OrZZeEx7eqbQ=="));
        }
        if (tvSub != null) {
            tvSub.setText(SharedAesGcmHelper.decrypt("WseDHQd2IRf1qlvw:LbDfriJLxE4TUrSNBFlhFUVPvqxEc1vDQsSGEy15ohCCefRyq0W6A6cBDwQhmPxzGx71ngM9Nu4/ZjQkYPk+nTJEpSlZulflGLBg8Q=="));
        }
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFinishing() && !isDestroyed()) {
            applyThemeSafely();
        }
    }

    private void applyThemeSafely() {
        protectViews("btnBackEmpty", "ivEmptyIcon");
        ThemeEngine.apply(this);
    }

    private void protectViews(String... viewNames) {
        for (String name : viewNames) {
            int id = getResId(name);
            if (id != 0) {
                View v = findViewById(id);
                if (v != null && v.getTag() == null) {
                    v.setTag("keepColor");
                }
            }
        }
    }

    private int getResId(String name) {
        return getResources().getIdentifier(name, "id", getPackageName());
    }
}
