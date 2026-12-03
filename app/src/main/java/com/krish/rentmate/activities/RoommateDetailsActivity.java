package com.krish.rentmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Conversation;
import com.krish.rentmate.models.Roommate;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.BlockRepository;
import com.krish.rentmate.repositories.ChatRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.RoommateRepository;

import java.util.Locale;

public class RoommateDetailsActivity extends AppCompatActivity {

    private Roommate roommate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_roommate_details);

        roommate = (Roommate) getIntent().getSerializableExtra("roommate");

        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView ivDetailAvatar = findViewById(R.id.ivDetailAvatar);

        TextView tvDetailNameAge = findViewById(R.id.tvDetailNameAge);
        TextView tvDetailProfession = findViewById(R.id.tvDetailProfession);
        TextView tvDetailCompatibility = findViewById(R.id.tvDetailCompatibility);
        TextView tvDetailLocation = findViewById(R.id.tvDetailLocation);
        TextView tvDetailBudget = findViewById(R.id.tvDetailBudget);
        TextView tvDetailBio = findViewById(R.id.tvDetailBio);

        ChipGroup chipGroupDetailTags = findViewById(R.id.chipGroupDetailTags);
        MaterialButton btnDetailConnect = findViewById(R.id.btnDetailConnect);
        MaterialButton btnMessageRoommate = findViewById(R.id.btnMessageRoommate);
        MaterialButton btnReportRoommate = findViewById(R.id.btnReportRoommate);
        MaterialButton btnBlockRoommate = findViewById(R.id.btnBlockRoommate);

        btnBack.setOnClickListener(v -> finish());

        if (roommate != null) {
            int fallbackRes = roommate.getAvatarResId() != 0 ? roommate.getAvatarResId() : R.drawable.ic_avatar_placeholder;
            if (roommate.getProfileImageUrl() != null && !roommate.getProfileImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(roommate.getProfileImageUrl())
                        .placeholder(fallbackRes)
                        .error(fallbackRes)
                        .circleCrop()
                        .into(ivDetailAvatar);
            } else {
                ivDetailAvatar.setImageResource(fallbackRes);
            }

            String verifiedTag = roommate.isCollegeVerified() ? " ✓" : "";
            tvDetailNameAge.setText(String.format(Locale.US, "%s, %d%s", roommate.getName(), roommate.getAge(), verifiedTag));
            tvDetailProfession.setText(roommate.getProfession() + (roommate.isCollegeVerified() ? " • Verified Student" : ""));
            tvDetailCompatibility.setText(String.format(Locale.US, "%d%% Match", roommate.getCompatibility()));
            tvDetailLocation.setText(roommate.getLocation());
            tvDetailBudget.setText(String.format(Locale.US, "₹%dk – ₹%dk / mo", roommate.getMinBudget() / 1000, roommate.getMaxBudget() / 1000));
            tvDetailBio.setText(roommate.getBio());

            if (roommate.getTags() != null) {
                for (String tag : roommate.getTags()) {
                    Chip chip = new Chip(this);
                    chip.setText(tag);
                    chip.setChipBackgroundColorResource(R.color.light_gray);
                    chip.setTextColor(getColor(R.color.dark_navy));
                    chip.setClickable(false);
                    chipGroupDetailTags.addView(chip);
                }
            }

            if (roommate.isConnected()) {
                btnDetailConnect.setText("Request Sent");
                btnDetailConnect.setEnabled(false);
            }

            btnDetailConnect.setOnClickListener(v -> sendConnectRequest(btnDetailConnect));
            btnMessageRoommate.setOnClickListener(v -> messageRoommate());

            btnReportRoommate.setOnClickListener(v -> {
                Intent i = new Intent(this, ReportActivity.class);
                i.putExtra("targetUserId", roommate.getUid());
                startActivity(i);
            });

            btnBlockRoommate.setOnClickListener(v -> confirmBlockUser());
        }
    }

    private void sendConnectRequest(MaterialButton btnDetailConnect) {
        if (roommate == null) return;
        if (!AuthRepository.getInstance().isUserAuthenticated()) {
            Snackbar.make(btnDetailConnect, "Please log in to connect with roommates.", Snackbar.LENGTH_SHORT).show();
            return;
        }
        FirebaseUser currentUser = AuthRepository.getInstance().getCurrentUser();
        String currentName = currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()
                ? currentUser.getDisplayName() : "RentMate Student";

        btnDetailConnect.setEnabled(false);
        RoommateRepository.getInstance().sendConnectionRequest(
                currentUser.getUid(), currentName, roommate.getUid(),
                new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        roommate.setConnected(true);
                        btnDetailConnect.setText("Request Sent");
                        Snackbar.make(btnDetailConnect, "Connection request sent to " + roommate.getName() + "!", Snackbar.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        btnDetailConnect.setEnabled(true);
                        Snackbar.make(btnDetailConnect, errorMessage, Snackbar.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void confirmBlockUser() {
        if (roommate == null || !AuthRepository.getInstance().isUserAuthenticated()) return;
        String currentUid = AuthRepository.getInstance().getCurrentUser().getUid();
        if (currentUid.equals(roommate.getUid())) {
            Snackbar.make(findViewById(R.id.btnBlockRoommate), "You cannot block yourself.", Snackbar.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Block " + roommate.getName() + "?")
                .setMessage("They will be hidden from your roommate discovery and chats.")
                .setPositiveButton("Block", (d, w) -> BlockRepository.getInstance().blockUser(
                        currentUid, roommate.getUid(), roommate.getName(),
                        new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                Snackbar.make(findViewById(R.id.btnBlockRoommate), "User blocked.", Snackbar.LENGTH_SHORT).show();
                                finish();
                            }

                            @Override
                            public void onError(String errorMessage) {
                                Snackbar.make(findViewById(R.id.btnBlockRoommate), errorMessage, Snackbar.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void messageRoommate() {
        if (roommate == null) return;

        if (!AuthRepository.getInstance().isUserAuthenticated()) {
            Snackbar.make(findViewById(R.id.btnMessageRoommate), "Please log in to message roommates.", Snackbar.LENGTH_LONG).show();
            return;
        }

        FirebaseUser currentUser = AuthRepository.getInstance().getCurrentUser();
        String currentUid = currentUser.getUid();
        String currentName = currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty() ?
                currentUser.getDisplayName() : "RentMate User";
        String currentImage = currentUser.getPhotoUrl() != null ? currentUser.getPhotoUrl().toString() : "";

        String roommateUid = roommate.getUid() != null && !roommate.getUid().isEmpty() ? roommate.getUid() : "roommate_1";

        if (currentUid.equals(roommateUid)) {
            Snackbar.make(findViewById(R.id.btnMessageRoommate), "You cannot message yourself.", Snackbar.LENGTH_LONG).show();
            return;
        }

        ChatRepository.getInstance().getOrCreateConversation(
                currentUid, currentName, currentImage,
                roommateUid, roommate.getName(), roommate.getProfileImageUrl(),
                "roommate", null,
                new RepositoryCallback<Conversation>() {
                    @Override
                    public void onSuccess(Conversation conversation) {
                        Intent intent = new Intent(RoommateDetailsActivity.this, ChatActivity.class);
                        intent.putExtra("conversation", conversation);
                        startActivity(intent);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Snackbar.make(findViewById(R.id.btnMessageRoommate), "Failed to start chat: " + errorMessage, Snackbar.LENGTH_SHORT).show();
                    }
                }
        );
    }
}
