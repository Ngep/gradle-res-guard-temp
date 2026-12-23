package com.mhd.absher;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class TrafficFinesActivity extends AppCompatActivity {

    private TextView tabUnpaid, tabPaid, tvMain, tvSub;
    private View indicatorUnpaid, indicatorPaid;
    private boolean currentUnpaidTab = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.traffic_fines);

        View back = findViewById(R.id.btnBackTraffic);
        if (back != null) {
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        tabUnpaid = findViewById(R.id.tvTabUnpaid);
        tabPaid = findViewById(R.id.tvTabPaid);
        indicatorUnpaid = findViewById(R.id.indicatorUnpaid);
        indicatorPaid = findViewById(R.id.indicatorPaid);
        tvMain = findViewById(R.id.tvEmptyMain);
        tvSub = findViewById(R.id.tvEmptySub);

        if (tabUnpaid != null) {
            tabUnpaid.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setTab(true);
                }
            });
        }

        if (tabPaid != null) {
            tabPaid.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setTab(false);
                }
            });
        }

        applyThemeSafely();
        setTab(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyThemeSafely();
        setTab(currentUnpaidTab);
    }

    private void applyThemeSafely() {
        protectViews(R.id.btnBackTraffic, R.id.indicatorUnpaid, R.id.indicatorPaid);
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

    private void setTab(boolean isUnpaidTab) {
        currentUnpaidTab = isUnpaidTab;

        if (indicatorUnpaid != null) {
            indicatorUnpaid.setVisibility(isUnpaidTab ? View.VISIBLE : View.INVISIBLE);
        }
        if (indicatorPaid != null) {
            indicatorPaid.setVisibility(isUnpaidTab ? View.INVISIBLE : View.VISIBLE);
        }

        boolean isDark = ThemeEngine.isDark(this);
        int activeColor = isDark ? Color.parseColor("#25B874") : Color.parseColor("#0E6B4E");
        int inactiveColor = isDark ? Color.parseColor("#9AA4AE") : Color.parseColor("#8A8A8A");

        if (tabUnpaid != null) {
            tabUnpaid.setTextColor(isUnpaidTab ? activeColor : inactiveColor);
        }
        if (tabPaid != null) {
            tabPaid.setTextColor(isUnpaidTab ? inactiveColor : activeColor);
        }
    }
}
