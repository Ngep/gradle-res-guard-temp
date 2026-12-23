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

public class GuestSettingsActivity extends AppCompatActivity {
	
	private GuestSettingsBinding binding;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = GuestSettingsBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		FirebaseApp.initializeApp(this);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
	}
	
	private void initializeLogic() {
		getWindow().getDecorView().setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
		
		// إنشاء الحاوية الرئيسية للشاشة بلون خلفية داكن (#121212)
		android.widget.LinearLayout root = new android.widget.LinearLayout(this);
		root.setOrientation(android.widget.LinearLayout.VERTICAL);
		root.setBackgroundColor(android.graphics.Color.parseColor("#121212"));
		root.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
		android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 
		android.widget.LinearLayout.LayoutParams.MATCH_PARENT));
		root.setPadding(40, 40, 40, 60);
		
		// زر "تم" في أعلى الشاشة للإغلاق
		android.widget.TextView tvDone = new android.widget.TextView(this);
		tvDone.setText("تم");
		tvDone.setTextSize(18);
		tvDone.setTextColor(android.graphics.Color.parseColor("#0C7A4A"));
		tvDone.setPadding(10, 10, 10, 30);
		android.widget.LinearLayout.LayoutParams doneParams = new android.widget.LinearLayout.LayoutParams(
		android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 
		android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		doneParams.gravity = android.view.Gravity.START;
		tvDone.setLayoutParams(doneParams);
		tvDone.setOnClickListener(new android.view.View.OnClickListener() {
			@Override
			public void onClick(android.view.View v) {
				finish(); // إغلاق الشاشة والعودة للخدمات
			}
		});
		root.addView(tvDone);
		
		// عنوان "التفضيلات"
		android.widget.TextView tvPreferences = new android.widget.TextView(this);
		tvPreferences.setText("التفضيلات");
		tvPreferences.setTextSize(14);
		tvPreferences.setTextColor(android.graphics.Color.parseColor("#AAAAAA"));
		tvPreferences.setGravity(android.view.Gravity.START);
		tvPreferences.setPadding(0, 0, 10, 20);
		root.addView(tvPreferences);
		
		// حاوية البطاقة (CardView) الخيارات
		androidx.cardview.widget.CardView cardContainer = new androidx.cardview.widget.CardView(this);
		cardContainer.setRadius(24f);
		cardContainer.setCardBackgroundColor(android.graphics.Color.parseColor("#24282C"));
		cardContainer.setContentPadding(20, 20, 20, 20);
		
		android.widget.LinearLayout.LayoutParams cardParams = new android.widget.LinearLayout.LayoutParams(
		android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 
		android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		cardParams.setMargins(0, 10, 0, 0);
		cardContainer.setLayoutParams(cardParams);
		
		android.widget.LinearLayout cardContent = new android.widget.LinearLayout(this);
		cardContent.setOrientation(android.widget.LinearLayout.VERTICAL);
		cardContent.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
		
		android.widget.TextView tvLanguageTitle = new android.widget.TextView(this);
		tvLanguageTitle.setText("اللغة");
		tvLanguageTitle.setTextSize(16);
		tvLanguageTitle.setTextColor(android.graphics.Color.WHITE);
		tvLanguageTitle.setGravity(android.view.Gravity.START);
		tvLanguageTitle.setPadding(20, 20, 20, 20);
		cardContent.addView(tvLanguageTitle);
		
		// خط فاصل دقيق
		android.view.View divider = new android.view.View(this);
		divider.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
		android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 2));
		divider.setBackgroundColor(android.graphics.Color.parseColor("#3A3F45"));
		cardContent.addView(divider);
		
		// خيارات اللغات (RadioGroup)
		android.widget.RadioGroup radioGroup = new android.widget.RadioGroup(this);
		radioGroup.setPadding(10, 20, 10, 10);
		radioGroup.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
		
		final android.widget.RadioButton rbArabic = new android.widget.RadioButton(this);
		rbArabic.setText("العربية");
		rbArabic.setTextSize(16);
		rbArabic.setTextColor(android.graphics.Color.WHITE);
		rbArabic.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
		
		final android.widget.RadioButton rbEnglish = new android.widget.RadioButton(this);
		rbEnglish.setText("English");
		rbEnglish.setTextSize(16);
		rbEnglish.setTextColor(android.graphics.Color.WHITE);
		rbEnglish.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
		
		radioGroup.addView(rbArabic);
		radioGroup.addView(rbEnglish);
		
		// قراءة اللغة المحفوظة مسبقاً
		final android.content.SharedPreferences spPrefs = getSharedPreferences("app_settings", MODE_PRIVATE);
		String savedLang = spPrefs.getString("app_language", "ar");
		if (savedLang.equals("en")) {
			rbEnglish.setChecked(true);
		} else {
			rbArabic.setChecked(true);
		}
		
		// حفظ اختيار اللغة عند التغيير
		radioGroup.setOnCheckedChangeListener(new android.widget.RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(android.widget.RadioGroup group, int checkedId) {
				String selectedLang = "ar";
				if (checkedId == rbEnglish.getId()) {
					selectedLang = "en";
				}
				spPrefs.edit().putString("app_language", selectedLang).apply();
				android.widget.Toast.makeText(getApplicationContext(), "تم تحديث اللغة بنجاح", android.widget.Toast.LENGTH_SHORT).show();
			}
		});
		
		cardContent.addView(radioGroup);
		cardContainer.addView(cardContent);
		root.addView(cardContainer);
		
		setContentView(root);
		
	}
	
}