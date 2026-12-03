package com.krish.rentmate.activities;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Roommate;
import com.krish.rentmate.models.User;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.RoommateRepository;
import com.krish.rentmate.repositories.StorageRepository;
import com.krish.rentmate.repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class CreateRoommateProfileActivity extends AppCompatActivity {

    private TextInputEditText etAge, etProfession, etLocation, etMinBudget, etMaxBudget, etBio;
    private ImageView ivRoommateAvatar;
    private ChipGroup chipGroupLifestyle;
    private MaterialButton btnSubmit;
    private Uri selectedAvatarUri;

    private final ActivityResultLauncher<String> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedAvatarUri = uri;
                    Glide.with(this).load(uri).circleCrop().into(ivRoommateAvatar);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_roommate_profile);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        ivRoommateAvatar = findViewById(R.id.ivRoommateAvatar);
        chipGroupLifestyle = findViewById(R.id.chipGroupLifestyle);

        etAge = findViewById(R.id.etAge);
        etProfession = findViewById(R.id.etProfession);
        etLocation = findViewById(R.id.etLocation);
        etMinBudget = findViewById(R.id.etMinBudget);
        etMaxBudget = findViewById(R.id.etMaxBudget);
        etBio = findViewById(R.id.etBio);

        MaterialButton btnPickAvatar = findViewById(R.id.btnPickAvatar);
        btnPickAvatar.setOnClickListener(v -> pickAvatarLauncher.launch("image/*"));

        btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submitProfile());
    }

    private List<String> getSelectedLifestyleTags() {
        List<String> tags = new ArrayList<>();
        for (int i = 0; i < chipGroupLifestyle.getChildCount(); i++) {
            if (chipGroupLifestyle.getChildAt(i) instanceof Chip) {
                Chip chip = (Chip) chipGroupLifestyle.getChildAt(i);
                if (chip.isChecked()) {
                    tags.add(chip.getText().toString());
                }
            }
        }
        return tags;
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

        int age = 20, minB = 5000, maxB = 15000;
        try {
            if (!ageStr.isEmpty()) age = Integer.parseInt(ageStr);
            if (!minBStr.isEmpty()) minB = Integer.parseInt(minBStr);
            if (!maxBStr.isEmpty()) maxB = Integer.parseInt(maxBStr);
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
                75,
                getSelectedLifestyleTags(),
                bio,
                false,
                R.drawable.ic_avatar_placeholder
        );
        String defaultPhoto = AuthRepository.getInstance().isUserAuthenticated() &&
                AuthRepository.getInstance().getCurrentUser().getPhotoUrl() != null ?
                AuthRepository.getInstance().getCurrentUser().getPhotoUrl().toString() : "";
        roommate.setProfileImageUrl(defaultPhoto);

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Publishing...");

        // Propagate collegeVerified status if user already verified student email
        UserRepository.getInstance().getUserProfile(currentUid, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user != null) {
                    roommate.setCollegeVerified(user.isCollegeVerified());
                    roommate.setCollege(user.getCollege());
                    if ((roommate.getProfileImageUrl() == null || roommate.getProfileImageUrl().isEmpty())
                            && user.getProfileImageUrl() != null) {
                        roommate.setProfileImageUrl(user.getProfileImageUrl());
                    }
                }
                uploadPhotoAndSave(currentUid, roommate);
            }

            @Override
            public void onError(String errorMessage) {
                uploadPhotoAndSave(currentUid, roommate);
            }
        });
    }

    private void uploadPhotoAndSave(String currentUid, Roommate roommate) {
        if (selectedAvatarUri != null) {
            StorageRepository.getInstance().uploadProfileImage(currentUid, selectedAvatarUri, new RepositoryCallback<String>() {
                @Override
                public void onSuccess(String downloadUrl) {
                    roommate.setProfileImageUrl(downloadUrl);
                    saveRoommate(roommate);
                }

                @Override
                public void onError(String errorMessage) {
                    saveRoommate(roommate);
                }
            });
        } else {
            saveRoommate(roommate);
        }
    }

    private void saveRoommate(Roommate roommate) {
        RoommateRepository.getInstance().updateRoommateProfile(roommate, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Snackbar.make(etAge, "Roommate profile published successfully!", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Publish Profile");
                Snackbar.make(etAge, "Failed to publish profile: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
