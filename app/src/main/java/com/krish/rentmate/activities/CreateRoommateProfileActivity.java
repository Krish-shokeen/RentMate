package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Roommate;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.RoommateRepository;

import java.util.ArrayList;

public class CreateRoommateProfileActivity extends AppCompatActivity {

    private TextInputEditText etAge, etProfession, etLocation, etMinBudget, etMaxBudget, etBio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_roommate_profile);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etAge = findViewById(R.id.etAge);
        etProfession = findViewById(R.id.etProfession);
        etLocation = findViewById(R.id.etLocation);
        etMinBudget = findViewById(R.id.etMinBudget);
        etMaxBudget = findViewById(R.id.etMaxBudget);
        etBio = findViewById(R.id.etBio);

        MaterialButton btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submitProfile());
    }

    private void submitProfile() {
        String ageStr = etAge.getText() != null ? etAge.getText().toString().trim() : "";
        String profession = etProfession.getText() != null ? etProfession.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";
        String minBStr = etMinBudget.getText() != null ? etMinBudget.getText().toString().trim() : "";
        String maxBStr = etMaxBudget.getText() != null ? etMaxBudget.getText().toString().trim() : "";
        String bio = etBio.getText() != null ? etBio.getText().toString().trim() : "";

        if (profession.isEmpty() || location.isEmpty()) {
            Snackbar.make(etAge, "Profession and Location are required.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        int age = 0, minB = 0, maxB = 0;
        try {
            age = Integer.parseInt(ageStr);
            minB = Integer.parseInt(minBStr);
            maxB = Integer.parseInt(maxBStr);
        } catch (NumberFormatException ignored) {}

        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";
        String name = AuthRepository.getInstance().isUserAuthenticated() && 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() != null ? 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() : "User";

        Roommate roommate = new Roommate(
                currentUid,
                name,
                age,
                profession,
                location,
                minB,
                maxB,
                50, // default compatibility logic handles later
                new ArrayList<>(),
                bio,
                false,
                R.drawable.ic_avatar_placeholder
        );
        // Note: Real avatar handling in full flow would upload image and save URL.
        roommate.setProfileImageUrl(AuthRepository.getInstance().isUserAuthenticated() && AuthRepository.getInstance().getCurrentUser().getPhotoUrl() != null ? AuthRepository.getInstance().getCurrentUser().getPhotoUrl().toString() : "");

        RoommateRepository.getInstance().updateRoommateProfile(roommate, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Snackbar.make(etAge, "Roommate profile published successfully!", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etAge, "Failed to publish profile: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}