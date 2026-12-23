package com.mhd.absher;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.widget.ImageViewCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PersonalInfoActivity extends AppCompatActivity {

    private static final String TAG = "PersonalInfoActivity";
    private static final int MAX_DECRYPT_DEPTH = 3;
    private static final int USER_IMAGE_MAX_SIDE_PX = 800;
    private static final int CRESCENT_TINT_DARK = Color.WHITE;
    private static final int CRESCENT_TINT_LIGHT = Color.parseColor("#4A4E54");

    private DatabaseReference dbRef;
    private ValueEventListener userDataListener;

    private LinearLayout linear92;
    private LinearLayout contentEmployerSection;
    private LinearLayout contentHealthSection;
    private LinearLayout contentHajjSection;

    private ImageView ivArrowPersonal;
    private ImageView ivArrowEmployer;
    private ImageView ivArrowHealth;
    private ImageView ivArrowHajj;

    private ImageView imageview88;
    private ImageView ivIconEmployerSection;
    private ImageView ivIconHealthSection;
    private ImageView ivIconHajjSection;

    private final ExecutorService userImageExecutor = Executors.newSingleThreadExecutor();
    private final LruCache<String, Bitmap> userImageMemoryCache = new LruCache<String, Bitmap>(
            Math.max(2 * 1024, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16))) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value == null ? 0 : value.getByteCount() / 1024;
        }
    };
    private CustomTarget<Bitmap> userImageGlideTarget = null;
    private volatile String activeUserImageUrl = "";
    private volatile String inFlightUserImageUrl = "";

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
                Log.e("PersonalInfoActivity",
                        "Encryption failed; value not stored for key: " + key);
            }
        } catch (Throwable t) {
            Log.e("PersonalInfoActivity",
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

    private void syncNightModeWithThemeEngine() {
        int tm = ThemeEngine.getMode(this);
        int desiredMode = tm == ThemeEngine.MODE_LIGHT ? AppCompatDelegate.MODE_NIGHT_NO
                : tm == ThemeEngine.MODE_DARK ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        if (AppCompatDelegate.getDefaultNightMode() != desiredMode) {
            AppCompatDelegate.setDefaultNightMode(desiredMode);
        }
    }

    private boolean isDarkThemeActive() {
        boolean isDark = false;
        try {
            isDark = ThemeEngine.isDark(this);
        } catch (Throwable ignored) {
        }
        if (!isDark) {
            try {
                int nightMask = getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;
                isDark = nightMask == Configuration.UI_MODE_NIGHT_YES;
            } catch (Throwable ignored) {
            }
        }
        return isDark;
    }

    private void applyCrescentThemeTint(ImageView crescentView) {
        if (crescentView == null || crescentView == imageview88) return;
        int tintColor = isDarkThemeActive() ? CRESCENT_TINT_DARK : CRESCENT_TINT_LIGHT;
        crescentView.setTag("keepColor");
        crescentView.clearColorFilter();
        ImageViewCompat.setImageTintList(crescentView, ColorStateList.valueOf(tintColor));
    }

    private void applyScreenTheme() {
        syncNightModeWithThemeEngine();
        ThemeEngine.apply(this);
        ensureSectionIconsIntact();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        syncNightModeWithThemeEngine();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.personal_info);

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        View btnBackPersonalInfo = findViewById(R.id.btnBackPersonalInfo);
        if (btnBackPersonalInfo == null) {
            int backBtnId = getResources().getIdentifier("btnBack", "id", getPackageName());
            if (backBtnId == 0) backBtnId = getResources().getIdentifier("ivBack", "id", getPackageName());
            if (backBtnId != 0) btnBackPersonalInfo = findViewById(backBtnId);
        }
        if (btnBackPersonalInfo != null) {
            btnBackPersonalInfo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        setupAccordionSections();
        applyScreenTheme();

        loadDataFromSharedPreferences();
        syncDataWithFirebase();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (ThemeEngine.getMode(this) == ThemeEngine.MODE_SYSTEM) {
            recreate();
        } else {
            applyScreenTheme();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyScreenTheme();
        loadDataFromSharedPreferences();
    }

    private int resolveDrawable(String name, int fallbackResId) {
        try {
            int id = getResources().getIdentifier(name, "drawable", getPackageName());
            return id != 0 ? id : fallbackResId;
        } catch (Exception e) {
            return fallbackResId;
        }
    }

    private ImageView findViewByNames(String... names) {
        for (String name : names) {
            int id = getResources().getIdentifier(name, "id", getPackageName());
            if (id != 0) {
                View v = findViewById(id);
                if (v instanceof ImageView) {
                    return (ImageView) v;
                }
            }
        }
        return null;
    }

    private ImageView findSecondaryImageInContainer(View container, ImageView excludeAvatar) {
        if (!(container instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) container;
        ImageView firstMatch = null;
        ImageView lastMatch = null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView && child != excludeAvatar) {
                if (firstMatch == null) firstMatch = (ImageView) child;
                lastMatch = (ImageView) child;
            } else if (child instanceof ViewGroup) {
                ImageView nested = findSecondaryImageInContainer(child, excludeAvatar);
                if (nested != null) {
                    if (firstMatch == null) firstMatch = nested;
                    lastMatch = nested;
                }
            }
        }
        return lastMatch != null ? lastMatch : firstMatch;
    }

    private ImageView findPrimaryIconInContainer(View container, ImageView excludeArrow) {
        if (!(container instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) container;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView && child != excludeArrow) {
                return (ImageView) child;
            } else if (child instanceof ViewGroup) {
                ImageView nested = findPrimaryIconInContainer(child, excludeArrow);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private void ensureSectionIconsIntact() {
        if (imageview88 == null) {
            imageview88 = findViewById(R.id.imageview88);
        }

        int downRes = resolveDrawable("ic_chevron_down", R.drawable.ic_chevron_down);
        int upRes = resolveDrawable("ic_chevron_up", R.drawable.ic_chevron_up);
        int employerIconRes = resolveDrawable("ic_section_employer", R.drawable.ic_section_employer);
        int healthIconRes = resolveDrawable("ic_section_health", R.drawable.ic_section_health);
        int hajjIconRes = resolveDrawable("ic_section_hajj", R.drawable.ic_section_hajj);

        if (ivArrowPersonal == null) {
            ivArrowPersonal = findViewByNames("ivArrowPersonal", "arrowPersonal", "iv_arrow_personal");
            if (ivArrowPersonal == null) {
                ivArrowPersonal = findSecondaryImageInContainer(findViewById(R.id.linear91), imageview88);
            }
        }
        if (ivArrowPersonal != null) {
            boolean open = linear92 != null && linear92.getVisibility() == View.VISIBLE;
            ivArrowPersonal.setImageResource(open ? upRes : downRes);
        }

        View headerEmployer = findViewById(R.id.headerEmployerSection);
        if (ivArrowEmployer == null) {
            ivArrowEmployer = findViewByNames("ivArrowEmployer", "arrowEmployer", "iv_arrow_employer");
            if (ivArrowEmployer == null) {
                ivArrowEmployer = findSecondaryImageInContainer(headerEmployer, imageview88);
            }
        }
        if (ivArrowEmployer != null) {
            boolean open = contentEmployerSection != null && contentEmployerSection.getVisibility() == View.VISIBLE;
            ivArrowEmployer.setImageResource(open ? upRes : downRes);
        }
        if (ivIconEmployerSection == null) {
            ivIconEmployerSection = findViewByNames("ivIconEmployerSection", "ivIconEmployer", "iconEmployer");
            if (ivIconEmployerSection == null) {
                ivIconEmployerSection = findPrimaryIconInContainer(headerEmployer, ivArrowEmployer);
            }
        }
        if (ivIconEmployerSection != null && ivIconEmployerSection != imageview88) {
            ivIconEmployerSection.setImageResource(employerIconRes);
        }

        View headerHealth = findViewById(R.id.headerHealthSection);
        if (ivArrowHealth == null) {
            ivArrowHealth = findViewByNames("ivArrowHealth", "arrowHealth", "iv_arrow_health");
            if (ivArrowHealth == null) {
                ivArrowHealth = findSecondaryImageInContainer(headerHealth, imageview88);
            }
        }
        if (ivArrowHealth != null) {
            boolean open = contentHealthSection != null && contentHealthSection.getVisibility() == View.VISIBLE;
            ivArrowHealth.setImageResource(open ? upRes : downRes);
        }
        if (ivIconHealthSection == null) {
            ivIconHealthSection = findViewByNames("ivIconHealthSection", "ivIconHealth", "iconHealth");
            if (ivIconHealthSection == null) {
                ivIconHealthSection = findPrimaryIconInContainer(headerHealth, ivArrowHealth);
            }
        }
        if (ivIconHealthSection != null && ivIconHealthSection != imageview88) {
            ivIconHealthSection.setImageResource(healthIconRes);
            applyCrescentThemeTint(ivIconHealthSection);
        }

        View headerHajj = findViewById(R.id.headerHajjSection);
        if (ivArrowHajj == null) {
            ivArrowHajj = findViewByNames("ivArrowHajj", "arrowHajj", "iv_arrow_hajj");
            if (ivArrowHajj == null) {
                ivArrowHajj = findSecondaryImageInContainer(headerHajj, imageview88);
            }
        }
        if (ivArrowHajj != null) {
            boolean open = contentHajjSection != null && contentHajjSection.getVisibility() == View.VISIBLE;
            ivArrowHajj.setImageResource(open ? upRes : downRes);
        }
        if (ivIconHajjSection == null) {
            ivIconHajjSection = findViewByNames("ivIconHajjSection", "ivIconHajj", "iconHajj");
            if (ivIconHajjSection == null) {
                ivIconHajjSection = findPrimaryIconInContainer(headerHajj, ivArrowHajj);
            }
        }
        if (ivIconHajjSection != null && ivIconHajjSection != imageview88) {
            ivIconHajjSection.setImageResource(hajjIconRes);
        }
    }

    private void setupAccordionSections() {
        linear92 = findViewById(R.id.linear92);
        contentEmployerSection = findViewById(R.id.contentEmployerSection);
        contentHealthSection = findViewById(R.id.contentHealthSection);
        contentHajjSection = findViewById(R.id.contentHajjSection);

        View headerPersonal = findViewById(R.id.linear91);
        if (headerPersonal != null) {
            headerPersonal.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleSection(linear92, ivArrowPersonal);
                }
            });
        }

        View headerEmployer = findViewById(R.id.headerEmployerSection);
        if (headerEmployer != null) {
            headerEmployer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleSection(contentEmployerSection, ivArrowEmployer);
                }
            });
        }

        View headerHealth = findViewById(R.id.headerHealthSection);
        if (headerHealth != null) {
            headerHealth.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleSection(contentHealthSection, ivArrowHealth);
                }
            });
        }

        View headerHajj = findViewById(R.id.headerHajjSection);
        if (headerHajj != null) {
            headerHajj.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleSection(contentHajjSection, ivArrowHajj);
                }
            });
        }
    }

    private void toggleSection(final LinearLayout targetLayout, final ImageView arrowView) {
        if (targetLayout == null) return;

        ensureSectionIconsIntact();
        final boolean willExpand = targetLayout.getVisibility() != View.VISIBLE;
        final int upRes = resolveDrawable("ic_chevron_up", R.drawable.ic_chevron_up);
        final int downRes = resolveDrawable("ic_chevron_down", R.drawable.ic_chevron_down);

        if (willExpand) {
            targetLayout.setAlpha(0f);
            targetLayout.setTranslationY(-10f);
            targetLayout.setVisibility(View.VISIBLE);
            targetLayout.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(200)
                    .start();

            if (arrowView != null) {
                arrowView.setImageResource(upRes);
            }
        } else {
            targetLayout.animate()
                    .alpha(0f)
                    .translationY(-10f)
                    .setDuration(160)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            targetLayout.setVisibility(View.GONE);
                        }
                    })
                    .start();

            if (arrowView != null) {
                arrowView.setImageResource(downRes);
            }
        }
    }

    private void loadDataFromSharedPreferences() {
        SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);

        String savedUserImage = getSpStringMultipleKeys(sp, "userImage", "user_image", "profileImage", "image", "photo", "userPhoto");
        if (!savedUserImage.isEmpty()) {
            updateUserImageUI(savedUserImage);
        }

        String rawIntentName = getIntent().getStringExtra("USER_NAME");
        String decodedIntentName = decodeValue(rawIntentName);
        String nameFallback = (decodedIntentName != null && !decodedIntentName.trim().isEmpty())
                ? decodedIntentName
                : SharedAesGcmHelper.decrypt("p0KDDyqwloiWBaks:LOhlWD3JscPidGVsTuTpUB4hSGghrieXWTlgHV0ypfffNrtbD+DW+sse1Q==");

        String savedNameAr = readDecodedPref(sp, "nameAr", nameFallback);
        String savedNameEn = readDecodedPref(sp, "nameEn", "");
        String savedIdNumber = readDecodedPref(sp, "idNumber", "");
        String savedBirthDate = readDecodedPref(sp, "birthDate", "");
        String savedNationality = readDecodedPref(sp, "nationality", SharedAesGcmHelper.decrypt("kM6yQYFT0tTamSie:+tMpjNquQtjYz+10t86TUHPnXa0UdrMDV5O/ZO0xpi/meymyMjd8SjM="));
        String savedProfession = readDecodedPref(sp, "profession", SharedAesGcmHelper.decrypt("Z88rpCMd6vXNSnSM:ZDX2hVcalnd7lUe5YT3z4NvI2aMr9bIq"));
        String savedExpiryDate = readDecodedPref(sp, "expiryDate", "");
        String savedIssueDate = readDecodedPref(sp, "issueDate", "");
        String savedReligion = readDecodedPref(sp, "religion", "");
        String savedBirthPlace = readDecodedPref(sp, "birthPlace", SharedAesGcmHelper.decrypt("dOD0NPCeEZoykJeH:G4WfjPU3YVuzjdW7i4bRFXz4ychTjT64hCE="));
        String savedBloodType = readDecodedPref(sp, "bloodType", "-");

        String savedInsuranceIssueDate = getSpStringMultipleKeys(
                sp, "insuranceIssueDate", "InsuranceIssueDate", "insurance_issue_date", "healthIssueDate");
        if (savedInsuranceIssueDate.isEmpty()) {
            savedInsuranceIssueDate = savedIssueDate;
        }

        String savedInsuranceExpiryDate = getSpStringMultipleKeys(
                sp, "insuranceExpiryDate", "InsuranceExpiryDate", "insurance_expiry_date", "healthExpiryDate");
        if (savedInsuranceExpiryDate.isEmpty()) {
            savedInsuranceExpiryDate = savedExpiryDate;
        }

        String savedInsuranceBloodType = getSpStringMultipleKeys(
                sp, "insuranceBloodType", "InsuranceBloodType", "insurance_blood_type", "bloodType");
        if (savedInsuranceBloodType.isEmpty()) {
            savedInsuranceBloodType = savedBloodType;
        }

        String savedMaritalStatus = readDecodedPref(sp, "maritalStatus", "");
        String savedEducationLevel = readDecodedPref(sp, "educationLevel", "");
        String savedBiometricStatus = readDecodedPref(sp, "biometricStatus", "");
        String savedTravelStatus = readDecodedPref(sp, "travelStatus", "");

        String savedEmployerName = getSpStringMultipleKeys(sp, "employerName", "employer_name");
        String savedEmployerId = getSpStringMultipleKeys(sp, "employerId", "employer_id");
        String savedHajjStatus = getSpStringMultipleKeys(sp, "hajjInfo", "hajjStatus", "hajj_status");

        setTextIfNotNull(R.id.tvName, savedNameAr);
        setTextIfNotNull(R.id.tvBirthPlace, savedBirthPlace);
        setTextIfNotNull(R.id.textview278, savedNationality);
        setTextIfNotNull(R.id.tvDob, savedBirthDate);
        setTextIfNotNull(R.id.textview27, savedProfession);
        setTextIfNotNull(R.id.textview29, savedProfession);
        setTextIfNotNull(R.id.tvBloodType, savedBloodType);

        if (!savedMaritalStatus.trim().isEmpty()) setTextIfNotNull(R.id.textview23, savedMaritalStatus);
        if (!savedEducationLevel.trim().isEmpty()) setTextIfNotNull(R.id.textview25, savedEducationLevel);
        if (!savedBiometricStatus.trim().isEmpty()) setTextIfNotNull(R.id.textview31, savedBiometricStatus);
        if (!savedTravelStatus.trim().isEmpty()) setTextIfNotNull(R.id.textview33, savedTravelStatus);

        if (!savedEmployerName.trim().isEmpty()) setTextIfNotNull(R.id.tvEmployerName, savedEmployerName);
        if (!savedEmployerId.trim().isEmpty()) setTextIfNotNull(R.id.tvEmployerId, toArabicNumbers(savedEmployerId));

        if (!savedInsuranceIssueDate.trim().isEmpty()) setTextIfNotNull(R.id.tvInsuranceIssueDate, savedInsuranceIssueDate);
        if (!savedInsuranceExpiryDate.trim().isEmpty()) setTextIfNotNull(R.id.tvInsuranceExpiryDate, savedInsuranceExpiryDate);
        if (!savedInsuranceBloodType.trim().isEmpty()) setTextIfNotNull(R.id.tvInsuranceBloodType, savedInsuranceBloodType);

        if (!savedHajjStatus.trim().isEmpty()) setTextIfNotNull(R.id.tvHajjStatus, savedHajjStatus);

        setTextIfNotNull("tvNameAr", savedNameAr);
        setTextIfNotNull("tvUserName", savedNameAr);
        setTextIfNotNull("tvNameEn", savedNameEn);

        setTextIfNotNull("tvIdNumber", toArabicNumbers(savedIdNumber));
        setTextIfNotNull("tvUserId", toArabicNumbers(savedIdNumber));
        setTextIfNotNull("tvNationalId", toArabicNumbers(savedIdNumber));

        setTextIfNotNull("tvBirthDate", toArabicNumbers(savedBirthDate));
        setTextIfNotNull("tvNationality", savedNationality);
        setTextIfNotNull("tvProfession", savedProfession);
        setTextIfNotNull("tvExpiryDate", toArabicNumbers(savedExpiryDate));
        setTextIfNotNull("tvIssueDate", toArabicNumbers(savedIssueDate));
        setTextIfNotNull("tvReligion", savedReligion);
        setTextIfNotNull("tvBirthPlace", savedBirthPlace);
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
            dbRef = FirebaseDatabase.getInstance(SharedAesGcmHelper.decrypt("yMqTzHSE1MEX5bwy:KU8V8VnXbzqS8ZPMMG+yFqQ6w4zq/QZb0kaEu/uf9prPIliR3Y1tVYgezUQcHqve4DQDMPsZz7zCzcNbmMSAVY5D9a4Qsy7PWdx8vqcugrJ8Xr0="))
                    .getReference("userData").child(secretKey);

            userDataListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        SharedPreferences sp = getSharedPreferences("userData", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sp.edit();

                        String userImage = getSafeString(snapshot,
                                "userImage", "UserImage", "user_image",
                                "profileImage", "profile_image",
                                "image", "Image", "photo", "Photo",
                                "userPhoto", "user_photo", "avatar", "personalImage");

                        if (userImage != null && !userImage.trim().isEmpty()) {
                            putEncryptedPref(editor, "userImage", userImage);
                            updateUserImageUI(userImage);
                        }

                        updateFieldAndUI(snapshot, editor, "nameAr", "NameAr", R.id.tvName, false);
                        updateFieldAndUI(snapshot, editor, "birthPlace", "BirthPlace", R.id.tvBirthPlace, false);
                        updateFieldAndUI(snapshot, editor, "nationality", "Nationality", R.id.textview278, false);
                        updateFieldAndUI(snapshot, editor, "birthDate", "BirthDate", R.id.tvDob, false);
                        updateFieldAndUI(snapshot, editor, "profession", "Profession", R.id.textview27, false);
                        updateFieldAndUI(snapshot, editor, "profession", "Profession", R.id.textview29, false);
                        updateFieldAndUI(snapshot, editor, "bloodType", "BloodType", R.id.tvBloodType, false);

                        updateFieldAndUI(snapshot, editor, "maritalStatus", "MaritalStatus", R.id.textview23, false);
                        updateFieldAndUI(snapshot, editor, "educationLevel", "EducationLevel", R.id.textview25, false);
                        updateFieldAndUI(snapshot, editor, "biometricStatus", "BiometricStatus", R.id.textview31, false);
                        updateFieldAndUI(snapshot, editor, "travelStatus", "TravelStatus", R.id.textview33, false);

                        String empName = getSafeString(snapshot, "employerName", "EmployerName", "employer_name");
                        if (empName != null) {
                            putEncryptedPref(editor, "employerName", empName);
                            setTextIfNotNull(R.id.tvEmployerName, empName);
                        }
                        String empId = getSafeString(snapshot, "employerId", "EmployerId", "employer_id");
                        if (empId != null) {
                            putEncryptedPref(editor, "employerId", empId);
                            setTextIfNotNull(R.id.tvEmployerId, toArabicNumbers(empId));
                        }

                        String insIssueDate = getSafeString(snapshot,
                                "insuranceIssueDate", "InsuranceIssueDate", "insurance_issue_date", "healthIssueDate");
                        if (insIssueDate == null) {
                            insIssueDate = getSafeString(snapshot, "issueDate", "IssueDate", "issue_date");
                        }
                        if (insIssueDate != null) {
                            putEncryptedPref(editor, "insuranceIssueDate", insIssueDate);
                            setTextIfNotNull(R.id.tvInsuranceIssueDate, insIssueDate);
                        }

                        String insExpiryDate = getSafeString(snapshot,
                                "insuranceExpiryDate", "InsuranceExpiryDate", "insurance_expiry_date", "healthExpiryDate");
                        if (insExpiryDate == null) {
                            insExpiryDate = getSafeString(snapshot, "expiryDate", "ExpiryDate", "expiry_date");
                        }
                        if (insExpiryDate != null) {
                            putEncryptedPref(editor, "insuranceExpiryDate", insExpiryDate);
                            setTextIfNotNull(R.id.tvInsuranceExpiryDate, insExpiryDate);
                        }

                        String insBloodType = getSafeString(snapshot,
                                "insuranceBloodType", "InsuranceBloodType", "insurance_blood_type");
                        if (insBloodType == null) {
                            insBloodType = getSafeString(snapshot, "bloodType", "BloodType", "blood_type");
                        }
                        if (insBloodType != null) {
                            putEncryptedPref(editor, "insuranceBloodType", insBloodType);
                            setTextIfNotNull(R.id.tvInsuranceBloodType, insBloodType);
                        }

                        String issueDateVal = getSafeString(snapshot, "issueDate", "IssueDate", "issue_date");
                        if (issueDateVal != null) {
                            putEncryptedPref(editor, "issueDate", issueDateVal);
                        }
                        String expiryDateVal = getSafeString(snapshot, "expiryDate", "ExpiryDate", "expiry_date");
                        if (expiryDateVal != null) {
                            putEncryptedPref(editor, "expiryDate", expiryDateVal);
                        }

                        String hajjVal = getSafeString(snapshot, "hajjInfo", "hajjStatus", "HajjStatus", "hajj_status");
                        if (hajjVal != null) {
                            putEncryptedPref(editor, "hajjInfo", hajjVal);
                            setTextIfNotNull(R.id.tvHajjStatus, hajjVal);
                        }

                        updateFieldAndUI(snapshot, editor, "nameAr", "NameAr", "tvNameAr", false);
                        updateFieldAndUI(snapshot, editor, "nameAr", "NameAr", "tvUserName", false);
                        updateFieldAndUI(snapshot, editor, "nameEn", "NameEn", "tvNameEn", false);

                        updateFieldAndUI(snapshot, editor, "idNumber", "IdNumber", "tvIdNumber", true);
                        updateFieldAndUI(snapshot, editor, "idNumber", "IdNumber", "tvUserId", true);
                        updateFieldAndUI(snapshot, editor, "idNumber", "IdNumber", "tvNationalId", true);

                        updateFieldAndUI(snapshot, editor, "birthDate", "BirthDate", "tvBirthDate", true);
                        updateFieldAndUI(snapshot, editor, "nationality", "Nationality", "tvNationality", false);
                        updateFieldAndUI(snapshot, editor, "profession", "Profession", "tvProfession", false);
                        updateFieldAndUI(snapshot, editor, "expiryDate", "ExpiryDate", "tvExpiryDate", true);
                        updateFieldAndUI(snapshot, editor, "issueDate", "IssueDate", "tvIssueDate", true);
                        updateFieldAndUI(snapshot, editor, "religion", "Religion", "tvReligion", false);
                        updateFieldAndUI(snapshot, editor, "birthPlace", "BirthPlace", "tvBirthPlace", false);

                        editor.apply();
                        applyScreenTheme();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            };
            dbRef.addValueEventListener(userDataListener);
        } catch (Exception ignored) {}
    }

    private String normalizeImageUrl(String rawUrl) {
        String decoded = decodeValue(rawUrl);
        if (decoded == null) return "";
        String trimmed = decoded.trim();
        if (trimmed.isEmpty()) return "";

        Matcher fileMatcher = Pattern.compile("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)").matcher(trimmed);
        if (fileMatcher.find()) {
            return SharedAesGcmHelper.decrypt("4e2oSFBHKU0659nh:a0dDg5sgoKpN/O6Md++u9gNVrxakbLZz4gmJBqYIC0dDI5D2ibBfKKTFX31RFTMjlggx6A==") + fileMatcher.group(1);
        }

        Matcher queryMatcher = Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)").matcher(trimmed);
        if (trimmed.contains("drive.google.com") && queryMatcher.find()) {
            return SharedAesGcmHelper.decrypt("+Us4m7dUbjqJSrWL:AHH2Tdt5KZi/UDC7asaas/PbulOz9re6gSPgZxAKSVDiG+Zr6w2cCe7anNtAOT3R4h5oeQ==") + queryMatcher.group(1);
        }

        return trimmed;
    }

    private void updateUserImageUI(final String imageSource) {
        String decodedSource = decodeValue(imageSource);
        if (decodedSource == null || decodedSource.trim().isEmpty()) return;

        final String source = decodedSource.trim();
        String lower = source.toLowerCase(Locale.ROOT);

        if (lower.startsWith(SharedAesGcmHelper.decrypt("UAfMv+f2237pwkga:AHTI0795uuwzsyKJfyd4niWDKjjuuEA="))
                || lower.startsWith(SharedAesGcmHelper.decrypt("NYaLlTzMswM+fvUb:g0PBtdyyF0oa4d2A5eJ7LJnbunsrUFb8"))) {
            loadUserImageFromUrl(normalizeImageUrl(source));
            return;
        }

        clearUserImageGlideTarget();
        activeUserImageUrl = "";
        inFlightUserImageUrl = "";

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    String cleanBase64 = source;
                    if (cleanBase64.contains(",")) {
                        cleanBase64 = cleanBase64.substring(cleanBase64.indexOf(",") + 1);
                    }
                    byte[] decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);

                    if (bitmap == null || isFinishing() || isDestroyed()) return;

                    applyUserBitmapToView(bitmap);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void applyUserBitmapToView(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return;
        if (imageview88 == null) {
            imageview88 = findViewById(R.id.imageview88);
        }
        if (imageview88 != null) {
            imageview88.setImageBitmap(bitmap);
        }
        ensureSectionIconsIntact();
    }

    private void clearUserImageGlideTarget() {
        if (userImageGlideTarget != null) {
            try {
                Glide.with(getApplicationContext()).clear(userImageGlideTarget);
            } catch (Exception ignored) {}
            userImageGlideTarget = null;
        }
    }

    private void saveBitmapToDiskCacheAsync(final String url, final Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || userImageExecutor.isShutdown()) return;
        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                FileOutputStream out = null;
                try {
                    File cacheFile = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".img");
                    out = new FileOutputStream(cacheFile);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
                    out.flush();
                } catch (Exception ignored) {
                } finally {
                    try {
                        if (out != null) out.close();
                    } catch (Exception ignored) {}
                }
            }
        });
    }

    private void loadUserImageFromUrl(final String url) {
        if (url == null || url.isEmpty() || isFinishing() || isDestroyed()) return;

        Bitmap cached = userImageMemoryCache.get(url);
        if (cached != null && !cached.isRecycled()) {
            activeUserImageUrl = url;
            applyUserBitmapToView(cached);
            return;
        }

        if (url.equals(inFlightUserImageUrl)) return;
        activeUserImageUrl = url;
        inFlightUserImageUrl = url;

        final File cacheFile = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".img");
        if (cacheFile.exists() && cacheFile.length() > 0 && !userImageExecutor.isShutdown()) {
            userImageExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    Bitmap diskBmp = decodeScaledBitmap(cacheFile.getAbsolutePath());
                    if (diskBmp != null && !diskBmp.isRecycled()) {
                        userImageMemoryCache.put(url, diskBmp);
                        final Bitmap finalDiskBmp = diskBmp;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (isFinishing() || isDestroyed()) return;
                                if (url.equals(activeUserImageUrl)) {
                                    applyUserBitmapToView(finalDiskBmp);
                                }
                            }
                        });
                    }
                }
            });
        }

        clearUserImageGlideTarget();
        userImageGlideTarget = new CustomTarget<Bitmap>(300, 400) {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                if (url.equals(inFlightUserImageUrl)) {
                    inFlightUserImageUrl = "";
                }
                if (isFinishing() || isDestroyed() || resource.isRecycled()) return;

                Bitmap safeCopy = null;
                try {
                    safeCopy = resource.copy(Bitmap.Config.ARGB_8888, false);
                } catch (Exception ignored) {}
                if (safeCopy == null) safeCopy = resource;

                userImageMemoryCache.put(url, safeCopy);
                saveBitmapToDiskCacheAsync(url, safeCopy);

                if (url.equals(activeUserImageUrl)) {
                    applyUserBitmapToView(safeCopy);
                }
            }

            @Override
            public void onLoadFailed(@Nullable Drawable errorDrawable) {
                Log.e(TAG, "Glide load failed for: " + url + ", fallback HTTP cache");
                if (url.equals(inFlightUserImageUrl)) {
                    inFlightUserImageUrl = "";
                }
                loadUserImageFromHttpFallback(url);
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        };

        try {
            Glide.with(getApplicationContext())
                    .asBitmap()
                    .load(url)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(userImageGlideTarget);
        } catch (Exception e) {
            Log.e(TAG, "Glide start error: " + e.getMessage());
            if (url.equals(inFlightUserImageUrl)) {
                inFlightUserImageUrl = "";
            }
            loadUserImageFromHttpFallback(url);
        }
    }

    private void loadUserImageFromHttpFallback(final String url) {
        if (url == null || url.isEmpty() || userImageExecutor.isShutdown()) return;
        inFlightUserImageUrl = url;

        userImageExecutor.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = null;
                try {
                    File cacheFile = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".img");

                    if (cacheFile.exists() && cacheFile.length() > 0) {
                        bitmap = decodeScaledBitmap(cacheFile.getAbsolutePath());
                    }

                    if (bitmap == null) {
                        File tmp = new File(getCacheDir(), "uimg_" + Integer.toHexString(url.hashCode()) + ".tmp");
                        HttpURLConnection conn = null;
                        InputStream in = null;
                        FileOutputStream out = null;
                        try {
                            conn = (HttpURLConnection) new URL(url).openConnection();
                            conn.setConnectTimeout(10000);
                            conn.setReadTimeout(15000);
                            conn.setInstanceFollowRedirects(true);
                            conn.connect();

                            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                                in = conn.getInputStream();
                                out = new FileOutputStream(tmp);
                                byte[] buffer = new byte[8192];
                                int len;
                                while ((len = in.read(buffer)) != -1) {
                                    out.write(buffer, 0, len);
                                }
                                out.flush();
                                out.close();
                                out = null;

                                bitmap = decodeScaledBitmap(tmp.getAbsolutePath());
                                if (bitmap != null) {
                                    if (cacheFile.exists()) cacheFile.delete();
                                    tmp.renameTo(cacheFile);
                                } else {
                                    tmp.delete();
                                }
                            }
                        } finally {
                            try { if (in != null) in.close(); } catch (Exception ignored) {}
                            try { if (out != null) out.close(); } catch (Exception ignored) {}
                            if (conn != null) conn.disconnect();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (url.equals(inFlightUserImageUrl)) {
                        inFlightUserImageUrl = "";
                    }
                }

                if (bitmap == null) {
                    return;
                }

                userImageMemoryCache.put(url, bitmap);
                final Bitmap finalBitmap = bitmap;

                if (isFinishing() || isDestroyed()) return;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) return;
                        if (url.equals(activeUserImageUrl)) {
                            applyUserBitmapToView(finalBitmap);
                        }
                    }
                });
            }
        });
    }

    private Bitmap decodeScaledBitmap(String path) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            int sample = 1;
            int maxSide = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxSide / sample > USER_IMAGE_MAX_SIDE_PX) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getSpStringMultipleKeys(SharedPreferences sp, String... keys) {
        for (String key : keys) {
            String val = readDecodedPref(sp, key, "");
            if (val != null && !val.trim().isEmpty()) {
                return val;
            }
        }
        return "";
    }

    private void updateFieldAndUI(DataSnapshot snapshot, SharedPreferences.Editor editor, String key1, String key2, int viewId, boolean convertToArabic) {
        String value = getSafeString(snapshot, key1, key2);
        if (value != null) {
            putEncryptedPref(editor, key1, value);
            setTextIfNotNull(viewId, convertToArabic ? toArabicNumbers(value) : value);
        }
    }

    private void updateFieldAndUI(DataSnapshot snapshot, SharedPreferences.Editor editor, String key1, String key2, String idName, boolean convertToArabic) {
        String value = getSafeString(snapshot, key1, key2);
        if (value != null) {
            putEncryptedPref(editor, key1, value);
            setTextIfNotNull(idName, convertToArabic ? toArabicNumbers(value) : value);
        }
    }

    private String toArabicNumbers(String text) {
        String decoded = decodeValue(text);
        if (decoded == null) return "";
        return decoded.replace("0", SharedAesGcmHelper.decrypt("80qmMHqF8UjQVVj1:q3VcvzKdKwzCM9cHtdiKvn7C")).replace("1", SharedAesGcmHelper.decrypt("/QsfE95Lj42VumTL:b74wIu1iw4sRhqPCgs80UMuY")).replace("2", SharedAesGcmHelper.decrypt("2EPw/YUnWuac1WCC:SiB8t80+59WQ61OxOb8KXJeq"))
                .replace("3", SharedAesGcmHelper.decrypt("O+LOTqwwPSb/0W1P:lHx/jK/Som3BED/VqtBvII/E")).replace("4", SharedAesGcmHelper.decrypt("+a4Mgk1/Gql4MnUi:DMpTh2H95nsAjZ5hRxkXzUyv")).replace("5", SharedAesGcmHelper.decrypt("+V80asVbnSWiTpzB:znnPkeEKb75azdccNC6eRiuw"))
                .replace("6", SharedAesGcmHelper.decrypt("XuRbk9NxBjDwMjuW:BEYfiFfDjMDZYJR252sS9LUj")).replace("7", SharedAesGcmHelper.decrypt("clNKXtMYCXb76GQ5:9D7FrQo4sE+ytrGVE3JQETRr")).replace("8", SharedAesGcmHelper.decrypt("rs4OWtt057PJP0vA:PIs6w3cPQFJ0tn2Q/D7sAtgw"))
                .replace("9", SharedAesGcmHelper.decrypt("iNGPBQKjwuMafuLi:6bP/Z1TwAIaIkx1+4qs2lx53"));
    }

    private void setTextIfNotNull(int id, String text) {
        TextView tv = findViewById(id);
        if (tv != null && text != null) {
            tv.setText(text);
        }
    }

    private void setTextIfNotNull(String idName, String text) {
        if (idName == null || text == null) return;
        int resId = getResources().getIdentifier(idName, "id", getPackageName());
        if (resId != 0) {
            TextView tv = findViewById(resId);
            if (tv != null) {
                tv.setText(text);
            }
        }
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
        clearUserImageGlideTarget();
        userImageExecutor.shutdownNow();
    }
}
