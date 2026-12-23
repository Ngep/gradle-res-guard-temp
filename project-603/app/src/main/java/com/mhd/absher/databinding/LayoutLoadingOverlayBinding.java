// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import pl.droidsonroids.gif.GifImageView;

public final class LayoutLoadingOverlayBinding {
    public final RelativeLayout layoutLoadingOverlay;
    public final GifImageView gifLoadingAnimation;

    private LayoutLoadingOverlayBinding(RelativeLayout layoutLoadingOverlay, GifImageView gifLoadingAnimation) {
        this.layoutLoadingOverlay = layoutLoadingOverlay;
        this.gifLoadingAnimation = gifLoadingAnimation;
    }

    public RelativeLayout getRoot() {
        return layoutLoadingOverlay;
    }

    public static LayoutLoadingOverlayBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static LayoutLoadingOverlayBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.layout_loading_overlay, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static LayoutLoadingOverlayBinding bind(View view) {
        RelativeLayout layoutLoadingOverlay = (RelativeLayout) view;
        GifImageView gifLoadingAnimation = findChildViewById(view, R.id.gifLoadingAnimation);

        if (gifLoadingAnimation == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new LayoutLoadingOverlayBinding(layoutLoadingOverlay, gifLoadingAnimation);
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