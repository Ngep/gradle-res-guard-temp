// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class PassportBinding {
    public final RelativeLayout rootPassport;
    public final ImageView ivPassport;
    public final RelativeLayout topBarPassport;
    public final TextView ivBack;
    public final TextView tvPassportTitle;

    private PassportBinding(RelativeLayout rootPassport, ImageView ivPassport, RelativeLayout topBarPassport, TextView ivBack, TextView tvPassportTitle) {
        this.rootPassport = rootPassport;
        this.ivPassport = ivPassport;
        this.topBarPassport = topBarPassport;
        this.ivBack = ivBack;
        this.tvPassportTitle = tvPassportTitle;
    }

    public RelativeLayout getRoot() {
        return rootPassport;
    }

    public static PassportBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static PassportBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.passport, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static PassportBinding bind(View view) {
        RelativeLayout rootPassport = (RelativeLayout) view;
        ImageView ivPassport = findChildViewById(view, R.id.ivPassport);
        RelativeLayout topBarPassport = findChildViewById(view, R.id.topBarPassport);
        TextView ivBack = findChildViewById(view, R.id.ivBack);
        TextView tvPassportTitle = findChildViewById(view, R.id.tvPassportTitle);

        if (ivPassport == null || topBarPassport == null || ivBack == null || tvPassportTitle == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new PassportBinding(rootPassport, ivPassport, topBarPassport, ivBack, tvPassportTitle);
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