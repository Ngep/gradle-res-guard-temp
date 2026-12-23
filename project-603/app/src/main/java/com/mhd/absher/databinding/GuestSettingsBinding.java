// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.cardview.widget.CardView;

public final class GuestSettingsBinding {
    public final CardView documentCard1;


    private GuestSettingsBinding(CardView documentCard1) {
        this.documentCard1 = documentCard1;

    }

    public CardView getRoot() {
        return documentCard1;
    }

    public static GuestSettingsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GuestSettingsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.guest_settings, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static GuestSettingsBinding bind(View view) {
        CardView documentCard1 = (CardView) view;


        return new GuestSettingsBinding(documentCard1);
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