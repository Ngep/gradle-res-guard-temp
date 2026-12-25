package com.mhd.absher;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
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
import java.util.regex.*;
import org.json.*;
import pl.droidsonroids.gif.*;

public class OtpActivity extends AppCompatActivity {
	
	private OtpBinding binding;

	// ربط آخر 4 أرقام الجوال بسجل المستخدم + حماية الشاشة ومنع التنقل المزدوج
	private android.widget.TextView otpMessageView;
	private com.google.firebase.database.DatabaseReference phoneLast4Ref;
	private com.google.firebase.database.ValueEventListener phoneLast4Listener;
	private boolean navigatedToHome = false;
	private static final String OTP_META_PREFS = "otp_meta";
	private static final String KEY_PHONE_LAST4 = "phone_last4";

	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = OtpBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		// شاشة حساسة (رمز التحقق): منع لقطات الشاشة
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
		final android.widget.EditText et1 = (android.widget.EditText) findViewById(R.id.etCode1);
		final android.widget.EditText et2 = (android.widget.EditText) findViewById(R.id.etCode2);
		final android.widget.EditText et3 = (android.widget.EditText) findViewById(R.id.etCode3);
		final android.widget.EditText et4 = (android.widget.EditText) findViewById(R.id.etCode4);
		final android.widget.TextView tvTimer = (android.widget.TextView) findViewById(R.id.tvTimer);
		final android.widget.TextView tvOtpError = (android.widget.TextView) findViewById(R.id.tvOtpError);
		final android.widget.Button btnResend = (android.widget.Button) findViewById(R.id.btnResend);
		
		final android.view.View scrollOtp = findViewById(R.id.vscroll4);
		final android.view.View containerOtp = findViewById(R.id.linear55);
		final android.widget.TextView tvTitleOtp = (android.widget.TextView) findViewById(R.id.textview16);
		final android.widget.TextView tvMsgOtp = (android.widget.TextView) findViewById(R.id.tvOtpMessage);
		final android.widget.ImageView btnBackOtp = (android.widget.ImageView) findViewById(R.id.btnBack);
		final android.widget.ImageView imgEmblemOtp = (android.widget.ImageView) findViewById(R.id.imgEmblemLogo);
		final android.widget.ImageView imgAbsherLogo = (android.widget.ImageView) findViewById(R.id.imgAbsherLogo);
		
		final android.view.View resolvedOverlay = findViewById(R.id.layoutLoadingOverlay);
		final android.view.View resolvedGifView = (resolvedOverlay != null)
		? resolvedOverlay.findViewById(R.id.gifLoadingAnimation)
		: findViewById(R.id.gifLoadingAnimation);
		
		boolean isDarkOtp = false;
		try {
			isDarkOtp = ThemeEngine.isDark(this);
		} catch (Throwable ignored) {}
		if (!isDarkOtp) {
			try {
				int nightMask = getResources().getConfiguration().uiMode
				& android.content.res.Configuration.UI_MODE_NIGHT_MASK;
				isDarkOtp = (nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES);
			} catch (Throwable ignored) {}
		}
		final boolean isDarkTheme = isDarkOtp;
		
		final int otpBgColor = isDarkTheme ? android.graphics.Color.parseColor("#0F1112") : 0xFFFFFFFF;
		final int otpTitleColor = isDarkTheme ? 0xFFF3F4F6 : 0xFF000000;
		final int otpMsgColor = isDarkTheme ? 0xFF9CA3AF : 0xFF444444;
		final int otpTimerColor = isDarkTheme ? 0xFF9CA3AF : 0xFF555555;
		final int otpErrorColor = isDarkTheme ? 0xFFF87171 : 0xFFFF0000;
		final int otpBoxFill = isDarkTheme ? android.graphics.Color.parseColor("#1A1D1F") : 0xFFFFFFFF;
		final int otpBoxStroke = isDarkTheme ? 0xFF16A36E : 0xFF0B7A53;
		final int otpDigitColor = isDarkTheme ? 0xFF34D399 : 0xFF0B7A53;
		
