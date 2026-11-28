package com.krish.rentmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.krish.rentmate.R;
import com.krish.rentmate.adapters.NotificationAdapter;
import com.krish.rentmate.models.NotificationModel;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.NotificationRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity implements NotificationAdapter.OnNotificationClickListener {

    private NotificationAdapter adapter;
    private List<NotificationModel> notificationList;
    private LinearLayout layoutEmpty;
    private String currentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvMarkAllRead = findViewById(R.id.tvMarkAllRead);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        RecyclerView rvNotifications = findViewById(R.id.rvNotifications);
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));

        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(notificationList, this);
        rvNotifications.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        tvMarkAllRead.setOnClickListener(v -> {
            NotificationRepository.getInstance().markAllAsRead(currentUid, new RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    for (NotificationModel n : notificationList) {
                        n.setRead(true);
                    }
                    adapter.notifyDataSetChanged();
                    Snackbar.make(rvNotifications, "All notifications marked as read.", Snackbar.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String errorMessage) {}
            });
        });

        loadNotifications();
    }

    private void loadNotifications() {
        NotificationRepository.getInstance().getNotifications(currentUid, new RepositoryCallback<List<NotificationModel>>() {
            @Override
            public void onSuccess(List<NotificationModel> result) {
                notificationList = result != null ? result : new ArrayList<>();
                if (notificationList.isEmpty()) {
                    // Populate initial welcome notification if empty
                    NotificationModel welcomeNotif = new NotificationModel(
                            "notif_welcome",
                            currentUid,
                            "Welcome to RentMate!",
                            "Find your place, meet roommates, and manage shared living expenses with ease.",
                            "general",
                            ""
                    );
                    notificationList.add(welcomeNotif);
                }
                adapter.updateList(notificationList);
                layoutEmpty.setVisibility(notificationList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onNotificationClick(NotificationModel notification) {
        notification.setRead(true);
        NotificationRepository.getInstance().markAsRead(currentUid, notification.getNotificationId(), null);
        adapter.notifyDataSetChanged();

        String type = notification.getType();
        Intent intent;
        if ("rent".equalsIgnoreCase(type) || "bills".equalsIgnoreCase(type)) {
            intent = new Intent(this, MainDashboardActivity.class);
            intent.putExtra("target_tab", R.id.nav_expenses);
            startActivity(intent);
        } else if ("roommates".equalsIgnoreCase(type)) {
            intent = new Intent(this, MainDashboardActivity.class);
            intent.putExtra("target_tab", R.id.nav_roommates);
            startActivity(intent);
        } else if ("properties".equalsIgnoreCase(type)) {
            intent = new Intent(this, MainDashboardActivity.class);
            intent.putExtra("target_tab", R.id.nav_explore);
            startActivity(intent);
        }
    }
}