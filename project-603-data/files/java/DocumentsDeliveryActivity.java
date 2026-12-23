package com.mhd.absher;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class DocumentsDeliveryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.documents_delivery);

        applyThemeSafely();

        View back = findViewById(R.id.btnBack);
        if (back != null) {
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        View received = findViewById(R.id.tabReceived);
        View sent = findViewById(R.id.tabSent);
        final View ir = findViewById(R.id.indicatorReceived);
        final View is = findViewById(R.id.indicatorSent);

        if (received != null) {
            received.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (ir != null) ir.setVisibility(View.VISIBLE);
                    if (is != null) is.setVisibility(View.INVISIBLE);
                }
            });
        }

        if (sent != null) {
            sent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (is != null) is.setVisibility(View.VISIBLE);
                    if (ir != null) ir.setVisibility(View.INVISIBLE);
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
        protectViews(R.id.btnBack, R.id.indicatorReceived, R.id.indicatorSent);
        ThemeEngine.apply(this);
    }

    private void protectViews(int... viewIds) {
        for (int id : viewIds) {
            View v = findViewById(id);
            if (v != null && v.getTag() == null) {
                v.setTag("keepColor");
            }
        }
    }
}
