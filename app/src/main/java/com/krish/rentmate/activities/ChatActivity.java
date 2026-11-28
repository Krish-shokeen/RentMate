package com.krish.rentmate.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.ListenerRegistration;
import com.krish.rentmate.R;
import com.krish.rentmate.adapters.MessageAdapter;
import com.krish.rentmate.models.ChatMessage;
import com.krish.rentmate.models.Conversation;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.ChatRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private Conversation conversation;
    private MessageAdapter adapter;
    private List<ChatMessage> messageList;
    private TextInputEditText etMessageInput;
    private RecyclerView rvMessages;
    private LinearLayout layoutEmpty;

    private ListenerRegistration messageListener;
    private String currentUid;
    private String otherUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        conversation = (Conversation) getIntent().getSerializableExtra("conversation");
        currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView ivHeaderAvatar = findViewById(R.id.ivHeaderAvatar);
        TextView tvHeaderName = findViewById(R.id.tvHeaderName);
        TextView tvHeaderSub = findViewById(R.id.tvHeaderSub);

        etMessageInput = findViewById(R.id.etMessageInput);
        MaterialCardView btnSend = findViewById(R.id.btnSend);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        rvMessages = findViewById(R.id.rvMessages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvMessages.setLayoutManager(layoutManager);

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList, currentUid);
        rvMessages.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        if (conversation != null) {
            otherUid = conversation.getOtherParticipantId(currentUid);
            String otherName = conversation.getOtherParticipantName(currentUid);
            String otherImage = conversation.getOtherParticipantImage(currentUid);

            tvHeaderName.setText(otherName);
            if ("property".equalsIgnoreCase(conversation.getConversationType())) {
                tvHeaderSub.setText("Property Inquiry");
            } else if ("roommate".equalsIgnoreCase(conversation.getConversationType())) {
                tvHeaderSub.setText("Roommate Match");
            } else {
                tvHeaderSub.setText("RentMate Chat");
            }

            if (otherImage != null && !otherImage.isEmpty()) {
                Glide.with(this).load(otherImage).placeholder(R.drawable.ic_avatar_placeholder).into(ivHeaderAvatar);
            } else {
                ivHeaderAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
            }

            // Mark as read upon opening
            ChatRepository.getInstance().markConversationAsRead(conversation.getConversationId(), currentUid, null);

            listenToMessages();
        }

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void listenToMessages() {
        if (conversation == null) return;

        if (messageListener != null) {
            messageListener.remove();
        }

        messageListener = ChatRepository.getInstance().listenToMessages(conversation.getConversationId(), new ChatRepository.RealtimeCallback<List<ChatMessage>>() {
            @Override
            public void onDataChanged(List<ChatMessage> data) {
                messageList = data != null ? data : new ArrayList<>();
                adapter.updateList(messageList);
                layoutEmpty.setVisibility(messageList.isEmpty() ? View.VISIBLE : View.GONE);
                if (!messageList.isEmpty()) {
                    rvMessages.smoothScrollToPosition(messageList.size() - 1);
                }
                // Update read status
                ChatRepository.getInstance().markConversationAsRead(conversation.getConversationId(), currentUid, null);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void sendMessage() {
        if (conversation == null || etMessageInput.getText() == null) return;

        String text = etMessageInput.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        etMessageInput.setText("");

        ChatMessage msg = new ChatMessage("msg_" + System.currentTimeMillis(), currentUid, text);

        ChatRepository.getInstance().sendMessage(conversation.getConversationId(), msg, currentUid, otherUid, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(rvMessages, "Failed to send message: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (messageListener != null) {
            messageListener.remove();
        }
    }
}