// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

public final class ServicePlaceholderBinding {
    public final LinearLayout rootView;
    public final ImageView ivServiceIcon;
    public final Space space95;
    public final TextView tvMainMessage;
    public final Space space96;
    public final TextView tvSubMessage;

    private ServicePlaceholderBinding(LinearLayout rootView, ImageView ivServiceIcon, Space space95, TextView tvMainMessage, Space space96, TextView tvSubMessage) {
        this.rootView = rootView;
        this.ivServiceIcon = ivServiceIcon;
        this.space95 = space95;
        this.tvMainMessage = tvMainMessage;
        this.space96 = space96;
        this.tvSubMessage = tvSubMessage;
    }

    public LinearLayout getRoot() {
        return rootView;
    }

    public static ServicePlaceholderBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ServicePlaceholderBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.service_placeholder, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static ServicePlaceholderBinding bind(View view) {
        LinearLayout rootView = (LinearLayout) view;
        ImageView ivServiceIcon = findChildViewById(view, R.id.ivServiceIcon);
        Space space95 = findChildViewById(view, R.id.space95);
        TextView tvMainMessage = findChildViewById(view, R.id.tvMainMessage);
        Space space96 = findChildViewById(view, R.id.space96);
        TextView tvSubMessage = findChildViewById(view, R.id.tvSubMessage);

        if (ivServiceIcon == null || space95 == null || tvMainMessage == null || space96 == null || tvSubMessage == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new ServicePlaceholderBinding(rootView, ivServiceIcon, space95, tvMainMessage, space96, tvSubMessage);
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