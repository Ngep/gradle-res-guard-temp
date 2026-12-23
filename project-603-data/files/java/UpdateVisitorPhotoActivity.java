package com.mhd.absher;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.ImageViewCompat;

import java.io.InputStream;

public class UpdateVisitorPhotoActivity extends AppCompatActivity {

    private static final int REQ_PICK_VISITOR_PHOTO = 9104;
    private static final int MAX_PREVIEW_SIDE_PX = 1600;

    private static final String STATE_STEP1_ACTIVE = "state_step1_active";
    private static final String STATE_SELECTED_PHOTO_URI = "state_selected_photo_uri";

    private static final float FRAME_CORNER_RADIUS_DP = 12f;
    private static final float FRAME_STROKE_WIDTH_DP = 1.25f;
    private static final float FRAME_DASH_WIDTH_DP = 6f;
    private static final float FRAME_DASH_GAP_DP = 4f;

    private static final int LIGHT_FRAME_FILL_EMPTY = Color.parseColor("#EAF4EE");
    private static final int LIGHT_FRAME_FILL_FILLED = Color.parseColor("#F5F7F6");
    private static final int LIGHT_FRAME_STROKE = Color.parseColor("#8CA69A");
    private static final int LIGHT_ICON_TINT = Color.parseColor("#0C7A4A");

    private static final int DARK_FRAME_FILL_EMPTY = Color.parseColor("#1B2822");
    private static final int DARK_FRAME_FILL_FILLED = ThemeEngine.DARK_CARD_BG;
    private static final int DARK_FRAME_STROKE = ThemeEngine.FRAME_COLOR_DARK;
    private static final int DARK_ICON_TINT = Color.parseColor("#34C77B");

    private boolean isStep1UploadActive = false;
    @Nullable
    private Uri selectedPhotoUri = null;

