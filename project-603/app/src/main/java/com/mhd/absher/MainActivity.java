package com.mhd.absher;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.Intent;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.bumptech.glide.*;
import com.bumptech.glide.gifdecoder.*;
import com.getkeepsafe.relinker.*;
import com.google.firebase.FirebaseApp;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.*;
import org.json.*;
import pl.droidsonroids.gif.*;

public class MainActivity extends AppCompatActivity {
	
	private Timer _timer = new Timer();
	
	private MainBinding binding;
	
	private Intent in = new Intent();
	private TimerTask t;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = MainBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		// شاشة حساسة (إدخال كلمة المرور): منع لقطات الشاشة
		try {
			getWindow().setFlags(
			android.view.WindowManager.LayoutParams.FLAG_SECURE,
			android.view.WindowManager.LayoutParams.FLAG_SECURE);
		} catch (Throwable ignored) {}
		initialize(_savedInstanceState);
		FirebaseApp.initializeApp(this);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
	}
	
	private void initializeLogic() {
		if (!getIntent().hasExtra("coming_from_guest")) {
			Intent intentStart = new Intent(this, SplashActivity.class);
			intentStart.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
			startActivity(intentStart);
			finish();
			return;
		}
		
		if (SessionKeepAliveHelper.redirectToHomeIfKeepAlive(this)) {
			return;
		}
		
		final android.widget.EditText userEdit = (android.widget.EditText) findViewById(R.id.etUsername);
		final android.widget.EditText passEdit = (android.widget.EditText) findViewById(R.id.etPassword);
		final android.widget.Button loginButton = (android.widget.Button) findViewById(R.id.btnLogin);
		final android.widget.TextView errorText = (android.widget.TextView) findViewById(R.id.tvError);
		final android.widget.CheckBox cbRemember = (android.widget.CheckBox) findViewById(R.id.cbRememberMe);
		final android.widget.ImageView btnBack = (android.widget.ImageView) findViewById(R.id.btnBack);
		final android.widget.ImageView logo1 = (android.widget.ImageView) findViewById(R.id.imageview22);
		final android.widget.ImageView logo2 = (android.widget.ImageView) findViewById(R.id.imageview23);
		final android.widget.LinearLayout boxUser = (android.widget.LinearLayout) findViewById(R.id.boxUsername);
		final android.widget.LinearLayout boxPass = (android.widget.LinearLayout) findViewById(R.id.boxPassword);
		final android.view.View scrollContainer = findViewById(R.id.vscroll2);
		final android.view.View mainLinear = findViewById(R.id.linear47);
		final android.widget.TextView tvTitle = (android.widget.TextView) findViewById(R.id.textview28);
		final android.widget.TextView tvUserLabel = (android.widget.TextView) findViewById(R.id.textview29);
		final android.widget.TextView tvPassLabel = (android.widget.TextView) findViewById(R.id.textview30);
		final android.widget.TextView tvRememberLabel = (android.widget.TextView) findViewById(R.id.textview31);
		final android.widget.TextView tvLockHint = (android.widget.TextView) findViewById(R.id.textview32);
		final android.widget.ImageView ivInfoIcon = (android.widget.ImageView) findViewById(R.id.imageview24);
		final android.widget.TextView tvForgotPass = (android.widget.TextView) findViewById(R.id.tvForgotPassword);
		
		final android.view.View resolvedOverlay = findViewById(R.id.layoutLoadingOverlay);
		final android.view.View resolvedGifView = (resolvedOverlay != null)
		? resolvedOverlay.findViewById(R.id.gifLoadingAnimation)
		: findViewById(R.id.gifLoadingAnimation);
		
		boolean isDarkMode = false;
		try {
			isDarkMode = ThemeEngine.isDark(this);
		} catch (Throwable ignored) {}
		if (!isDarkMode) {
			try {
				int nightMask = getResources().getConfiguration().uiMode
				& android.content.res.Configuration.UI_MODE_NIGHT_MASK;
				isDarkMode = (nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES);
			} catch (Throwable ignored) {}
		}
		final boolean isDarkTheme = isDarkMode;
		
		final int screenBgColor = isDarkTheme ? android.graphics.Color.parseColor("#0F1112") : 0xFFFFFFFF;
		final int boxFillColor = isDarkTheme ? android.graphics.Color.parseColor("#1A1D1F") : 0xFFFFFFFF;
		final int boxStrokeColor = isDarkTheme ? 0xFF16A36E : 0xFF0B7A53;
		final int primaryTextColor = isDarkTheme ? 0xFFF3F4F6 : 0xFF222222;
		final int inputTextColor = isDarkTheme ? 0xFFFFFFFF : 0xFF000000;
		final int labelTextColor = isDarkTheme ? 0xFF9CA3AF : 0xFF888888;
		final int rememberTextColor = isDarkTheme ? 0xFFD1D5DB : 0xFF999999;
		final int hintHintColor = isDarkTheme ? 0xFF9CA3AF : 0xFFA0A0A0;
		final int editHintColor = isDarkTheme ? 0xFF6B7280 : 0xFFCCCCCC;
		final int forgotPassColor = isDarkTheme ? 0xFF34D399 : 0xFF0B7A53;
		final int cursorColor = isDarkTheme ? 0xFF34D399 : 0xFF0B5D3B;
		final int btnFillColor = isDarkTheme ? 0xFF108A5E : 0xFF0B7A53;
		
		if (scrollContainer != null) {
			scrollContainer.setBackgroundColor(screenBgColor);
		}
		if (mainLinear != null) {
			mainLinear.setBackgroundColor(screenBgColor);
		}
		if (tvTitle != null) {
			tvTitle.setTextColor(primaryTextColor);
		}
		if (tvUserLabel != null) {
			tvUserLabel.setTextColor(labelTextColor);
		}
		if (tvPassLabel != null) {
			tvPassLabel.setTextColor(labelTextColor);
		}
		if (tvRememberLabel != null) {
			tvRememberLabel.setTextColor(rememberTextColor);
		}
		if (tvLockHint != null) {
			tvLockHint.setTextColor(hintHintColor);
		}
		if (ivInfoIcon != null && isDarkTheme) {
			ivInfoIcon.setColorFilter(0xFF9CA3AF, android.graphics.PorterDuff.Mode.SRC_IN);
		}
		if (cbRemember != null && android.os.Build.VERSION.SDK_INT >= 21) {
			cbRemember.setButtonTintList(android.content.res.ColorStateList.valueOf(
			isDarkTheme ? 0xFF34D399 : 0xFFCCCCCC));
		}
		if (tvForgotPass != null) {
			tvForgotPass.setTextColor(forgotPassColor);
		}
		
		final android.content.SharedPreferences spUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
		final android.content.SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
		final android.content.SharedPreferences spUserSession = getSharedPreferences("user_session", MODE_PRIVATE);
		
		final String[] secretKeyRef = new String[] { CryptoHelper.decryptOrLegacy(spUserPrefs.getString("userSecretId", "")) };
		if (secretKeyRef[0] == null || secretKeyRef[0].isEmpty()) secretKeyRef[0] = CryptoHelper.decryptOrLegacy(spUserSession.getString("saved_secret_key", ""));
		if (secretKeyRef[0] == null || secretKeyRef[0].isEmpty()) secretKeyRef[0] = CryptoHelper.decryptOrLegacy(spUserData.getString("secretKey", ""));
		if (secretKeyRef[0] == null || secretKeyRef[0].isEmpty()) secretKeyRef[0] = CryptoHelper.decryptOrLegacy(spUserData.getString("userKey", ""));
		
		String savedId = CryptoHelper.decryptOrLegacy(spUserData.getString("idNumber", ""));
		if (savedId == null || savedId.isEmpty()) savedId = CryptoHelper.decryptOrLegacy(spUserPrefs.getString("saved_id_number", ""));
		if (savedId == null || savedId.isEmpty()) savedId = CryptoHelper.decryptOrLegacy(spUserSession.getString("saved_id_number", ""));
		
		final String[] activeId = new String[]{savedId != null ? savedId : ""};
		
		if (secretKeyRef[0] != null && !secretKeyRef[0].isEmpty()) {
			try {
				com.google.firebase.database.DatabaseReference dbRefLogin =
				com.google.firebase.database.FirebaseDatabase.getInstance("https://absher-b01bb-default-rtdb.europe-west1.firebasedatabase.app")
				.getReference("userData").child(secretKeyRef[0]);
				
				dbRefLogin.addValueEventListener(new com.google.firebase.database.ValueEventListener() {
					@Override
					public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
						try {
							if (snapshot.exists() && snapshot.hasChild("idNumber")) {
								Object val = snapshot.child("idNumber").getValue();
								if (val != null) {
									String rawId = String.valueOf(val);
									String liveId = CryptoHelper.decryptOrLegacy(rawId);
									if (liveId == null || liveId.isEmpty()) {
										liveId = rawId;
									}
									activeId[0] = liveId;
									
									String encId = CryptoHelper.encrypt(liveId);
										// التحصين: تشفير صارم — null عند الفشل: لا نخزن نصاً صريحاً أبداً
										if (encId != null && !encId.isEmpty()) {
											spUserPrefs.edit().putString("saved_id_number", encId).apply();
											spUserData.edit().putString("idNumber", encId).apply();
											spUserSession.edit().putString("saved_id_number", encId).apply();
										}
								}
							}
						} catch (Exception e) {}
					}
					
					@Override
					public void onCancelled(com.google.firebase.database.DatabaseError error) {}
				});
			} catch (Exception e) {}
		}
		
		if (btnBack != null) {
			try {
				btnBack.setImageResource(R.drawable.ic_left_arrow2);
				btnBack.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
				btnBack.setAdjustViewBounds(true);
				if (isDarkTheme) {
					btnBack.setColorFilter(0xFFFFFFFF, android.graphics.PorterDuff.Mode.SRC_IN);
				} else {
					btnBack.clearColorFilter();
				}
				btnBack.setOnClickListener(new android.view.View.OnClickListener() {
					@Override
					public void onClick(android.view.View v) {
						try {
							Intent intentBack = new Intent(MainActivity.this, GuestServicesActivity.class);
							intentBack.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
							startActivity(intentBack);
							finish();
						} catch (Exception e) {}
					}
				});
			} catch (Exception e) {}
		}
		
		if (logo1 != null) {
			try {
				logo1.setImageResource(isDarkTheme ? R.drawable.whhhhn : R.drawable.hhn_1);
				logo1.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
				logo1.setAdjustViewBounds(true);
			} catch (Exception e) {}
		}
		
		if (logo2 != null) {
			try {
				logo2.setImageResource(isDarkTheme ? R.drawable.sblwhan : R.drawable.hhn_2);
				logo2.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
				logo2.setAdjustViewBounds(true);
			} catch (Exception e) {}
		}
		
		try {
			float density = getResources().getDisplayMetrics().density;
			android.graphics.drawable.GradientDrawable userDrawable = new android.graphics.drawable.GradientDrawable();
			userDrawable.setColor(boxFillColor);
			userDrawable.setCornerRadius(12 * density);
			userDrawable.setStroke((int)(2 * density), boxStrokeColor);
			
			if (boxUser != null) {
				boxUser.setBackground(userDrawable);
			}
			
			android.graphics.drawable.GradientDrawable passDrawable = new android.graphics.drawable.GradientDrawable();
			passDrawable.setColor(boxFillColor);
			passDrawable.setCornerRadius(12 * density);
			passDrawable.setStroke((int)(2 * density), boxStrokeColor);
			
			if (boxPass != null) {
				boxPass.setBackground(passDrawable);
			}
			
			if (boxUser != null) {
				android.widget.LinearLayout.LayoutParams userParams =
				(android.widget.LinearLayout.LayoutParams) boxUser.getLayoutParams();
				
				if (userParams != null) {
					userParams.height = (int)(60 * density);
					boxUser.setLayoutParams(userParams);
				}
			}
			
			if (boxPass != null) {
				android.widget.LinearLayout.LayoutParams passParams =
				(android.widget.LinearLayout.LayoutParams) boxPass.getLayoutParams();
				
				if (passParams != null) {
					passParams.height = (int)(60 * density);
					boxPass.setLayoutParams(passParams);
				}
			}
		} catch (Exception e) {}
		
		if (userEdit != null) {
			userEdit.setSingleLine(true);
			userEdit.setGravity(android.view.Gravity.RIGHT | android.view.Gravity.CENTER_VERTICAL);
			userEdit.setTextSize(14);
			userEdit.setTextColor(inputTextColor);
			userEdit.setHintTextColor(editHintColor);
			userEdit.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
			userEdit.setPadding(0, 0, 0, 0);
		}
		
		if (passEdit != null) {
			passEdit.setSingleLine(true);
			passEdit.setGravity(android.view.Gravity.RIGHT | android.view.Gravity.CENTER_VERTICAL);
			passEdit.setTextSize(14);
			passEdit.setTextColor(inputTextColor);
			passEdit.setHintTextColor(editHintColor);
			passEdit.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
			passEdit.setPadding(0, 0, 0, 0);
			passEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
		}
		
		if (android.os.Build.VERSION.SDK_INT >= 29) {
			try {
				android.graphics.drawable.GradientDrawable greenCursor =
				new android.graphics.drawable.GradientDrawable();
				
				greenCursor.setColor(cursorColor);
				greenCursor.setSize(
				(int)(3 * getResources().getDisplayMetrics().density),
				(int)(28 * getResources().getDisplayMetrics().density)
				);
				
				if (userEdit != null) {
					userEdit.setTextCursorDrawable(greenCursor);
				}
				
				if (passEdit != null) {
					passEdit.setTextCursorDrawable(greenCursor);
				}
			} catch (Exception e) {}
		}
		
		try {
			android.graphics.drawable.GradientDrawable btnDrawable = new android.graphics.drawable.GradientDrawable();
			btnDrawable.setColor(btnFillColor);
			btnDrawable.setCornerRadius(30 * getResources().getDisplayMetrics().density);
			
			if (loginButton != null) {
				loginButton.setBackground(btnDrawable);
				loginButton.setTextColor(0xFFFFFFFF);
				loginButton.setTextSize(16);
				loginButton.setGravity(android.view.Gravity.CENTER);
				loginButton.setAllCaps(false);
			}
		} catch (Exception e) {}
		
		if (errorText != null && isDarkTheme) {
			errorText.setTextColor(0xFFF87171);
		}
		
		if (loginButton != null && userEdit != null && passEdit != null && errorText != null) {
			loginButton.setOnClickListener(new android.view.View.OnClickListener() {
				@Override
				public void onClick(android.view.View v) {
					try {
						String userStr = userEdit.getText().toString().trim();
						String passStr = passEdit.getText().toString().trim();
						
						if (!ServerGate.isOnline(MainActivity.this)) {
							// لا اتصال: شاشة عدم الإنترنت فوراً — لا نداءات ولا رسائل خادم
							NetworkGuard netGuard = NetworkGuard.getInstance();
							if (netGuard != null) {
								netGuard.showNoInternetFrom(MainActivity.this);
							} else {
								try {
									startActivity(new Intent(MainActivity.this, NoInternetActivity.class)
									.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP));
								} catch (Throwable ignored) {}
							}
							return;
						}
						if (System.currentTimeMillis() < loginLockUntilMs) {
							errorText.setText(getString(R.string.login_error_unified));
							return;
						}
						if (userStr.equals(activeId[0]) && !passStr.isEmpty()) {
							// التحصين: أُزيلت كلمة المرور الثابتة التي كانت ملتزمة هنا نهائياً من المصدر.
							// التحقق: (1) دالة خادمية verifyLogin إن كانت مهيأة، وإلا (2) loginCode
							// المحفوظ في عقدة المستخدم على Firebase (يعينه المسؤول، وقواعد الأمان تحميه).
							loginButton.setEnabled(false);
verifyLoginCredential(userStr, passStr, secretKeyRef[0], new LoginResult() {
								@Override
								public void onResult(int status) {
									runOnUiThread(new Runnable() {
										@Override
										public void run() {
											loginButton.setEnabled(true);
											if (status == LOGIN_OK) {
												loginFailCount = 0;
												loginLockUntilMs = 0L;
							errorText.setText("");
							
							android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
							if (imm != null && v != null) {
								imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
							}
							
							boolean isDarkNow = false;
							try {
								isDarkNow = ThemeEngine.isDark(MainActivity.this);
							} catch (Throwable ignored) {}
							if (!isDarkNow) {
								try {
									int nightMask = getResources().getConfiguration().uiMode
									& android.content.res.Configuration.UI_MODE_NIGHT_MASK;
									isDarkNow = (nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES);
								} catch (Throwable ignored) {}
							}
							
							final int bgColor = isDarkNow
							? android.graphics.Color.parseColor("#0F1112")
							: android.graphics.Color.WHITE;
							final int gifResId = isDarkNow ? R.drawable.loading2 : R.drawable.loading;
							
							android.view.View targetOverlay = resolvedOverlay;
							android.view.View targetGif = resolvedGifView;
							
							if (targetOverlay == null) {
								try {
									android.view.ViewGroup rootGroup = (android.view.ViewGroup) findViewById(android.R.id.content);
									if (rootGroup != null) {
										android.view.View inflated = getLayoutInflater().inflate(
										R.layout.layout_loading_overlay, rootGroup, false);
										if (inflated != null) {
											rootGroup.addView(inflated);
											targetOverlay = inflated;
											targetGif = inflated.findViewById(R.id.gifLoadingAnimation);
										}
									}
								} catch (Throwable ignored) {}
							}
							
							if (targetOverlay != null) {
								targetOverlay.setBackgroundColor(bgColor);
								targetOverlay.setVisibility(android.view.View.VISIBLE);
								targetOverlay.setClickable(true);
								targetOverlay.setFocusable(true);
								targetOverlay.bringToFront();
							}
							
							if (targetGif != null) {
								targetGif.setBackgroundColor(bgColor);
								if (targetGif instanceof android.widget.ImageView) {
									final android.widget.ImageView gifIv = (android.widget.ImageView) targetGif;
									gifIv.clearColorFilter();
									try {
										pl.droidsonroids.gif.GifDrawable gifDrawable =
										new pl.droidsonroids.gif.GifDrawable(getResources(), gifResId);
										gifDrawable.setLoopCount(0);
										gifDrawable.start();
										gifIv.setImageDrawable(gifDrawable);
									} catch (Throwable ignored) {
										gifIv.setImageResource(gifResId);
									}
								}
							}
							
							final int codeInt = 1000 + new java.security.SecureRandom().nextInt(9000); // التحصين: مولد آمن بدل Random
							final boolean rememberMe = cbRemember != null && cbRemember.isChecked();
							
							new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
								@Override
								public void run() {
									try {
										Intent intentOtp = new Intent(MainActivity.this, OtpActivity.class);
										intentOtp.putExtra("VERIFICATION_CODE", codeInt);
										intentOtp.putExtra("REMEMBER_ME", rememberMe);
										
										startActivity(intentOtp);
										finish();
									} catch (Exception e) {}
								}
							}, 3500);
							
											} else if (status == LOGIN_NET) {
												registerLoginFailure();
												if (!ServerGate.isOnline(MainActivity.this)) {
													NetworkGuard netGuard2 = NetworkGuard.getInstance();
													if (netGuard2 != null) {
														netGuard2.showNoInternetFrom(MainActivity.this);
													}
												} else {
													errorText.setText(getString(R.string.login_error_unified));
												}
											} else {
												// رسالة موحدة لكل حالات الخطأ — لا تفاصيل نظام أو خادم
												registerLoginFailure();
												errorText.setText(getString(R.string.login_error_unified));
											}
										}
									});
								}
							});
						} else {
							registerLoginFailure();
							errorText.setText(getString(R.string.login_error_unified));
						}
					} catch (Exception e) {}
				}
			});
		}
		
	}
	

	// ============================================================================
	// التحصين: التحقق من بيانات الدخول بدون أي سر ملتزم في الكود
	// ============================================================================
	private int loginFailCount = 0;
	private long loginLockUntilMs = 0L;
	private static final int LOGIN_MAX_FAILS = 5;
	private static final long LOGIN_LOCK_MS = 30000L;

	private static final int LOGIN_OK = 0;
	private static final int LOGIN_WRONG = 1;
	private static final int LOGIN_NO_CODE = 2;
	private static final int LOGIN_NET = 3;

	private interface LoginResult {
		void onResult(int status);
	}

	private void verifyLoginCredential(final String user, final String pass,
			final String secretKey, final LoginResult cb) {
		if (ServerGate.isConfigured(this)) {
			ServerGate.verifyLoginWithToken(this, secretKey.isEmpty() ? user : secretKey, pass,
					new ServerGate.TokenCallback() {
						@Override
						public void onResult(boolean ok, boolean available, String customToken) {
							if (available) {
								if (ok && customToken != null && !customToken.isEmpty()) {
									upgradeFirebaseSession(customToken);
								}
								cb.onResult(ok ? LOGIN_OK : LOGIN_WRONG);
							} else {
								verifyLoginViaDatabase(pass, secretKey, cb);
							}
						}
					});
		} else {
			verifyLoginViaDatabase(pass, secretKey, cb);
		}
	}

	/** ترقية جلسة Firebase بتوكن الخادم (uid=secretId) — القواعد الصارمة تسمح بقراءة بياناته فقط. */
	private void upgradeFirebaseSession(String customToken) {
		try {
			com.google.firebase.auth.FirebaseAuth.getInstance().signInWithCustomToken(customToken);
		} catch (Throwable ignored) {
		}
	}

	/** عدّاد محاولات فاشلة: بعد 5 محاولات قفل 30 ثانية (حماية من التخمين ومن استنزاف الخطة). */
	private void registerLoginFailure() {
		loginFailCount++;
		if (loginFailCount >= LOGIN_MAX_FAILS) {
			loginFailCount = 0;
			loginLockUntilMs = System.currentTimeMillis() + LOGIN_LOCK_MS;
		}
	}

	private void verifyLoginViaDatabase(final String pass, final String secretKey, final LoginResult cb) {
		try {
			if (secretKey == null || secretKey.isEmpty()) {
				cb.onResult(LOGIN_NO_CODE);
				return;
			}
			if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() == null) {
				cb.onResult(LOGIN_NET);
				return;
			}
			String dbUrl = SecretUrls.firebaseDbUrl(MainActivity.this);
			if (dbUrl == null || dbUrl.isEmpty()) {
				cb.onResult(LOGIN_NET);
				return;
			}
			com.google.firebase.database.FirebaseDatabase.getInstance(dbUrl)
					.getReference("userData").child(secretKey).child("loginCode")
					.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
						@Override
						public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
							Object v = snapshot.getValue();
							if (v == null) {
								cb.onResult(LOGIN_NO_CODE);
								return;
							}
							cb.onResult(constantTimeEquals(pass, String.valueOf(v)) ? LOGIN_OK : LOGIN_WRONG);
						}

						@Override
						public void onCancelled(com.google.firebase.database.DatabaseError error) {
							cb.onResult(LOGIN_NET);
						}
					});
		} catch (Throwable t) {
			cb.onResult(LOGIN_NET);
		}
	}

	private static boolean constantTimeEquals(String a, String b) {
		if (a == null || b == null) return false;
		if (a.length() != b.length()) return false;
		int diff = 0;
		for (int i = 0; i < a.length(); i++) diff |= a.charAt(i) ^ b.charAt(i);
		return diff == 0;
	}
}
