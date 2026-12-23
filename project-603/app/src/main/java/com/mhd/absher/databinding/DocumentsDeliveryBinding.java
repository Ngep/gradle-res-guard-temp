// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class DocumentsDeliveryBinding {
    public final RelativeLayout rootDelivery;
    public final RelativeLayout topBar;
    public final ImageView btnBack;
    public final TextView tvTitle;
    public final LinearLayout bottomNav;
    public final LinearLayout navHome;
    public final ImageView imageview120;
    public final TextView textview212;
    public final LinearLayout navMyServices;
    public final ImageView imageview119;
    public final TextView textview211;
    public final LinearLayout navFamily;
    public final ImageView imageview118;
    public final TextView textview210;
    public final LinearLayout navWorkers;
    public final ImageView imageview117;
    public final TextView textview209;
    public final LinearLayout navOtherServices;
    public final ImageView imageview116;
    public final TextView textview208;
    public final LinearLayout contentWrap;
    public final LinearLayout tabsRow;
    public final LinearLayout tabReceived;
    public final TextView tvTabReceived;
    public final View indicatorReceived;
    public final LinearLayout tabSent;
    public final TextView tvTabSent;
    public final View indicatorSent;
    public final LinearLayout linear124;
    public final ImageView ivEmptyIcon;
    public final TextView tvMainMessage;
    public final TextView tvSubMessage;
    public final Button btnCreate;

    private DocumentsDeliveryBinding(RelativeLayout rootDelivery, RelativeLayout topBar, ImageView btnBack, TextView tvTitle, LinearLayout bottomNav, LinearLayout navHome, ImageView imageview120, TextView textview212, LinearLayout navMyServices, ImageView imageview119, TextView textview211, LinearLayout navFamily, ImageView imageview118, TextView textview210, LinearLayout navWorkers, ImageView imageview117, TextView textview209, LinearLayout navOtherServices, ImageView imageview116, TextView textview208, LinearLayout contentWrap, LinearLayout tabsRow, LinearLayout tabReceived, TextView tvTabReceived, View indicatorReceived, LinearLayout tabSent, TextView tvTabSent, View indicatorSent, LinearLayout linear124, ImageView ivEmptyIcon, TextView tvMainMessage, TextView tvSubMessage, Button btnCreate) {
        this.rootDelivery = rootDelivery;
        this.topBar = topBar;
        this.btnBack = btnBack;
        this.tvTitle = tvTitle;
        this.bottomNav = bottomNav;
        this.navHome = navHome;
        this.imageview120 = imageview120;
        this.textview212 = textview212;
        this.navMyServices = navMyServices;
        this.imageview119 = imageview119;
        this.textview211 = textview211;
        this.navFamily = navFamily;
        this.imageview118 = imageview118;
        this.textview210 = textview210;
        this.navWorkers = navWorkers;
        this.imageview117 = imageview117;
        this.textview209 = textview209;
        this.navOtherServices = navOtherServices;
        this.imageview116 = imageview116;
        this.textview208 = textview208;
        this.contentWrap = contentWrap;
        this.tabsRow = tabsRow;
        this.tabReceived = tabReceived;
        this.tvTabReceived = tvTabReceived;
        this.indicatorReceived = indicatorReceived;
        this.tabSent = tabSent;
        this.tvTabSent = tvTabSent;
        this.indicatorSent = indicatorSent;
        this.linear124 = linear124;
        this.ivEmptyIcon = ivEmptyIcon;
        this.tvMainMessage = tvMainMessage;
        this.tvSubMessage = tvSubMessage;
        this.btnCreate = btnCreate;
    }

    public RelativeLayout getRoot() {
        return rootDelivery;
    }

    public static DocumentsDeliveryBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static DocumentsDeliveryBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.documents_delivery, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static DocumentsDeliveryBinding bind(View view) {
        RelativeLayout rootDelivery = (RelativeLayout) view;
        RelativeLayout topBar = findChildViewById(view, R.id.topBar);
        ImageView btnBack = findChildViewById(view, R.id.btnBack);
        TextView tvTitle = findChildViewById(view, R.id.tvTitle);
        LinearLayout bottomNav = findChildViewById(view, R.id.bottomNav);
        LinearLayout navHome = findChildViewById(view, R.id.navHome);
        ImageView imageview120 = findChildViewById(view, R.id.imageview120);
        TextView textview212 = findChildViewById(view, R.id.textview212);
        LinearLayout navMyServices = findChildViewById(view, R.id.navMyServices);
        ImageView imageview119 = findChildViewById(view, R.id.imageview119);
        TextView textview211 = findChildViewById(view, R.id.textview211);
        LinearLayout navFamily = findChildViewById(view, R.id.navFamily);
        ImageView imageview118 = findChildViewById(view, R.id.imageview118);
        TextView textview210 = findChildViewById(view, R.id.textview210);
        LinearLayout navWorkers = findChildViewById(view, R.id.navWorkers);
        ImageView imageview117 = findChildViewById(view, R.id.imageview117);
        TextView textview209 = findChildViewById(view, R.id.textview209);
        LinearLayout navOtherServices = findChildViewById(view, R.id.navOtherServices);
        ImageView imageview116 = findChildViewById(view, R.id.imageview116);
        TextView textview208 = findChildViewById(view, R.id.textview208);
        LinearLayout contentWrap = findChildViewById(view, R.id.contentWrap);
        LinearLayout tabsRow = findChildViewById(view, R.id.tabsRow);
        LinearLayout tabReceived = findChildViewById(view, R.id.tabReceived);
        TextView tvTabReceived = findChildViewById(view, R.id.tvTabReceived);
        View indicatorReceived = findChildViewById(view, R.id.indicatorReceived);
        LinearLayout tabSent = findChildViewById(view, R.id.tabSent);
        TextView tvTabSent = findChildViewById(view, R.id.tvTabSent);
        View indicatorSent = findChildViewById(view, R.id.indicatorSent);
        LinearLayout linear124 = findChildViewById(view, R.id.linear124);
        ImageView ivEmptyIcon = findChildViewById(view, R.id.ivEmptyIcon);
        TextView tvMainMessage = findChildViewById(view, R.id.tvMainMessage);
        TextView tvSubMessage = findChildViewById(view, R.id.tvSubMessage);
        Button btnCreate = findChildViewById(view, R.id.btnCreate);

        if (topBar == null || btnBack == null || tvTitle == null || bottomNav == null || navHome == null || imageview120 == null || textview212 == null || navMyServices == null || imageview119 == null || textview211 == null || navFamily == null || imageview118 == null || textview210 == null || navWorkers == null || imageview117 == null || textview209 == null || navOtherServices == null || imageview116 == null || textview208 == null || contentWrap == null || tabsRow == null || tabReceived == null || tvTabReceived == null || indicatorReceived == null || tabSent == null || tvTabSent == null || indicatorSent == null || linear124 == null || ivEmptyIcon == null || tvMainMessage == null || tvSubMessage == null || btnCreate == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new DocumentsDeliveryBinding(rootDelivery, topBar, btnBack, tvTitle, bottomNav, navHome, imageview120, textview212, navMyServices, imageview119, textview211, navFamily, imageview118, textview210, navWorkers, imageview117, textview209, navOtherServices, imageview116, textview208, contentWrap, tabsRow, tabReceived, tvTabReceived, indicatorReceived, tabSent, tvTabSent, indicatorSent, linear124, ivEmptyIcon, tvMainMessage, tvSubMessage, btnCreate);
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