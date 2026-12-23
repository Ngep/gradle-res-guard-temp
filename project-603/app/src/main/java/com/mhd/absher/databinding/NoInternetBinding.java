// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class NoInternetBinding {
    public final RelativeLayout rootNoInternet;
    public final LinearLayout cardNoInternet;
    public final ImageView ivWarningNoInternet;
    public final TextView textview79;
    public final TextView textview80;
    public final TextView btnOkNoInternet;

    private NoInternetBinding(RelativeLayout rootNoInternet, LinearLayout cardNoInternet, ImageView ivWarningNoInternet, TextView textview79, TextView textview80, TextView btnOkNoInternet) {
        this.rootNoInternet = rootNoInternet;
        this.cardNoInternet = cardNoInternet;
        this.ivWarningNoInternet = ivWarningNoInternet;
        this.textview79 = textview79;
        this.textview80 = textview80;
        this.btnOkNoInternet = btnOkNoInternet;
    }

    public RelativeLayout getRoot() {
        return rootNoInternet;
    }

    public static NoInternetBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NoInternetBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.no_internet, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static NoInternetBinding bind(View view) {
        RelativeLayout rootNoInternet = (RelativeLayout) view;
        LinearLayout cardNoInternet = findChildViewById(view, R.id.cardNoInternet);
        ImageView ivWarningNoInternet = findChildViewById(view, R.id.ivWarningNoInternet);
        TextView textview79 = findChildViewById(view, R.id.textview79);
        TextView textview80 = findChildViewById(view, R.id.textview80);
        TextView btnOkNoInternet = findChildViewById(view, R.id.btnOkNoInternet);

        if (cardNoInternet == null || ivWarningNoInternet == null || textview79 == null || textview80 == null || btnOkNoInternet == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new NoInternetBinding(rootNoInternet, cardNoInternet, ivWarningNoInternet, textview79, textview80, btnOkNoInternet);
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