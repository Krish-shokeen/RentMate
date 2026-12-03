package com.krish.rentmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Roommate;
import com.krish.rentmate.models.RoommateRecommendation;

import java.util.List;
import java.util.Locale;

public class RecommendedRoommateAdapter extends RecyclerView.Adapter<RecommendedRoommateAdapter.RecommendedRoommateViewHolder> {

    public interface OnRecommendedRoommateClickListener {
        void onViewProfileClick(Roommate roommate);
        void onConnectClick(Roommate roommate, int position);
    }

    private List<RoommateRecommendation> recommendationList;
    private final OnRecommendedRoommateClickListener listener;

    public RecommendedRoommateAdapter(List<RoommateRecommendation> recommendationList, OnRecommendedRoommateClickListener listener) {
        this.recommendationList = recommendationList;
        this.listener = listener;
    }

    public void updateList(List<RoommateRecommendation> newList) {
        this.recommendationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecommendedRoommateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommended_roommate, parent, false);
        return new RecommendedRoommateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecommendedRoommateViewHolder holder, int position) {
        RoommateRecommendation rec = recommendationList.get(position);
        holder.bind(rec, listener);
    }

    @Override
    public int getItemCount() {
        return recommendationList != null ? recommendationList.size() : 0;
    }

    static class RecommendedRoommateViewHolder extends RecyclerView.ViewHolder {
        ImageView ivRecAvatar;
        TextView tvRecNameAge, tvRecProfession, tvRoommateMatchScore, tvRoommateReason;
        MaterialButton btnRecViewProfile, btnRecConnect;

        public RecommendedRoommateViewHolder(@NonNull View itemView) {
            super(itemView);
            ivRecAvatar = itemView.findViewById(R.id.ivRecAvatar);
            tvRecNameAge = itemView.findViewById(R.id.tvRecNameAge);
            tvRecProfession = itemView.findViewById(R.id.tvRecProfession);
            tvRoommateMatchScore = itemView.findViewById(R.id.tvRoommateMatchScore);
            tvRoommateReason = itemView.findViewById(R.id.tvRoommateReason);
            btnRecViewProfile = itemView.findViewById(R.id.btnRecViewProfile);
            btnRecConnect = itemView.findViewById(R.id.btnRecConnect);
        }

        public void bind(RoommateRecommendation rec, OnRecommendedRoommateClickListener listener) {
            Roommate r = rec.getRoommate();
            if (r == null) return;

            int fallbackRes = r.getAvatarResId() != 0 ? r.getAvatarResId() : R.drawable.ic_avatar_placeholder;
            if (r.getProfileImageUrl() != null && !r.getProfileImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(r.getProfileImageUrl())
                        .placeholder(fallbackRes)
                        .error(fallbackRes)
                        .circleCrop()
                        .into(ivRecAvatar);
            } else {
                ivRecAvatar.setImageResource(fallbackRes);
            }
            tvRecNameAge.setText(String.format(Locale.US, "%s, %d", r.getName(), r.getAge()));
            tvRecProfession.setText(String.format(Locale.US, "%s • %s", r.getProfession(), r.getLocation()));
            tvRoommateMatchScore.setText(String.format(Locale.US, "%d%% Match", rec.getMatchScore()));
            tvRoommateReason.setText(rec.getPrimaryExplanation());

            if (r.isConnected()) {
                btnRecConnect.setText("Sent");
                btnRecConnect.setEnabled(false);
            } else {
                btnRecConnect.setText("Connect");
                btnRecConnect.setEnabled(true);
            }

            btnRecViewProfile.setOnClickListener(v -> listener.onViewProfileClick(r));
            btnRecConnect.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onConnectClick(r, pos);
                }
            });
        }
    }
}