package com.mhd.absher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DrivingLicenseActivity extends AppCompatActivity {

    private DatabaseReference dbRef;
    private ValueEventListener licenseDataListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int themeMode = ThemeEngine.getMode(this);
        AppCompatDelegate.setDefaultNightMode(
                themeMode == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO :
                themeMode == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES :
                                                     AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.driving_license);

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        applyThemeSafely();

        bindLicenseFromPreferences();
        syncLicenseDataWithFirebase();

        ImageView btnBackDrivingLicense = findViewById(R.id.btnBackDrivingLicense);
        if (btnBackDrivingLicense != null) {
            btnBackDrivingLicense.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        LinearLayout btnHomeNav = findViewById(R.id.linear38);
        if (btnHomeNav != null) {
            btnHomeNav.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DrivingLicenseActivity.this, ActivityHomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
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
        protectViews(
                R.id.btnBackDrivingLicense,
                R.id.linear38,
                R.id.tvLicenseType,
                R.id.tvLicenseIssueDate,
                R.id.tvLicenseExpiryDate,
                R.id.tvLicenseStatus,
                R.id.tvLicenseName,
                R.id.tvLicenseNationality,
                R.id.tvLicenseId,
                R.id.tvLicenseDob,
                R.id.textview21
        );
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

    private String readEncryptedPref(SharedPreferences sp, String key, String fallback) {
        if (sp == null || key == null) return fallback;
        String raw = sp.getString(key, null);
        if (raw == null) return fallback;
        try {
            // التحصين: مسار هجرة صريح — قيمة قديمة بنص واضح تُعاد كما هي،
            // وقيمة مشفرة يفشل فكها تُرجع البديل (لا يُعرض نص مشفر للمستخدم)
            String decrypted = CryptoHelper.decryptOrLegacy(raw);
            return decrypted != null ? decrypted : fallback;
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
                android.util.Log.e("DrivingLicenseActivity",
                        "Encryption failed; value not stored for key: " + key);
            }
        } catch (Throwable t) {
            android.util.Log.e("DrivingLicenseActivity",
                    "Encryption failed; value not stored for key: " + key, t);
        }
    }

    private void persistSnapshotField(SharedPreferences.Editor editor, DataSnapshot snapshot,
                                      String prefKey, String... firebaseKeys) {
        String value = getSafeString(snapshot, firebaseKeys);
        if (value != null) {
            writeEncryptedPref(editor, prefKey, value);
        }
    }

    private void bindLicenseFromPreferences() {
        SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);

        String savedNameAr = readEncryptedPref(sp, "nameAr", "---");
        String savedIdNumber = readEncryptedPref(sp, "idNumber", SharedAesGcmHelper.decrypt("١٢٣٤٥٦٧٨٩٠"));
        String savedBirthDate = readEncryptedPref(sp, "birthDate", SharedAesGcmHelper.decrypt("١٩٩٣/١٢/١٤"));
        String savedNationality = readEncryptedPref(sp, "nationality", SharedAesGcmHelper.decrypt("اليمن"));
        String savedLicenseType = readEncryptedPref(sp, "licenseType", SharedAesGcmHelper.decrypt("خصوصي"));
        String savedIssueDate = readEncryptedPref(sp, "issueDate", SharedAesGcmHelper.decrypt("١٤٤٠/٠١/٠١"));
        String savedExpiryDate = readEncryptedPref(sp, "expiryDate", SharedAesGcmHelper.decrypt("١٤٥٠/٠١/٠١"));
        String savedLicenseExpiryDate = readEncryptedPref(sp, "licenseExpiryDate", "");
        String effectiveLicenseExpiryDate = !savedLicenseExpiryDate.trim().isEmpty()
                ? savedLicenseExpiryDate
                : savedExpiryDate;
        String savedLicenseStatus = readEncryptedPref(sp, "licenseStatus", SharedAesGcmHelper.decrypt("سارية"));

        applyLicenseFieldsToUI(
                savedLicenseType,
                savedIssueDate,
                effectiveLicenseExpiryDate,
                savedLicenseStatus,
                savedNameAr,
                savedNationality,
                savedIdNumber,
                savedBirthDate
        );
    }

    private void syncLicenseDataWithFirebase() {
        SharedPreferences spUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
        SharedPreferences spUserSession = getSharedPreferences("user_session", MODE_PRIVATE);

        String secretKey = readEncryptedPref(spUserPrefs, "userSecretId", "");
        if (secretKey.isEmpty()) secretKey = readEncryptedPref(spUserSession, "saved_secret_key", "");
        if (secretKey.isEmpty()) secretKey = readEncryptedPref(spUserData, "secretKey", "");
        if (secretKey.isEmpty()) secretKey = readEncryptedPref(spUserData, "userKey", "");

        if (secretKey.isEmpty()) return;

        try {
            dbRef = FirebaseDatabase.getInstance(SharedAesGcmHelper.decrypt("https://absher-b01bb-default-rtdb.europe-west1.firebasedatabase.app"))
                    .getReference("userData").child(secretKey);

            licenseDataListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists()) return;

                    SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sp.edit();

                    persistSnapshotField(editor, snapshot, "nameAr", "nameAr", "NameAr");
                    persistSnapshotField(editor, snapshot, "idNumber", "idNumber", "IdNumber");
                    persistSnapshotField(editor, snapshot, "birthDate", "birthDate", "BirthDate");
                    persistSnapshotField(editor, snapshot, "nationality", "nationality", "Nationality");
                    persistSnapshotField(editor, snapshot, "licenseType", "licenseType", "LicenseType");
                    persistSnapshotField(editor, snapshot, "issueDate", "issueDate", "IssueDate");
                    persistSnapshotField(editor, snapshot, "expiryDate", "expiryDate", "ExpiryDate");
                    persistSnapshotField(editor, snapshot, "licenseExpiryDate",
                            "licenseExpiryDate", "LicenseExpiryDate", "license_expiry_date");
                    persistSnapshotField(editor, snapshot, "licenseStatus", "licenseStatus", "LicenseStatus");

                    editor.apply();
                    bindLicenseFromPreferences();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            };
            dbRef.addValueEventListener(licenseDataListener);
        } catch (Exception ignored) {
        }
    }

    private void applyLicenseFieldsToUI(
            String licenseType,
            String issueDate,
            String licenseExpiryDate,
            String licenseStatus,
            String nameAr,
            String nationality,
            String idNumber,
            String birthDate
    ) {
        TextView tvLicenseType = findViewById(R.id.tvLicenseType);
        TextView tvLicenseIssueDate = findViewById(R.id.tvLicenseIssueDate);
        TextView tvLicenseExpiryDate = findViewById(R.id.tvLicenseExpiryDate);
        TextView tvLicenseStatus = findViewById(R.id.tvLicenseStatus);
        TextView tvLicenseName = findViewById(R.id.tvLicenseName);
        TextView tvLicenseNationality = findViewById(R.id.tvLicenseNationality);
        TextView tvLicenseId = findViewById(R.id.tvLicenseId);
        TextView tvLicenseDob = findViewById(R.id.tvLicenseDob);
        TextView tvCardTopTitle = findViewById(R.id.textview21);

        if (tvLicenseType != null) tvLicenseType.setText(licenseType);
        if (tvCardTopTitle != null) tvCardTopTitle.setText(licenseType);
        if (tvLicenseIssueDate != null) tvLicenseIssueDate.setText(toArabicNumbers(issueDate));
        if (tvLicenseExpiryDate != null) tvLicenseExpiryDate.setText(toArabicNumbers(licenseExpiryDate));
        if (tvLicenseStatus != null) tvLicenseStatus.setText(licenseStatus);
        if (tvLicenseName != null) tvLicenseName.setText(nameAr);
        if (tvLicenseNationality != null) tvLicenseNationality.setText(nationality);
        if (tvLicenseId != null) tvLicenseId.setText(toArabicNumbers(idNumber));
        if (tvLicenseDob != null) tvLicenseDob.setText(toArabicNumbers(birthDate));
    }

    private String getSafeString(DataSnapshot snapshot, String... keys) {
        for (String key : keys) {
            if (snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                return String.valueOf(snapshot.child(key).getValue());
            }
        }
        return null;
    }

    private String toArabicNumbers(String text) {
        if (text == null) return "";
        return text.replace("0", SharedAesGcmHelper.decrypt("٠")).replace("1", SharedAesGcmHelper.decrypt("١")).replace("2", SharedAesGcmHelper.decrypt("٢"))
                   .replace("3", SharedAesGcmHelper.decrypt("٣")).replace("4", SharedAesGcmHelper.decrypt("٤")).replace("5", SharedAesGcmHelper.decrypt("٥"))
                   .replace("6", SharedAesGcmHelper.decrypt("٦")).replace("7", SharedAesGcmHelper.decrypt("٧")).replace("8", SharedAesGcmHelper.decrypt("٨"))
                   .replace("9", SharedAesGcmHelper.decrypt("٩"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbRef != null && licenseDataListener != null) {
            dbRef.removeEventListener(licenseDataListener);
        }
    }
}
