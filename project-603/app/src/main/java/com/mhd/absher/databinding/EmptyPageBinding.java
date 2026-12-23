// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class EmptyPageBinding {
    public final RelativeLayout rootView;
    public final RelativeLayout topBar;
    public final TextView tvTitleEmpty;
    public final ImageView btnBackEmpty;
    public final LinearLayout linear122;
    public final ImageView ivEmptyIcon;
    public final TextView tvMainMessage;
    public final TextView tvSubMessage;

    private EmptyPageBinding(RelativeLayout rootView, RelativeLayout topBar, TextView tvTitleEmpty, ImageView btnBackEmpty, LinearLayout linear122, ImageView ivEmptyIcon, TextView tvMainMessage, TextView tvSubMessage) {
        this.rootView = rootView;
        this.topBar = topBar;
        this.tvTitleEmpty = tvTitleEmpty;
        this.btnBackEmpty = btnBackEmpty;
        this.linear122 = linear122;
        this.ivEmptyIcon = ivEmptyIcon;
        this.tvMainMessage = tvMainMessage;
        this.tvSubMessage = tvSubMessage;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static EmptyPageBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static EmptyPageBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.empty_page, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static EmptyPageBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        RelativeLayout topBar = findChildViewById(view, R.id.topBar);
        TextView tvTitleEmpty = findChildViewById(view, R.id.tvTitleEmpty);
        ImageView btnBackEmpty = findChildViewById(view, R.id.btnBackEmpty);
        LinearLayout linear122 = findChildViewById(view, R.id.linear122);
        ImageView ivEmptyIcon = findChildViewById(view, R.id.ivEmptyIcon);
        TextView tvMainMessage = findChildViewById(view, R.id.tvMainMessage);
        TextView tvSubMessage = findChildViewById(view, R.id.tvSubMessage);

        if (topBar == null || tvTitleEmpty == null || btnBackEmpty == null || linear122 == null || ivEmptyIcon == null || tvMainMessage == null || tvSubMessage == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new EmptyPageBinding(rootView, topBar, tvTitleEmpty, btnBackEmpty, linear122, ivEmptyIcon, tvMainMessage, tvSubMessage);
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