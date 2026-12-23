// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class SplashBinding {
    public final RelativeLayout rootView;
    public final LinearLayout linear4;
    public final ImageView ivSplashLogo;
    public final TextView tvSplashAbsher;

    private SplashBinding(RelativeLayout rootView, LinearLayout linear4, ImageView ivSplashLogo, TextView tvSplashAbsher) {
        this.rootView = rootView;
        this.linear4 = linear4;
        this.ivSplashLogo = ivSplashLogo;
        this.tvSplashAbsher = tvSplashAbsher;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static SplashBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SplashBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.splash, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static SplashBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        LinearLayout linear4 = findChildViewById(view, R.id.linear4);
        ImageView ivSplashLogo = findChildViewById(view, R.id.ivSplashLogo);
        TextView tvSplashAbsher = findChildViewById(view, R.id.tvSplashAbsher);

        if (linear4 == null || ivSplashLogo == null || tvSplashAbsher == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new SplashBinding(rootView, linear4, ivSplashLogo, tvSplashAbsher);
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