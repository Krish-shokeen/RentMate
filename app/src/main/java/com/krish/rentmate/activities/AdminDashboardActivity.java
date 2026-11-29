package com.krish.rentmate.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.krish.rentmate.R;
import com.krish.rentmate.models.PropertyVerification;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.VerificationRepository;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        layoutEmpty = findViewById(R.id.layoutEmpty);
        RecyclerView rvAdminItems = findViewById(R.id.rvAdminItems);
        rvAdminItems.setLayoutManager(new LinearLayoutManager(this));

        loadVerifications();
    }

    private void loadVerifications() {
        VerificationRepository.getInstance().getPendingVerifications(new RepositoryCallback<List<PropertyVerification>>() {
            @Override
            public void onSuccess(List<PropertyVerification> result) {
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