package com.mhd.absher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class BlockedActivity extends AppCompatActivity {

    private String whatsappNumber = "714691031";
    private DatabaseReference dbRef;
    private ValueEventListener banListener;
    private boolean navigatedAway = false;
    private static final String SUPPORT_PHONE_CACHE_PREFIX = "cachedSupportPhone_";
    private static final String ALI_PHONE = "714691031";
    private static final String MOHAMMAD_PHONE = "778227617";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);

        int layoutId = getResources().getIdentifier("blocked", "layout", getPackageName());
        if (layoutId == 0) layoutId = getResources().getIdentifier("activity_blocked", "layout", getPackageName());
        if (layoutId != 0) setContentView(layoutId);

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        applyThemeSafely();
        loadCachedSupportPhone();
        setupClickListeners();
        setupExitButton();
        checkFirebaseBanAndSupportPhone();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFinishing() && !isDestroyed()) {
            applyThemeSafely();
            updatePhoneNumberOnUI(whatsappNumber);
        }
    }

    private void applyThemeSafely() {
        protectViews("tvPhoneNumber", "textview16", "linear_whatsapp_btn", "linear_exit_btn");
        ThemeEngine.apply(this);
    }

    private void protectViews(String... viewNames) {
        for (String name : viewNames) {
            int resId = getResources().getIdentifier(name, "id", getPackageName());
            if (resId != 0) {
                View v = findViewById(resId);
                if (v != null && v.getTag() == null) {
                    v.setTag("keepColor");
                }
            }
        }
    }

    private String readEncryptedPref(SharedPreferences sp, String key, String fallback) {
        if (sp == null || key == null) return fallback;
        String raw = sp.getString(key, null);
        if (raw == null) return fallback;
        try {
            String decrypted = CryptoHelper.decrypt(raw);
            return decrypted != null ? decrypted : raw;
        } catch (Throwable ignored) {
            return raw;
        }
    }

    private void writeEncryptedPref(SharedPreferences.Editor editor, String key, String value) {
        if (editor == null || key == null || value == null) return;
        try {
            String encrypted = CryptoHelper.encrypt(value);
            if (encrypted != null && !encrypted.isEmpty()
                    && !encrypted.equals(value)) {
                editor.putString(key, encrypted);
            } else {
                android.util.Log.e("BlockedActivity",
                        "Encryption failed; value not stored for key: " + key);
            }
        } catch (Throwable t) {
            android.util.Log.e("BlockedActivity",
                    "Encryption failed; value not stored for key: " + key, t);
        }
    }

    private void loadCachedSupportPhone() {
        try {
            SharedPreferences sp = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            String savedSecretId = readEncryptedPref(sp, "userSecretId", "");
            if (savedSecretId.isEmpty()) return;

            String cached = readEncryptedPref(sp, SUPPORT_PHONE_CACHE_PREFIX + savedSecretId, "");
            if (cached != null && !cached.trim().isEmpty()) {
                whatsappNumber = cached.trim();
            }
        } catch (Exception ignored) {
        }
    }

    private void saveCachedSupportPhone(String secretId, String phone) {
        try {
            if (secretId == null || secretId.isEmpty() || phone == null || phone.trim().isEmpty()) return;
            SharedPreferences.Editor editor = getSharedPreferences("USER_PREFS", MODE_PRIVATE).edit();
            writeEncryptedPref(editor, SUPPORT_PHONE_CACHE_PREFIX + secretId, phone.trim());
            editor.apply();
        } catch (Exception ignored) {
        }
    }

    private void checkFirebaseBanAndSupportPhone() {
        SharedPreferences sp = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        final String savedSecretId = readEncryptedPref(sp, "userSecretId", "");

        if (!savedSecretId.isEmpty()) {
            dbRef = FirebaseDatabase.getInstance(SharedAesGcmHelper.decrypt("Wg48pbOZ8UOCpxG3:2kLFOa50WJkyaFSK6v8oPEp4HPSYI4uU2M86bbxH3kfkfvq3oU6h28hG8gGplQL3CYp5De82r8or+q1Xn9oX1lfz5G0sObUbH9gaAZ894zqG+JE="))
                    .getReference("userData").child(savedSecretId);

            banListener = dbRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        Boolean isBanned = snapshot.child("isBanned").getValue(Boolean.class);

                        if (isBanned == null || !isBanned) {
                            getSharedPreferences("userData", MODE_PRIVATE).edit().putBoolean("isBanned", false).apply();
                            if (navigatedAway) return;
                            navigatedAway = true;
                            Intent intent = new Intent(BlockedActivity.this, GuestServicesActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                            return;
                        }

                        getSharedPreferences("userData", MODE_PRIVATE).edit().putBoolean("isBanned", true).apply();

                        if (snapshot.hasChild("supportPhone")) {
                            String fetchedPhone = String.valueOf(snapshot.child("supportPhone").getValue());
                            if (fetchedPhone != null && !fetchedPhone.isEmpty() && !"null".equals(fetchedPhone)) {
                                whatsappNumber = fetchedPhone;
                                saveCachedSupportPhone(savedSecretId, fetchedPhone);
                                updatePhoneNumberOnUI(whatsappNumber);
                            }
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
    }

    private void updatePhoneNumberOnUI(String phone) {
        String[] possibleIds = {"tvPhoneNumber", "textview16"};
        for (String idName : possibleIds) {
            int resId = getResources().getIdentifier(idName, "id", getPackageName());
            if (resId != 0) {
                View view = findViewById(resId);
                if (view instanceof TextView) {
                    ((TextView) view).setText(phone);
                }
            }
        }
    }

    private void setupClickListeners() {
        View.OnClickListener whatsappClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openWhatsAppChat(whatsappNumber);
            }
        };

        String[] possibleIds = {"btnContactWhatsapp", "btnWhatsApp", "btn_whatsapp", "button1", "button2", "tvPhoneNumber", "textview16", "linear1", "linear2", "linear_whatsapp_btn", "linear_phone"};
        for (String idName : possibleIds) {
            int resId = getResources().getIdentifier(idName, "id", getPackageName());
            if (resId != 0) {
                View view = findViewById(resId);
                if (view != null) {
                    if ((idName.equals("tvPhoneNumber") || idName.equals("textview16")) && view instanceof TextView) {
                        ((TextView) view).setTextIsSelectable(false);
                        ((TextView) view).setText(whatsappNumber);
                    }
                    view.setOnClickListener(whatsappClickListener);
                }
            }
        }
        View rootView = findViewById(android.R.id.content);
        if (rootView != null) attachClickListenerToButtons(rootView, whatsappClickListener);
    }

    private void setupExitButton() {
        String[] exitIds = {"linear_exit_btn", "btnExit", "btn_exit"};
        for (String idName : exitIds) {
            int resId = getResources().getIdentifier(idName, "id", getPackageName());
            if (resId != 0) {
                View view = findViewById(resId);
                if (view != null) {
                    view.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            finishAffinity();
                        }
                    });
                }
            }
        }
    }

    private void attachClickListenerToButtons(View view, View.OnClickListener listener) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) attachClickListenerToButtons(group.getChildAt(i), listener);
        } else if (view != null && view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && (text.toString().contains(SharedAesGcmHelper.decrypt("xCWRjzzoK6f5y2Qa:H0hQIWAfo8yxoGHQPISyQCauvVJOmN2NzJFfAw==")) || text.toString().contains(SharedAesGcmHelper.decrypt("rgS5srvYoFqhxNei:Q5ir4Vyxz8OBpm/oTmHGdWN5PnScuuYDFABfAM6Y")) || text.toString().contains(ALI_PHONE) || text.toString().contains(MOHAMMAD_PHONE))) {
                view.setOnClickListener(listener);
            }
        }
    }

    private void openWhatsAppChat(String phone) {
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        if (!cleanPhone.startsWith("967") && !cleanPhone.startsWith("966")) cleanPhone = "967" + (cleanPhone.startsWith("0") ? cleanPhone.substring(1) : cleanPhone);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SharedAesGcmHelper.decrypt("hDa23Y5S82Uu00VQ:E8cWnYfWD6aT4IbhSD6qnzMpII16ugbfzvyB9YPCEAzn+jFySVb0OEt+KVKlukMi5VogVw==") + cleanPhone + "&text=" + Uri.encode(SharedAesGcmHelper.decrypt("bJhsB1lW51rosxTO:gYglkV5UaadiLAk3kXBJmKi75BhQ/Y+IRnoKf3PjIPmNDpoSbZlkdNx3H3jDirmlYERAU5VCG2c4PIyKtndEin0=")))));
        } catch (Exception e1) {
            Toast.makeText(this, SharedAesGcmHelper.decrypt("5rf41cQja1oqp/Mj:sP2tapJKPbDf4bipfR5TMQW6oOvia79rsVKmALMD7CHyD5X1Pr3MQZLL1EE9"), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbRef != null && banListener != null) {
            dbRef.removeEventListener(banListener);
        }
    }
}
