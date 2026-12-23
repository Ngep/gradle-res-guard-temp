// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatButton;

public final class AiConsentBinding {
    public final RelativeLayout consentRoot;
    public final ImageView ivTopPattern;
    public final ImageButton btnCloseConsent;
    public final ScrollView scrollConsentBody;
    public final LinearLayout consentContentContainer;
    public final ImageView ivConsentChatIcon;
    public final TextView tvConsentTitle;
    public final TextView tvConsentParagraph1;
    public final TextView tvConsentParagraph2;
    public final LinearLayout bottomConsentSection;
    public final LinearLayout rowTermsAgreement;
    public final CheckBox cbAcceptTerms;
    public final TextView tvTermsLabel;
    public final AppCompatButton btnStartChat;

    private AiConsentBinding(RelativeLayout consentRoot, ImageView ivTopPattern, ImageButton btnCloseConsent, ScrollView scrollConsentBody, LinearLayout consentContentContainer, ImageView ivConsentChatIcon, TextView tvConsentTitle, TextView tvConsentParagraph1, TextView tvConsentParagraph2, LinearLayout bottomConsentSection, LinearLayout rowTermsAgreement, CheckBox cbAcceptTerms, TextView tvTermsLabel, AppCompatButton btnStartChat) {
        this.consentRoot = consentRoot;
        this.ivTopPattern = ivTopPattern;
        this.btnCloseConsent = btnCloseConsent;
        this.scrollConsentBody = scrollConsentBody;
        this.consentContentContainer = consentContentContainer;
        this.ivConsentChatIcon = ivConsentChatIcon;
        this.tvConsentTitle = tvConsentTitle;
        this.tvConsentParagraph1 = tvConsentParagraph1;
        this.tvConsentParagraph2 = tvConsentParagraph2;
        this.bottomConsentSection = bottomConsentSection;
        this.rowTermsAgreement = rowTermsAgreement;
        this.cbAcceptTerms = cbAcceptTerms;
        this.tvTermsLabel = tvTermsLabel;
        this.btnStartChat = btnStartChat;
    }

    public RelativeLayout getRoot() {
        return consentRoot;
    }

    public static AiConsentBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static AiConsentBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.ai_consent, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static AiConsentBinding bind(View view) {
        RelativeLayout consentRoot = (RelativeLayout) view;
        ImageView ivTopPattern = findChildViewById(view, R.id.ivTopPattern);
        ImageButton btnCloseConsent = findChildViewById(view, R.id.btnCloseConsent);
        ScrollView scrollConsentBody = findChildViewById(view, R.id.scrollConsentBody);
        LinearLayout consentContentContainer = findChildViewById(view, R.id.consentContentContainer);
        ImageView ivConsentChatIcon = findChildViewById(view, R.id.ivConsentChatIcon);
        TextView tvConsentTitle = findChildViewById(view, R.id.tvConsentTitle);
        TextView tvConsentParagraph1 = findChildViewById(view, R.id.tvConsentParagraph1);
        TextView tvConsentParagraph2 = findChildViewById(view, R.id.tvConsentParagraph2);
        LinearLayout bottomConsentSection = findChildViewById(view, R.id.bottomConsentSection);
        LinearLayout rowTermsAgreement = findChildViewById(view, R.id.rowTermsAgreement);
        CheckBox cbAcceptTerms = findChildViewById(view, R.id.cbAcceptTerms);
        TextView tvTermsLabel = findChildViewById(view, R.id.tvTermsLabel);
        AppCompatButton btnStartChat = findChildViewById(view, R.id.btnStartChat);

        if (ivTopPattern == null || btnCloseConsent == null || scrollConsentBody == null || consentContentContainer == null || ivConsentChatIcon == null || tvConsentTitle == null || tvConsentParagraph1 == null || tvConsentParagraph2 == null || bottomConsentSection == null || rowTermsAgreement == null || cbAcceptTerms == null || tvTermsLabel == null || btnStartChat == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new AiConsentBinding(consentRoot, ivTopPattern, btnCloseConsent, scrollConsentBody, consentContentContainer, ivConsentChatIcon, tvConsentTitle, tvConsentParagraph1, tvConsentParagraph2, bottomConsentSection, rowTermsAgreement, cbAcceptTerms, tvTermsLabel, btnStartChat);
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