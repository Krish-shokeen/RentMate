package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.PropertyVerification;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.VerificationRepository;

import java.util.Collections;

public class PropertyVerificationActivity extends AppCompatActivity {

    private TextInputEditText etVerPropertyTitle, etVerDocUrl, etVerNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_verification);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etVerPropertyTitle = findViewById(R.id.etVerPropertyTitle);
        etVerDocUrl = findViewById(R.id.etVerDocUrl);
        etVerNotes = findViewById(R.id.etVerNotes);

        MaterialButton btnSubmitVerification = findViewById(R.id.btnSubmitVerification);
        btnSubmitVerification.setOnClickListener(v -> submitVerification());
    }

    private void submitVerification() {
        String title = etVerPropertyTitle.getText() != null ? etVerPropertyTitle.getText().toString().trim() : "";
        String docUrl = etVerDocUrl.getText() != null ? etVerDocUrl.getText().toString().trim() : "";
        String notes = etVerNotes.getText() != null ? etVerNotes.getText().toString().trim() : "";

        if (title.isEmpty()) {
            Snackbar.make(etVerPropertyTitle, "Property title is required.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";
        String currentName = AuthRepository.getInstance().isUserAuthenticated() && 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() != null ? 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() : "Owner";

        PropertyVerification pv = new PropertyVerification(
                "ver_" + System.currentTimeMillis(),
                "prop_1",
                title,
                currentUid,
                currentName
        );
        if (!docUrl.isEmpty()) {
            pv.setDocumentUrls(Collections.singletonList(docUrl));
        }
        pv.setAdminNotes(notes);

        VerificationRepository.getInstance().submitPropertyVerification(pv, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Snackbar.make(etVerPropertyTitle, "Verification submitted for admin review!", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etVerPropertyTitle, "Submission failed: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}