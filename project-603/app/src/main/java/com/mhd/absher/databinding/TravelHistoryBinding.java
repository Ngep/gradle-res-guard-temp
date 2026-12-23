// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class TravelHistoryBinding {
    public final RelativeLayout rootView;
    public final RelativeLayout topBarTravelHistory;
    public final ImageView btnBackTravelHistory;
    public final TextView tvTravelHistoryTitle;
    public final LinearLayout linear12;
    public final ImageView imgEmptyTravel;
    public final TextView tvNoDataTitle;
    public final TextView tvNoDataSub;

    private TravelHistoryBinding(RelativeLayout rootView, RelativeLayout topBarTravelHistory, ImageView btnBackTravelHistory, TextView tvTravelHistoryTitle, LinearLayout linear12, ImageView imgEmptyTravel, TextView tvNoDataTitle, TextView tvNoDataSub) {
        this.rootView = rootView;
        this.topBarTravelHistory = topBarTravelHistory;
        this.btnBackTravelHistory = btnBackTravelHistory;
        this.tvTravelHistoryTitle = tvTravelHistoryTitle;
        this.linear12 = linear12;
        this.imgEmptyTravel = imgEmptyTravel;
        this.tvNoDataTitle = tvNoDataTitle;
        this.tvNoDataSub = tvNoDataSub;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static TravelHistoryBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TravelHistoryBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.travel_history, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static TravelHistoryBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        RelativeLayout topBarTravelHistory = findChildViewById(view, R.id.topBarTravelHistory);
        ImageView btnBackTravelHistory = findChildViewById(view, R.id.btnBackTravelHistory);
        TextView tvTravelHistoryTitle = findChildViewById(view, R.id.tvTravelHistoryTitle);
        LinearLayout linear12 = findChildViewById(view, R.id.linear12);
        ImageView imgEmptyTravel = findChildViewById(view, R.id.imgEmptyTravel);
        TextView tvNoDataTitle = findChildViewById(view, R.id.tvNoDataTitle);
        TextView tvNoDataSub = findChildViewById(view, R.id.tvNoDataSub);

        if (topBarTravelHistory == null || btnBackTravelHistory == null || tvTravelHistoryTitle == null || linear12 == null || imgEmptyTravel == null || tvNoDataTitle == null || tvNoDataSub == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new TravelHistoryBinding(rootView, topBarTravelHistory, btnBackTravelHistory, tvTravelHistoryTitle, linear12, imgEmptyTravel, tvNoDataTitle, tvNoDataSub);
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