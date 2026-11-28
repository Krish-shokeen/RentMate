package com.krish.rentmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.krish.rentmate.R;
import com.krish.rentmate.models.NotificationModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationModel notification);
    }

    private List<NotificationModel> notificationList;
    private final OnNotificationClickListener listener;

    public NotificationAdapter(List<NotificationModel> notificationList, OnNotificationClickListener listener) {
        this.notificationList = notificationList;
        this.listener = listener;
    }

    public void updateList(List<NotificationModel> newList) {
        this.notificationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationModel model = notificationList.get(position);
        holder.bind(model, listener);
    }

    @Override
    public int getItemCount() {
        return notificationList != null ? notificationList.size() : 0;
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        ImageView ivNotifIcon;
        TextView tvNotifTitle, tvNotifBody, tvNotifTime;
        View vUnreadDot;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivNotifIcon = itemView.findViewById(R.id.ivNotifIcon);
            tvNotifTitle = itemView.findViewById(R.id.tvNotifTitle);
            tvNotifBody = itemView.findViewById(R.id.tvNotifBody);
            tvNotifTime = itemView.findViewById(R.id.tvNotifTime);
            vUnreadDot = itemView.findViewById(R.id.vUnreadDot);
        }

        public void bind(NotificationModel notification, OnNotificationClickListener listener) {
            tvNotifTitle.setText(notification.getTitle());
            tvNotifBody.setText(notification.getBody());

            String formattedTime = new SimpleDateFormat("MMM dd, hh:mm a", Locale.US).format(new Date(notification.getCreatedAt()));
            tvNotifTime.setText(formattedTime);

            int iconRes = R.drawable.ic_notifications;
            String type = notification.getType();
            if ("rent".equalsIgnoreCase(type) || "bills".equalsIgnoreCase(type)) {
                iconRes = R.drawable.ic_receipt;
            } else if ("roommates".equalsIgnoreCase(type)) {
                iconRes = R.drawable.ic_people;
            } else if ("properties".equalsIgnoreCase(type)) {
                iconRes = R.drawable.ic_house;
            }
            ivNotifIcon.setImageResource(iconRes);

            vUnreadDot.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);

            itemView.setOnClickListener(v -> listener.onNotificationClick(notification));
        }
    }
}