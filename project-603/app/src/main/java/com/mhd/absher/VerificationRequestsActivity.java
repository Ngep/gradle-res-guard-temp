package com.mhd.absher;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class VerificationRequestsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.verification_requests);

        // ضبط اتجاه الشاشة من اليمين إلى اليسار (RTL)
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        applyThemeSafely();

        // زر الإغلاق / العودة
        ImageView btnClose = findViewById(R.id.btnCloseVerification);
        if (btnClose != null) {
            btnClose.setOnClickListener(new View.OnClickListener() {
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
        applyThemeSafely();
    }

    private void applyThemeSafely() {
        View btnClose = findViewById(R.id.btnCloseVerification);
        if (btnClose != null && btnClose.getTag() == null) {
            btnClose.setTag("keepColor");
        }
        ThemeEngine.apply(this);
    }
}
