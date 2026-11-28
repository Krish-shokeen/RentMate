package com.krish.rentmate.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.krish.rentmate.R;
import com.krish.rentmate.adapters.ExpenseAdapter;
import com.krish.rentmate.models.Expense;
import com.krish.rentmate.models.Household;
import com.krish.rentmate.models.PaymentRecord;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.ExpenseRepository;
import com.krish.rentmate.repositories.HouseholdRepository;
import com.krish.rentmate.repositories.PaymentRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentHistoryActivity extends AppCompatActivity {

    private ExpenseAdapter adapter;
    private List<Expense> historyList;
    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        layoutEmpty = findViewById(R.id.layoutEmpty);
        RecyclerView rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        historyList = new ArrayList<>();
        adapter = new ExpenseAdapter(historyList);
        rvHistory.setAdapter(adapter);

        loadHistory();
    }

    private void loadHistory() {
        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        // First fetch general expenses
        ExpenseRepository.getInstance().getExpenses(new RepositoryCallback<List<Expense>>() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                historyList.clear();
                if (expenses != null) historyList.addAll(expenses);

                // Fetch household payments
                HouseholdRepository.getInstance().getUserHousehold(currentUid, new RepositoryCallback<Household>() {
                    @Override
                    public void onSuccess(Household household) {
                        PaymentRepository.getInstance().getHouseholdPayments(household.getHouseholdId(), new RepositoryCallback<List<PaymentRecord>>() {
                            @Override
                            public void onSuccess(List<PaymentRecord> payments) {
                                if (payments != null) {
                                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                                    for (PaymentRecord p : payments) {
                                        Expense payExpense = new Expense(
                                                p.getPaymentId(),
                                                "Payment to " + p.getReceiverName(),
                                                p.getAmountInRupees().doubleValue(),
                                                sdf.format(new Date(p.getPaymentDate())),
                                                p.getRelatedRecordType() != null ? p.getRelatedRecordType() : "Payment",
                                                p.getStatus(),
                                                p.getPayerName(),
                                                "Paid",
                                                R.drawable.ic_check
                                        );
                                        historyList.add(0, payExpense);
                                    }
                                }
                                adapter.updateList(historyList);
                                layoutEmpty.setVisibility(historyList.isEmpty() ? View.VISIBLE : View.GONE);
                            }

                            @Override
                            public void onError(String errorMessage) {
                                adapter.updateList(historyList);
                                layoutEmpty.setVisibility(historyList.isEmpty() ? View.VISIBLE : View.GONE);
                            }
                        });
                    }

                    @Override
                    public void onError(String errorMessage) {
                        adapter.updateList(historyList);
                        layoutEmpty.setVisibility(historyList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }
}