package com.krish.rentmate.activities;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.models.PropertyVerification;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.PropertyRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.StorageRepository;
import com.krish.rentmate.repositories.VerificationRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PropertyVerificationActivity extends AppCompatActivity {

    private TextInputEditText etVerPropertyTitle, etVerDocUrl, etVerNotes;
    private MaterialButton btnSubmitVerification, btnUploadDocImage;
    private List<Property> myProperties = new ArrayList<>();
    private String selectedPropertyId = "";
    private Uri selectedDocUri;

    private final ActivityResultLauncher<String> pickDocLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedDocUri = uri;
                    btnUploadDocImage.setText("Document Photo Selected ✓");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_verification);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etVerPropertyTitle = findViewById(R.id.etVerPropertyTitle);
        etVerDocUrl = findViewById(R.id.etVerDocUrl);
        etVerNotes = findViewById(R.id.etVerNotes);

        MaterialButton btnSelectMyProperty = findViewById(R.id.btnSelectMyProperty);
        btnUploadDocImage = findViewById(R.id.btnUploadDocImage);
        btnSubmitVerification = findViewById(R.id.btnSubmitVerification);

        String passedPropId = getIntent().getStringExtra("propertyId");
        String passedPropTitle = getIntent().getStringExtra("propertyTitle");
        if (passedPropId != null) selectedPropertyId = passedPropId;
        if (passedPropTitle != null) etVerPropertyTitle.setText(passedPropTitle);

        loadOwnerProperties();

        btnSelectMyProperty.setOnClickListener(v -> showPropertyPicker());
        btnUploadDocImage.setOnClickListener(v -> pickDocLauncher.launch("image/*"));
        btnSubmitVerification.setOnClickListener(v -> submitVerification());
    }

    private void loadOwnerProperties() {
        String uid = AuthRepository.getInstance().isUserAuthenticated() ?
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";
        PropertyRepository.getInstance().getPropertiesByOwner(uid, new RepositoryCallback<List<Property>>() {
            @Override
            public void onSuccess(List<Property> result) {
                if (result != null) myProperties = result;
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    private void showPropertyPicker() {
        if (myProperties.isEmpty()) {
            Snackbar.make(etVerPropertyTitle, "No listings found. Enter property title manually or publish one first.", Snackbar.LENGTH_SHORT).show();
            return;
        }
        String[] titles = new String[myProperties.size()];
        for (int i = 0; i < myProperties.size(); i++) {
            titles[i] = myProperties.get(i).getTitle();
        }
        new AlertDialog.Builder(this)
                .setTitle("Choose Listing to Verify")
                .setItems(titles, (dialog, which) -> {
                    Property p = myProperties.get(which);
                    selectedPropertyId = p.getId();
                    etVerPropertyTitle.setText(p.getTitle());
                })
                .show();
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
                selectedPropertyId.isEmpty() ? "unlinked_property" : selectedPropertyId,
                title,
                currentUid,
                currentName
        );
        if (!docUrl.isEmpty()) {
            pv.setDocumentUrls(Collections.singletonList(docUrl));
        }
        pv.setAdminNotes(notes);

        btnSubmitVerification.setEnabled(false);
        btnSubmitVerification.setText("Submitting...");

        if (selectedDocUri != null) {
            StorageRepository.getInstance().uploadVerificationDocument(currentUid, selectedDocUri, new RepositoryCallback<String>() {
                @Override
                public void onSuccess(String downloadUrl) {
                    pv.setDocumentUrls(Collections.singletonList(downloadUrl));
                    sendVerification(pv);
                }

                @Override
                public void onError(String errorMessage) {
                    sendVerification(pv);
                }
            });
        } else {
            sendVerification(pv);
        }
    }

    private void sendVerification(PropertyVerification pv) {
        VerificationRepository.getInstance().submitPropertyVerification(pv, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Snackbar.make(etVerPropertyTitle, "Verification submitted for admin review!", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                btnSubmitVerification.setEnabled(true);
                btnSubmitVerification.setText("Submit for Admin Verification");
                Snackbar.make(etVerPropertyTitle, "Submission failed: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
