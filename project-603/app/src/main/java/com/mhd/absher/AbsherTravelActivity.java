package com.mhd.absher;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class AbsherTravelActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.absher_travel);

        applyThemeSafely();

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        final LinearLayout cardNotifications = findViewById(R.id.cardNotifications);

        TextView tvClose = findViewById(R.id.tvClose);
        if (tvClose != null) {
            tvClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (cardNotifications != null) {
                        cardNotifications.setVisibility(View.GONE);
                    }
                }
            });
        }

        TextView tvEnableNotif = findViewById(R.id.tvEnableNotif);
        if (tvEnableNotif != null) {
            tvEnableNotif.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            AbsherTravelActivity.this,
                            "تم الضغط على تفعيل الإشعارات",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        TextView btnCreateTrip = findViewById(R.id.btnCreateTrip);
        if (btnCreateTrip != null) {
            btnCreateTrip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            AbsherTravelActivity.this,
                            "إنشاء طلب سفر",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        LinearLayout navHome = findViewById(R.id.navHome);
        if (navHome != null) {
            navHome.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        LinearLayout navServices = findViewById(R.id.linear12);
        if (navServices != null) {
            navServices.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            AbsherTravelActivity.this,
                            "خدماتي",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        LinearLayout navFamily = findViewById(R.id.linear11);
        if (navFamily != null) {
            navFamily.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            AbsherTravelActivity.this,
                            "عائلتي",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        LinearLayout navLabor = findViewById(R.id.linear10);
        if (navLabor != null) {
            navLabor.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            AbsherTravelActivity.this,
                            "عمالتي",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        LinearLayout navOtherServices = findViewById(R.id.linear9);
        if (navOtherServices != null) {
            navOtherServices.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            AbsherTravelActivity.this,
                            "خدمات أخرى",
                            Toast.LENGTH_SHORT
                    ).show();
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
        protectViews(R.id.btnBack, R.id.navHome, R.id.linear12, R.id.linear11, R.id.linear10, R.id.linear9);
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
