// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class OtpBinding {
    public final RelativeLayout rootView;
    public final ScrollView vscroll4;
    public final LinearLayout linear55;
    public final RelativeLayout otpTopBar;
    public final ImageView btnBack;
    public final LinearLayout otpLogosRow;
    public final ImageView imgAbsherLogo;
    public final ImageView imgEmblemLogo;
    public final TextView textview16;
    public final TextView tvOtpMessage;
    public final LinearLayout linear56;
    public final EditText etCode1;
    public final EditText etCode2;
    public final EditText etCode3;
    public final EditText etCode4;
    public final TextView tvOtpError;
    public final TextView tvTimer;
    public final Button btnResend;

    private OtpBinding(RelativeLayout rootView, ScrollView vscroll4, LinearLayout linear55, RelativeLayout otpTopBar, ImageView btnBack, LinearLayout otpLogosRow, ImageView imgAbsherLogo, ImageView imgEmblemLogo, TextView textview16, TextView tvOtpMessage, LinearLayout linear56, EditText etCode1, EditText etCode2, EditText etCode3, EditText etCode4, TextView tvOtpError, TextView tvTimer, Button btnResend) {
        this.rootView = rootView;
        this.vscroll4 = vscroll4;
        this.linear55 = linear55;
        this.otpTopBar = otpTopBar;
        this.btnBack = btnBack;
        this.otpLogosRow = otpLogosRow;
        this.imgAbsherLogo = imgAbsherLogo;
        this.imgEmblemLogo = imgEmblemLogo;
        this.textview16 = textview16;
        this.tvOtpMessage = tvOtpMessage;
        this.linear56 = linear56;
        this.etCode1 = etCode1;
        this.etCode2 = etCode2;
        this.etCode3 = etCode3;
        this.etCode4 = etCode4;
        this.tvOtpError = tvOtpError;
        this.tvTimer = tvTimer;
        this.btnResend = btnResend;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static OtpBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static OtpBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.otp, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static OtpBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        ScrollView vscroll4 = findChildViewById(view, R.id.vscroll4);
        LinearLayout linear55 = findChildViewById(view, R.id.linear55);
        RelativeLayout otpTopBar = findChildViewById(view, R.id.otpTopBar);
        ImageView btnBack = findChildViewById(view, R.id.btnBack);
        LinearLayout otpLogosRow = findChildViewById(view, R.id.otpLogosRow);
        ImageView imgAbsherLogo = findChildViewById(view, R.id.imgAbsherLogo);
        ImageView imgEmblemLogo = findChildViewById(view, R.id.imgEmblemLogo);
        TextView textview16 = findChildViewById(view, R.id.textview16);
        TextView tvOtpMessage = findChildViewById(view, R.id.tvOtpMessage);
        LinearLayout linear56 = findChildViewById(view, R.id.linear56);
        EditText etCode1 = findChildViewById(view, R.id.etCode1);
        EditText etCode2 = findChildViewById(view, R.id.etCode2);
        EditText etCode3 = findChildViewById(view, R.id.etCode3);
        EditText etCode4 = findChildViewById(view, R.id.etCode4);
        TextView tvOtpError = findChildViewById(view, R.id.tvOtpError);
        TextView tvTimer = findChildViewById(view, R.id.tvTimer);
        Button btnResend = findChildViewById(view, R.id.btnResend);

        if (vscroll4 == null || linear55 == null || otpTopBar == null || btnBack == null || otpLogosRow == null || imgAbsherLogo == null || imgEmblemLogo == null || textview16 == null || tvOtpMessage == null || linear56 == null || etCode1 == null || etCode2 == null || etCode3 == null || etCode4 == null || tvOtpError == null || tvTimer == null || btnResend == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new OtpBinding(rootView, vscroll4, linear55, otpTopBar, btnBack, otpLogosRow, imgAbsherLogo, imgEmblemLogo, textview16, tvOtpMessage, linear56, etCode1, etCode2, etCode3, etCode4, tvOtpError, tvTimer, btnResend);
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