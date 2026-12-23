package com.mhd.absher;

import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class IdentityAdapter extends RecyclerView.Adapter<IdentityAdapter.ViewHolder> {
    private final List<Integer> images;
    public IdentityAdapter(List<Integer> images) { this.images = images; }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView img;
        public ViewHolder(ImageView view) { super(view); img = view; }
    }
    @Override public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ImageView image = new ImageView(parent.getContext());
        image.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return new ViewHolder(image);
    }
    @Override public void onBindViewHolder(ViewHolder holder, int position) { holder.img.setImageResource(images.get(position)); }
    @Override public int getItemCount() { return images == null ? 0 : images.size(); }
}
