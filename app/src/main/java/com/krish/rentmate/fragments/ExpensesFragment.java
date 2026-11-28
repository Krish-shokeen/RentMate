package com.krish.rentmate.fragments;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.krish.rentmate.R;
import com.krish.rentmate.activities.AddExpenseActivity;
import com.krish.rentmate.activities.PaymentHistoryActivity;
import com.krish.rentmate.activities.RecordPaymentActivity;
import com.krish.rentmate.activities.RentManagementActivity;
import com.krish.rentmate.adapters.ExpenseAdapter;
import com.krish.rentmate.models.BillReminder;
import com.krish.rentmate.models.Expense;
import com.krish.rentmate.models.Household;
import com.krish.rentmate.models.RentRecord;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.BillReminderRepository;
import com.krish.rentmate.repositories.ExpenseRepository;
import com.krish.rentmate.repositories.HouseholdRepository;
import com.krish.rentmate.repositories.RentRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ExpensesFragment extends Fragment {

    private ExpenseAdapter adapter;
    private List<Expense> expenseList;
    private TextView tvTotalExpenses, tvTotalRent, tvYouOwe, tvOwedToYou;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_expenses, container, false);

        expenseList = new ArrayList<>();

        tvTotalExpenses = view.findViewById(R.id.tvTotalExpenses);
        tvTotalRent = view.findViewById(R.id.tvTotalRent);
        tvYouOwe = view.findViewById(R.id.tvYouOwe);
        tvOwedToYou = view.findViewById(R.id.tvOwedToYou);

        ImageView btnHistory = view.findViewById(R.id.btnHistory);
        TextView tvViewAllHistory = view.findViewById(R.id.tvViewAllHistory);

        MaterialButton btnAddExpense = view.findViewById(R.id.btnAddExpense);
        MaterialButton btnManageRent = view.findViewById(R.id.btnManageRent);
        MaterialButton btnRecordPayment = view.findViewById(R.id.btnRecordPayment);
        MaterialButton btnSetReminder = view.findViewById(R.id.btnSetReminder);

        RecyclerView rvExpenses = view.findViewById(R.id.rvExpenses);
        rvExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ExpenseAdapter(expenseList);
        rvExpenses.setAdapter(adapter);

        btnAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddExpenseActivity.class);
            startActivity(intent);
        });

        btnManageRent.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), RentManagementActivity.class);
            startActivity(intent);
        });

        btnRecordPayment.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), RecordPaymentActivity.class);
            startActivity(intent);
        });

        btnSetReminder.setOnClickListener(v -> showSetReminderDialog());

        View.OnClickListener openHistory = v -> {
            Intent intent = new Intent(getActivity(), PaymentHistoryActivity.class);
            startActivity(intent);
        };

        btnHistory.setOnClickListener(openHistory);
        tvViewAllHistory.setOnClickListener(openHistory);

        loadDashboardData();

        return view;
    }

    private void showSetReminderDialog() {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_bill_reminder, null);
        EditText etTitle = dialogView.findViewById(R.id.etReminderTitle);
        EditText etAmount = dialogView.findViewById(R.id.etReminderAmount);
        EditText etCategory = dialogView.findViewById(R.id.etReminderCategory);
        EditText etDate = dialogView.findViewById(R.id.etReminderDate);

        Calendar calendar = Calendar.getInstance();

        etDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(
                    requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth, 9, 0, 0); // 9:00 AM on due date
                        etDate.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePicker.show();
        });

        new AlertDialog.Builder(requireContext())
                .setTitle("Schedule Bill Reminder")
                .setView(dialogView)
                .setPositiveButton("Schedule", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String amountStr = etAmount.getText().toString().trim();
                    String category = etCategory.getText().toString().trim();
                    String dueDate = etDate.getText().toString().trim();

                    if (title.isEmpty()) {
                        if (getView() != null) Snackbar.make(getView(), "Title is required.", Snackbar.LENGTH_SHORT).show();
                        return;
                    }

                    double amount = 0;
                    try {
                        amount = Double.parseDouble(amountStr);
                    } catch (Exception ignored) {}

                    String uid = AuthRepository.getInstance().isUserAuthenticated() ? 
                            AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

                    BillReminder reminder = new BillReminder(
                            "rem_" + System.currentTimeMillis(),
                            uid,
                            title,
                            amount,
                            category.isEmpty() ? "Bills" : category,
                            dueDate.isEmpty() ? "Upcoming" : dueDate,
                            calendar.getTimeInMillis()
                    );

                    BillReminderRepository.getInstance().addOrUpdateReminder(getContext(), reminder, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            if (getView() != null) {
                                Snackbar.make(getView(), "Bill reminder scheduled for " + reminder.getTitle() + "!", Snackbar.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getView() != null) {
                                Snackbar.make(getView(), "Reminder set locally.", Snackbar.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadDashboardData() {
        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        // Load Expenses
        ExpenseRepository.getInstance().getExpenses(new RepositoryCallback<List<Expense>>() {
            @Override
            public void onSuccess(List<Expense> result) {
                if (result != null) {
                    expenseList = result;
                    adapter.updateList(expenseList);

                    double total = 0;
                    for (Expense e : expenseList) {
                        total += e.getAmount();
                    }
                    if (tvTotalExpenses != null) {
                        tvTotalExpenses.setText(CurrencyUtils.formatINR(total));
                    }
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });

        // Load Rent & Balances
        HouseholdRepository.getInstance().getUserHousehold(currentUid, new RepositoryCallback<Household>() {
            @Override
            public void onSuccess(Household household) {
                RentRepository.getInstance().getRentRecords(household.getHouseholdId(), new RepositoryCallback<List<RentRecord>>() {
                    @Override
                    public void onSuccess(List<RentRecord> records) {
                        if (records != null && !records.isEmpty() && tvTotalRent != null) {
                            double rentSum = 0;
                            for (RentRecord r : records) {
                                rentSum += r.getMonthlyAmountInRupees().doubleValue();
                            }
                            tvTotalRent.setText(CurrencyUtils.formatINR(rentSum));
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {}
                });
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }
}