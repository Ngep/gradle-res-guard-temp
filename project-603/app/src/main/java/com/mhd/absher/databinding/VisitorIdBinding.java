// Generated file. Do not modify.
package com.mhd.absher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

public final class VisitorIdBinding {
    public final RelativeLayout rootView;
    public final CardView cardSurfaceRoot;
    public final RelativeLayout layerCanvasStack;
    public final ImageView imgLayerBase;
    public final ImageView imgSlotPrimary;
    public final FrameLayout boxSlotMatrix;
    public final ImageView imgSlotMatrix;
    public final ImageView imgSlotBadge;
    public final TextView txtSlot01;
    public final TextView txtSlot02;
    public final TextView txtSlot03;
    public final TextView txtSlot04;
    public final TextView txtSlot05;
    public final TextView txtSlot06;
    public final TextView txtSlot07;
    public final TextView txtSlot08;
    public final TextView txtSlot09;
    public final TextView txtSlot10;
    public final TextView txtSlot11;

    private VisitorIdBinding(RelativeLayout rootView, CardView cardSurfaceRoot, RelativeLayout layerCanvasStack, ImageView imgLayerBase, ImageView imgSlotPrimary, FrameLayout boxSlotMatrix, ImageView imgSlotMatrix, ImageView imgSlotBadge, TextView txtSlot01, TextView txtSlot02, TextView txtSlot03, TextView txtSlot04, TextView txtSlot05, TextView txtSlot06, TextView txtSlot07, TextView txtSlot08, TextView txtSlot09, TextView txtSlot10, TextView txtSlot11) {
        this.rootView = rootView;
        this.cardSurfaceRoot = cardSurfaceRoot;
        this.layerCanvasStack = layerCanvasStack;
        this.imgLayerBase = imgLayerBase;
        this.imgSlotPrimary = imgSlotPrimary;
        this.boxSlotMatrix = boxSlotMatrix;
        this.imgSlotMatrix = imgSlotMatrix;
        this.imgSlotBadge = imgSlotBadge;
        this.txtSlot01 = txtSlot01;
        this.txtSlot02 = txtSlot02;
        this.txtSlot03 = txtSlot03;
        this.txtSlot04 = txtSlot04;
        this.txtSlot05 = txtSlot05;
        this.txtSlot06 = txtSlot06;
        this.txtSlot07 = txtSlot07;
        this.txtSlot08 = txtSlot08;
        this.txtSlot09 = txtSlot09;
        this.txtSlot10 = txtSlot10;
        this.txtSlot11 = txtSlot11;
    }

    public RelativeLayout getRoot() {
        return rootView;
    }

    public static VisitorIdBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static VisitorIdBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.visitor_id, parent, false);
        if (attachToParent) parent.addView(root);
        return bind(root);
    }

    public static VisitorIdBinding bind(View view) {
        RelativeLayout rootView = (RelativeLayout) view;
        CardView cardSurfaceRoot = findChildViewById(view, R.id.card_surface_root);
        RelativeLayout layerCanvasStack = findChildViewById(view, R.id.layer_canvas_stack);
        ImageView imgLayerBase = findChildViewById(view, R.id.img_layer_base);
        ImageView imgSlotPrimary = findChildViewById(view, R.id.img_slot_primary);
        FrameLayout boxSlotMatrix = findChildViewById(view, R.id.box_slot_matrix);
        ImageView imgSlotMatrix = findChildViewById(view, R.id.img_slot_matrix);
        ImageView imgSlotBadge = findChildViewById(view, R.id.img_slot_badge);
        TextView txtSlot01 = findChildViewById(view, R.id.txt_slot_01);
        TextView txtSlot02 = findChildViewById(view, R.id.txt_slot_02);
        TextView txtSlot03 = findChildViewById(view, R.id.txt_slot_03);
        TextView txtSlot04 = findChildViewById(view, R.id.txt_slot_04);
        TextView txtSlot05 = findChildViewById(view, R.id.txt_slot_05);
        TextView txtSlot06 = findChildViewById(view, R.id.txt_slot_06);
        TextView txtSlot07 = findChildViewById(view, R.id.txt_slot_07);
        TextView txtSlot08 = findChildViewById(view, R.id.txt_slot_08);
        TextView txtSlot09 = findChildViewById(view, R.id.txt_slot_09);
        TextView txtSlot10 = findChildViewById(view, R.id.txt_slot_10);
        TextView txtSlot11 = findChildViewById(view, R.id.txt_slot_11);

        if (cardSurfaceRoot == null || layerCanvasStack == null || imgLayerBase == null || imgSlotPrimary == null || boxSlotMatrix == null || imgSlotMatrix == null || imgSlotBadge == null || txtSlot01 == null || txtSlot02 == null || txtSlot03 == null || txtSlot04 == null || txtSlot05 == null || txtSlot06 == null || txtSlot07 == null || txtSlot08 == null || txtSlot09 == null || txtSlot10 == null || txtSlot11 == null) {
             throw new IllegalStateException("Required views are missing");
        }

        return new VisitorIdBinding(rootView, cardSurfaceRoot, layerCanvasStack, imgLayerBase, imgSlotPrimary, boxSlotMatrix, imgSlotMatrix, imgSlotBadge, txtSlot01, txtSlot02, txtSlot03, txtSlot04, txtSlot05, txtSlot06, txtSlot07, txtSlot08, txtSlot09, txtSlot10, txtSlot11);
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