    @Nullable
    private View dropZoneAttachPhoto;
    @Nullable
    private ImageView ivSelectedVisitorPhoto;
    @Nullable
    private ImageView ivUploadIcon;
    @Nullable
    private View emptyDropZonePlaceholder;
    @Nullable
    private Button btnContinueUpload;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState != null) {
            isStep1UploadActive = savedInstanceState.getBoolean(STATE_STEP1_ACTIVE, false);
            String uriString = savedInstanceState.getString(STATE_SELECTED_PHOTO_URI, null);
            if (uriString != null) {
                selectedPhotoUri = Uri.parse(uriString);
            }
        }

        if (isStep1UploadActive) {
            bindUploadStep1Screen();
        } else {
            bindRequestsScreen();
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        applyScreenTheme();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_STEP1_ACTIVE, isStep1UploadActive);
        outState.putString(
                STATE_SELECTED_PHOTO_URI,
                selectedPhotoUri != null ? selectedPhotoUri.toString() : null
        );
    }

    private void bindRequestsScreen() {
        isStep1UploadActive = false;
        clearStep1References();
        setContentView(R.layout.update_visitor_photo);
        applyScreenTheme();

        ImageButton btnBackRequests = findViewById(R.id.btnBackRequests);
        if (btnBackRequests != null) {
            btnBackRequests.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        Button btnUpdateVisitorPhoto = findViewById(R.id.btnUpdateVisitorPhoto);
        if (btnUpdateVisitorPhoto != null) {
            btnUpdateVisitorPhoto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bindUploadStep1Screen();
                }
            });
        }
    }

    private void bindUploadStep1Screen() {
        isStep1UploadActive = true;
        setContentView(R.layout.visitor_photo_upload_step1);

        ImageButton btnBackUploadStep1 = findViewById(R.id.btnBackUploadStep1);
        if (btnBackUploadStep1 != null) {
            btnBackUploadStep1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    bindRequestsScreen();
                }
            });
        }

        View cardMoreInfoNotice = findViewById(R.id.cardMoreInfoNotice);
        if (cardMoreInfoNotice != null) {
            cardMoreInfoNotice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showServiceInfoDialog();
                }
            });
        }

        dropZoneAttachPhoto = findViewById(R.id.dropZoneAttachPhoto);
        ivSelectedVisitorPhoto = findViewById(R.id.ivSelectedVisitorPhoto);
        ivUploadIcon = findViewById(R.id.ivUploadIcon);
        emptyDropZonePlaceholder = findViewById(R.id.emptyDropZonePlaceholder);
        btnContinueUpload = findViewById(R.id.btnContinueUpload);

        stylePhotoFrameViews();
        bindPlaceholderIcon();

        if (dropZoneAttachPhoto != null) {
            dropZoneAttachPhoto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openImagePicker();
                }
            });
        }

        if (btnContinueUpload != null) {
            btnContinueUpload.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selectedPhotoUri == null) {
                        Toast.makeText(
                                UpdateVisitorPhotoActivity.this,
                                "يرجى إرفاق صورة الزائر أولاً",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
                    Toast.makeText(
                            UpdateVisitorPhotoActivity.this,
                            "تم إرفاق صورة الزائر بنجاح",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }

        syncSelectedPhotoPreview();
        applyScreenTheme();
    }

    private void applyScreenTheme() {
        ThemeEngine.apply(this);
        boolean dark = ThemeEngine.isDark(this);
        if (!dark) {
            configureLightStatusBar();
        }
        bindPlaceholderIcon();
        refreshFrameAppearance();
    }

    private void bindPlaceholderIcon() {
        if (ivUploadIcon != null) {
            ivUploadIcon.setImageResource(R.drawable.ic_custom_action);
            ivUploadIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int tintColor = ThemeEngine.isDark(this) ? DARK_ICON_TINT : LIGHT_ICON_TINT;
            ImageViewCompat.setImageTintList(
                    ivUploadIcon,
                    ColorStateList.valueOf(tintColor)
            );
        }
    }

    private void stylePhotoFrameViews() {
        float radiusPx = dpToPx(FRAME_CORNER_RADIUS_DP);

        if (dropZoneAttachPhoto != null) {
            dropZoneAttachPhoto.setBackground(createDashedFrameDrawable(getCurrentFrameFillColor()));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                dropZoneAttachPhoto.setOutlineProvider(new RoundedCornerOutlineProvider(radiusPx));
                dropZoneAttachPhoto.setClipToOutline(true);
            }
        }

        if (ivSelectedVisitorPhoto != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ivSelectedVisitorPhoto.setOutlineProvider(new RoundedCornerOutlineProvider(radiusPx));
            ivSelectedVisitorPhoto.setClipToOutline(true);
        }
    }

    private int getCurrentFrameFillColor() {
        boolean dark = ThemeEngine.isDark(this);
        boolean hasPhoto = selectedPhotoUri != null;
        if (dark) {
            return hasPhoto ? DARK_FRAME_FILL_FILLED : DARK_FRAME_FILL_EMPTY;
        }
        return hasPhoto ? LIGHT_FRAME_FILL_FILLED : LIGHT_FRAME_FILL_EMPTY;
    }

    private int getCurrentFrameStrokeColor() {
        return ThemeEngine.isDark(this) ? DARK_FRAME_STROKE : LIGHT_FRAME_STROKE;
    }

    private GradientDrawable createDashedFrameDrawable(int fillColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dpToPx(FRAME_CORNER_RADIUS_DP));
        drawable.setStroke(
                Math.max(1, Math.round(dpToPx(FRAME_STROKE_WIDTH_DP))),
                getCurrentFrameStrokeColor(),
                dpToPx(FRAME_DASH_WIDTH_DP),
                dpToPx(FRAME_DASH_GAP_DP)
        );
        return drawable;
    }

    private void refreshFrameAppearance() {
        if (dropZoneAttachPhoto != null) {
            dropZoneAttachPhoto.setBackground(createDashedFrameDrawable(getCurrentFrameFillColor()));
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.putExtra(Intent.EXTRA_LOCAL_ONLY, true);
        try {
            startActivityForResult(
                    Intent.createChooser(intent, "إرفاق صورة الزائر"),
                    REQ_PICK_VISITOR_PHOTO
            );
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح منتقي الصور", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_VISITOR_PHOTO && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedPhotoUri = data.getData();
            if (isStep1UploadActive) {
                syncSelectedPhotoPreview();
            }
        }
    }

    private void syncSelectedPhotoPreview() {
        boolean hasPhoto = selectedPhotoUri != null;

        refreshFrameAppearance();

        if (ivSelectedVisitorPhoto != null) {
            ivSelectedVisitorPhoto.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
            if (hasPhoto) {
                ivSelectedVisitorPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Bitmap bitmap = decodeSampledBitmap(selectedPhotoUri, MAX_PREVIEW_SIDE_PX);
                if (bitmap != null) {
                    ivSelectedVisitorPhoto.setImageBitmap(bitmap);
                } else {
                    ivSelectedVisitorPhoto.setImageURI(selectedPhotoUri);
                }
            } else {
                ivSelectedVisitorPhoto.setImageDrawable(null);
            }
        }

        if (emptyDropZonePlaceholder != null) {
            emptyDropZonePlaceholder.setVisibility(hasPhoto ? View.GONE : View.VISIBLE);
        }

        if (btnContinueUpload != null) {
            btnContinueUpload.setEnabled(hasPhoto);
            btnContinueUpload.setAlpha(hasPhoto ? 1.0f : 0.55f);
        }
    }

    @Nullable
    private Bitmap decodeSampledBitmap(@NonNull Uri uri, int maxSide) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;

            InputStream boundsStream = getContentResolver().openInputStream(uri);
            if (boundsStream == null) return null;
            try {
                BitmapFactory.decodeStream(boundsStream, null, options);
            } finally {
                boundsStream.close();
            }

            if (options.outWidth <= 0 || options.outHeight <= 0) return null;

            int sampleSize = 1;
            while ((options.outWidth / sampleSize) > maxSide || (options.outHeight / sampleSize) > maxSide) {
                sampleSize *= 2;
            }

            BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
            decodeOptions.inSampleSize = sampleSize;
            decodeOptions.inPreferredConfig = Bitmap.Config.ARGB_8888;

            InputStream decodeStream = getContentResolver().openInputStream(uri);
            if (decodeStream == null) return null;
            try {
                return BitmapFactory.decodeStream(decodeStream, null, decodeOptions);
            } finally {
                decodeStream.close();
            }
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }

    private float dpToPx(float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        );
    }

    private void clearStep1References() {
        dropZoneAttachPhoto = null;
        ivSelectedVisitorPhoto = null;
        ivUploadIcon = null;
        emptyDropZonePlaceholder = null;
        btnContinueUpload = null;
    }

    private void showServiceInfoDialog() {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
                .setTitle("معلومات الخدمة")
                .setMessage("تتيح خدمة تحديث صورة الزائر رفع صورة واضحة ومطابقة للمتطلبات لإتمام طلب التحديث بسهولة.")
                .setPositiveButton("حسناً", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    @Override
    public void onBackPressed() {
        if (isStep1UploadActive) {
            bindRequestsScreen();
        } else {
            super.onBackPressed();
        }
    }

    private void configureLightStatusBar() {
        Window window = getWindow();
        if (window == null) return;

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.WHITE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            if (decor != null) {
                int flags = decor.getSystemUiVisibility();
                decor.setSystemUiVisibility(flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
    }

    private static final class RoundedCornerOutlineProvider extends ViewOutlineProvider {
        private final float radiusPx;

        RoundedCornerOutlineProvider(float radiusPx) {
            this.radiusPx = radiusPx;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
        }
    }
}
