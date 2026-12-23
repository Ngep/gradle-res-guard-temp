// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;

public final class FamilyBinding {
    public final RelativeLayout rootFamily;
    public final ScrollView scrollFamily;
    public final LinearLayout contentFamily;
    public final RelativeLayout topHeader;
    public final ImageView ivBell;
    public final ImageView ivSettings;
    public final ImageView ivAbsherLogo;
    public final ImageView ivInterior;
    public final TextView tvTitle;
    public final RelativeLayout searchContainer;
    public final ImageView ivSearch;
    public final TextView tvSearchHint;
    public final LinearLayout emptyState;
    public final ImageView ivFamilyIcon;
    public final TextView tvMainMessage;
    public final TextView tvSubMessage;
    public final Space space40;
    public final ImageButton btnChat;
    public final LinearLayout bottomNavFamily;
    public final LinearLayout navHome;
    public final ImageView imageview24;
    public final TextView textview44;
    public final LinearLayout navMyServices;
    public final ImageView imageview23;
    public final TextView textview43;
    public final LinearLayout navFamily;
    public final ImageView imageview22;
    public final TextView textview42;
    public final LinearLayout navWorkers;
    public final ImageView imageview21;
    public final TextView textview41;
    public final LinearLayout navOther;
    public final ImageView imageview20;
    public final TextView textview40;

    private FamilyBinding(RelativeLayout rootFamily, ScrollView scrollFamily, LinearLayout contentFamily, RelativeLayout topHeader, ImageView ivBell, ImageView ivSettings, ImageView ivAbsherLogo, ImageView ivInterior, TextView tvTitle, RelativeLayout searchContainer, ImageView ivSearch, TextView tvSearchHint, LinearLayout emptyState, ImageView ivFamilyIcon, TextView tvMainMessage, TextView tvSubMessage, Space space40, ImageButton btnChat, LinearLayout bottomNavFamily, LinearLayout navHome, ImageView imageview24, TextView textview44, LinearLayout navMyServices, ImageView imageview23, TextView textview43, LinearLayout navFamily, ImageView imageview22, TextView textview42, LinearLayout navWorkers, ImageView imageview21, TextView textview41, LinearLayout navOther, ImageView imageview20, TextView textview40) {
        this.rootFamily = rootFamily;
        this.scrollFamily = scrollFamily;
        this.contentFamily = contentFamily;
        this.topHeader = topHeader;
        this.ivBell = ivBell;
        this.ivSettings = ivSettings;
        this.ivAbsherLogo = ivAbsherLogo;
        this.ivInterior = ivInterior;
        this.tvTitle = tvTitle;
        this.searchContainer = searchContainer;
        this.ivSearch = ivSearch;
        this.tvSearchHint = tvSearchHint;
        this.emptyState = emptyState;
        this.ivFamilyIcon = ivFamilyIcon;
        this.tvMainMessage = tvMainMessage;
        this.tvSubMessage = tvSubMessage;
        this.space40 = space40;
        this.btnChat = btnChat;
        this.bottomNavFamily = bottomNavFamily;
        this.navHome = navHome;
        this.imageview24 = imageview24;
        this.textview44 = textview44;
        this.navMyServices = navMyServices;
        this.imageview23 = imageview23;
        this.textview43 = textview43;
        this.navFamily = navFamily;
        this.imageview22 = imageview22;
        this.textview42 = textview42;
        this.navWorkers = navWorkers;
        this.imageview21 = imageview21;
        this.textview41 = textview41;
        this.navOther = navOther;
        this.imageview20 = imageview20;
        this.textview40 = textview40;
    }

    public RelativeLayout getRoot() {
        return rootFamily;
    }

    public static FamilyBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static FamilyBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.family, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static FamilyBinding bind(View view) {
        RelativeLayout rootFamily = (RelativeLayout) view;
        ScrollView scrollFamily = findChildViewById(view, R.id.scrollFamily);
        LinearLayout contentFamily = findChildViewById(view, R.id.contentFamily);
        RelativeLayout topHeader = findChildViewById(view, R.id.topHeader);
        ImageView ivBell = findChildViewById(view, R.id.ivBell);
        ImageView ivSettings = findChildViewById(view, R.id.ivSettings);
        ImageView ivAbsherLogo = findChildViewById(view, R.id.ivAbsherLogo);
        ImageView ivInterior = findChildViewById(view, R.id.ivInterior);
        TextView tvTitle = findChildViewById(view, R.id.tvTitle);
        RelativeLayout searchContainer = findChildViewById(view, R.id.searchContainer);
        ImageView ivSearch = findChildViewById(view, R.id.ivSearch);
        TextView tvSearchHint = findChildViewById(view, R.id.tvSearchHint);
        LinearLayout emptyState = findChildViewById(view, R.id.emptyState);
        ImageView ivFamilyIcon = findChildViewById(view, R.id.ivFamilyIcon);
        TextView tvMainMessage = findChildViewById(view, R.id.tvMainMessage);
        TextView tvSubMessage = findChildViewById(view, R.id.tvSubMessage);
        Space space40 = findChildViewById(view, R.id.space40);
        ImageButton btnChat = findChildViewById(view, R.id.btnChat);
        LinearLayout bottomNavFamily = findChildViewById(view, R.id.bottomNavFamily);
        LinearLayout navHome = findChildViewById(view, R.id.navHome);
        ImageView imageview24 = findChildViewById(view, R.id.imageview24);
        TextView textview44 = findChildViewById(view, R.id.textview44);
        LinearLayout navMyServices = findChildViewById(view, R.id.navMyServices);
        ImageView imageview23 = findChildViewById(view, R.id.imageview23);
        TextView textview43 = findChildViewById(view, R.id.textview43);
        LinearLayout navFamily = findChildViewById(view, R.id.navFamily);
        ImageView imageview22 = findChildViewById(view, R.id.imageview22);
        TextView textview42 = findChildViewById(view, R.id.textview42);
        LinearLayout navWorkers = findChildViewById(view, R.id.navWorkers);
        ImageView imageview21 = findChildViewById(view, R.id.imageview21);
        TextView textview41 = findChildViewById(view, R.id.textview41);
        LinearLayout navOther = findChildViewById(view, R.id.navOther);
        ImageView imageview20 = findChildViewById(view, R.id.imageview20);
        TextView textview40 = findChildViewById(view, R.id.textview40);

        if (scrollFamily == null || contentFamily == null || topHeader == null || ivBell == null || ivSettings == null || ivAbsherLogo == null || ivInterior == null || tvTitle == null || searchContainer == null || ivSearch == null || tvSearchHint == null || emptyState == null || ivFamilyIcon == null || tvMainMessage == null || tvSubMessage == null || space40 == null || btnChat == null || bottomNavFamily == null || navHome == null || imageview24 == null || textview44 == null || navMyServices == null || imageview23 == null || textview43 == null || navFamily == null || imageview22 == null || textview42 == null || navWorkers == null || imageview21 == null || textview41 == null || navOther == null || imageview20 == null || textview40 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new FamilyBinding(rootFamily, scrollFamily, contentFamily, topHeader, ivBell, ivSettings, ivAbsherLogo, ivInterior, tvTitle, searchContainer, ivSearch, tvSearchHint, emptyState, ivFamilyIcon, tvMainMessage, tvSubMessage, space40, btnChat, bottomNavFamily, navHome, imageview24, textview44, navMyServices, imageview23, textview43, navFamily, imageview22, textview42, navWorkers, imageview21, textview41, navOther, imageview20, textview40);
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