// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class TrafficFinesBinding {
    public final RelativeLayout rootTraffic;
    public final RelativeLayout topBarTraffic;
    public final TextView btnBackTraffic;
    public final TextView tvTitleTraffic;
    public final TextView btnSearchTraffic;
    public final LinearLayout tabsRow;
    public final TextView tvTabUnpaid;
    public final TextView tvTabPaid;
    public final LinearLayout indicatorRow;
    public final View indicatorUnpaid;
    public final View indicatorPaid;
    public final LinearLayout emptyContent;
    public final ImageView imgEmpty;
    public final TextView tvEmptyMain;
    public final TextView tvEmptySub;
    public final LinearLayout bottomAreaTraffic;
    public final LinearLayout btnHandledObjections;
    public final TextView textview174;

    private TrafficFinesBinding(RelativeLayout rootTraffic, RelativeLayout topBarTraffic, TextView btnBackTraffic, TextView tvTitleTraffic, TextView btnSearchTraffic, LinearLayout tabsRow, TextView tvTabUnpaid, TextView tvTabPaid, LinearLayout indicatorRow, View indicatorUnpaid, View indicatorPaid, LinearLayout emptyContent, ImageView imgEmpty, TextView tvEmptyMain, TextView tvEmptySub, LinearLayout bottomAreaTraffic, LinearLayout btnHandledObjections, TextView textview174) {
        this.rootTraffic = rootTraffic;
        this.topBarTraffic = topBarTraffic;
        this.btnBackTraffic = btnBackTraffic;
        this.tvTitleTraffic = tvTitleTraffic;
        this.btnSearchTraffic = btnSearchTraffic;
        this.tabsRow = tabsRow;
        this.tvTabUnpaid = tvTabUnpaid;
        this.tvTabPaid = tvTabPaid;
        this.indicatorRow = indicatorRow;
        this.indicatorUnpaid = indicatorUnpaid;
        this.indicatorPaid = indicatorPaid;
        this.emptyContent = emptyContent;
        this.imgEmpty = imgEmpty;
        this.tvEmptyMain = tvEmptyMain;
        this.tvEmptySub = tvEmptySub;
        this.bottomAreaTraffic = bottomAreaTraffic;
        this.btnHandledObjections = btnHandledObjections;
        this.textview174 = textview174;
    }

    public RelativeLayout getRoot() {
        return rootTraffic;
    }

    public static TrafficFinesBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TrafficFinesBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.traffic_fines, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static TrafficFinesBinding bind(View view) {
        RelativeLayout rootTraffic = (RelativeLayout) view;
        RelativeLayout topBarTraffic = findChildViewById(view, R.id.topBarTraffic);
        TextView btnBackTraffic = findChildViewById(view, R.id.btnBackTraffic);
        TextView tvTitleTraffic = findChildViewById(view, R.id.tvTitleTraffic);
        TextView btnSearchTraffic = findChildViewById(view, R.id.btnSearchTraffic);
        LinearLayout tabsRow = findChildViewById(view, R.id.tabsRow);
        TextView tvTabUnpaid = findChildViewById(view, R.id.tvTabUnpaid);
        TextView tvTabPaid = findChildViewById(view, R.id.tvTabPaid);
        LinearLayout indicatorRow = findChildViewById(view, R.id.indicatorRow);
        View indicatorUnpaid = findChildViewById(view, R.id.indicatorUnpaid);
        View indicatorPaid = findChildViewById(view, R.id.indicatorPaid);
        LinearLayout emptyContent = findChildViewById(view, R.id.emptyContent);
        ImageView imgEmpty = findChildViewById(view, R.id.imgEmpty);
        TextView tvEmptyMain = findChildViewById(view, R.id.tvEmptyMain);
        TextView tvEmptySub = findChildViewById(view, R.id.tvEmptySub);
        LinearLayout bottomAreaTraffic = findChildViewById(view, R.id.bottomAreaTraffic);
        LinearLayout btnHandledObjections = findChildViewById(view, R.id.btnHandledObjections);
        TextView textview174 = findChildViewById(view, R.id.textview174);

        if (topBarTraffic == null || btnBackTraffic == null || tvTitleTraffic == null || btnSearchTraffic == null || tabsRow == null || tvTabUnpaid == null || tvTabPaid == null || indicatorRow == null || indicatorUnpaid == null || indicatorPaid == null || emptyContent == null || imgEmpty == null || tvEmptyMain == null || tvEmptySub == null || bottomAreaTraffic == null || btnHandledObjections == null || textview174 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new TrafficFinesBinding(rootTraffic, topBarTraffic, btnBackTraffic, tvTitleTraffic, btnSearchTraffic, tabsRow, tvTabUnpaid, tvTabPaid, indicatorRow, indicatorUnpaid, indicatorPaid, emptyContent, imgEmpty, tvEmptyMain, tvEmptySub, bottomAreaTraffic, btnHandledObjections, textview174);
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