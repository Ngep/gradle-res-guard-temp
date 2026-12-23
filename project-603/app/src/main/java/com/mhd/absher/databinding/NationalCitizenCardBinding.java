// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class NationalCitizenCardBinding {
    public final RelativeLayout rootView;
    public final RelativeLayout documentCardCitizen;
    public final RelativeLayout relativelayout6;
    public final ImageView imgCitizenCardBg;
    public final ImageView imgCitizenUserPhoto;
    public final FrameLayout frameLayout4;
    public final ImageView imgCitizenQrcode;
    public final TextView tvCitizenCopyNumber;
    public final TextView tvCitizenNameAr;
    public final TextView tvCitizenNameEn;
    public final TextView tvCitizenIdNumber;
    public final TextView tvCitizenIdNumberEn;
    public final TextView tvCitizenBirthDate;
    public final TextView tvCitizenBirthDateEn;
    public final TextView tvCitizenExpiryDate;
    public final TextView tvCitizenExpiryDateEn;
    public final TextView tvCitizenBirthPlace;

    private NationalCitizenCardBinding(RelativeLayout rootView, RelativeLayout documentCardCitizen, RelativeLayout relativelayout6, ImageView imgCitizenCardBg, ImageView imgCitizenUserPhoto, FrameLayout frameLayout4, ImageView imgCitizenQrcode, TextView tvCitizenCopyNumber, TextView tvCitizenNameAr, TextView tvCitizenNameEn, TextView tvCitizenIdNumber, TextView tvCitizenIdNumberEn, TextView tvCitizenBirthDate, TextView tvCitizenBirthDateEn, TextView tvCitizenExpiryDate, TextView tvCitizenExpiryDateEn, TextView tvCitizenBirthPlace) {
        this.rootView = rootView;
        this.documentCardCitizen = documentCardCitizen;
        this.relativelayout6 = relativelayout6;
        this.imgCitizenCardBg = imgCitizenCardBg;
        this.imgCitizenUserPhoto = imgCitizenUserPhoto;
        this.frameLayout4 = frameLayout4;
        this.imgCitizenQrcode = imgCitizenQrcode;
        this.tvCitizenCopyNumber = tvCitizenCopyNumber;
        this.tvCitizenNameAr = tvCitizenNameAr;
        this.tvCitizenNameEn = tvCitizenNameEn;
        this.tvCitizenIdNumber = tvCitizenIdNumber;
        this.tvCitizenIdNumberEn = tvCitizenIdNumberEn;
        this.tvCitizenBirthDate = tvCitizenBirthDate;
        this.tvCitizenBirthDateEn = tvCitizenBirthDateEn;
        this.tvCitizenExpiryDate = tvCitizenExpiryDate;
        this.tvCitizenExpiryDateEn = tvCitizenExpiryDateEn;
        this.tvCitizenBirthPlace = tvCitizenBirthPlace;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static NationalCitizenCardBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NationalCitizenCardBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.national_citizen_card, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static NationalCitizenCardBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        RelativeLayout documentCardCitizen = findChildViewById(view, R.id.documentCardCitizen);
        RelativeLayout relativelayout6 = findChildViewById(view, R.id.relativelayout6);
        ImageView imgCitizenCardBg = findChildViewById(view, R.id.img_citizen_card_bg);
        ImageView imgCitizenUserPhoto = findChildViewById(view, R.id.img_citizen_user_photo);
        FrameLayout frameLayout4 = findChildViewById(view, R.id.frame_layout4);
        ImageView imgCitizenQrcode = findChildViewById(view, R.id.img_citizen_qrcode);
        TextView tvCitizenCopyNumber = findChildViewById(view, R.id.tv_citizen_copy_number);
        TextView tvCitizenNameAr = findChildViewById(view, R.id.tv_citizen_name_ar);
        TextView tvCitizenNameEn = findChildViewById(view, R.id.tv_citizen_name_en);
        TextView tvCitizenIdNumber = findChildViewById(view, R.id.tv_citizen_id_number);
        TextView tvCitizenIdNumberEn = findChildViewById(view, R.id.tv_citizen_id_number_en);
        TextView tvCitizenBirthDate = findChildViewById(view, R.id.tv_citizen_birth_date);
        TextView tvCitizenBirthDateEn = findChildViewById(view, R.id.tv_citizen_birth_date_en);
        TextView tvCitizenExpiryDate = findChildViewById(view, R.id.tv_citizen_expiry_date);
        TextView tvCitizenExpiryDateEn = findChildViewById(view, R.id.tv_citizen_expiry_date_en);
        TextView tvCitizenBirthPlace = findChildViewById(view, R.id.tv_citizen_birth_place);

        if (documentCardCitizen == null || relativelayout6 == null || imgCitizenCardBg == null || imgCitizenUserPhoto == null || frameLayout4 == null || imgCitizenQrcode == null || tvCitizenCopyNumber == null || tvCitizenNameAr == null || tvCitizenNameEn == null || tvCitizenIdNumber == null || tvCitizenIdNumberEn == null || tvCitizenBirthDate == null || tvCitizenBirthDateEn == null || tvCitizenExpiryDate == null || tvCitizenExpiryDateEn == null || tvCitizenBirthPlace == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new NationalCitizenCardBinding(rootView, documentCardCitizen, relativelayout6, imgCitizenCardBg, imgCitizenUserPhoto, frameLayout4, imgCitizenQrcode, tvCitizenCopyNumber, tvCitizenNameAr, tvCitizenNameEn, tvCitizenIdNumber, tvCitizenIdNumberEn, tvCitizenBirthDate, tvCitizenBirthDateEn, tvCitizenExpiryDate, tvCitizenExpiryDateEn, tvCitizenBirthPlace);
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