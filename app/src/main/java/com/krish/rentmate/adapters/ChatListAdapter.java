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
import com.krish.rentmate.models.Conversation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ConversationViewHolder> {

    public interface OnConversationClickListener {
        void onConversationClick(Conversation conversation);
    }

    private List<Conversation> conversationList;
    private final String currentUid;
    private final OnConversationClickListener listener;

    public ChatListAdapter(List<Conversation> conversationList, String currentUid, OnConversationClickListener listener) {
        this.conversationList = conversationList;
        this.currentUid = currentUid;
        this.listener = listener;
    }

    public void updateList(List<Conversation> newList) {
        this.conversationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false);
        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        Conversation conv = conversationList.get(position);
        holder.bind(conv, currentUid, listener);
    }

    @Override
    public int getItemCount() {
        return conversationList != null ? conversationList.size() : 0;
    }

    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        ImageView ivConvAvatar;
        TextView tvConvName, tvConvLastMsg, tvConvTime, tvUnreadBadge;

        public ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivConvAvatar = itemView.findViewById(R.id.ivConvAvatar);
            tvConvName = itemView.findViewById(R.id.tvConvName);
            tvConvLastMsg = itemView.findViewById(R.id.tvConvLastMsg);
            tvConvTime = itemView.findViewById(R.id.tvConvTime);
            tvUnreadBadge = itemView.findViewById(R.id.tvUnreadBadge);
        }

        public void bind(Conversation conv, String currentUid, OnConversationClickListener listener) {
            String otherName = conv.getOtherParticipantName(currentUid);
            String otherImage = conv.getOtherParticipantImage(currentUid);

            tvConvName.setText(otherName);
            tvConvLastMsg.setText(conv.getLastMessage() != null ? conv.getLastMessage() : "No messages");

            if (conv.getLastMessageTime() > 0) {
                String formattedTime = new SimpleDateFormat("hh:mm a", Locale.US).format(new Date(conv.getLastMessageTime()));
                tvConvTime.setText(formattedTime);
            } else {
                tvConvTime.setText("");
            }

            if (otherImage != null && !otherImage.isEmpty() && itemView.getContext() != null) {
                Glide.with(itemView.getContext()).load(otherImage).placeholder(R.drawable.ic_avatar_placeholder).into(ivConvAvatar);
            } else {
                ivConvAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
            }

            long unread = 0;
            if (conv.getUnreadCounts() != null && conv.getUnreadCounts().containsKey(currentUid)) {
                Long u = conv.getUnreadCounts().get(currentUid);
                if (u != null) unread = u;
            }

            if (unread > 0) {
                tvUnreadBadge.setText(String.valueOf(unread));
                tvUnreadBadge.setVisibility(View.VISIBLE);
            } else {
                tvUnreadBadge.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onConversationClick(conv));
        }
    }
}