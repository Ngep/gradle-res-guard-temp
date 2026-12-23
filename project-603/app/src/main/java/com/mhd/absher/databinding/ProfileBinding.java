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
import androidx.cardview.widget.CardView;

public final class ProfileBinding {
    public final RelativeLayout rootProfileLayout;
    public final RelativeLayout topBarProfile;
    public final ImageView btnBackProfile;
    public final TextView tvProfileTitle;
    public final LinearLayout bottomNavProfile;
    public final LinearLayout navHome;
    public final ImageView imageview200;
    public final TextView textview200;
    public final LinearLayout navMyServices;
    public final ImageView imageview201;
    public final TextView textview201;
    public final LinearLayout navFamily;
    public final ImageView imageview202;
    public final TextView textview202;
    public final LinearLayout navWorkers;
    public final ImageView imageview203;
    public final TextView textview203;
    public final LinearLayout navOtherServices;
    public final ImageView imageview204;
    public final TextView textview204;
    public final ScrollView scrollProfile;
    public final LinearLayout linear93;
    public final Space space94;
    public final LinearLayout layoutProfileCard;
    public final CardView cardview6;
    public final ImageView ivUserPhotoProfile;
    public final TextView tvUserNameProfile;
    public final LinearLayout linear95;
    public final TextView tvUserIdProfile;
    public final ImageView imageview205;
    public final LinearLayout linear96;
    public final TextView tvGoToPersonalInfo;
    public final TextView textview205;
    public final Space space97;
    public final LinearLayout linear98;
    public final LinearLayout cardMyNationalId;
    public final ImageView imageview206;
    public final TextView textview206;
    public final LinearLayout cardMyPassport;
    public final ImageView imageview207;
    public final TextView textview207;
    public final Space space99;
    public final LinearLayout linear100;
    public final LinearLayout rowFamilyRecord;
    public final ImageView imageview208;
    public final TextView textview208;
    public final View view101;
    public final LinearLayout rowDrivingLicense;
    public final ImageView imageview209;
    public final TextView textview209;
    public final Space space102;
    public final RelativeLayout relativelayout12;
    public final ImageView imgTravelHistory;
    public final TextView tvInsideKingdom;
    public final Space space103;
    public final LinearLayout rowRecruitmentRequests;
    public final ImageView imageview210;
    public final TextView textview210;
    public final Space space104;

    private ProfileBinding(RelativeLayout rootProfileLayout, RelativeLayout topBarProfile, ImageView btnBackProfile, TextView tvProfileTitle, LinearLayout bottomNavProfile, LinearLayout navHome, ImageView imageview200, TextView textview200, LinearLayout navMyServices, ImageView imageview201, TextView textview201, LinearLayout navFamily, ImageView imageview202, TextView textview202, LinearLayout navWorkers, ImageView imageview203, TextView textview203, LinearLayout navOtherServices, ImageView imageview204, TextView textview204, ScrollView scrollProfile, LinearLayout linear93, Space space94, LinearLayout layoutProfileCard, CardView cardview6, ImageView ivUserPhotoProfile, TextView tvUserNameProfile, LinearLayout linear95, TextView tvUserIdProfile, ImageView imageview205, LinearLayout linear96, TextView tvGoToPersonalInfo, TextView textview205, Space space97, LinearLayout linear98, LinearLayout cardMyNationalId, ImageView imageview206, TextView textview206, LinearLayout cardMyPassport, ImageView imageview207, TextView textview207, Space space99, LinearLayout linear100, LinearLayout rowFamilyRecord, ImageView imageview208, TextView textview208, View view101, LinearLayout rowDrivingLicense, ImageView imageview209, TextView textview209, Space space102, RelativeLayout relativelayout12, ImageView imgTravelHistory, TextView tvInsideKingdom, Space space103, LinearLayout rowRecruitmentRequests, ImageView imageview210, TextView textview210, Space space104) {
        this.rootProfileLayout = rootProfileLayout;
        this.topBarProfile = topBarProfile;
        this.btnBackProfile = btnBackProfile;
        this.tvProfileTitle = tvProfileTitle;
        this.bottomNavProfile = bottomNavProfile;
        this.navHome = navHome;
        this.imageview200 = imageview200;
        this.textview200 = textview200;
        this.navMyServices = navMyServices;
        this.imageview201 = imageview201;
        this.textview201 = textview201;
        this.navFamily = navFamily;
        this.imageview202 = imageview202;
        this.textview202 = textview202;
        this.navWorkers = navWorkers;
        this.imageview203 = imageview203;
        this.textview203 = textview203;
        this.navOtherServices = navOtherServices;
        this.imageview204 = imageview204;
        this.textview204 = textview204;
        this.scrollProfile = scrollProfile;
        this.linear93 = linear93;
        this.space94 = space94;
        this.layoutProfileCard = layoutProfileCard;
        this.cardview6 = cardview6;
        this.ivUserPhotoProfile = ivUserPhotoProfile;
        this.tvUserNameProfile = tvUserNameProfile;
        this.linear95 = linear95;
        this.tvUserIdProfile = tvUserIdProfile;
        this.imageview205 = imageview205;
        this.linear96 = linear96;
        this.tvGoToPersonalInfo = tvGoToPersonalInfo;
        this.textview205 = textview205;
        this.space97 = space97;
        this.linear98 = linear98;
        this.cardMyNationalId = cardMyNationalId;
        this.imageview206 = imageview206;
        this.textview206 = textview206;
        this.cardMyPassport = cardMyPassport;
        this.imageview207 = imageview207;
        this.textview207 = textview207;
        this.space99 = space99;
        this.linear100 = linear100;
        this.rowFamilyRecord = rowFamilyRecord;
        this.imageview208 = imageview208;
        this.textview208 = textview208;
        this.view101 = view101;
        this.rowDrivingLicense = rowDrivingLicense;
        this.imageview209 = imageview209;
        this.textview209 = textview209;
        this.space102 = space102;
        this.relativelayout12 = relativelayout12;
        this.imgTravelHistory = imgTravelHistory;
        this.tvInsideKingdom = tvInsideKingdom;
        this.space103 = space103;
        this.rowRecruitmentRequests = rowRecruitmentRequests;
        this.imageview210 = imageview210;
        this.textview210 = textview210;
        this.space104 = space104;
    }

