package com.krish.rentmate.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.krish.rentmate.R;
import com.krish.rentmate.models.BlockedUser;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.BlockRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.util.ArrayList;
import java.util.List;

public class BlockedUsersActivity extends AppCompatActivity {

    private LinearLayout layoutEmpty;
    private RecyclerView rvBlockedUsers;
    private final List<BlockedUser> blockedList = new ArrayList<>();
    private BlockedAdapter adapter;
    private String currentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blocked_users);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        currentUid = AuthRepository.getInstance().isUserAuthenticated() ?
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        layoutEmpty = findViewById(R.id.layoutEmpty);
        rvBlockedUsers = findViewById(R.id.rvBlockedUsers);
        rvBlockedUsers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BlockedAdapter();
        rvBlockedUsers.setAdapter(adapter);

        loadBlockedUsers();
    }

    private void loadBlockedUsers() {
        BlockRepository.getInstance().getBlockedUsers(currentUid, new RepositoryCallback<List<BlockedUser>>() {
            @Override
            public void onSuccess(List<BlockedUser> result) {
                blockedList.clear();
                if (result != null) blockedList.addAll(result);
                adapter.notifyDataSetChanged();
                layoutEmpty.setVisibility(blockedList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private class BlockedAdapter extends RecyclerView.Adapter<BlockedAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_action_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            BlockedUser bu = blockedList.get(position);
            h.tvTitle.setText(bu.getBlockedName() != null && !bu.getBlockedName().isEmpty() ? bu.getBlockedName() : bu.getBlockedUid());
            h.tvSubtitle.setText("Blocked user ID: " + bu.getBlockedUid());
            h.tvStatus.setText("Blocked");
            h.btnPrimary.setText("Unblock");
            h.btnSecondary.setVisibility(View.GONE);

            h.btnPrimary.setOnClickListener(v -> BlockRepository.getInstance().unblockUser(currentUid, bu.getBlockedUid(), new RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    int pos = h.getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        blockedList.remove(pos);
                        adapter.notifyItemRemoved(pos);
                        layoutEmpty.setVisibility(blockedList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                    Snackbar.make(rvBlockedUsers, "User unblocked.", Snackbar.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String errorMessage) {
                    Snackbar.make(rvBlockedUsers, errorMessage, Snackbar.LENGTH_SHORT).show();
                }
            }));
        }

        @Override
        public int getItemCount() {
            return blockedList.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSubtitle, tvStatus;
            MaterialButton btnPrimary, btnSecondary;

            VH(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvItemTitle);
                tvSubtitle = itemView.findViewById(R.id.tvItemSubtitle);
                tvStatus = itemView.findViewById(R.id.tvItemStatus);
                btnPrimary = itemView.findViewById(R.id.btnActionPrimary);
                btnSecondary = itemView.findViewById(R.id.btnActionSecondary);
            }
        }
    }
}
