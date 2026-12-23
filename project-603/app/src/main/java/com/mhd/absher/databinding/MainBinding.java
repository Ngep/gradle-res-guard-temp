// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainBinding {
    public final RelativeLayout rootView;
    public final ScrollView vscroll2;
    public final LinearLayout linear47;
    public final RelativeLayout relativelayout8;
    public final ImageView btnBack;
    public final LinearLayout linear48;
    public final ImageView imageview22;
    public final ImageView imageview23;
    public final TextView textview28;
    public final View view49;
    public final LinearLayout boxUsername;
    public final TextView textview29;
    public final EditText etUsername;
    public final View view50;
    public final LinearLayout boxPassword;
    public final TextView textview30;
    public final EditText etPassword;
    public final LinearLayout linear51;
    public final TextView textview31;
    public final CheckBox cbRememberMe;
    public final LinearLayout linear52;
    public final TextView textview32;
    public final ImageView imageview24;
    public final TextView tvError;
    public final Button btnLogin;
    public final TextView tvForgotPassword;

    private MainBinding(RelativeLayout rootView, ScrollView vscroll2, LinearLayout linear47, RelativeLayout relativelayout8, ImageView btnBack, LinearLayout linear48, ImageView imageview22, ImageView imageview23, TextView textview28, View view49, LinearLayout boxUsername, TextView textview29, EditText etUsername, View view50, LinearLayout boxPassword, TextView textview30, EditText etPassword, LinearLayout linear51, TextView textview31, CheckBox cbRememberMe, LinearLayout linear52, TextView textview32, ImageView imageview24, TextView tvError, Button btnLogin, TextView tvForgotPassword) {
        this.rootView = rootView;
        this.vscroll2 = vscroll2;
        this.linear47 = linear47;
        this.relativelayout8 = relativelayout8;
        this.btnBack = btnBack;
        this.linear48 = linear48;
        this.imageview22 = imageview22;
        this.imageview23 = imageview23;
        this.textview28 = textview28;
        this.view49 = view49;
        this.boxUsername = boxUsername;
        this.textview29 = textview29;
        this.etUsername = etUsername;
        this.view50 = view50;
        this.boxPassword = boxPassword;
        this.textview30 = textview30;
        this.etPassword = etPassword;
        this.linear51 = linear51;
        this.textview31 = textview31;
        this.cbRememberMe = cbRememberMe;
        this.linear52 = linear52;
        this.textview32 = textview32;
        this.imageview24 = imageview24;
        this.tvError = tvError;
        this.btnLogin = btnLogin;
        this.tvForgotPassword = tvForgotPassword;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static MainBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MainBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.main, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static MainBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        ScrollView vscroll2 = findChildViewById(view, R.id.vscroll2);
        LinearLayout linear47 = findChildViewById(view, R.id.linear47);
        RelativeLayout relativelayout8 = findChildViewById(view, R.id.relativelayout8);
        ImageView btnBack = findChildViewById(view, R.id.btnBack);
        LinearLayout linear48 = findChildViewById(view, R.id.linear48);
        ImageView imageview22 = findChildViewById(view, R.id.imageview22);
        ImageView imageview23 = findChildViewById(view, R.id.imageview23);
        TextView textview28 = findChildViewById(view, R.id.textview28);
        View view49 = findChildViewById(view, R.id.view49);
        LinearLayout boxUsername = findChildViewById(view, R.id.boxUsername);
        TextView textview29 = findChildViewById(view, R.id.textview29);
        EditText etUsername = findChildViewById(view, R.id.etUsername);
        View view50 = findChildViewById(view, R.id.view50);
        LinearLayout boxPassword = findChildViewById(view, R.id.boxPassword);
        TextView textview30 = findChildViewById(view, R.id.textview30);
        EditText etPassword = findChildViewById(view, R.id.etPassword);
        LinearLayout linear51 = findChildViewById(view, R.id.linear51);
        TextView textview31 = findChildViewById(view, R.id.textview31);
        CheckBox cbRememberMe = findChildViewById(view, R.id.cbRememberMe);
        LinearLayout linear52 = findChildViewById(view, R.id.linear52);
        TextView textview32 = findChildViewById(view, R.id.textview32);
        ImageView imageview24 = findChildViewById(view, R.id.imageview24);
        TextView tvError = findChildViewById(view, R.id.tvError);
        Button btnLogin = findChildViewById(view, R.id.btnLogin);
        TextView tvForgotPassword = findChildViewById(view, R.id.tvForgotPassword);

        if (vscroll2 == null || linear47 == null || relativelayout8 == null || btnBack == null || linear48 == null || imageview22 == null || imageview23 == null || textview28 == null || view49 == null || boxUsername == null || textview29 == null || etUsername == null || view50 == null || boxPassword == null || textview30 == null || etPassword == null || linear51 == null || textview31 == null || cbRememberMe == null || linear52 == null || textview32 == null || imageview24 == null || tvError == null || btnLogin == null || tvForgotPassword == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new MainBinding(rootView, vscroll2, linear47, relativelayout8, btnBack, linear48, imageview22, imageview23, textview28, view49, boxUsername, textview29, etUsername, view50, boxPassword, textview30, etPassword, linear51, textview31, cbRememberMe, linear52, textview32, imageview24, tvError, btnLogin, tvForgotPassword);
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