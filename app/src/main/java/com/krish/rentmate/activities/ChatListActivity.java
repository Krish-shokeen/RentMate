package com.krish.rentmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;
import com.krish.rentmate.R;
import com.krish.rentmate.adapters.ChatListAdapter;
import com.krish.rentmate.models.BlockedUser;
import com.krish.rentmate.models.Conversation;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.BlockRepository;
import com.krish.rentmate.repositories.ChatRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatListActivity extends AppCompatActivity implements ChatListAdapter.OnConversationClickListener {

    private ChatListAdapter adapter;
    private List<Conversation> conversationList;
    private LinearLayout layoutEmpty;
    private ListenerRegistration conversationListener;
    private String currentUid;
    private final Set<String> blockedUids = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        ImageView btnBack = findViewById(R.id.btnBack);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        RecyclerView rvConversations = findViewById(R.id.rvConversations);
        rvConversations.setLayoutManager(new LinearLayoutManager(this));

        conversationList = new ArrayList<>();
        currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        adapter = new ChatListAdapter(conversationList, currentUid, this);
        rvConversations.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        BlockRepository.getInstance().getBlockedUsers(currentUid, new RepositoryCallback<List<BlockedUser>>() {
            @Override
            public void onSuccess(List<BlockedUser> blocked) {
                blockedUids.clear();
                if (blocked != null) {
                    for (BlockedUser bu : blocked) {
                        blockedUids.add(bu.getBlockedUid());
                    }
                }
                listenToConversations();
            }

            @Override
            public void onError(String errorMessage) {
                listenToConversations();
            }
        });
    }

    private void listenToConversations() {
        if (conversationListener != null) {
            conversationListener.remove();
        }

        conversationListener = ChatRepository.getInstance().listenToConversations(currentUid, new ChatRepository.RealtimeCallback<List<Conversation>>() {
            @Override
            public void onDataChanged(List<Conversation> data) {
                conversationList = new ArrayList<>();
                if (data != null) {
                    for (Conversation c : data) {
                        if (!blockedUids.contains(c.getOtherParticipantId(currentUid))) {
                            conversationList.add(c);
                        }
                    }
                }
                adapter.updateList(conversationList);
                layoutEmpty.setVisibility(conversationList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onConversationClick(Conversation conversation) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("conversation", conversation);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (conversationListener != null) {
            conversationListener.remove();
        }
    }
}