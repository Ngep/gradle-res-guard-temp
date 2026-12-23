package com.mhd.absher;

import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class IdentityPagerAdapter
        extends RecyclerView.Adapter<IdentityPagerAdapter.ImageViewHolder> {

    private final List<Integer> images;

    public IdentityPagerAdapter(List<Integer> images) {
        this.images = images;
    }

    public static class ImageViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imageView;

        public ImageViewHolder(ImageView view) {
            super(view);
            imageView = view;
        }
    }

    @Override
    public ImageViewHolder onCreateViewHolder(
            ViewGroup parent,
            int viewType) {

        ImageView imageView =
                new ImageView(parent.getContext());

        imageView.setLayoutParams(
                new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );

        imageView.setScaleType(
                ImageView.ScaleType.FIT_CENTER
        );

        imageView.setAdjustViewBounds(true);

        return new ImageViewHolder(imageView);
    }

    @Override
    public void onBindViewHolder(
            ImageViewHolder holder,
            int position) {

        holder.imageView.setImageResource(
                images.get(position)
        );
    }

    @Override
    public int getItemCount() {
        return images.size();
    }
}