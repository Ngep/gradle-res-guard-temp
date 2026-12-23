// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

public final class NationalIdCardBinding {
    public final RelativeLayout rootView;
    public final CardView documentCard1;
    public final RelativeLayout relativelayout28;
    public final ImageView ivDocument1Background;
    public final TextView tvCardCopyNumber;
    public final ImageView imageviewIdPhoto;
    public final FrameLayout frameQrcode;
    public final ImageView imageviewQrcode;
    public final ImageView imageviewQrLogo;
    public final TextView tvCardNameHome;
    public final TextView tvCardIdHome;
    public final TextView tvCardBirthDate;
    public final TextView tvCardExpiryDate;
    public final TextView tvCardBirthPlace;
    public final TextView tvCardReligion;
    public final TextView tvCardNationality;
    public final TextView tvCardProfession;
    public final TextView tvCardEmployerId;
    public final TextView tvCardIssuePlace;
    public final TextView tvCardEmployerName;
    public final TextView tvCardNameEn;

    private NationalIdCardBinding(RelativeLayout rootView, CardView documentCard1, RelativeLayout relativelayout28, ImageView ivDocument1Background, TextView tvCardCopyNumber, ImageView imageviewIdPhoto, FrameLayout frameQrcode, ImageView imageviewQrcode, ImageView imageviewQrLogo, TextView tvCardNameHome, TextView tvCardIdHome, TextView tvCardBirthDate, TextView tvCardExpiryDate, TextView tvCardBirthPlace, TextView tvCardReligion, TextView tvCardNationality, TextView tvCardProfession, TextView tvCardEmployerId, TextView tvCardIssuePlace, TextView tvCardEmployerName, TextView tvCardNameEn) {
        this.rootView = rootView;
        this.documentCard1 = documentCard1;
        this.relativelayout28 = relativelayout28;
        this.ivDocument1Background = ivDocument1Background;
        this.tvCardCopyNumber = tvCardCopyNumber;
        this.imageviewIdPhoto = imageviewIdPhoto;
        this.frameQrcode = frameQrcode;
        this.imageviewQrcode = imageviewQrcode;
        this.imageviewQrLogo = imageviewQrLogo;
        this.tvCardNameHome = tvCardNameHome;
        this.tvCardIdHome = tvCardIdHome;
        this.tvCardBirthDate = tvCardBirthDate;
        this.tvCardExpiryDate = tvCardExpiryDate;
        this.tvCardBirthPlace = tvCardBirthPlace;
        this.tvCardReligion = tvCardReligion;
        this.tvCardNationality = tvCardNationality;
        this.tvCardProfession = tvCardProfession;
        this.tvCardEmployerId = tvCardEmployerId;
        this.tvCardIssuePlace = tvCardIssuePlace;
        this.tvCardEmployerName = tvCardEmployerName;
        this.tvCardNameEn = tvCardNameEn;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static NationalIdCardBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NationalIdCardBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.national_id_card, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static NationalIdCardBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        CardView documentCard1 = findChildViewById(view, R.id.documentCard1);
        RelativeLayout relativelayout28 = findChildViewById(view, R.id.relativelayout28);
        ImageView ivDocument1Background = findChildViewById(view, R.id.ivDocument1Background);
        TextView tvCardCopyNumber = findChildViewById(view, R.id.tvCardCopyNumber);
        ImageView imageviewIdPhoto = findChildViewById(view, R.id.imageview_id_photo);
        FrameLayout frameQrcode = findChildViewById(view, R.id.frame_qrcode);
        ImageView imageviewQrcode = findChildViewById(view, R.id.imageview_qrcode);
        ImageView imageviewQrLogo = findChildViewById(view, R.id.imageview_qr_logo);
        TextView tvCardNameHome = findChildViewById(view, R.id.tvCardNameHome);
        TextView tvCardIdHome = findChildViewById(view, R.id.tvCardIdHome);
        TextView tvCardBirthDate = findChildViewById(view, R.id.tvCardBirthDate);
        TextView tvCardExpiryDate = findChildViewById(view, R.id.tvCardExpiryDate);
        TextView tvCardBirthPlace = findChildViewById(view, R.id.tvCardBirthPlace);
        TextView tvCardReligion = findChildViewById(view, R.id.tvCardReligion);
        TextView tvCardNationality = findChildViewById(view, R.id.tvCardNationality);
        TextView tvCardProfession = findChildViewById(view, R.id.tvCardProfession);
        TextView tvCardEmployerId = findChildViewById(view, R.id.tvCardEmployerId);
        TextView tvCardIssuePlace = findChildViewById(view, R.id.tvCardIssuePlace);
        TextView tvCardEmployerName = findChildViewById(view, R.id.tvCardEmployerName);
        TextView tvCardNameEn = findChildViewById(view, R.id.tvCardNameEn);

        if (documentCard1 == null || relativelayout28 == null || ivDocument1Background == null || tvCardCopyNumber == null || imageviewIdPhoto == null || frameQrcode == null || imageviewQrcode == null || imageviewQrLogo == null || tvCardNameHome == null || tvCardIdHome == null || tvCardBirthDate == null || tvCardExpiryDate == null || tvCardBirthPlace == null || tvCardReligion == null || tvCardNationality == null || tvCardProfession == null || tvCardEmployerId == null || tvCardIssuePlace == null || tvCardEmployerName == null || tvCardNameEn == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new NationalIdCardBinding(rootView, documentCard1, relativelayout28, ivDocument1Background, tvCardCopyNumber, imageviewIdPhoto, frameQrcode, imageviewQrcode, imageviewQrLogo, tvCardNameHome, tvCardIdHome, tvCardBirthDate, tvCardExpiryDate, tvCardBirthPlace, tvCardReligion, tvCardNationality, tvCardProfession, tvCardEmployerId, tvCardIssuePlace, tvCardEmployerName, tvCardNameEn);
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