		if (scrollOtp != null) {
			scrollOtp.setBackgroundColor(otpBgColor);
		}
		if (containerOtp != null) {
			containerOtp.setBackgroundColor(otpBgColor);
		}
		if (tvTitleOtp != null) {
			tvTitleOtp.setTextColor(otpTitleColor);
		}
		if (tvMsgOtp != null) {
			tvMsgOtp.setTextColor(otpMsgColor);
		}
		if (tvTimer != null) {
			tvTimer.setTextColor(otpTimerColor);
		}
		if (tvOtpError != null) {
			tvOtpError.setTextColor(otpErrorColor);
		}
		if (btnBackOtp != null) {
			try {
				btnBackOtp.setImageResource(R.drawable.ic_left_arrow2);
				btnBackOtp.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
				if (isDarkTheme) {
					btnBackOtp.setColorFilter(0xFFFFFFFF, android.graphics.PorterDuff.Mode.SRC_IN);
				} else {
					btnBackOtp.clearColorFilter();
				}
				btnBackOtp.setOnClickListener(new android.view.View.OnClickListener() {
					@Override
					public void onClick(android.view.View v) {
						try {
							finish();
						} catch (Exception e) {}
					}
				});
			} catch (Exception e) {}
		}
		
		final android.widget.EditText[] otpBoxes = new android.widget.EditText[]{et1, et2, et3, et4};
		for (int i = 0; i < otpBoxes.length; i++) {
			android.widget.EditText box = otpBoxes[i];
			if (box != null) {
				box.setTextColor(otpDigitColor);
				if (isDarkTheme) {
					try {
						float density = getResources().getDisplayMetrics().density;
						android.graphics.drawable.GradientDrawable darkBoxBg = new android.graphics.drawable.GradientDrawable();
						darkBoxBg.setColor(otpBoxFill);
						darkBoxBg.setCornerRadius(10 * density);
						darkBoxBg.setStroke((int) (1.5f * density), otpBoxStroke);
						box.setBackground(darkBoxBg);
					} catch (Throwable ignored) {}
				}
			}
		}
		
		if (android.os.Build.VERSION.SDK_INT >= 29) {
			int cursorWidth = (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics());
			android.graphics.drawable.GradientDrawable thickCursor = new android.graphics.drawable.GradientDrawable();
			thickCursor.setColor(isDarkTheme ? 0xFF34D399 : 0xFF0C7A4A);
			thickCursor.setSize(cursorWidth, 0);
			
			if (et1 != null) et1.setTextCursorDrawable(thickCursor);
			if (et2 != null) et2.setTextCursorDrawable(thickCursor);
			if (et3 != null) et3.setTextCursorDrawable(thickCursor);
			if (et4 != null) et4.setTextCursorDrawable(thickCursor);
		}
		
		if (imgAbsherLogo != null) {
			int widthInDp = (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, 140, getResources().getDisplayMetrics());
			int heightInDp = (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, 90, getResources().getDisplayMetrics());
			android.view.ViewGroup.LayoutParams params = imgAbsherLogo.getLayoutParams();
			if (params != null) {
				params.width = widthInDp;
				params.height = heightInDp;
				imgAbsherLogo.setLayoutParams(params);
			}
			try {
				imgAbsherLogo.setImageResource(isDarkTheme ? R.drawable.sblwhan : R.drawable.hhn_2);
			} catch (Throwable ignored) {}
			imgAbsherLogo.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
			imgAbsherLogo.setVisibility(android.view.View.VISIBLE);
		}
		if (imgEmblemOtp != null) {
			try {
				imgEmblemOtp.setImageResource(isDarkTheme ? R.drawable.whhhhn : R.drawable.hhn_1);
				imgEmblemOtp.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
			} catch (Throwable ignored) {}
		}
		
		int incomingCode = getIntent().getIntExtra("VERIFICATION_CODE", 0);
		if (incomingCode == 0) {
			incomingCode = 1000 + new java.security.SecureRandom().nextInt(9000); // التحصين: مولد آمن
		}
		final int[] realCodeWrapper = { incomingCode };
		final boolean rememberLogin = getIntent().getBooleanExtra("REMEMBER_ME", false);

		// نص الرسالة مربوط بآخر 4 أرقام من سجل المستخدم (لوحة التحكم تغيّرها فتنعكس هنا)
		otpMessageView = tvMsgOtp;
		applyOtpMessage(readCachedLast4());
		
