package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.ReportModel;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.ReportRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

public class ReportActivity extends AppCompatActivity {

    private TextInputEditText etReportCategory, etReportDescription;
    private String targetPropertyId, targetUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        targetPropertyId = getIntent().getStringExtra("targetPropertyId");
        targetUserId = getIntent().getStringExtra("targetUserId");

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etReportCategory = findViewById(R.id.etReportCategory);
        etReportDescription = findViewById(R.id.etReportDescription);

        MaterialButton btnSubmitReport = findViewById(R.id.btnSubmitReport);
        btnSubmitReport.setOnClickListener(v -> submitReport());
    }

    private void submitReport() {
        String category = etReportCategory.getText() != null ? etReportCategory.getText().toString().trim() : "";
        String description = etReportDescription.getText() != null ? etReportDescription.getText().toString().trim() : "";

        if (category.isEmpty()) {
            Snackbar.make(etReportCategory, "Report category is required.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";
        String currentName = AuthRepository.getInstance().isUserAuthenticated() && 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() != null ? 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() : "Reporter";

        ReportModel report = new ReportModel(
                "rep_" + System.currentTimeMillis(),
                currentUid,
                currentName,
                targetUserId != null ? targetUserId : "general_user",
                targetPropertyId != null ? targetPropertyId : "general_property",
                category,
                description
        );

        ReportRepository.getInstance().submitReport(report, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Snackbar.make(etReportCategory, "Report submitted to Safety Team.", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etReportCategory, "Failed to submit report: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}