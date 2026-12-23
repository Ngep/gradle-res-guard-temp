package com.mhd.absher;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class AccidentRegistrationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.accident_registration);

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        applyThemeSafely();

        ImageView btnClose = findViewById(R.id.btnCloseAccident);
        if (btnClose != null) {
            btnClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        Button btnRegister = findViewById(R.id.btnRegisterAccidentAction);
        if (btnRegister != null) {
            btnRegister.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(
                            AccidentRegistrationActivity.this,
                            SharedAesGcmHelper.decrypt("UGKfRI5xzw1mkyee:Oi5AjCfLSmfT49eo9MI4jcMIPsC+mj4z0Y3Nv3DjWiChdMfQ1HUfdYZ8IqFJjNp5uvvwpqNImD0nytPvLOThLD4zuQnH"),
                            Toast.LENGTH_SHORT
                    ).show();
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
        protectViews(R.id.btnCloseAccident, R.id.btnRegisterAccidentAction);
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
