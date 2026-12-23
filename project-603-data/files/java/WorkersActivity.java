package com.mhd.absher;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class WorkersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.workers);

        applyThemeSafely();

        View home = findViewById(R.id.navHome);
        if (home != null) {
            home.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(WorkersActivity.this, ActivityHomeActivity.class));
                    finish();
                }
            });
        }

        View family = findViewById(R.id.navFamily);
        if (family != null) {
            family.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(WorkersActivity.this, FamilyActivity.class));
                    finish();
                }
            });
        }

        View services = findViewById(R.id.navMyServices);
        if (services != null) {
            services.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(WorkersActivity.this, MyServicesActivity.class));
                    finish();
                }
            });
        }

        View other = findViewById(R.id.navOther);
        if (other != null) {
            other.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(WorkersActivity.this, OtherServicesActivity.class));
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
        protectViews(R.id.navHome, R.id.navFamily, R.id.navMyServices, R.id.navOther);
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
