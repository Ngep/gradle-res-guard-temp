package com.mhd.absher;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class ServicePlaceholderActivity extends AppCompatActivity {

    public static final String EXTRA_ICON_RES = "extra_icon_res";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.service_placeholder);

        applyThemeSafely();

        ImageView iconView = findViewById(R.id.ivServiceIcon);
        TextView mainText = findViewById(R.id.tvMainMessage);
        TextView subText = findViewById(R.id.tvSubMessage);

        int iconRes = getIntent().getIntExtra(EXTRA_ICON_RES, 0);
        if (iconRes != 0 && iconView != null) {
            iconView.setImageResource(iconRes);
        }

        String title = getIntent().getStringExtra("title");
        if (title != null && mainText != null) {
            mainText.setText(title);
        }

        if (subText != null) {
            subText.setText(SharedAesGcmHelper.decrypt(
                    "fvpLQLxWbnWGUb7N:omgETT3MS6BKFqmSP+L2n8lWtH9R/3soDd66rD+O75rdwG6pMltuEto/UxomVjN9pfcaHt+abcYq4Q2xqLQ6Tbp9"));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyThemeSafely();
    }

    private void applyThemeSafely() {
        View iconView = findViewById(R.id.ivServiceIcon);
        if (iconView != null && iconView.getTag() == null) {
            iconView.setTag("keepColor");
        }
        ThemeEngine.apply(this);
    }
}
