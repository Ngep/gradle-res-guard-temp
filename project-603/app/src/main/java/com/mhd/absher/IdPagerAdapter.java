package com.mhd.absher;

import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class IdPagerAdapter extends RecyclerView.Adapter<IdPagerAdapter.IdViewHolder> {
    private final List<Integer> images;

    public IdPagerAdapter(List<Integer> images) {
        this.images = images;
    }

    public static class IdViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgIdPage;

        public IdViewHolder(ImageView itemView) {
            super(itemView);
            imgIdPage = itemView;
        }
    }

    @Override
    public IdViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ImageView imageView = new ImageView(parent.getContext());
        imageView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setAdjustViewBounds(true);
        return new IdViewHolder(imageView);
    }

    @Override
    public void onBindViewHolder(IdViewHolder holder, int position) {
        holder.imgIdPage.setImageResource(images.get(position));
    }

    @Override
    public int getItemCount() {
        return images == null ? 0 : images.size();
    }
}
