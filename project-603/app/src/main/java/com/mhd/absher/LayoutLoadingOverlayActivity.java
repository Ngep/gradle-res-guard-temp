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

public class LayoutLoadingOverlayActivity extends AppCompatActivity {
	
	private LayoutLoadingOverlayBinding binding;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = LayoutLoadingOverlayBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		FirebaseApp.initializeApp(this);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
	}
	
	private void initializeLogic() {
		final android.view.View overlayView = findViewById(R.id.layoutLoadingOverlay);
		final android.view.View gifView = (overlayView != null)
		? overlayView.findViewById(R.id.gifLoadingAnimation)
		: findViewById(R.id.gifLoadingAnimation);
		
		boolean isDarkOverlay = false;
		try {
			isDarkOverlay = ThemeEngine.isDark(this);
		} catch (Throwable ignored) {
		}
		if (!isDarkOverlay) {
			try {
				int nightMask = getResources().getConfiguration().uiMode
				& android.content.res.Configuration.UI_MODE_NIGHT_MASK;
				isDarkOverlay = (nightMask == android.content.res.Configuration.UI_MODE_NIGHT_YES);
			} catch (Throwable ignored) {
			}
		}
		
		final int darkBg = android.graphics.Color.parseColor("#0F1112");
		final int lightBg = android.graphics.Color.WHITE;
		final int targetBg = isDarkOverlay ? darkBg : lightBg;
		
		if (overlayView != null) {
			overlayView.setBackgroundColor(targetBg);
		}
		
		if (gifView != null) {
			gifView.setBackgroundColor(targetBg);
			
			if (gifView instanceof android.widget.ImageView) {
				final android.widget.ImageView iv = (android.widget.ImageView) gifView;
				iv.clearColorFilter();
				
				try {
					if (iv.getDrawable() == null) {
						iv.setImageResource(R.drawable.loading);
					}
					try {
						java.lang.reflect.Method setLoop = iv.getClass().getMethod("setLoopCount", int.class);
						setLoop.invoke(iv, 0);
					} catch (Throwable ignored) {
					}
					android.graphics.drawable.Drawable dr = iv.getDrawable();
					if (dr != null) {
						try {
							java.lang.reflect.Method startM = dr.getClass().getMethod("start");
							startM.invoke(dr);
						} catch (Throwable ignored) {
						}
					}
				} catch (Throwable ignored) {
				}
				
				if (isDarkOverlay) {
					android.graphics.ColorMatrix darkGifMatrix = new android.graphics.ColorMatrix(new float[]{
						-0.94f,  0.00f,  0.00f, 0f, 255f,
						0.00f, -0.55f,  0.00f, 0f, 200f,
						0.00f, -0.93f,  0.00f, 0f, 255f,
						0.00f,  0.00f,  0.00f, 1f,   0f
					});
					iv.setColorFilter(new android.graphics.ColorMatrixColorFilter(darkGifMatrix));
				} else {
					iv.clearColorFilter();
				}
			}
		}
		
	}
	
}