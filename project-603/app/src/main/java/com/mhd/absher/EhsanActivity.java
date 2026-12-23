package com.mhd.absher;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class EhsanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.ehsan);

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        applyThemeSafely();

        View btnBackEhsan = findViewById(R.id.btnBackEhsan);
        if (btnBackEhsan != null) {
            btnBackEhsan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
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
        View btnBackEhsan = findViewById(R.id.btnBackEhsan);
        if (btnBackEhsan != null && btnBackEhsan.getTag() == null) {
            btnBackEhsan.setTag("keepColor");
        }
        ThemeEngine.apply(this);
    }
}
