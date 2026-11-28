package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.UserPreferences;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.PreferencesRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

public class PreferencesActivity extends AppCompatActivity {

    private TextInputEditText etPrefLocality, etPrefMinBudget, etPrefMaxBudget, etPrefType, etPrefSleep, etPrefClean;
    private UserPreferences currentPrefs;
    private String currentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etPrefLocality = findViewById(R.id.etPrefLocality);
        etPrefMinBudget = findViewById(R.id.etPrefMinBudget);
        etPrefMaxBudget = findViewById(R.id.etPrefMaxBudget);
        etPrefType = findViewById(R.id.etPrefType);
        etPrefSleep = findViewById(R.id.etPrefSleep);
        etPrefClean = findViewById(R.id.etPrefClean);

        MaterialButton btnSavePreferences = findViewById(R.id.btnSavePreferences);
        btnSavePreferences.setOnClickListener(v -> savePreferences());

        currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        loadPreferences();
    }

    private void loadPreferences() {
        PreferencesRepository.getInstance().getUserPreferences(currentUid, new RepositoryCallback<UserPreferences>() {
            @Override
            public void onSuccess(UserPreferences result) {
                currentPrefs = result != null ? result : new UserPreferences(currentUid);
                etPrefLocality.setText(currentPrefs.getPreferredLocality());
                etPrefMinBudget.setText(String.valueOf(currentPrefs.getMinBudget()));
                etPrefMaxBudget.setText(String.valueOf(currentPrefs.getMaxBudget()));
                etPrefType.setText(currentPrefs.getPreferredPropertyType());
                etPrefSleep.setText(currentPrefs.getSleepSchedule());
                etPrefClean.setText(currentPrefs.getCleanliness());
            }

            @Override
            public void onError(String errorMessage) {
                currentPrefs = new UserPreferences(currentUid);
            }
        });
    }

    private void savePreferences() {
        if (currentPrefs == null) {
            currentPrefs = new UserPreferences(currentUid);
        }

        String locality = etPrefLocality.getText() != null ? etPrefLocality.getText().toString().trim() : "Sector 56";
        String minStr = etPrefMinBudget.getText() != null ? etPrefMinBudget.getText().toString().trim() : "5000";
        String maxStr = etPrefMaxBudget.getText() != null ? etPrefMaxBudget.getText().toString().trim() : "15000";
        String type = etPrefType.getText() != null ? etPrefType.getText().toString().trim() : "Any";
        String sleep = etPrefSleep.getText() != null ? etPrefSleep.getText().toString().trim() : "Night owl";
        String clean = etPrefClean.getText() != null ? etPrefClean.getText().toString().trim() : "Clean";

        int minBudget = 5000;
        int maxBudget = 15000;
        try {
            minBudget = Integer.parseInt(minStr);
            maxBudget = Integer.parseInt(maxStr);
        } catch (Exception ignored) {}

        currentPrefs.setPreferredLocality(locality);
        currentPrefs.setMinBudget(minBudget);
        currentPrefs.setMaxBudget(maxBudget);
        currentPrefs.setPreferredPropertyType(type);
        currentPrefs.setSleepSchedule(sleep);
        currentPrefs.setCleanliness(clean);

        PreferencesRepository.getInstance().saveUserPreferences(currentPrefs, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Snackbar.make(etPrefLocality, "Preferences saved & recommendations updated!", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etPrefLocality, "Preferences saved locally.", Snackbar.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}