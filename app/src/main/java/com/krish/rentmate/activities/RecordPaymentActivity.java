package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Household;
import com.krish.rentmate.models.NotificationModel;
import com.krish.rentmate.models.PaymentRecord;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.HouseholdRepository;
import com.krish.rentmate.repositories.NotificationRepository;
import com.krish.rentmate.repositories.PaymentRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.utils.CurrencyUtils;

public class RecordPaymentActivity extends AppCompatActivity {

    private TextInputEditText etPayerName, etReceiverName, etPaymentAmount, etPaymentMethod, etReferenceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_payment);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etPayerName = findViewById(R.id.etPayerName);
        etReceiverName = findViewById(R.id.etReceiverName);
        etPaymentAmount = findViewById(R.id.etPaymentAmount);
        etPaymentMethod = findViewById(R.id.etPaymentMethod);
        etReferenceId = findViewById(R.id.etReferenceId);

        double prefill = getIntent().getDoubleExtra("prefill_amount", 0.0);
        if (prefill > 0) {
            etPaymentAmount.setText(String.valueOf(prefill));
        }

        MaterialButton btnSubmitPayment = findViewById(R.id.btnSubmitPayment);
        btnSubmitPayment.setOnClickListener(v -> submitPayment());
    }

    private void submitPayment() {
        String payer = etPayerName.getText() != null ? etPayerName.getText().toString().trim() : "";
        String receiver = etReceiverName.getText() != null ? etReceiverName.getText().toString().trim() : "";
        String amountStr = etPaymentAmount.getText() != null ? etPaymentAmount.getText().toString().trim() : "";
        String method = etPaymentMethod.getText() != null ? etPaymentMethod.getText().toString().trim() : "Cash";
        String reference = etReferenceId.getText() != null ? etReferenceId.getText().toString().trim() : "";

        if (payer.isEmpty()) {
            Snackbar.make(etPayerName, "Payer name is required.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        double amount = 0;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (Exception ignored) {}

        if (amount <= 0) {
            Snackbar.make(etPaymentAmount, "Enter a valid amount.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        long amountPaise = CurrencyUtils.rupeesToPaise(amount);
        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        double finalAmount = amount;
        HouseholdRepository.getInstance().getUserHousehold(currentUid, new RepositoryCallback<Household>() {
            @Override
            public void onSuccess(Household household) {
                PaymentRecord payment = new PaymentRecord(
                        "pay_" + System.currentTimeMillis(),
                        household.getHouseholdId(),
                        currentUid,
                        payer,
                        "receiver_uid",
                        receiver.isEmpty() ? "Landlord / Roommate" : receiver,
                        "rec_general",
                        "Expense",
                        amountPaise,
                        method.isEmpty() ? "Cash" : method,
                        reference
                );

                PaymentRepository.getInstance().recordPayment(payment, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        // Create notification record for payment event
                        NotificationModel notif = new NotificationModel(
                                "notif_" + System.currentTimeMillis(),
                                currentUid,
                                "Payment Recorded",
                                String.format("A payment of %s by %s was recorded.", CurrencyUtils.formatINR(finalAmount), payer),
                                "bills",
                                payment.getPaymentId()
                        );
                        NotificationRepository.getInstance().saveNotification(notif, null);

                        Snackbar.make(etPayerName, "Payment recorded successfully!", Snackbar.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Snackbar.make(etPayerName, "Payment recorded locally.", Snackbar.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etPayerName, "Error recording payment: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}