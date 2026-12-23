// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class VerificationRequestsBinding {
    public final RelativeLayout rootView;
    public final RelativeLayout topBarVerification;
    public final ImageView btnCloseVerification;
    public final TextView tvVerificationTitle;
    public final LinearLayout linear2;
    public final ImageView imgFingerprint;
    public final TextView tvNoPendingTitle;
    public final TextView tvNoPendingSub;

    private VerificationRequestsBinding(RelativeLayout rootView, RelativeLayout topBarVerification, ImageView btnCloseVerification, TextView tvVerificationTitle, LinearLayout linear2, ImageView imgFingerprint, TextView tvNoPendingTitle, TextView tvNoPendingSub) {
        this.rootView = rootView;
        this.topBarVerification = topBarVerification;
        this.btnCloseVerification = btnCloseVerification;
        this.tvVerificationTitle = tvVerificationTitle;
        this.linear2 = linear2;
        this.imgFingerprint = imgFingerprint;
        this.tvNoPendingTitle = tvNoPendingTitle;
        this.tvNoPendingSub = tvNoPendingSub;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static VerificationRequestsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static VerificationRequestsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.verification_requests, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static VerificationRequestsBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        RelativeLayout topBarVerification = findChildViewById(view, R.id.topBarVerification);
        ImageView btnCloseVerification = findChildViewById(view, R.id.btnCloseVerification);
        TextView tvVerificationTitle = findChildViewById(view, R.id.tvVerificationTitle);
        LinearLayout linear2 = findChildViewById(view, R.id.linear2);
        ImageView imgFingerprint = findChildViewById(view, R.id.imgFingerprint);
        TextView tvNoPendingTitle = findChildViewById(view, R.id.tvNoPendingTitle);
        TextView tvNoPendingSub = findChildViewById(view, R.id.tvNoPendingSub);

        if (topBarVerification == null || btnCloseVerification == null || tvVerificationTitle == null || linear2 == null || imgFingerprint == null || tvNoPendingTitle == null || tvNoPendingSub == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new VerificationRequestsBinding(rootView, topBarVerification, btnCloseVerification, tvVerificationTitle, linear2, imgFingerprint, tvNoPendingTitle, tvNoPendingSub);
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