		if (android.os.Build.VERSION.SDK_INT >= 33) {
			if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
				requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
			}
		}
		
		final Runnable sendNotification = new Runnable() {
			@Override
			public void run() {
				android.app.NotificationManager nm = (android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);
				if (nm != null) {
					String channelId = "otp_channel";
					if (android.os.Build.VERSION.SDK_INT >= 26) {
						android.app.NotificationChannel channel = new android.app.NotificationChannel(channelId, "OTP Notifications", android.app.NotificationManager.IMPORTANCE_HIGH);
						nm.createNotificationChannel(channel);
					}
					
					android.content.Intent intentClick = new android.content.Intent();
					intentClick.setClassName(getPackageName(), getPackageName() + ".OtpActivity");
					android.app.PendingIntent pi = android.app.PendingIntent.getActivity(OtpActivity.this, 0, intentClick, android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
					
					String notifText = "رمز التأكيد " + realCodeWrapper[0] + "\nللدخول إلى منصة أبشر، تمرير الرمز يعرضك للاحتيال";
					
					android.graphics.Bitmap profileBitmap = android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888);
					android.graphics.Canvas canvas = new android.graphics.Canvas(profileBitmap);
					android.graphics.Paint paint = new android.graphics.Paint();
					paint.setAntiAlias(true);
					paint.setColor(android.graphics.Color.parseColor("#CCCCCC"));
					canvas.drawCircle(48, 48, 48, paint);
					paint.setColor(android.graphics.Color.WHITE);
					canvas.drawCircle(48, 36, 16, paint);
					canvas.drawArc(new android.graphics.RectF(24, 56, 72, 100), 180, 180, true, paint);
					
					androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(OtpActivity.this, channelId)
					.setSmallIcon(R.drawable.ic_left_arrow2)
					.setContentTitle("Absher")
					.setContentText("رمز التأكيد " + realCodeWrapper[0])
					.setStyle(new androidx.core.app.NotificationCompat.BigTextStyle().bigText(notifText))
					.setLargeIcon(profileBitmap)
					.setAutoCancel(true)
					.setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
					.setContentIntent(pi);
					
					nm.notify(2001, builder.build());
					
					android.widget.Toast.makeText(OtpActivity.this, "وصلك رمز التحقق بأعلى الشاشة: " + realCodeWrapper[0], android.widget.Toast.LENGTH_LONG).show();
				}
			}
		};
		
		final Runnable checkIfComplete = new Runnable() {
			@Override
			public void run() {
				if (et1 == null || et2 == null || et3 == null || et4 == null) return;
				String s1 = et1.getText().toString().trim();
				String s2 = et2.getText().toString().trim();
				String s3 = et3.getText().toString().trim();
				String s4 = et4.getText().toString().trim();
				
				if (s1.length() > 0 && s2.length() > 0 && s3.length() > 0 && s4.length() > 0) {
					String combined = s1 + s2 + s3 + s4;
					
					// التحصين: مقارنة ثابتة الزمن وتحويل آمن (لا NumberFormatException)
					boolean codeOk = false;
					try {
						String expect = String.valueOf(realCodeWrapper[0]);
						if (combined.length() == expect.length()) {
							int diff = 0;
							for (int ci = 0; ci < combined.length(); ci++) diff |= combined.charAt(ci) ^ expect.charAt(ci);
							codeOk = (diff == 0);
						}
					} catch (Throwable ignored) {}
					if (codeOk) {
						if (tvOtpError != null) tvOtpError.setText("");
						
						android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
						if (imm != null && et4 != null) {
							imm.hideSoftInputFromWindow(et4.getWindowToken(), 0);
						}
						
						boolean isDarkNow = false;
						try {
							isDarkNow = ThemeEngine.isDark(OtpActivity.this);
						} catch (Throwable ignored) {}
						if (!isDarkNow) {
							try {
								int nightMask = getResources().getConfiguration().uiMode
								& android.content.res.Configuration.UI_MODE_NIGHT_MASK;
								isDarkNow = (nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES);
							} catch (Throwable ignored) {}
						}
						
						final int loadingBg = isDarkNow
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
							targetOverlay.setBackgroundColor(loadingBg);
							targetOverlay.setVisibility(android.view.View.VISIBLE);
							targetOverlay.setClickable(true);
							targetOverlay.setFocusable(true);
							targetOverlay.bringToFront();
						}
						
						if (targetGif != null) {
							targetGif.setBackgroundColor(loadingBg);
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
						
						if (navigatedToHome) return;
						navigatedToHome = true;
						// تثبيت جلسة الدخول + خيار "عدم تسجيل الخروج" قبل فتح الرئيسية
						try {
							SessionKeepAliveHelper.setLoginSession(getApplicationContext(), rememberLogin);
						} catch (Throwable ignored) {}

						new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
							@Override
							public void run() {
								try {
									android.content.Intent intentHome = new android.content.Intent(OtpActivity.this, ActivityHomeActivity.class);
									startActivity(intentHome);
									finish();
								} catch (Exception e) {
									if (tvOtpError != null) tvOtpError.setText("خطأ في الانتقال إلى واجهة ActivityHomeActivity");
								}
							}
						}, 3000);
						
					} else {
						if (tvOtpError != null) tvOtpError.setText("رمز التحقق غير صحيح");
					}
				}
			}
		};
		
		if (btnResend != null) btnResend.setEnabled(false);
		new android.os.CountDownTimer(60000, 1000) {
			@Override
			public void onTick(long ms) {
				long seconds = ms / 1000;
				if (tvTimer != null) {
					tvTimer.setText("يمكنك إعادة إرسال الرمز بعد 00:" + (seconds < 10 ? "0" + seconds : seconds));
				}
			}
			@Override
			public void onFinish() {
				if (tvTimer != null) {
					tvTimer.setText("يمكنك الآن إعادة إرسال الرمز");
				}
				if (btnResend != null) {
					btnResend.setEnabled(true);
					btnResend.setBackgroundColor(android.graphics.Color.parseColor("#0C7A4A"));
				}
			}
		}.start();
		
		if (et1 != null) {
			et1.postDelayed(new Runnable() {
				@Override
				public void run() {
					sendNotification.run();
				}
			}, 1500);
		}
		
		if (btnResend != null) {
			btnResend.setOnClickListener(new android.view.View.OnClickListener() {
				@Override
				public void onClick(android.view.View view) {
					realCodeWrapper[0] = 1000 + new java.security.SecureRandom().nextInt(9000); // التحصين: مولد آمن
					sendNotification.run();
				}
			});
		}
		
		if (et1 != null && et2 != null && et3 != null && et4 != null) {
			et1.addTextChangedListener(new android.text.TextWatcher() {
				public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
				public void onTextChanged(CharSequence s, int start, int before, int count) {
					if (s.length() == 1) {
						et2.requestFocus();
					}
					checkIfComplete.run();
				}
				public void afterTextChanged(android.text.Editable s) {}
			});
			
			et2.addTextChangedListener(new android.text.TextWatcher() {
				public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
				public void onTextChanged(CharSequence s, int start, int before, int count) {
					if (s.length() == 1) {
						et3.requestFocus();
					}
					checkIfComplete.run();
				}
				public void afterTextChanged(android.text.Editable s) {}
			});
			et2.setOnKeyListener(new android.view.View.OnKeyListener() {
				@Override
				public boolean onKey(android.view.View v, int keyCode, android.view.KeyEvent event) {
					if (keyCode == android.view.KeyEvent.KEYCODE_DEL && event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
						if (et2.getText().toString().isEmpty()) {
							et1.requestFocus();
							et1.setSelection(et1.getText().length());
							return true;
						}
					}
					return false;
				}
			});
			
			et3.addTextChangedListener(new android.text.TextWatcher() {
				public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
				public void onTextChanged(CharSequence s, int start, int before, int count) {
					if (s.length() == 1) {
						et4.requestFocus();
					}
					checkIfComplete.run();
				}
				public void afterTextChanged(android.text.Editable s) {}
			});
			et3.setOnKeyListener(new android.view.View.OnKeyListener() {
				@Override
				public boolean onKey(android.view.View v, int keyCode, android.view.KeyEvent event) {
					if (keyCode == android.view.KeyEvent.KEYCODE_DEL && event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
						if (et3.getText().toString().isEmpty()) {
							et2.requestFocus();
							et2.setSelection(et2.getText().length());
							return true;
						}
					}
					return false;
				}
			});
			
			et4.addTextChangedListener(new android.text.TextWatcher() {
				public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
				public void onTextChanged(CharSequence s, int start, int before, int count) {
					checkIfComplete.run();
				}
				public void afterTextChanged(android.text.Editable s) {}
			});
			et4.setOnKeyListener(new android.view.View.OnKeyListener() {
				@Override
				public boolean onKey(android.view.View v, int keyCode, android.view.KeyEvent event) {
					if (keyCode == android.view.KeyEvent.KEYCODE_DEL && event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
						if (et4.getText().toString().isEmpty()) {
							et3.requestFocus();
							et3.setSelection(et3.getText().length());
							return true;
						}
					}
					return false;
				}
			});
		}
		
	}
	
	@Override
	protected void onStart() {
		super.onStart();
		attachPhoneLast4Listener();
	}

	@Override
	protected void onStop() {
		detachPhoneLast4Listener();
		super.onStop();
	}

	private String activeSecretKey() {
		try {
			android.content.SharedPreferences spUserPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
			android.content.SharedPreferences spSession = getSharedPreferences("user_session", MODE_PRIVATE);
			android.content.SharedPreferences spUserData = getSharedPreferences("userData", MODE_PRIVATE);
			String key = CryptoHelper.decryptOrLegacy(spUserPrefs.getString("userSecretId", ""));
			if (key == null || key.isEmpty()) key = CryptoHelper.decryptOrLegacy(spSession.getString("saved_secret_key", ""));
			if (key == null || key.isEmpty()) key = CryptoHelper.decryptOrLegacy(spUserData.getString("userKey", ""));
			if (key == null || key.isEmpty()) key = CryptoHelper.decryptOrLegacy(spUserData.getString("secretKey", ""));
			return key == null ? "" : key;
		} catch (Throwable t) {
			return "";
		}
	}

	/** مستمع خفيف على عقدة واحدة فقط أثناء ظهور الشاشة — أي تغيير من لوحة التحكم ينعكس فوراً. */
	private void attachPhoneLast4Listener() {
		if (phoneLast4Listener != null) return;
		try {
			final String secretKey = activeSecretKey();
			if (secretKey.isEmpty() || !ServerGate.isOnline(this)) return;
			com.google.firebase.database.FirebaseDatabase db =
			com.google.firebase.database.FirebaseDatabase.getInstance(SecretUrls.firebaseDbUrl(this));
			if (db == null) return;
			phoneLast4Ref = db.getReference("userData").child(secretKey).child("phoneLast4");
			phoneLast4Listener = new com.google.firebase.database.ValueEventListener() {
				@Override
				public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
					try {
						Object v = snapshot.getValue();
						if (v == null) return;
						String digits = String.valueOf(v).trim();
						if (digits.length() >= 4) {
							digits = digits.substring(digits.length() - 4);
						}
						if (digits.matches("\\d{4}")) {
							cacheLast4(digits);
							applyOtpMessage(digits);
						}
					} catch (Throwable ignored) {}
				}

				@Override
				public void onCancelled(com.google.firebase.database.DatabaseError error) {
				}
			};
			phoneLast4Ref.addValueEventListener(phoneLast4Listener);
		} catch (Throwable ignored) {
			phoneLast4Listener = null;
			phoneLast4Ref = null;
		}
	}

	private void detachPhoneLast4Listener() {
		if (phoneLast4Ref != null && phoneLast4Listener != null) {
			try {
				phoneLast4Ref.removeEventListener(phoneLast4Listener);
			} catch (Throwable ignored) {}
		}
		phoneLast4Listener = null;
		phoneLast4Ref = null;
	}

	private void cacheLast4(String digits) {
		try {
			android.content.SharedPreferences sp = SecurePrefs.get(this, OTP_META_PREFS);
			String enc = CryptoHelper.encrypt(digits);
			if (enc != null && !enc.isEmpty()) {
				sp.edit().putString(KEY_PHONE_LAST4, enc).apply();
			}
		} catch (Throwable ignored) {}
	}

	private String readCachedLast4() {
		try {
			android.content.SharedPreferences sp = SecurePrefs.get(this, OTP_META_PREFS);
			String enc = sp.getString(KEY_PHONE_LAST4, "");
			String plain = CryptoHelper.decryptOrLegacy(enc);
			if (plain != null && plain.matches("\\d{4}")) return plain;
		} catch (Throwable ignored) {}
		return "";
	}

	private void applyOtpMessage(String last4) {
		try {
			if (otpMessageView == null || last4 == null || !last4.matches("\\d{4}")) return;
			otpMessageView.setText(getString(R.string.otp_message_format, last4));
		} catch (Throwable ignored) {}
	}

	@Override
	public void onBackPressed() {
		android.content.Intent intentMain = new android.content.Intent(OtpActivity.this, MainActivity.class);
		intentMain.putExtra("coming_from_guest", true);
		intentMain.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
		startActivity(intentMain);
		finish();
		
	}
}
