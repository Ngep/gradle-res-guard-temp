// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewpager2.widget.ViewPager2;

public final class NationalIdBinding {
    public final RelativeLayout rootView;
    public final ViewPager2 viewPagerId;
    public final TextView tvUpdateText;
    public final ImageView btnClose;

    private NationalIdBinding(RelativeLayout rootView, ViewPager2 viewPagerId, TextView tvUpdateText, ImageView btnClose) {
        this.rootView = rootView;
        this.viewPagerId = viewPagerId;
        this.tvUpdateText = tvUpdateText;
        this.btnClose = btnClose;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static NationalIdBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NationalIdBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.national_id, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static NationalIdBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        ViewPager2 viewPagerId = findChildViewById(view, R.id.viewPagerId);
        TextView tvUpdateText = findChildViewById(view, R.id.tvUpdateText);
        ImageView btnClose = findChildViewById(view, R.id.btnClose);

        if (viewPagerId == null || tvUpdateText == null || btnClose == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new NationalIdBinding(rootView, viewPagerId, tvUpdateText, btnClose);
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