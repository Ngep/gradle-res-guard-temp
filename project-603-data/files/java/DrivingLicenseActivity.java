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

        String savedNameAr = readEncryptedPref(sp, "nameAr", SharedAesGcmHelper.decrypt("fKP3AIeiy5MSQlaS:Toaya5ADepybmuQ4JD6uGSnuGPg9ybBMfPJCjV/XMIeUG87QoG2e9Hjm1A=="));
        String savedIdNumber = readEncryptedPref(sp, "idNumber", SharedAesGcmHelper.decrypt("ngaIJhyQKDSCxqD+:MJbVD8YjRxWjAS2doE/g2zaMcZNNkPvlViCamhDyiz4R0xmS"));
        String savedBirthDate = readEncryptedPref(sp, "birthDate", SharedAesGcmHelper.decrypt("akxqL4tJOpOJjr27:ax/2FJmAAmpRZALZvYONw+Bgu4OU74W/K/eCyyxtEPSm7g=="));
        String savedNationality = readEncryptedPref(sp, "nationality", SharedAesGcmHelper.decrypt("3g+BBeH/r/IxpqDt:EaPT/e7KClbzBUx5VCsY6dFrgOYdDQbHzY8="));
        String savedLicenseType = readEncryptedPref(sp, "licenseType", SharedAesGcmHelper.decrypt("ShUplsuAqPE3ScvK:QqdDwcC8Eb1JLeC0WvtiKH0v0LcTFTPdt2A="));
        String savedIssueDate = readEncryptedPref(sp, "issueDate", SharedAesGcmHelper.decrypt("+vPzlkCXocZ+kkiw:hrM7vlAcdnSvEv5JY0GU4cEI/UKKUGLglPF/Bn8uP39okw=="));
        String savedExpiryDate = readEncryptedPref(sp, "expiryDate", SharedAesGcmHelper.decrypt("WvQfuVW27Y+TwDgl:7CCOSB1mSK7iLMYp0/S5ee9KeBN6LgIpOG2b6jlhneXeXQ=="));
        String savedLicenseExpiryDate = readEncryptedPref(sp, "licenseExpiryDate", "");
        String effectiveLicenseExpiryDate = !savedLicenseExpiryDate.trim().isEmpty()
                ? savedLicenseExpiryDate
                : savedExpiryDate;
        String savedLicenseStatus = readEncryptedPref(sp, "licenseStatus", SharedAesGcmHelper.decrypt("7HWIM66e+u2ZGa9b:t5QRJMKl6wJS6mK4T0QLu55Hb0XVzU20UBI="));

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
            dbRef = FirebaseDatabase.getInstance(SharedAesGcmHelper.decrypt("BxodXIo4dFxdpE2a:HM4Yetqy94G5Vn+2J1HPwZN3xDK1YS6LrKDtlc/vCsdexB8VuoYBE3UsrZgkSsKRSpPEKpTo4GiBm0G7ZnBFGyBD7TsS059UP7GZ6qt9V4hlaSg="))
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
        return text.replace("0", SharedAesGcmHelper.decrypt("Yfokh0wrTw1wyLex:S7h6Wq+/JbGMUILGTHCTenuv")).replace("1", SharedAesGcmHelper.decrypt("IvEc9+ThVUPNMjrx:GKN90aKiT1FCNQYcXNiBKCkD")).replace("2", SharedAesGcmHelper.decrypt("wRD+dx3zPIqg+a0S:Dshy/bdmczqZ5JZbTgiCv/Hn"))
                   .replace("3", SharedAesGcmHelper.decrypt("Nx38bG0mBnpLWPeW:oL615l06Bsv8AD8lAjkItT6d")).replace("4", SharedAesGcmHelper.decrypt("IoS/A1q0wurvZ6ys:Jl5oUA4sqod4DHlZEGb1x6Bz")).replace("5", SharedAesGcmHelper.decrypt("ki9LQE/Rl2QJ9K3m:i+txiAIEkQcvBQ8GAH8Xz77b"))
                   .replace("6", SharedAesGcmHelper.decrypt("RMB8O0iMHltqcWV1:4Ki4LgDy7avNxsnzhEFK7pI/")).replace("7", SharedAesGcmHelper.decrypt("kICASKjBiIUCrZyj:zU8rlSZBsy1rF9uyhOAtKw4R")).replace("8", SharedAesGcmHelper.decrypt("LzHxLsIQXAMnWtFz:ieMQ3m/aGavqoUbb1xvGtcJj"))
                   .replace("9", SharedAesGcmHelper.decrypt("5+39XyilvO97nnlb:n2XkAQGjFQT/IOd9JuZzZbjg"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbRef != null && licenseDataListener != null) {
            dbRef.removeEventListener(licenseDataListener);
        }
    }
}
