// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;

public final class VehiclesBinding {
    public final RelativeLayout rootVehicles;
    public final RelativeLayout topBar;
    public final ImageView btnBack;
    public final TextView textview184;
    public final ScrollView vscroll6;
    public final LinearLayout linear109;
    public final LinearLayout linear110;
    public final TextView textview185;
    public final ImageView imageview95;
    public final LinearLayout linear111;
    public final ImageView imageview96;
    public final TextView textview186;
    public final TextView textview187;
    public final LinearLayout linear112;
    public final TextView textview188;
    public final HorizontalScrollView hscroll2;
    public final LinearLayout linear113;
    public final LinearLayout linear114;
    public final ImageView imageview97;
    public final TextView textview189;
    public final LinearLayout linear115;
    public final ImageView imageview98;
    public final TextView textview190;
    public final LinearLayout linear116;
    public final ImageView imageview99;
    public final TextView textview191;
    public final LinearLayout linear117;
    public final ImageView imageview100;
    public final TextView textview192;
    public final Space space118;

    private VehiclesBinding(RelativeLayout rootVehicles, RelativeLayout topBar, ImageView btnBack, TextView textview184, ScrollView vscroll6, LinearLayout linear109, LinearLayout linear110, TextView textview185, ImageView imageview95, LinearLayout linear111, ImageView imageview96, TextView textview186, TextView textview187, LinearLayout linear112, TextView textview188, HorizontalScrollView hscroll2, LinearLayout linear113, LinearLayout linear114, ImageView imageview97, TextView textview189, LinearLayout linear115, ImageView imageview98, TextView textview190, LinearLayout linear116, ImageView imageview99, TextView textview191, LinearLayout linear117, ImageView imageview100, TextView textview192, Space space118) {
        this.rootVehicles = rootVehicles;
        this.topBar = topBar;
        this.btnBack = btnBack;
        this.textview184 = textview184;
        this.vscroll6 = vscroll6;
        this.linear109 = linear109;
        this.linear110 = linear110;
        this.textview185 = textview185;
        this.imageview95 = imageview95;
        this.linear111 = linear111;
        this.imageview96 = imageview96;
        this.textview186 = textview186;
        this.textview187 = textview187;
        this.linear112 = linear112;
        this.textview188 = textview188;
        this.hscroll2 = hscroll2;
        this.linear113 = linear113;
        this.linear114 = linear114;
        this.imageview97 = imageview97;
        this.textview189 = textview189;
        this.linear115 = linear115;
        this.imageview98 = imageview98;
        this.textview190 = textview190;
        this.linear116 = linear116;
        this.imageview99 = imageview99;
        this.textview191 = textview191;
        this.linear117 = linear117;
        this.imageview100 = imageview100;
        this.textview192 = textview192;
        this.space118 = space118;
    }

    public RelativeLayout getRoot() {
        return rootVehicles;
    }

    public static VehiclesBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static VehiclesBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.vehicles, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static VehiclesBinding bind(View view) {
        RelativeLayout rootVehicles = (RelativeLayout) view;
        RelativeLayout topBar = findChildViewById(view, R.id.topBar);
        ImageView btnBack = findChildViewById(view, R.id.btnBack);
        TextView textview184 = findChildViewById(view, R.id.textview184);
        ScrollView vscroll6 = findChildViewById(view, R.id.vscroll6);
        LinearLayout linear109 = findChildViewById(view, R.id.linear109);
        LinearLayout linear110 = findChildViewById(view, R.id.linear110);
        TextView textview185 = findChildViewById(view, R.id.textview185);
        ImageView imageview95 = findChildViewById(view, R.id.imageview95);
        LinearLayout linear111 = findChildViewById(view, R.id.linear111);
        ImageView imageview96 = findChildViewById(view, R.id.imageview96);
        TextView textview186 = findChildViewById(view, R.id.textview186);
        TextView textview187 = findChildViewById(view, R.id.textview187);
        LinearLayout linear112 = findChildViewById(view, R.id.linear112);
        TextView textview188 = findChildViewById(view, R.id.textview188);
        HorizontalScrollView hscroll2 = findChildViewById(view, R.id.hscroll2);
        LinearLayout linear113 = findChildViewById(view, R.id.linear113);
        LinearLayout linear114 = findChildViewById(view, R.id.linear114);
        ImageView imageview97 = findChildViewById(view, R.id.imageview97);
        TextView textview189 = findChildViewById(view, R.id.textview189);
        LinearLayout linear115 = findChildViewById(view, R.id.linear115);
        ImageView imageview98 = findChildViewById(view, R.id.imageview98);
        TextView textview190 = findChildViewById(view, R.id.textview190);
        LinearLayout linear116 = findChildViewById(view, R.id.linear116);
        ImageView imageview99 = findChildViewById(view, R.id.imageview99);
        TextView textview191 = findChildViewById(view, R.id.textview191);
        LinearLayout linear117 = findChildViewById(view, R.id.linear117);
        ImageView imageview100 = findChildViewById(view, R.id.imageview100);
        TextView textview192 = findChildViewById(view, R.id.textview192);
        Space space118 = findChildViewById(view, R.id.space118);

        if (topBar == null || btnBack == null || textview184 == null || vscroll6 == null || linear109 == null || linear110 == null || textview185 == null || imageview95 == null || linear111 == null || imageview96 == null || textview186 == null || textview187 == null || linear112 == null || textview188 == null || hscroll2 == null || linear113 == null || linear114 == null || imageview97 == null || textview189 == null || linear115 == null || imageview98 == null || textview190 == null || linear116 == null || imageview99 == null || textview191 == null || linear117 == null || imageview100 == null || textview192 == null || space118 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new VehiclesBinding(rootVehicles, topBar, btnBack, textview184, vscroll6, linear109, linear110, textview185, imageview95, linear111, imageview96, textview186, textview187, linear112, textview188, hscroll2, linear113, linear114, imageview97, textview189, linear115, imageview98, textview190, linear116, imageview99, textview191, linear117, imageview100, textview192, space118);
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