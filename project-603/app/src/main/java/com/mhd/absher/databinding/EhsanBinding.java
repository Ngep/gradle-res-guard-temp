// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class EhsanBinding {
    public final RelativeLayout rootView;
    public final ImageView imageview4;
    public final LinearLayout linear3;
    public final FrameLayout frameLayout4;
    public final ImageView imageview3;
    public final TextView textview5;
    public final TextView textview6;
    public final RelativeLayout topHeaderEhsan;
    public final ImageView btnBackEhsan;
    public final TextView textview4;

    private EhsanBinding(RelativeLayout rootView, ImageView imageview4, LinearLayout linear3, FrameLayout frameLayout4, ImageView imageview3, TextView textview5, TextView textview6, RelativeLayout topHeaderEhsan, ImageView btnBackEhsan, TextView textview4) {
        this.rootView = rootView;
        this.imageview4 = imageview4;
        this.linear3 = linear3;
        this.frameLayout4 = frameLayout4;
        this.imageview3 = imageview3;
        this.textview5 = textview5;
        this.textview6 = textview6;
        this.topHeaderEhsan = topHeaderEhsan;
        this.btnBackEhsan = btnBackEhsan;
        this.textview4 = textview4;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static EhsanBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static EhsanBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.ehsan, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static EhsanBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        ImageView imageview4 = findChildViewById(view, R.id.imageview4);
        LinearLayout linear3 = findChildViewById(view, R.id.linear3);
        FrameLayout frameLayout4 = findChildViewById(view, R.id.frame_layout4);
        ImageView imageview3 = findChildViewById(view, R.id.imageview3);
        TextView textview5 = findChildViewById(view, R.id.textview5);
        TextView textview6 = findChildViewById(view, R.id.textview6);
        RelativeLayout topHeaderEhsan = findChildViewById(view, R.id.topHeaderEhsan);
        ImageView btnBackEhsan = findChildViewById(view, R.id.btnBackEhsan);
        TextView textview4 = findChildViewById(view, R.id.textview4);

        if (imageview4 == null || linear3 == null || frameLayout4 == null || imageview3 == null || textview5 == null || textview6 == null || topHeaderEhsan == null || btnBackEhsan == null || textview4 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new EhsanBinding(rootView, imageview4, linear3, frameLayout4, imageview3, textview5, textview6, topHeaderEhsan, btnBackEhsan, textview4);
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