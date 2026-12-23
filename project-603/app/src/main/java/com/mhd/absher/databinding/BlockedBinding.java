// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class BlockedBinding {
    public final LinearLayout rootView;
    public final LinearLayout linear12;
    public final LinearLayout linear13;
    public final ImageView imageviewBanIcon;
    public final TextView textviewBanTitle;
    public final TextView textviewBanDesc;
    public final LinearLayout linear14;
    public final LinearLayout linearPhone;
    public final TextView textview15;
    public final TextView textview16;
    public final LinearLayout linearWhatsappBtn;
    public final TextView textview7;
    public final LinearLayout linearExitBtn;
    public final TextView textview8;

    private BlockedBinding(LinearLayout rootView, LinearLayout linear12, LinearLayout linear13, ImageView imageviewBanIcon, TextView textviewBanTitle, TextView textviewBanDesc, LinearLayout linear14, LinearLayout linearPhone, TextView textview15, TextView textview16, LinearLayout linearWhatsappBtn, TextView textview7, LinearLayout linearExitBtn, TextView textview8) {
        this.rootView = rootView;
        this.linear12 = linear12;
        this.linear13 = linear13;
        this.imageviewBanIcon = imageviewBanIcon;
        this.textviewBanTitle = textviewBanTitle;
        this.textviewBanDesc = textviewBanDesc;
        this.linear14 = linear14;
        this.linearPhone = linearPhone;
        this.textview15 = textview15;
        this.textview16 = textview16;
        this.linearWhatsappBtn = linearWhatsappBtn;
        this.textview7 = textview7;
        this.linearExitBtn = linearExitBtn;
        this.textview8 = textview8;
    }

    public LinearLayout getRoot() {
        return rootView;
    }

    public static BlockedBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static BlockedBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.blocked, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static BlockedBinding bind(View view) {
        LinearLayout rootView = (LinearLayout) view;
        LinearLayout linear12 = findChildViewById(view, R.id.linear12);
        LinearLayout linear13 = findChildViewById(view, R.id.linear13);
        ImageView imageviewBanIcon = findChildViewById(view, R.id.imageview_ban_icon);
        TextView textviewBanTitle = findChildViewById(view, R.id.textview_ban_title);
        TextView textviewBanDesc = findChildViewById(view, R.id.textview_ban_desc);
        LinearLayout linear14 = findChildViewById(view, R.id.linear14);
        LinearLayout linearPhone = findChildViewById(view, R.id.linear_phone);
        TextView textview15 = findChildViewById(view, R.id.textview15);
        TextView textview16 = findChildViewById(view, R.id.textview16);
        LinearLayout linearWhatsappBtn = findChildViewById(view, R.id.linear_whatsapp_btn);
        TextView textview7 = findChildViewById(view, R.id.textview7);
        LinearLayout linearExitBtn = findChildViewById(view, R.id.linear_exit_btn);
        TextView textview8 = findChildViewById(view, R.id.textview8);

        if (linear12 == null || linear13 == null || imageviewBanIcon == null || textviewBanTitle == null || textviewBanDesc == null || linear14 == null || linearPhone == null || textview15 == null || textview16 == null || linearWhatsappBtn == null || textview7 == null || linearExitBtn == null || textview8 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new BlockedBinding(rootView, linear12, linear13, imageviewBanIcon, textviewBanTitle, textviewBanDesc, linear14, linearPhone, textview15, textview16, linearWhatsappBtn, textview7, linearExitBtn, textview8);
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