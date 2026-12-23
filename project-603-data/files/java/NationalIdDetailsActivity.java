package com.mhd.absher;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class NationalIdDetailsActivity extends AppCompatActivity {

    private static final int MAX_DECRYPT_DEPTH = 3;

    private DatabaseReference dbRef;
    private ValueEventListener userDataListener;

    private TextView tvIdNumber;
    private TextView tvIssueDate;
    private TextView tvIssuePlace;
    private TextView tvExpiryDate;
    private TextView tvIdVersion;
    private TextView tvTitle;     // عنوان الشاشة الأعلى
    private TextView tvCardTitle; // عنوان البطاقة الداخلي

    private static boolean isB64Char(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                || c == '+' || c == '/' || c == '=';
    }

    private static boolean looksEncrypted(String s) {
        if (s == null) return false;
        int n = s.length();
        if (n < 37) return false;
        int colon = s.indexOf(':');
        if (colon < 12 || colon > 24) return false;
        if (n - colon - 1 < 24) return false;
        for (int i = 0; i < n; i++) {
            if (i == colon) continue;
            if (!isB64Char(s.charAt(i))) return false;
        }
        return true;
    }

    private static String tryKeystoreDecrypt(String payload) {
        try {
            String r = CryptoHelper.decrypt(payload);
            if (r == null || r.equals(payload)) return null;
            return r;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String trySharedDecrypt(String payload) {
        try {
            String r = SharedAesGcmHelper.decrypt(payload);
            if (r == null || r.equals(payload)) return null;
            return r;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String decodeValue(String raw) {
        if (raw == null) return null;
        String cur = raw.trim();
        for (int i = 0; i < MAX_DECRYPT_DEPTH && looksEncrypted(cur); i++) {
            String next = tryKeystoreDecrypt(cur);
            if (next == null) next = trySharedDecrypt(cur);
            if (next == null) return null;
            cur = next.trim();
        }
        return looksEncrypted(cur) ? null : cur;
    }

    private static void putEncryptedPref(
            SharedPreferences.Editor editor, String key, String plain) {
        if (editor == null || key == null || plain == null) return;
        try {
            String encrypted = CryptoHelper.encrypt(plain);
            if (encrypted != null && !encrypted.isEmpty()
                    && !encrypted.equals(plain)) {
                editor.putString(key, encrypted);
            } else {
                android.util.Log.e("NationalIdDetailsActivity",
                        "Encryption failed; value not stored for key: " + key);
            }
        } catch (Throwable t) {
            android.util.Log.e("NationalIdDetailsActivity",
                    "Encryption failed; value not stored for key: " + key, t);
        }
    }

    private String readDecodedPref(SharedPreferences prefs, String key, String fallback) {
        if (prefs == null || key == null) return fallback;
        try {
            String raw = prefs.getString(key, null);
            if (raw == null) return fallback;
            String decoded = decodeValue(raw);
            return decoded != null ? decoded : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        setContentView(R.layout.national_id_details);

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        // =========================
        // 1. تهيئة العناصر النصية
        // =========================
        tvIdNumber = findViewById(R.id.tvIdNumber);
        tvIssueDate = findViewById(R.id.tvIssueDate);
        tvIssuePlace = findViewById(R.id.tvIssuePlace);
        tvExpiryDate = findViewById(R.id.tvExpiryDate);
        tvIdVersion = findViewById(R.id.tvIdVersion);
        tvTitle = findViewById(R.id.tvTitle);
        tvCardTitle = findViewById(R.id.tvCardTitle);

        // =========================
        // 2. زر العودة
        // =========================
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        // =========================
        // 3. تحميل البيانات ومزامنتها
        // =========================
        loadDataFromSharedPreferences();
        syncDataWithFirebase();
    }

    private void loadDataFromSharedPreferences() {
        SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);

        String savedIdNumber = readDecodedPref(sp, "idNumber", "1234567890");
        String savedIssueDate = readDecodedPref(sp, "issueDate", "2022/06/08");
        String savedIssuePlace = readDecodedPref(sp, "issuePlace", SharedAesGcmHelper.decrypt("U8PwyP9OT6DXSqg6:L7GLR8ahA3hG0/PbqTNkgK2ThdkLiTjWyqIqFWvYehV30qWGXuRr46QDHQ=="));
        String savedExpiryDate = readDecodedPref(sp, "expiryDate", "2027/06/08");
        String savedCopyNumber = readDecodedPref(sp, "copyNumber", "4");

        boolean showCitizenId = sp.getBoolean("showCitizenId", true);
        boolean showResidentId = sp.getBoolean("showResidentId", true);
        boolean showVisitorId = sp.getBoolean("showVisitorId", false);

        updateTitlesDynamically(showCitizenId, showResidentId, showVisitorId);

        if (tvIdNumber != null) tvIdNumber.setText(savedIdNumber);
        if (tvIssueDate != null) tvIssueDate.setText(savedIssueDate);
        if (tvIssuePlace != null) tvIssuePlace.setText(savedIssuePlace);
        if (tvExpiryDate != null) tvExpiryDate.setText(savedExpiryDate);
        if (tvIdVersion != null) tvIdVersion.setText(savedCopyNumber);
    }

    private void updateTitlesDynamically(boolean showCitizenId, boolean showResidentId, boolean showVisitorId) {
        String titleText = SharedAesGcmHelper.decrypt("TR+tqfvjmDE+0cd0:6PQ5g8qPQas9TuNZbGw8I2DHn6eKUy7M9+7mGTKeO3uTi5Xev+zP8Dz9ESrUSl7W");
        if (showCitizenId) {
            titleText = SharedAesGcmHelper.decrypt("3nPzG4lIv6/PnsLO:6LsCTkC8h1NKkzvmdIH53poCcFXq9xrfhIwEHHjto6FRaFzpuxLxigYvBBhPQ+wn7HMepskndfc7aQ==");
        } else if (showResidentId) {
            titleText = SharedAesGcmHelper.decrypt("ovpuX8AtITypP5JB:KWc2RNEj6cdHgW/xQewhxN5qO5ejhXjMFzbBhqppmcjZckwQoQVMaePWPYCa7uNO");
        } else if (showVisitorId) {
            titleText = SharedAesGcmHelper.decrypt("/58J6HZEi6Irwu40:8vUj7A0vFxr2OjUtg2E9za2KRLD9BKkEA+x3s6HjARBymUJ/95wIzUy6o8PSyuMw");
        }

        if (tvTitle != null) tvTitle.setText(titleText);
        if (tvCardTitle != null) tvCardTitle.setText(titleText);
    }

    private void syncDataWithFirebase() {
        SharedPreferences spUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
        SharedPreferences spUserSession = getSharedPreferences("user_session", MODE_PRIVATE);

        String secretKey = readDecodedPref(spUserPrefs, "userSecretId", "");
        if (secretKey.isEmpty()) secretKey = readDecodedPref(spUserSession, "saved_secret_key", "");
        if (secretKey.isEmpty()) secretKey = readDecodedPref(spUserData, "secretKey", "");
        if (secretKey.isEmpty()) secretKey = readDecodedPref(spUserData, "userKey", "");

        if (secretKey.isEmpty()) return;

        try {
            dbRef = FirebaseDatabase.getInstance(SharedAesGcmHelper.decrypt("Gl+3O+cybj787kmr:o9XDIRI+KLD9wpbUsuTA83LGVo2ZuG9lTTg/GrE4PViLUqIDJcMlzvHnXhrY7/sSly34nRkL1liRd5JKfA4toDVRMQmjFCqaq8qrE8z9f3/A/M0="))
                    .getReference("userData").child(secretKey);

            userDataListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sp.edit();

                        String idNumber = getSafeString(snapshot, "idNumber", "IdNumber");
                        if (idNumber != null) {
                            putEncryptedPref(editor, "idNumber", idNumber);
                            if (tvIdNumber != null) tvIdNumber.setText(idNumber);
                        }

                        String issueDate = getSafeString(snapshot, "issueDate", "IssueDate");
                        if (issueDate != null) {
                            putEncryptedPref(editor, "issueDate", issueDate);
                            if (tvIssueDate != null) tvIssueDate.setText(issueDate);
                        }

                        String issuePlace = getSafeString(snapshot, "issuePlace", "IssuePlace");
                        if (issuePlace != null) {
                            putEncryptedPref(editor, "issuePlace", issuePlace);
                            if (tvIssuePlace != null) tvIssuePlace.setText(issuePlace);
                        }

                        String expiryDate = getSafeString(snapshot, "expiryDate", "ExpiryDate");
                        if (expiryDate != null) {
                            putEncryptedPref(editor, "expiryDate", expiryDate);
                            if (tvExpiryDate != null) tvExpiryDate.setText(expiryDate);
                        }

                        String copyNumber = getSafeString(snapshot, "copyNumber", "CopyNumber");
                        if (copyNumber != null) {
                            putEncryptedPref(editor, "copyNumber", copyNumber);
                            if (tvIdVersion != null) tvIdVersion.setText(copyNumber);
                        }

                        boolean showCitizenId = parseBoolean(snapshot, "showCitizenId", true);
                        boolean showResidentId = parseBoolean(snapshot, "showResidentId", true);
                        boolean showVisitorId = parseBoolean(snapshot, "showVisitorId", false);

                        editor.putBoolean("showCitizenId", showCitizenId);
                        editor.putBoolean("showResidentId", showResidentId);
                        editor.putBoolean("showVisitorId", showVisitorId);

                        updateTitlesDynamically(showCitizenId, showResidentId, showVisitorId);

                        editor.apply();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            };
            dbRef.addValueEventListener(userDataListener);
        } catch (Exception ignored) {}
    }

    private boolean parseBoolean(DataSnapshot snapshot, String key, boolean defaultValue) {
        if (snapshot.hasChild(key)) {
            Object val = snapshot.child(key).getValue();
            if (val instanceof Boolean) return (Boolean) val;
            if (val != null) return "true".equalsIgnoreCase(String.valueOf(val));
        }
        return defaultValue;
    }

    private String getSafeString(DataSnapshot snapshot, String... keys) {
        for (String key : keys) {
            if (snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                String raw = String.valueOf(snapshot.child(key).getValue());
                String decoded = decodeValue(raw);
                if (decoded != null) {
                    return decoded;
                }
            }
        }
        return null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbRef != null && userDataListener != null) {
            dbRef.removeEventListener(userDataListener);
        }
    }
}