    public RelativeLayout getRoot() {
        return rootProfileLayout;
    }

    public static ProfileBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ProfileBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.profile, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static ProfileBinding bind(View view) {
        RelativeLayout rootProfileLayout = (RelativeLayout) view;
        RelativeLayout topBarProfile = findChildViewById(view, R.id.topBarProfile);
        ImageView btnBackProfile = findChildViewById(view, R.id.btnBackProfile);
        TextView tvProfileTitle = findChildViewById(view, R.id.tvProfileTitle);
        LinearLayout bottomNavProfile = findChildViewById(view, R.id.bottomNavProfile);
        LinearLayout navHome = findChildViewById(view, R.id.navHome);
        ImageView imageview200 = findChildViewById(view, R.id.imageview200);
        TextView textview200 = findChildViewById(view, R.id.textview200);
        LinearLayout navMyServices = findChildViewById(view, R.id.navMyServices);
        ImageView imageview201 = findChildViewById(view, R.id.imageview201);
        TextView textview201 = findChildViewById(view, R.id.textview201);
        LinearLayout navFamily = findChildViewById(view, R.id.navFamily);
        ImageView imageview202 = findChildViewById(view, R.id.imageview202);
        TextView textview202 = findChildViewById(view, R.id.textview202);
        LinearLayout navWorkers = findChildViewById(view, R.id.navWorkers);
        ImageView imageview203 = findChildViewById(view, R.id.imageview203);
        TextView textview203 = findChildViewById(view, R.id.textview203);
        LinearLayout navOtherServices = findChildViewById(view, R.id.navOtherServices);
        ImageView imageview204 = findChildViewById(view, R.id.imageview204);
        TextView textview204 = findChildViewById(view, R.id.textview204);
        ScrollView scrollProfile = findChildViewById(view, R.id.scrollProfile);
        LinearLayout linear93 = findChildViewById(view, R.id.linear93);
        Space space94 = findChildViewById(view, R.id.space94);
        LinearLayout layoutProfileCard = findChildViewById(view, R.id.layoutProfileCard);
        CardView cardview6 = findChildViewById(view, R.id.cardview6);
        ImageView ivUserPhotoProfile = findChildViewById(view, R.id.ivUserPhotoProfile);
        TextView tvUserNameProfile = findChildViewById(view, R.id.tvUserNameProfile);
        LinearLayout linear95 = findChildViewById(view, R.id.linear95);
        TextView tvUserIdProfile = findChildViewById(view, R.id.tvUserIdProfile);
        ImageView imageview205 = findChildViewById(view, R.id.imageview205);
        LinearLayout linear96 = findChildViewById(view, R.id.linear96);
        TextView tvGoToPersonalInfo = findChildViewById(view, R.id.tvGoToPersonalInfo);
        TextView textview205 = findChildViewById(view, R.id.textview205);
        Space space97 = findChildViewById(view, R.id.space97);
        LinearLayout linear98 = findChildViewById(view, R.id.linear98);
        LinearLayout cardMyNationalId = findChildViewById(view, R.id.cardMyNationalId);
        ImageView imageview206 = findChildViewById(view, R.id.imageview206);
        TextView textview206 = findChildViewById(view, R.id.textview206);
        LinearLayout cardMyPassport = findChildViewById(view, R.id.cardMyPassport);
        ImageView imageview207 = findChildViewById(view, R.id.imageview207);
        TextView textview207 = findChildViewById(view, R.id.textview207);
        Space space99 = findChildViewById(view, R.id.space99);
        LinearLayout linear100 = findChildViewById(view, R.id.linear100);
        LinearLayout rowFamilyRecord = findChildViewById(view, R.id.rowFamilyRecord);
        ImageView imageview208 = findChildViewById(view, R.id.imageview208);
        TextView textview208 = findChildViewById(view, R.id.textview208);
        View view101 = findChildViewById(view, R.id.view101);
        LinearLayout rowDrivingLicense = findChildViewById(view, R.id.rowDrivingLicense);
        ImageView imageview209 = findChildViewById(view, R.id.imageview209);
        TextView textview209 = findChildViewById(view, R.id.textview209);
        Space space102 = findChildViewById(view, R.id.space102);
        RelativeLayout relativelayout12 = findChildViewById(view, R.id.relativelayout12);
        ImageView imgTravelHistory = findChildViewById(view, R.id.imgTravelHistory);
        TextView tvInsideKingdom = findChildViewById(view, R.id.tvInsideKingdom);
        Space space103 = findChildViewById(view, R.id.space103);
        LinearLayout rowRecruitmentRequests = findChildViewById(view, R.id.rowRecruitmentRequests);
        ImageView imageview210 = findChildViewById(view, R.id.imageview210);
        TextView textview210 = findChildViewById(view, R.id.textview210);
        Space space104 = findChildViewById(view, R.id.space104);

        if (topBarProfile == null || btnBackProfile == null || tvProfileTitle == null || bottomNavProfile == null || navHome == null || imageview200 == null || textview200 == null || navMyServices == null || imageview201 == null || textview201 == null || navFamily == null || imageview202 == null || textview202 == null || navWorkers == null || imageview203 == null || textview203 == null || navOtherServices == null || imageview204 == null || textview204 == null || scrollProfile == null || linear93 == null || space94 == null || layoutProfileCard == null || cardview6 == null || ivUserPhotoProfile == null || tvUserNameProfile == null || linear95 == null || tvUserIdProfile == null || imageview205 == null || linear96 == null || tvGoToPersonalInfo == null || textview205 == null || space97 == null || linear98 == null || cardMyNationalId == null || imageview206 == null || textview206 == null || cardMyPassport == null || imageview207 == null || textview207 == null || space99 == null || linear100 == null || rowFamilyRecord == null || imageview208 == null || textview208 == null || view101 == null || rowDrivingLicense == null || imageview209 == null || textview209 == null || space102 == null || relativelayout12 == null || imgTravelHistory == null || tvInsideKingdom == null || space103 == null || rowRecruitmentRequests == null || imageview210 == null || textview210 == null || space104 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new ProfileBinding(rootProfileLayout, topBarProfile, btnBackProfile, tvProfileTitle, bottomNavProfile, navHome, imageview200, textview200, navMyServices, imageview201, textview201, navFamily, imageview202, textview202, navWorkers, imageview203, textview203, navOtherServices, imageview204, textview204, scrollProfile, linear93, space94, layoutProfileCard, cardview6, ivUserPhotoProfile, tvUserNameProfile, linear95, tvUserIdProfile, imageview205, linear96, tvGoToPersonalInfo, textview205, space97, linear98, cardMyNationalId, imageview206, textview206, cardMyPassport, imageview207, textview207, space99, linear100, rowFamilyRecord, imageview208, textview208, view101, rowDrivingLicense, imageview209, textview209, space102, relativelayout12, imgTravelHistory, tvInsideKingdom, space103, rowRecruitmentRequests, imageview210, textview210, space104);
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