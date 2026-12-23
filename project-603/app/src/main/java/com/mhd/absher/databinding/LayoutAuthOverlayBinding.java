// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

public final class LayoutAuthOverlayBinding {
    public final RelativeLayout layoutAuthOverlay;
    public final CardView cardview4;
    public final LinearLayout linear50;
    public final TextView textview63;
    public final TextView textview64;
    public final TextView textview65;
    public final EditText etAuthSecretId;
    public final Button btnAuthConfirm;
    public final TextView textview66;

    private LayoutAuthOverlayBinding(RelativeLayout layoutAuthOverlay, CardView cardview4, LinearLayout linear50, TextView textview63, TextView textview64, TextView textview65, EditText etAuthSecretId, Button btnAuthConfirm, TextView textview66) {
        this.layoutAuthOverlay = layoutAuthOverlay;
        this.cardview4 = cardview4;
        this.linear50 = linear50;
        this.textview63 = textview63;
        this.textview64 = textview64;
        this.textview65 = textview65;
        this.etAuthSecretId = etAuthSecretId;
        this.btnAuthConfirm = btnAuthConfirm;
        this.textview66 = textview66;
    }

    public RelativeLayout getRoot() {
        return layoutAuthOverlay;
    }

    public static LayoutAuthOverlayBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static LayoutAuthOverlayBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.layout_auth_overlay, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static LayoutAuthOverlayBinding bind(View view) {
        RelativeLayout layoutAuthOverlay = (RelativeLayout) view;
        CardView cardview4 = findChildViewById(view, R.id.cardview4);
        LinearLayout linear50 = findChildViewById(view, R.id.linear50);
        TextView textview63 = findChildViewById(view, R.id.textview63);
        TextView textview64 = findChildViewById(view, R.id.textview64);
        TextView textview65 = findChildViewById(view, R.id.textview65);
        EditText etAuthSecretId = findChildViewById(view, R.id.etAuthSecretId);
        Button btnAuthConfirm = findChildViewById(view, R.id.btnAuthConfirm);
        TextView textview66 = findChildViewById(view, R.id.textview66);

        if (cardview4 == null || linear50 == null || textview63 == null || textview64 == null || textview65 == null || etAuthSecretId == null || btnAuthConfirm == null || textview66 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new LayoutAuthOverlayBinding(layoutAuthOverlay, cardview4, linear50, textview63, textview64, textview65, etAuthSecretId, btnAuthConfirm, textview66);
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