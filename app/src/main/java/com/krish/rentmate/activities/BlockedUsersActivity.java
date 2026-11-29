package com.krish.rentmate.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.krish.rentmate.R;
import com.krish.rentmate.models.BlockedUser;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.BlockRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.util.ArrayList;
import java.util.List;

public class BlockedUsersActivity extends AppCompatActivity {

    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blocked_users);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        layoutEmpty = findViewById(R.id.layoutEmpty);
        RecyclerView rvBlockedUsers = findViewById(R.id.rvBlockedUsers);
        rvBlockedUsers.setLayoutManager(new LinearLayoutManager(this));

        loadBlockedUsers();
    }

    private void loadBlockedUsers() {
        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        BlockRepository.getInstance().getBlockedUsers(currentUid, new RepositoryCallback<List<BlockedUser>>() {
            @Override
            public void onSuccess(List<BlockedUser> result) {
                if (result == null || result.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }
}