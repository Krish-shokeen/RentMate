package com.krish.rentmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.models.PropertyRecommendation;

import java.util.List;
import java.util.Locale;

public class RecommendedPropertyAdapter extends RecyclerView.Adapter<RecommendedPropertyAdapter.RecommendedPropertyViewHolder> {

    public interface OnRecommendedPropertyClickListener {
        void onPropertyClick(Property property);
        void onFavoriteClick(Property property, int position);
    }

    private List<PropertyRecommendation> recommendationList;
    private final OnRecommendedPropertyClickListener listener;

    public RecommendedPropertyAdapter(List<PropertyRecommendation> recommendationList, OnRecommendedPropertyClickListener listener) {
        this.recommendationList = recommendationList;
        this.listener = listener;
    }

    public void updateList(List<PropertyRecommendation> newList) {
        this.recommendationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecommendedPropertyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommended_property, parent, false);
        return new RecommendedPropertyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecommendedPropertyViewHolder holder, int position) {
        PropertyRecommendation rec = recommendationList.get(position);
        holder.bind(rec, listener);
    }

    @Override
    public int getItemCount() {
        return recommendationList != null ? recommendationList.size() : 0;
    }

    static class RecommendedPropertyViewHolder extends RecyclerView.ViewHolder {
        ImageView ivRecPropertyImage, ivRecFavorite;
        TextView tvMatchScore, tvRecTitle, tvRecRentLocation, tvRecReason;

        public RecommendedPropertyViewHolder(@NonNull View itemView) {
            super(itemView);
            ivRecPropertyImage = itemView.findViewById(R.id.ivRecPropertyImage);
            ivRecFavorite = itemView.findViewById(R.id.ivRecFavorite);
            tvMatchScore = itemView.findViewById(R.id.tvMatchScore);
            tvRecTitle = itemView.findViewById(R.id.tvRecTitle);
            tvRecRentLocation = itemView.findViewById(R.id.tvRecRentLocation);
            tvRecReason = itemView.findViewById(R.id.tvRecReason);
        }

        public void bind(PropertyRecommendation rec, OnRecommendedPropertyClickListener listener) {
            Property p = rec.getProperty();
            if (p == null) return;

            int fallbackRes = p.getImageResId() != 0 ? p.getImageResId() : R.drawable.ic_property_placeholder1;
            if (p.getImageUrls() != null && !p.getImageUrls().isEmpty()
                    && p.getImageUrls().get(0) != null && !p.getImageUrls().get(0).isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(p.getImageUrls().get(0))
                        .placeholder(fallbackRes)
                        .error(fallbackRes)
                        .centerCrop()
                        .into(ivRecPropertyImage);
            } else {
                ivRecPropertyImage.setImageResource(fallbackRes);
            }
            tvMatchScore.setText(String.format(Locale.US, "%d%% Match", rec.getMatchScore()));
            tvRecTitle.setText(p.getTitle());
            tvRecRentLocation.setText(String.format(Locale.US, "₹%,d/mo • %s", p.getRent(), p.getLocation()));
            tvRecReason.setText(rec.getPrimaryExplanation());

            ivRecFavorite.setImageResource(p.isFavorite() ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

            itemView.setOnClickListener(v -> listener.onPropertyClick(p));
            ivRecFavorite.setOnClickListener(v -> {
                p.setFavorite(!p.isFavorite());
                ivRecFavorite.setImageResource(p.isFavorite() ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onFavoriteClick(p, pos);
                }
            });
        }
    }
}