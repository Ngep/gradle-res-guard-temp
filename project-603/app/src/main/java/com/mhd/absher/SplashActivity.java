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

public class SplashActivity extends AppCompatActivity {
	
	private SplashBinding binding;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = SplashBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		FirebaseApp.initializeApp(this);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
	}
	
	private void initializeLogic() {
		final boolean isDarkSplash = ThemeEngine.isDark(this);
		final int splashMode = ThemeEngine.getMode(this);
		
		if (splashMode == ThemeEngine.MODE_DARK) {
			androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
			androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
			);
		} else if (splashMode == ThemeEngine.MODE_LIGHT) {
			androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
			androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
			);
		} else {
			androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
			androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
			);
		}
		
		getWindow().setBackgroundDrawable(
		new android.graphics.drawable.ColorDrawable(
		isDarkSplash ? ThemeEngine.DARK_SCREEN_BG : android.graphics.Color.WHITE
		)
		);
		
		try {
			ThemeEngine.apply(this);
		} catch (Throwable ignored) {
		}
		
		final android.os.Handler splashHandler = new android.os.Handler(android.os.Looper.getMainLooper());
		final Runnable splashRunnable = new Runnable() {
			@Override
			public void run() {
				if (isFinishing() || isDestroyed()) return;
				if (SessionKeepAliveHelper.redirectToHomeIfKeepAlive(SplashActivity.this)) {
					return;
				}
				// فحص الإنترنت قبل أي نداء: عند عدم توفره تُفتح شاشة عدم الإنترنت مباشرة
				// فوق شاشة الخدمات — لا أخطاء خادم، ولا شاشة المعرف السري، ولا استهلاك Firebase
				boolean online = true;
				try {
					NetworkGuard guard = NetworkGuard.getInstance();
					if (guard != null) {
						online = guard.checkCurrentNetworkState();
					}
				} catch (Throwable ignored) {}
				android.content.Intent intent = new android.content.Intent(SplashActivity.this, GuestServicesActivity.class);
				startActivity(intent);
				if (!online) {
					try {
						android.content.Intent noNet = new android.content.Intent(SplashActivity.this, NoInternetActivity.class);
						noNet.addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
						startActivity(noNet);
					} catch (Throwable ignored) {}
				}
				finish();
			}
		};
		splashHandler.postDelayed(splashRunnable, 3000);
		
	}
	
}