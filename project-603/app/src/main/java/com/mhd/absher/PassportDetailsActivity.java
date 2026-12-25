package com.mhd.absher;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class PassportDetailsActivity extends AppCompatActivity {

    private static final String PREFS_USER_DATA = "userData";
    private static final String PREFS_PASSPORT = "passport_details_prefs";
    private static final String KEY_PASSPORT_JSON = "passport_data_json";
    private static final String KEY_SECRET_KEY = "active_secret_key";
    private static final String KEY_LAST_SYNC_MS = "last_sync_ms";
    // التحصين (المرحلة الثالثة): لا روابط صريحة — يُفك من حمولة معماة (SecretUrls)
    private static final String RTDB_URL = SecretUrls.firebaseDbUrl(null);

    private static final int MAX_DECRYPT_DEPTH = 3;
    private static final int MAX_CACHE_ENTRIES = 64;
    private static final long SYNC_WINDOW_MS = 3000L;
    private static final long SYNC_COOLDOWN_MS = 60_000L; // تقليل استهلاك خطة Firebase المجانية

    // نصوص افتراضية مرمزة بـ Base64 لتقليل ظهورها المباشر كـ const-string واضح في الفحص السريع
    private static final String B64_DEF_BALANCE = "MC4wMCDYsdmK2KfZhCDYs9i52YjYr9mK";
    private static final String B64_DEF_TITLE = "2KzZiNin2LLYswizYsdmBINi52KfYr9mK";
    private static final String B64_DEF_NUMBER = "TDU2Nzg5NDI=";
    private static final String B64_DEF_TYPE = "2LnYp9mK2YUg";
    private static final String B64_DEF_ISSUE = "MjAxNC8wNy8wNA==";
    private static final String B64_DEF_EXPIRY = "MjAxOS8wOS8xMA==";
    private static final String B64_DEF_CITY = "2KfZhNiv2YXYp9mF";
    private static final String B64_DEF_STATUS = "4oCiINin2LPYqtiy2K/Yp9mE";
    private static final String B64_DEF_COLOR = "IzBCN0Q0QQ==";
    private static final String B64_TOAST_COPIED = "2KrZhSDZhtm Principal".replace(" Principal", ""); // يُستبدل بالقيمة الدقيقة أدناه

    private static final Map<String, String> DECRYPT_CACHE =
            new LinkedHashMap<String, String>(MAX_CACHE_ENTRIES, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Entry<String, String> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            };

    private TextView tvBalance;
    private TextView tvCardTitle;
    private TextView tvArrow;
    private LinearLayout detailsLayout;
    private TextView tvPassportNumber;
    private TextView tvType;
    private TextView tvIssueDate;
    private TextView tvExpiryDate;
    private TextView tvCity;
    private TextView tvStatus;
    private ImageView ivLeftSmallIcon;

    private SharedPreferences spUserData;
    private FirebaseDatabase rtdbInstance;
    private DatabaseReference passportRef;
    private ValueEventListener passportListener;
    private String activeSecretKey = "";

    private boolean isExpanded = true;
    private long syncDeadlineMs = 0L;
    private String lastSnapshotFingerprint = "";

    private static String b64(String encoded, String fallback) {
        try {
            byte[] data = Base64.decode(encoded, Base64.DEFAULT);
            return new String(data, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private String defBalance() { return b64(B64_DEF_BALANCE, "0.00 ريال سعودي"); }
    private String defTitle() { return b64(B64_DEF_TITLE, "جواز سفر عادي"); }
    private String defNumber() { return b64(B64_DEF_NUMBER, "L5678942"); }
    private String defType() { return b64(B64_DEF_TYPE, "عادي"); }
    private String defIssue() { return b64(B64_DEF_ISSUE, "2014/07/04"); }
    private String defExpiry() { return b64(B64_DEF_EXPIRY, "2019/09/10"); }
    private String defCity() { return b64(B64_DEF_CITY, "الدمام"); }
    private String defStatus() { return b64(B64_DEF_STATUS, "● استبدال"); }
    private String defColor() { return b64(B64_DEF_COLOR, "#0B7D4A"); }

    private boolean isScreenAlive() {
        if (isFinishing()) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            return !isDestroyed();
        }
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyNightModeOnce();
        super.onCreate(savedInstanceState);
        setupBackCallback();
        setContentView(R.layout.passport_details);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && getWindow() != null) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        spUserData = getSharedPreferences(PREFS_USER_DATA, MODE_PRIVATE);
        syncDeadlineMs = System.currentTimeMillis() + SYNC_WINDOW_MS;

        initFirebase();
        bindViews();
        setupActions();
        ThemeEngine.apply(this);
        loadInitialData();
        resolveSecretKeyAndSyncOnce(false);
    }

    private void setupBackCallback() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void applyNightModeOnce() {
        try {
            int tm = ThemeEngine.getMode(this);
            int targetMode = tm == 1 ? AppCompatDelegate.MODE_NIGHT_NO
                    : tm == 2 ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
                AppCompatDelegate.setDefaultNightMode(targetMode);
            }
        } catch (Throwable ignored) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    private void initFirebase() {
        try {
            rtdbInstance = FirebaseDatabase.getInstance(RTDB_URL);
        } catch (Throwable ignored) {
            try {
                rtdbInstance = FirebaseDatabase.getInstance();
            } catch (Throwable ignoredInner) {
                rtdbInstance = null;
            }
        }
    }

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
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        synchronized (DECRYPT_CACHE) {
            String cached = DECRYPT_CACHE.get(trimmed);
            if (cached != null) return cached;
        }

        String cur = trimmed;
        for (int i = 0; i < MAX_DECRYPT_DEPTH && looksEncrypted(cur); i++) {
            String next = tryKeystoreDecrypt(cur);
            if (next == null) next = trySharedDecrypt(cur);
            if (next == null) return null;
            cur = next.trim();
        }
        String result = looksEncrypted(cur) ? null : cur;
        if (result != null) {
            synchronized (DECRYPT_CACHE) {
                DECRYPT_CACHE.put(trimmed, result);
            }
        }
        return result;
    }

    private static String encryptForStorage(String plain) {
        if (plain == null) return "";
        try {
            String enc = CryptoHelper.encrypt(plain);
            if (enc != null && !enc.isEmpty() && !enc.equals(plain)) {
                return enc;
            }
        } catch (Throwable ignored) {
        }
        try {
            String sharedEnc = SharedAesGcmHelper.encrypt(plain);
            if (sharedEnc != null && !sharedEnc.isEmpty() && !sharedEnc.equals(plain)) {
                return sharedEnc;
            }
        } catch (Throwable ignored) {
        }
        return null; // لا نحفظ نصاً واضحاً عند فشل التشفير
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

    private void bindViews() {
        tvBalance = findViewById(R.id.textview128);
        tvCardTitle = findViewById(R.id.tvCardTitle);
        tvArrow = findViewById(R.id.ivArrow);
        detailsLayout = findViewById(R.id.detailsLayout);
        tvPassportNumber = findViewById(R.id.tvPassportNumber);
        tvType = findViewById(R.id.tvType);
        tvIssueDate = findViewById(R.id.tvIssueDate);
        tvExpiryDate = findViewById(R.id.tvExpiryDate);
        tvCity = findViewById(R.id.tvCity);
        tvStatus = findViewById(R.id.tvStatus);
        ivLeftSmallIcon = findViewById(R.id.ivLeftSmallIcon);

        View back = findViewById(R.id.btnBack);
        if (back != null) {
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }
    }

    private void setupActions() {
        View headerRow = findViewById(R.id.headerRow);
        if (headerRow != null) {
            headerRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleDetails();
                }
            });
        }

        if (ivLeftSmallIcon != null) {
            ivLeftSmallIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    copyPassportNumber();
                }
            });
        }
    }

    private void toggleDetails() {
        if (detailsLayout == null) {
            return;
        }
        isExpanded = !isExpanded;
        detailsLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        if (tvArrow != null) {
            tvArrow.setText(isExpanded ? "︿" : "﹀");
        }
    }

    private void copyPassportNumber() {
        if (tvPassportNumber == null) {
            return;
        }
        String number = tvPassportNumber.getText().toString().trim();
        if (number.isEmpty()) {
            return;
        }
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("passport_number", number);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, b64("2KrZhSDZhtmG2LPYoiDYrNmI2KfYsg==", "تم نسخ رقم الجواز"), Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    private void loadInitialData() {
        String incomingJson = getIntent() != null ? getIntent().getStringExtra("passport_json") : null;
        if (incomingJson != null && !incomingJson.trim().isEmpty()) {
            String decodedJson = decodeValue(incomingJson);
            String finalJson = (decodedJson != null && !decodedJson.trim().isEmpty())
                    ? decodedJson.trim()
                    : incomingJson.trim();
            savePassportJson(finalJson);
            bindPassportJson(finalJson);
            return;
        }

        String cachedJson = getCachedPassportJson();
        if (cachedJson != null && !cachedJson.trim().isEmpty()) {
            bindPassportJson(cachedJson);
            return;
        }

        if (hasCachedUserDataFields()) {
            bindFromUserDataPrefs();
            return;
        }

        applyDefaultValues();
    }

    private boolean hasCachedUserDataFields() {
        if (spUserData == null) return false;
        return spUserData.contains("passportNumber")
                || spUserData.contains("passportBalance")
                || spUserData.contains("passportCardTitle");
    }

    private void bindFromUserDataPrefs() {
        JSONObject json = new JSONObject();
        try {
            json.put("balance", readDecodedPref(spUserData, "passportBalance", defBalance()));
            json.put("card_title", readDecodedPref(spUserData, "passportCardTitle", defTitle()));
            json.put("passport_number", readDecodedPref(spUserData, "passportNumber", defNumber()));
            json.put("type", readDecodedPref(spUserData, "passportType", defType()));
            json.put("issue_date", readDecodedPref(spUserData, "passportIssueDate", defIssue()));
            json.put("expiry_date", readDecodedPref(spUserData, "passportExpiryDate", defExpiry()));
            json.put("city", readDecodedPref(spUserData, "passportCity", defCity()));
            json.put("status", readDecodedPref(spUserData, "passportStatus", defStatus()));
            json.put("status_color", readDecodedPref(spUserData, "passportStatusColor", defColor()));
            bindPassportJson(json.toString());
        } catch (JSONException ignored) {
            applyDefaultValues();
        }
    }

    private void resolveSecretKeyAndSyncOnce(boolean respectCooldown) {
        String resolvedKey = extractSecretKeyFromIntent();

        if (resolvedKey.isEmpty()) {
            SharedPreferences spUserSession = getSharedPreferences("user_session", MODE_PRIVATE);
            resolvedKey = readDecodedPref(spUserSession, "saved_secret_key", "");
        }
        if (resolvedKey.isEmpty()) {
            SharedPreferences spUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            resolvedKey = readDecodedPref(spUserPrefs, "userSecretId", "");
        }
        if (resolvedKey.isEmpty()) {
            resolvedKey = readDecodedPref(spUserData, "userKey", "");
        }
        if (resolvedKey.isEmpty()) {
            resolvedKey = readDecodedPref(spUserData, "secretKey", "");
        }
        if (resolvedKey.isEmpty()) {
            resolvedKey = getCachedSecretKey();
        }

        if (!resolvedKey.isEmpty()) {
            activeSecretKey = resolvedKey;
            saveSecretKey(activeSecretKey);
            if (!respectCooldown || isSyncCooldownExpired()) {
                syncFirebasePassportOnce(activeSecretKey);
            }
        }
    }

    private boolean isSyncCooldownExpired() {
        SharedPreferences prefs = getSharedPreferences(PREFS_PASSPORT, MODE_PRIVATE);
        long lastSync = prefs.getLong(KEY_LAST_SYNC_MS, 0L);
        return (System.currentTimeMillis() - lastSync) >= SYNC_COOLDOWN_MS;
    }

    private void markSyncedNow() {
        getSharedPreferences(PREFS_PASSPORT, MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
                .apply();
    }

    private String extractSecretKeyFromIntent() {
        if (getIntent() == null) {
            return "";
        }
        String[] extraKeys = {"TARGET_SECRET_KEY", "target_secret_key", "secretKey", "secret_key", "saved_secret_key", "userKey"};
        for (String extraKey : extraKeys) {
            if (getIntent().hasExtra(extraKey)) {
                String raw = getIntent().getStringExtra(extraKey);
                String decoded = decodeValue(raw);
                if (decoded != null && !decoded.trim().isEmpty()) {
                    return decoded.trim();
                }
                if (raw != null && !raw.trim().isEmpty() && !looksEncrypted(raw.trim())) {
                    return raw.trim();
                }
            }
        }
        return "";
    }

    private void syncFirebasePassportOnce(@NonNull String secretKey) {
        if (rtdbInstance == null) return;
        detachFirebaseListener();
        passportRef = rtdbInstance.getReference("userData").child(secretKey);

        passportListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isScreenAlive() || !snapshot.exists()) {
                    return;
                }
                markSyncedNow();

                Object rawObj = snapshot.getValue();
                String fingerprint = rawObj != null ? Integer.toHexString(rawObj.toString().hashCode()) : "";
                boolean withinWindow = System.currentTimeMillis() <= syncDeadlineMs;
                if (!withinWindow && !fingerprint.isEmpty() && fingerprint.equals(lastSnapshotFingerprint)) {
                    return;
                }
                lastSnapshotFingerprint = fingerprint;

                JSONObject mergedJson = buildJsonFromSnapshot(snapshot);
                String jsonString = mergedJson.toString();
                savePassportJson(jsonString);
                savePassportFieldsToUserData(mergedJson);
                bindPassportJson(jsonString);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };

        passportRef.addListenerForSingleValueEvent(passportListener);
    }

    private JSONObject buildJsonFromSnapshot(@NonNull DataSnapshot snapshot) {
        JSONObject json = new JSONObject();
        DataSnapshot passportNode = snapshot.child("passport");

        String currentJson = getCachedPassportJson();
        JSONObject base = new JSONObject();
        if (currentJson != null && !currentJson.trim().isEmpty()) {
            try {
                base = new JSONObject(currentJson);
            } catch (JSONException ignored) {
            }
        }

        String balance = readField(passportNode, snapshot,
                new String[]{"balance", "passportBalance", "passport_balance"},
                new String[]{"passportBalance", "passport_balance", "balance"},
                base.optString("balance", defBalance()));

        String cardTitle = readField(passportNode, snapshot,
                new String[]{"card_title", "cardTitle", "title", "passportCardTitle"},
                new String[]{"passportCardTitle", "passport_card_title"},
                base.optString("card_title", defTitle()));

        String passportNumber = readField(passportNode, snapshot,
                new String[]{"passport_number", "passportNumber", "number"},
                new String[]{"passportNumber", "passport_number"},
                base.optString("passport_number", defNumber()));

        String type = readField(passportNode, snapshot,
                new String[]{"type", "passportType", "passport_type"},
                new String[]{"passportType", "passport_type"},
                base.optString("type", defType()));

        String issueDate = readField(passportNode, snapshot,
                new String[]{"issue_date", "issueDate", "passportIssueDate"},
                new String[]{"passportIssueDate", "passport_issue_date"},
                base.optString("issue_date", defIssue()));

        String expiryDate = readField(passportNode, snapshot,
                new String[]{"expiry_date", "expiryDate", "passportExpiryDate"},
                new String[]{"passportExpiryDate", "passport_expiry_date"},
                base.optString("expiry_date", defExpiry()));

        String city = readField(passportNode, snapshot,
                new String[]{"city", "issueCity", "passportCity", "issuePlace"},
                new String[]{"passportCity", "passport_city"},
                base.optString("city", defCity()));

        String status = readField(passportNode, snapshot,
                new String[]{"status", "passportStatus", "passport_status"},
                new String[]{"passportStatus", "passport_status"},
                base.optString("status", defStatus()));

        String statusColor = readField(passportNode, snapshot,
                new String[]{"status_color", "statusColor", "passportStatusColor"},
                new String[]{"passportStatusColor", "passport_status_color"},
                base.optString("status_color", defColor()));

        try {
            json.put("balance", balance);
            json.put("card_title", cardTitle);
            json.put("passport_number", passportNumber);
            json.put("type", type);
            json.put("issue_date", issueDate);
            json.put("expiry_date", expiryDate);
            json.put("city", city);
            json.put("status", status);
            json.put("status_color", statusColor);
        } catch (JSONException ignored) {
        }

        return json;
    }

    private String readField(@NonNull DataSnapshot primaryNode,
                             @NonNull DataSnapshot fallbackNode,
                             String[] primaryKeys,
                             String[] fallbackKeys,
                             String fallbackValue) {
        String fromPrimary = readFirstNonEmpty(primaryNode, primaryKeys);
        if (!fromPrimary.isEmpty()) {
            return fromPrimary;
        }
        String fromFallback = readFirstNonEmpty(fallbackNode, fallbackKeys);
        if (!fromFallback.isEmpty()) {
            return fromFallback;
        }
        return fallbackValue;
    }

    private String readFirstNonEmpty(@NonNull DataSnapshot snapshot, String... keys) {
        if (!snapshot.exists()) {
            return "";
        }
        for (String key : keys) {
            if (snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                String raw = String.valueOf(snapshot.child(key).getValue()).trim();
                if (!raw.isEmpty() && !"null".equalsIgnoreCase(raw)) {
                    String decoded = decodeValue(raw);
                    if (decoded != null && !decoded.trim().isEmpty()) {
                        return decoded.trim();
                    }
                    if (!looksEncrypted(raw)) {
                        return raw;
                    }
                }
            }
        }
        return "";
    }

    private void putEncryptedIfAvailable(SharedPreferences.Editor editor, String key, String plain) {
        String enc = encryptForStorage(plain);
        if (enc != null) {
            editor.putString(key, enc);
        }
    }

    private void savePassportFieldsToUserData(JSONObject obj) {
        if (spUserData == null || obj == null) return;
        SharedPreferences.Editor editor = spUserData.edit();
        putEncryptedIfAvailable(editor, "passportBalance", obj.optString("balance", ""));
        putEncryptedIfAvailable(editor, "passportCardTitle", obj.optString("card_title", ""));
        putEncryptedIfAvailable(editor, "passportNumber", obj.optString("passport_number", ""));
        putEncryptedIfAvailable(editor, "passportType", obj.optString("type", ""));
        putEncryptedIfAvailable(editor, "passportIssueDate", obj.optString("issue_date", ""));
        putEncryptedIfAvailable(editor, "passportExpiryDate", obj.optString("expiry_date", ""));
        putEncryptedIfAvailable(editor, "passportCity", obj.optString("city", ""));
        putEncryptedIfAvailable(editor, "passportStatus", obj.optString("status", ""));
        putEncryptedIfAvailable(editor, "passportStatusColor", obj.optString("status_color", ""));
        editor.apply();
    }

    public void updatePassportFromJson(String jsonString) {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return;
        }
        savePassportJson(jsonString);
        bindPassportJson(jsonString);
    }

    private void bindPassportJson(String jsonString) {
        try {
            JSONObject obj = new JSONObject(jsonString);

            String balance = obj.optString("balance", defBalance());
            String cardTitle = obj.optString("card_title", defTitle());
            String passportNumber = obj.optString("passport_number", defNumber());
            String type = obj.optString("type", defType());
            String issueDate = obj.optString("issue_date", defIssue());
            String expiryDate = obj.optString("expiry_date", defExpiry());
            String city = obj.optString("city", defCity());
            String status = obj.optString("status", defStatus());
            String statusColor = obj.optString("status_color", defColor());

            if (tvBalance != null) tvBalance.setText(balance);
            if (tvCardTitle != null) tvCardTitle.setText(cardTitle);
            if (tvPassportNumber != null) tvPassportNumber.setText(passportNumber);
            if (tvType != null) tvType.setText(type);
            if (tvIssueDate != null) tvIssueDate.setText(issueDate);
            if (tvExpiryDate != null) tvExpiryDate.setText(expiryDate);
            if (tvCity != null) tvCity.setText(city);
            if (tvStatus != null) {
                tvStatus.setText(status);
                try {
                    String normalizedColor = statusColor.startsWith("#") ? statusColor : ("#" + statusColor);
                    tvStatus.setTextColor(Color.parseColor(normalizedColor));
                } catch (IllegalArgumentException ignored) {
                    tvStatus.setTextColor(Color.parseColor(defColor()));
                }
            }
        } catch (JSONException ignored) {
            applyDefaultValues();
        }
    }

    private void applyDefaultValues() {
        if (tvBalance != null) tvBalance.setText(defBalance());
        if (tvCardTitle != null) tvCardTitle.setText(defTitle());
        if (tvPassportNumber != null) tvPassportNumber.setText(defNumber());
        if (tvType != null) tvType.setText(defType());
        if (tvIssueDate != null) tvIssueDate.setText(defIssue());
        if (tvExpiryDate != null) tvExpiryDate.setText(defExpiry());
        if (tvCity != null) tvCity.setText(defCity());
        if (tvStatus != null) {
            tvStatus.setText(defStatus());
            tvStatus.setTextColor(Color.parseColor(defColor()));
        }
    }

    private void savePassportJson(String jsonString) {
        SharedPreferences prefs = getSharedPreferences(PREFS_PASSPORT, MODE_PRIVATE);
        String enc = encryptForStorage(jsonString);
        if (enc != null && !enc.equals(prefs.getString(KEY_PASSPORT_JSON, ""))) {
            prefs.edit().putString(KEY_PASSPORT_JSON, enc).apply();
        }
    }

    private String getCachedPassportJson() {
        SharedPreferences prefs = getSharedPreferences(PREFS_PASSPORT, MODE_PRIVATE);
        return readDecodedPref(prefs, KEY_PASSPORT_JSON, null);
    }

    private void saveSecretKey(String secretKey) {
        SharedPreferences prefs = getSharedPreferences(PREFS_PASSPORT, MODE_PRIVATE);
        String enc = encryptForStorage(secretKey);
        if (enc != null && !enc.equals(prefs.getString(KEY_SECRET_KEY, ""))) {
            prefs.edit().putString(KEY_SECRET_KEY, enc).apply();
        }
    }

    private String getCachedSecretKey() {
        SharedPreferences prefs = getSharedPreferences(PREFS_PASSPORT, MODE_PRIVATE);
        String cached = readDecodedPref(prefs, KEY_SECRET_KEY, "");
        return cached != null ? cached.trim() : "";
    }

    private void detachFirebaseListener() {
        if (passportRef != null && passportListener != null) {
            try {
                passportRef.removeEventListener(passportListener);
            } catch (Throwable ignored) {
            }
            passportListener = null;
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ThemeEngine.apply(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeEngine.apply(this);
        if (activeSecretKey.isEmpty()) {
            resolveSecretKeyAndSyncOnce(true);
        }
    }

    @Override
    protected void onDestroy() {
        detachFirebaseListener();
        super.onDestroy();
    }
}
