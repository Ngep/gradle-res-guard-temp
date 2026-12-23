// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatButton;

public final class VisitorPhotoUploadStep1Binding {
    public final RelativeLayout visitorUploadRoot;
    public final RelativeLayout uploadTopBar;
    public final ImageButton btnBackUploadStep1;
    public final TextView tvUploadScreenTitle;
    public final ScrollView scrollUploadBody;
    public final LinearLayout uploadContentContainer;
    public final TextView tvStepIndicator;
    public final TextView tvAttachSectionHeading;
    public final LinearLayout cardMoreInfoNotice;
    public final ImageView ivMoreInfoIcon;
    public final TextView tvMoreInfoText;
    public final LinearLayout cardVisitorPhotoBox;
    public final TextView tvPhotoCardTitle;
    public final TextView tvPhotoCardHint;
    public final FrameLayout dropZoneAttachPhoto;
    public final ImageView ivSelectedVisitorPhoto;
    public final LinearLayout emptyDropZonePlaceholder;
    public final ImageView ivUploadIcon;
    public final TextView tvDropZoneLabel;
    public final LinearLayout bottomUploadActionBar;
    public final AppCompatButton btnContinueUpload;

    private VisitorPhotoUploadStep1Binding(RelativeLayout visitorUploadRoot, RelativeLayout uploadTopBar, ImageButton btnBackUploadStep1, TextView tvUploadScreenTitle, ScrollView scrollUploadBody, LinearLayout uploadContentContainer, TextView tvStepIndicator, TextView tvAttachSectionHeading, LinearLayout cardMoreInfoNotice, ImageView ivMoreInfoIcon, TextView tvMoreInfoText, LinearLayout cardVisitorPhotoBox, TextView tvPhotoCardTitle, TextView tvPhotoCardHint, FrameLayout dropZoneAttachPhoto, ImageView ivSelectedVisitorPhoto, LinearLayout emptyDropZonePlaceholder, ImageView ivUploadIcon, TextView tvDropZoneLabel, LinearLayout bottomUploadActionBar, AppCompatButton btnContinueUpload) {
        this.visitorUploadRoot = visitorUploadRoot;
        this.uploadTopBar = uploadTopBar;
        this.btnBackUploadStep1 = btnBackUploadStep1;
        this.tvUploadScreenTitle = tvUploadScreenTitle;
        this.scrollUploadBody = scrollUploadBody;
        this.uploadContentContainer = uploadContentContainer;
        this.tvStepIndicator = tvStepIndicator;
        this.tvAttachSectionHeading = tvAttachSectionHeading;
        this.cardMoreInfoNotice = cardMoreInfoNotice;
        this.ivMoreInfoIcon = ivMoreInfoIcon;
        this.tvMoreInfoText = tvMoreInfoText;
        this.cardVisitorPhotoBox = cardVisitorPhotoBox;
        this.tvPhotoCardTitle = tvPhotoCardTitle;
        this.tvPhotoCardHint = tvPhotoCardHint;
        this.dropZoneAttachPhoto = dropZoneAttachPhoto;
        this.ivSelectedVisitorPhoto = ivSelectedVisitorPhoto;
        this.emptyDropZonePlaceholder = emptyDropZonePlaceholder;
        this.ivUploadIcon = ivUploadIcon;
        this.tvDropZoneLabel = tvDropZoneLabel;
        this.bottomUploadActionBar = bottomUploadActionBar;
        this.btnContinueUpload = btnContinueUpload;
    }

    public RelativeLayout getRoot() {
        return visitorUploadRoot;
    }

    public static VisitorPhotoUploadStep1Binding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static VisitorPhotoUploadStep1Binding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.visitor_photo_upload_step1, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static VisitorPhotoUploadStep1Binding bind(View view) {
        RelativeLayout visitorUploadRoot = (RelativeLayout) view;
        RelativeLayout uploadTopBar = findChildViewById(view, R.id.uploadTopBar);
        ImageButton btnBackUploadStep1 = findChildViewById(view, R.id.btnBackUploadStep1);
        TextView tvUploadScreenTitle = findChildViewById(view, R.id.tvUploadScreenTitle);
        ScrollView scrollUploadBody = findChildViewById(view, R.id.scrollUploadBody);
        LinearLayout uploadContentContainer = findChildViewById(view, R.id.uploadContentContainer);
        TextView tvStepIndicator = findChildViewById(view, R.id.tvStepIndicator);
        TextView tvAttachSectionHeading = findChildViewById(view, R.id.tvAttachSectionHeading);
        LinearLayout cardMoreInfoNotice = findChildViewById(view, R.id.cardMoreInfoNotice);
        ImageView ivMoreInfoIcon = findChildViewById(view, R.id.ivMoreInfoIcon);
        TextView tvMoreInfoText = findChildViewById(view, R.id.tvMoreInfoText);
        LinearLayout cardVisitorPhotoBox = findChildViewById(view, R.id.cardVisitorPhotoBox);
        TextView tvPhotoCardTitle = findChildViewById(view, R.id.tvPhotoCardTitle);
        TextView tvPhotoCardHint = findChildViewById(view, R.id.tvPhotoCardHint);
        FrameLayout dropZoneAttachPhoto = findChildViewById(view, R.id.dropZoneAttachPhoto);
        ImageView ivSelectedVisitorPhoto = findChildViewById(view, R.id.ivSelectedVisitorPhoto);
        LinearLayout emptyDropZonePlaceholder = findChildViewById(view, R.id.emptyDropZonePlaceholder);
        ImageView ivUploadIcon = findChildViewById(view, R.id.ivUploadIcon);
        TextView tvDropZoneLabel = findChildViewById(view, R.id.tvDropZoneLabel);
        LinearLayout bottomUploadActionBar = findChildViewById(view, R.id.bottomUploadActionBar);
        AppCompatButton btnContinueUpload = findChildViewById(view, R.id.btnContinueUpload);

        if (uploadTopBar == null || btnBackUploadStep1 == null || tvUploadScreenTitle == null || scrollUploadBody == null || uploadContentContainer == null || tvStepIndicator == null || tvAttachSectionHeading == null || cardMoreInfoNotice == null || ivMoreInfoIcon == null || tvMoreInfoText == null || cardVisitorPhotoBox == null || tvPhotoCardTitle == null || tvPhotoCardHint == null || dropZoneAttachPhoto == null || ivSelectedVisitorPhoto == null || emptyDropZonePlaceholder == null || ivUploadIcon == null || tvDropZoneLabel == null || bottomUploadActionBar == null || btnContinueUpload == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new VisitorPhotoUploadStep1Binding(visitorUploadRoot, uploadTopBar, btnBackUploadStep1, tvUploadScreenTitle, scrollUploadBody, uploadContentContainer, tvStepIndicator, tvAttachSectionHeading, cardMoreInfoNotice, ivMoreInfoIcon, tvMoreInfoText, cardVisitorPhotoBox, tvPhotoCardTitle, tvPhotoCardHint, dropZoneAttachPhoto, ivSelectedVisitorPhoto, emptyDropZonePlaceholder, ivUploadIcon, tvDropZoneLabel, bottomUploadActionBar, btnContinueUpload);
    }

    private static <T extends View> T findChildViewById(View rootView, int id) {
         if (rootView instanceof ViewGroup) {
              ViewGroup rootViewGroup = (ViewGroup) rootView;
              for (int i = 0; i < rootViewGroup.getChildCount(); i++) {
                   T view = rootViewGroup.getChildAt(i).findViewById(id);
                   if (view != null) return view;
              }
         }
         return null;
    }
}