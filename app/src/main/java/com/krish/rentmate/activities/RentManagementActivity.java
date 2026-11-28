package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Household;
import com.krish.rentmate.models.RentRecord;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.HouseholdRepository;
import com.krish.rentmate.repositories.RentRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.utils.CurrencyUtils;

import java.util.Collections;
import java.util.Map;

public class RentManagementActivity extends AppCompatActivity {

    private TextInputEditText etPropertyTitle, etMonthlyRent, etDueDay, etLandlordInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rent_management);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etPropertyTitle = findViewById(R.id.etPropertyTitle);
        etMonthlyRent = findViewById(R.id.etMonthlyRent);
        etDueDay = findViewById(R.id.etDueDay);
        etLandlordInfo = findViewById(R.id.etLandlordInfo);

        MaterialButton btnSaveRentRecord = findViewById(R.id.btnSaveRentRecord);
        btnSaveRentRecord.setOnClickListener(v -> saveRentRecord());
    }

    private void saveRentRecord() {
        String title = etPropertyTitle.getText() != null ? etPropertyTitle.getText().toString().trim() : "";
        String rentStr = etMonthlyRent.getText() != null ? etMonthlyRent.getText().toString().trim() : "";
        String dueDayStr = etDueDay.getText() != null ? etDueDay.getText().toString().trim() : "1";
        String landlord = etLandlordInfo.getText() != null ? etLandlordInfo.getText().toString().trim() : "";

        if (title.isEmpty()) {
            Snackbar.make(etPropertyTitle, "Property title is required.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        double rentAmount = 0;
        try {
            rentAmount = Double.parseDouble(rentStr);
        } catch (Exception ignored) {}

        if (rentAmount <= 0) {
            Snackbar.make(etMonthlyRent, "Enter a valid rent amount.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        int dueDay = 1;
        try {
            dueDay = Integer.parseInt(dueDayStr);
            if (dueDay < 1 || dueDay > 31) dueDay = 1;
        } catch (Exception ignored) {}

        long rentPaise = CurrencyUtils.rupeesToPaise(rentAmount);
        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        int finalDueDay = dueDay;
        HouseholdRepository.getInstance().getUserHousehold(currentUid, new RepositoryCallback<Household>() {
            @Override
            public void onSuccess(Household household) {
                Map<String, Long> shares = CurrencyUtils.splitEquallyInPaise(rentPaise, 
                        household.getMemberIds() != null && !household.getMemberIds().isEmpty() ? 
                                household.getMemberIds() : Collections.singletonList(currentUid));

                RentRecord record = new RentRecord(
                        "rent_" + System.currentTimeMillis(),
                        household.getHouseholdId(),
                        "prop_1",
                        landlord.isEmpty() ? "landlord_owner_1" : landlord,
                        title,
                        rentPaise,
                        finalDueDay
                );
                record.setParticipantShares(shares);

                RentRepository.getInstance().saveRentRecord(record, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        Snackbar.make(etPropertyTitle, "Rent agreement saved successfully!", Snackbar.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Snackbar.make(etPropertyTitle, "Saved locally.", Snackbar.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etPropertyTitle, "Error saving record: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}