// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public final class RecruitmentRequestsBinding {
    public final RelativeLayout rootView;
    public final RelativeLayout topBarRecruitment;
    public final ImageView btnBackRecruitment;
    public final TextView tvRecruitmentTitle;
    public final LinearLayout linear14;
    public final ImageView imgEmptyRecruitment;
    public final TextView tvNoRecruitmentTitle;
    public final TextView tvNoRecruitmentSub;

    private RecruitmentRequestsBinding(RelativeLayout rootView, RelativeLayout topBarRecruitment, ImageView btnBackRecruitment, TextView tvRecruitmentTitle, LinearLayout linear14, ImageView imgEmptyRecruitment, TextView tvNoRecruitmentTitle, TextView tvNoRecruitmentSub) {
        this.rootView = rootView;
        this.topBarRecruitment = topBarRecruitment;
        this.btnBackRecruitment = btnBackRecruitment;
        this.tvRecruitmentTitle = tvRecruitmentTitle;
        this.linear14 = linear14;
        this.imgEmptyRecruitment = imgEmptyRecruitment;
        this.tvNoRecruitmentTitle = tvNoRecruitmentTitle;
        this.tvNoRecruitmentSub = tvNoRecruitmentSub;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static RecruitmentRequestsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static RecruitmentRequestsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.recruitment_requests, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static RecruitmentRequestsBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        RelativeLayout topBarRecruitment = findChildViewById(view, R.id.topBarRecruitment);
        ImageView btnBackRecruitment = findChildViewById(view, R.id.btnBackRecruitment);
        TextView tvRecruitmentTitle = findChildViewById(view, R.id.tvRecruitmentTitle);
        LinearLayout linear14 = findChildViewById(view, R.id.linear14);
        ImageView imgEmptyRecruitment = findChildViewById(view, R.id.imgEmptyRecruitment);
        TextView tvNoRecruitmentTitle = findChildViewById(view, R.id.tvNoRecruitmentTitle);
        TextView tvNoRecruitmentSub = findChildViewById(view, R.id.tvNoRecruitmentSub);

        if (topBarRecruitment == null || btnBackRecruitment == null || tvRecruitmentTitle == null || linear14 == null || imgEmptyRecruitment == null || tvNoRecruitmentTitle == null || tvNoRecruitmentSub == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new RecruitmentRequestsBinding(rootView, topBarRecruitment, btnBackRecruitment, tvRecruitmentTitle, linear14, imgEmptyRecruitment, tvNoRecruitmentTitle, tvNoRecruitmentSub);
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