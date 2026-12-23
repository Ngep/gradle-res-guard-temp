// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;

public final class NationalIdDetailsBinding {
    public final RelativeLayout rootView;
    public final RelativeLayout topBar;
    public final ImageView btnBack;
    public final TextView tvTitle;
    public final ScrollView scrollContent;
    public final LinearLayout linear51;
    public final LinearLayout linear52;
    public final RelativeLayout headerRow;
    public final ImageView ivIdIcon;
    public final TextView tvCardTitle;
    public final View view8;
    public final LinearLayout detailsLayout;
    public final LinearLayout linear53;
    public final TextView textview72;
    public final TextView tvIdNumber;
    public final LinearLayout linear54;
    public final TextView textview73;
    public final TextView tvIssueDate;
    public final LinearLayout linear55;
    public final TextView textview74;
    public final TextView tvIssuePlace;
    public final LinearLayout linear56;
    public final TextView textview75;
    public final TextView tvExpiryDate;
    public final LinearLayout linear57;
    public final TextView textview76;
    public final TextView tvIdVersion;
    public final Space space58;

    private NationalIdDetailsBinding(RelativeLayout rootView, RelativeLayout topBar, ImageView btnBack, TextView tvTitle, ScrollView scrollContent, LinearLayout linear51, LinearLayout linear52, RelativeLayout headerRow, ImageView ivIdIcon, TextView tvCardTitle, View view8, LinearLayout detailsLayout, LinearLayout linear53, TextView textview72, TextView tvIdNumber, LinearLayout linear54, TextView textview73, TextView tvIssueDate, LinearLayout linear55, TextView textview74, TextView tvIssuePlace, LinearLayout linear56, TextView textview75, TextView tvExpiryDate, LinearLayout linear57, TextView textview76, TextView tvIdVersion, Space space58) {
        this.rootView = rootView;
        this.topBar = topBar;
        this.btnBack = btnBack;
        this.tvTitle = tvTitle;
        this.scrollContent = scrollContent;
        this.linear51 = linear51;
        this.linear52 = linear52;
        this.headerRow = headerRow;
        this.ivIdIcon = ivIdIcon;
        this.tvCardTitle = tvCardTitle;
        this.view8 = view8;
        this.detailsLayout = detailsLayout;
        this.linear53 = linear53;
        this.textview72 = textview72;
        this.tvIdNumber = tvIdNumber;
        this.linear54 = linear54;
        this.textview73 = textview73;
        this.tvIssueDate = tvIssueDate;
        this.linear55 = linear55;
        this.textview74 = textview74;
        this.tvIssuePlace = tvIssuePlace;
        this.linear56 = linear56;
        this.textview75 = textview75;
        this.tvExpiryDate = tvExpiryDate;
        this.linear57 = linear57;
        this.textview76 = textview76;
        this.tvIdVersion = tvIdVersion;
        this.space58 = space58;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static NationalIdDetailsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NationalIdDetailsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.national_id_details, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static NationalIdDetailsBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        RelativeLayout topBar = findChildViewById(view, R.id.topBar);
        ImageView btnBack = findChildViewById(view, R.id.btnBack);
        TextView tvTitle = findChildViewById(view, R.id.tvTitle);
        ScrollView scrollContent = findChildViewById(view, R.id.scrollContent);
        LinearLayout linear51 = findChildViewById(view, R.id.linear51);
        LinearLayout linear52 = findChildViewById(view, R.id.linear52);
        RelativeLayout headerRow = findChildViewById(view, R.id.headerRow);
        ImageView ivIdIcon = findChildViewById(view, R.id.ivIdIcon);
        TextView tvCardTitle = findChildViewById(view, R.id.tvCardTitle);
        View view8 = findChildViewById(view, R.id.view8);
        LinearLayout detailsLayout = findChildViewById(view, R.id.detailsLayout);
        LinearLayout linear53 = findChildViewById(view, R.id.linear53);
        TextView textview72 = findChildViewById(view, R.id.textview72);
        TextView tvIdNumber = findChildViewById(view, R.id.tvIdNumber);
        LinearLayout linear54 = findChildViewById(view, R.id.linear54);
        TextView textview73 = findChildViewById(view, R.id.textview73);
        TextView tvIssueDate = findChildViewById(view, R.id.tvIssueDate);
        LinearLayout linear55 = findChildViewById(view, R.id.linear55);
        TextView textview74 = findChildViewById(view, R.id.textview74);
        TextView tvIssuePlace = findChildViewById(view, R.id.tvIssuePlace);
        LinearLayout linear56 = findChildViewById(view, R.id.linear56);
        TextView textview75 = findChildViewById(view, R.id.textview75);
        TextView tvExpiryDate = findChildViewById(view, R.id.tvExpiryDate);
        LinearLayout linear57 = findChildViewById(view, R.id.linear57);
        TextView textview76 = findChildViewById(view, R.id.textview76);
        TextView tvIdVersion = findChildViewById(view, R.id.tvIdVersion);
        Space space58 = findChildViewById(view, R.id.space58);

        if (topBar == null || btnBack == null || tvTitle == null || scrollContent == null || linear51 == null || linear52 == null || headerRow == null || ivIdIcon == null || tvCardTitle == null || view8 == null || detailsLayout == null || linear53 == null || textview72 == null || tvIdNumber == null || linear54 == null || textview73 == null || tvIssueDate == null || linear55 == null || textview74 == null || tvIssuePlace == null || linear56 == null || textview75 == null || tvExpiryDate == null || linear57 == null || textview76 == null || tvIdVersion == null || space58 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new NationalIdDetailsBinding(rootView, topBar, btnBack, tvTitle, scrollContent, linear51, linear52, headerRow, ivIdIcon, tvCardTitle, view8, detailsLayout, linear53, textview72, tvIdNumber, linear54, textview73, tvIssueDate, linear55, textview74, tvIssuePlace, linear56, textview75, tvExpiryDate, linear57, textview76, tvIdVersion, space58);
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