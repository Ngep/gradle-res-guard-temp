// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatButton;

public final class UpdateVisitorPhotoBinding {
    public final RelativeLayout visitorRequestsRoot;
    public final RelativeLayout requestsTopBar;
    public final TextView tvRequestsTitle;
    public final ImageButton btnBackRequests;
    public final LinearLayout emptyRequestsContainer;
    public final ImageView ivEmptyRequestsIcon;
    public final TextView tvEmptyRequestsTitle;
    public final TextView tvEmptyRequestsSubtitle;
    public final LinearLayout bottomVisitorActionBar;
    public final AppCompatButton btnUpdateVisitorPhoto;

    private UpdateVisitorPhotoBinding(RelativeLayout visitorRequestsRoot, RelativeLayout requestsTopBar, TextView tvRequestsTitle, ImageButton btnBackRequests, LinearLayout emptyRequestsContainer, ImageView ivEmptyRequestsIcon, TextView tvEmptyRequestsTitle, TextView tvEmptyRequestsSubtitle, LinearLayout bottomVisitorActionBar, AppCompatButton btnUpdateVisitorPhoto) {
        this.visitorRequestsRoot = visitorRequestsRoot;
        this.requestsTopBar = requestsTopBar;
        this.tvRequestsTitle = tvRequestsTitle;
        this.btnBackRequests = btnBackRequests;
        this.emptyRequestsContainer = emptyRequestsContainer;
        this.ivEmptyRequestsIcon = ivEmptyRequestsIcon;
        this.tvEmptyRequestsTitle = tvEmptyRequestsTitle;
        this.tvEmptyRequestsSubtitle = tvEmptyRequestsSubtitle;
        this.bottomVisitorActionBar = bottomVisitorActionBar;
        this.btnUpdateVisitorPhoto = btnUpdateVisitorPhoto;
    }

    public RelativeLayout getRoot() {
        return visitorRequestsRoot;
    }

    public static UpdateVisitorPhotoBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UpdateVisitorPhotoBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.update_visitor_photo, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static UpdateVisitorPhotoBinding bind(View view) {
        RelativeLayout visitorRequestsRoot = (RelativeLayout) view;
        RelativeLayout requestsTopBar = findChildViewById(view, R.id.requestsTopBar);
        TextView tvRequestsTitle = findChildViewById(view, R.id.tvRequestsTitle);
        ImageButton btnBackRequests = findChildViewById(view, R.id.btnBackRequests);
        LinearLayout emptyRequestsContainer = findChildViewById(view, R.id.emptyRequestsContainer);
        ImageView ivEmptyRequestsIcon = findChildViewById(view, R.id.ivEmptyRequestsIcon);
        TextView tvEmptyRequestsTitle = findChildViewById(view, R.id.tvEmptyRequestsTitle);
        TextView tvEmptyRequestsSubtitle = findChildViewById(view, R.id.tvEmptyRequestsSubtitle);
        LinearLayout bottomVisitorActionBar = findChildViewById(view, R.id.bottomVisitorActionBar);
        AppCompatButton btnUpdateVisitorPhoto = findChildViewById(view, R.id.btnUpdateVisitorPhoto);

        if (requestsTopBar == null || tvRequestsTitle == null || btnBackRequests == null || emptyRequestsContainer == null || ivEmptyRequestsIcon == null || tvEmptyRequestsTitle == null || tvEmptyRequestsSubtitle == null || bottomVisitorActionBar == null || btnUpdateVisitorPhoto == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new UpdateVisitorPhotoBinding(visitorRequestsRoot, requestsTopBar, tvRequestsTitle, btnBackRequests, emptyRequestsContainer, ivEmptyRequestsIcon, tvEmptyRequestsTitle, tvEmptyRequestsSubtitle, bottomVisitorActionBar, btnUpdateVisitorPhoto);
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