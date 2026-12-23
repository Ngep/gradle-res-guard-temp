// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;

public final class NationalBarcodeCardBinding {
    public final RelativeLayout rootView;
    public final RelativeLayout relativelayout12;
    public final FrameLayout frameLayout2;
    public final ImageView imageview12;
    public final ImageView imageviewQrLogo;

    private NationalBarcodeCardBinding(RelativeLayout rootView, RelativeLayout relativelayout12, FrameLayout frameLayout2, ImageView imageview12, ImageView imageviewQrLogo) {
        this.rootView = rootView;
        this.relativelayout12 = relativelayout12;
        this.frameLayout2 = frameLayout2;
        this.imageview12 = imageview12;
        this.imageviewQrLogo = imageviewQrLogo;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static NationalBarcodeCardBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NationalBarcodeCardBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.national_barcode_card, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static NationalBarcodeCardBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        RelativeLayout relativelayout12 = findChildViewById(view, R.id.relativelayout12);
        FrameLayout frameLayout2 = findChildViewById(view, R.id.frame_layout2);
        ImageView imageview12 = findChildViewById(view, R.id.imageview12);
        ImageView imageviewQrLogo = findChildViewById(view, R.id.imageview_qr_logo);

        if (relativelayout12 == null || frameLayout2 == null || imageview12 == null || imageviewQrLogo == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new NationalBarcodeCardBinding(rootView, relativelayout12, frameLayout2, imageview12, imageviewQrLogo);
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