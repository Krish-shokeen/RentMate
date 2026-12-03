package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Expense;
import com.krish.rentmate.models.Household;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.ExpenseRepository;
import com.krish.rentmate.repositories.HouseholdRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.utils.CurrencyUtils;
import com.krish.rentmate.utils.ValidationUtils;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddExpenseActivity extends AppCompatActivity {

    private TextInputLayout tilExpenseTitle, tilExpenseAmount;
    private TextInputEditText etExpenseTitle, etExpenseAmount, etExpenseCategory, etPaidBy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        tilExpenseTitle = findViewById(R.id.tilExpenseTitle);
        tilExpenseAmount = findViewById(R.id.tilExpenseAmount);

        etExpenseTitle = findViewById(R.id.etExpenseTitle);
        etExpenseAmount = findViewById(R.id.etExpenseAmount);
        etExpenseCategory = findViewById(R.id.etExpenseCategory);
        etPaidBy = findViewById(R.id.etPaidBy);

        if (AuthRepository.getInstance().isUserAuthenticated()
                && AuthRepository.getInstance().getCurrentUser().getDisplayName() != null) {
            etPaidBy.setText(AuthRepository.getInstance().getCurrentUser().getDisplayName());
        }

        MaterialButton btnSaveExpense = findViewById(R.id.btnSaveExpense);
        btnSaveExpense.setOnClickListener(v -> saveExpense());
    }

    private void saveExpense() {
        String title = etExpenseTitle.getText() != null ? etExpenseTitle.getText().toString().trim() : "";
        String amountStr = etExpenseAmount.getText() != null ? etExpenseAmount.getText().toString().trim() : "";
        String category = etExpenseCategory.getText() != null ? etExpenseCategory.getText().toString().trim() : "General";
        String paidBy = etPaidBy.getText() != null ? etPaidBy.getText().toString().trim() : "Me";

        tilExpenseTitle.setError(null);
        tilExpenseAmount.setError(null);

        boolean isValid = true;

        if (!ValidationUtils.isNotEmpty(title)) {
            tilExpenseTitle.setError("Title is required");
            isValid = false;
        }

        double amount = 0;
        if (!ValidationUtils.isNotEmpty(amountStr)) {
            tilExpenseAmount.setError("Amount is required");
            isValid = false;
        } else {
            try {
                amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    tilExpenseAmount.setError("Enter a valid amount");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilExpenseAmount.setError("Invalid number");
                isValid = false;
            }
        }

        if (!isValid) return;

        String today = new SimpleDateFormat("MMM dd, yyyy", Locale.US).format(new Date());
        int iconRes = R.drawable.ic_receipt;
        String lowerCat = category.toLowerCase(Locale.US);
        if (lowerCat.contains("rent")) iconRes = R.drawable.ic_house;
        else if (lowerCat.contains("electr")) iconRes = R.drawable.ic_flash;
        else if (lowerCat.contains("water")) iconRes = R.drawable.ic_water;
        else if (lowerCat.contains("wifi") || lowerCat.contains("net")) iconRes = R.drawable.ic_wifi;
        else if (lowerCat.contains("groc") || lowerCat.contains("food")) iconRes = R.drawable.ic_shopping_cart;

        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ?
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";
        double finalAmount = amount;
        int finalIconRes = iconRes;

        HouseholdRepository.getInstance().getUserHousehold(currentUid, new RepositoryCallback<Household>() {
            @Override
            public void onSuccess(Household household) {
                List<String> members = (household.getMemberIds() != null && !household.getMemberIds().isEmpty())
                        ? household.getMemberIds() : Collections.singletonList(currentUid);

                long totalPaise = CurrencyUtils.rupeesToPaise(finalAmount);
                Map<String, Long> shares = CurrencyUtils.splitEquallyInPaise(totalPaise, members);

                String splitLabel = members.size() > 1 ? ("Split (" + members.size() + " roommates)") : "Personal";

                Expense newExpense = new Expense(
                        "e_" + System.currentTimeMillis(),
                        title,
                        finalAmount,
                        today,
                        category.isEmpty() ? "General" : category,
                        "Paid",
                        paidBy.isEmpty() ? "Roommate" : paidBy,
                        splitLabel,
                        finalIconRes
                );
                newExpense.setCreatedBy(currentUid);
                newExpense.setHouseholdId(household.getHouseholdId());
                newExpense.setParticipantIds(members);
                newExpense.setParticipantShares(shares);

                ExpenseRepository.getInstance().addHouseholdExpense(household.getHouseholdId(), newExpense, new RepositoryCallback<String>() {
                    @Override
                    public void onSuccess(String result) {
                        Snackbar.make(tilExpenseTitle, "Expense split & saved!", Snackbar.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Snackbar.make(tilExpenseTitle, "Failed to save: " + errorMessage, Snackbar.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(tilExpenseTitle, "Household lookup failed: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
