package com.krish.rentmate.fragments;

import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.krish.rentmate.models.PaymentRecord;
import com.krish.rentmate.models.RentRecord;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.BillReminderRepository;
import com.krish.rentmate.repositories.ExpenseRepository;
import com.krish.rentmate.repositories.HouseholdRepository;
import com.krish.rentmate.repositories.PaymentRepository;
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
    private Household currentHousehold;
    private long netYouOwePaise = 0;
    private long netOwedToYouPaise = 0;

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
        MaterialButton btnHousehold = view.findViewById(R.id.btnHousehold);
        MaterialButton btnSettleUp = view.findViewById(R.id.btnSettleUp);

        RecyclerView rvExpenses = view.findViewById(R.id.rvExpenses);
        rvExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ExpenseAdapter(expenseList);
        rvExpenses.setAdapter(adapter);

        btnAddExpense.setOnClickListener(v -> startActivity(new Intent(getActivity(), AddExpenseActivity.class)));
        btnManageRent.setOnClickListener(v -> startActivity(new Intent(getActivity(), RentManagementActivity.class)));
        btnRecordPayment.setOnClickListener(v -> startActivity(new Intent(getActivity(), RecordPaymentActivity.class)));
        btnSetReminder.setOnClickListener(v -> showSetReminderDialog());
        btnHousehold.setOnClickListener(v -> showHouseholdDialog());
        btnSettleUp.setOnClickListener(v -> showSettleUpDialog());

        View.OnClickListener openHistory = v -> startActivity(new Intent(getActivity(), PaymentHistoryActivity.class));
        btnHistory.setOnClickListener(openHistory);
        tvViewAllHistory.setOnClickListener(openHistory);

        loadDashboardData();

        return view;
    }

    private void showHouseholdDialog() {
        if (getContext() == null) return;
        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ?
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";
        String currentName = AuthRepository.getInstance().isUserAuthenticated() &&
                AuthRepository.getInstance().getCurrentUser().getDisplayName() != null ?
                AuthRepository.getInstance().getCurrentUser().getDisplayName() : "Roommate";

        if (currentHousehold == null) {
            if (getView() != null) Snackbar.make(getView(), "Loading household...", Snackbar.LENGTH_SHORT).show();
            return;
        }

        int memberCount = currentHousehold.getMemberIds() != null ? currentHousehold.getMemberIds().size() : 1;
        String inviteText = (currentHousehold.getInviteCode() != null && !currentHousehold.getInviteCode().isEmpty())
                ? currentHousehold.getInviteCode() : "Not generated yet";

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        TextView tvInfo = new TextView(requireContext());
        tvInfo.setText(String.format(Locale.US,
                "Household: %s\nMembers: %d\nInvite Code: %s\n\nShare your code so flatmates can split expenses & rent together, or enter a flatmate's code below:",
                currentHousehold.getName(), memberCount, inviteText));
        layout.addView(tvInfo);

        EditText etJoinCode = new EditText(requireContext());
        etJoinCode.setHint("Enter 6-char invite code (e.g. RM4K9P)");
        layout.addView(etJoinCode);

        new AlertDialog.Builder(requireContext())
                .setTitle("Shared Household")
                .setView(layout)
                .setPositiveButton("Join by Code", (d, w) -> {
                    String code = etJoinCode.getText().toString().trim();
                    HouseholdRepository.getInstance().joinHouseholdByCode(code, currentUid, currentName, new RepositoryCallback<Household>() {
                        @Override
                        public void onSuccess(Household joined) {
                            currentHousehold = joined;
                            loadDashboardData();
                            if (getView() != null) {
                                Snackbar.make(getView(), "Joined household: " + (joined != null ? joined.getName() : ""), Snackbar.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getView() != null) {
                                Snackbar.make(getView(), errorMessage, Snackbar.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .setNeutralButton("Generate / Copy Invite", (d, w) -> HouseholdRepository.getInstance().getOrCreateInviteCode(
                        currentHousehold, currentUid, new RepositoryCallback<String>() {
                            @Override
                            public void onSuccess(String code) {
                                ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                                if (cm != null) {
                                    cm.setPrimaryClip(ClipData.newPlainText("RentMate Household Code", code));
                                }
                                if (getView() != null) {
                                    Snackbar.make(getView(), "Invite code " + code + " copied!", Snackbar.LENGTH_LONG).show();
                                }
                            }

                            @Override
                            public void onError(String errorMessage) {
                                if (getView() != null) Snackbar.make(getView(), errorMessage, Snackbar.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Close", null)
                .show();
    }

    private void showSettleUpDialog() {
        if (getContext() == null) return;
        String youOweStr = CurrencyUtils.formatINR(CurrencyUtils.paiseToRupees(netYouOwePaise));
        String owedStr = CurrencyUtils.formatINR(CurrencyUtils.paiseToRupees(netOwedToYouPaise));

        new AlertDialog.Builder(requireContext())
                .setTitle("Household Settlement Summary")
                .setMessage("You Owe: " + youOweStr + "\nOwed To You: " + owedStr + "\n\nRecord a payment now to settle your household balance.")
                .setPositiveButton("Pay / Settle Now", (d, w) -> {
                    Intent i = new Intent(getActivity(), RecordPaymentActivity.class);
                    if (netYouOwePaise > 0) {
                        i.putExtra("prefill_amount", CurrencyUtils.paiseToRupees(netYouOwePaise));
                    }
                    startActivity(i);
                })
                .setNegativeButton("Close", null)
                .show();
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
                        calendar.set(year, month, dayOfMonth, 9, 0, 0);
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

        HouseholdRepository.getInstance().getUserHousehold(currentUid, new RepositoryCallback<Household>() {
            @Override
            public void onSuccess(Household household) {
                currentHousehold = household;
                String hhId = household.getHouseholdId();

                ExpenseRepository.getInstance().getHouseholdExpenses(hhId, new RepositoryCallback<List<Expense>>() {
                    @Override
                    public void onSuccess(List<Expense> result) {
                        expenseList = result != null ? result : new ArrayList<>();
                        adapter.updateList(expenseList);

                        long totalPaise = 0;
                        for (Expense e : expenseList) {
                            totalPaise += e.getTotalAmountInPaise();
                        }
                        if (tvTotalExpenses != null) {
                            tvTotalExpenses.setText(CurrencyUtils.formatINR(CurrencyUtils.paiseToRupees(totalPaise)));
                        }

                        PaymentRepository.getInstance().getHouseholdPayments(hhId, new RepositoryCallback<List<PaymentRecord>>() {
                            @Override
                            public void onSuccess(List<PaymentRecord> payments) {
                                recomputeBalances(currentUid, expenseList, payments);
                            }

                            @Override
                            public void onError(String errorMessage) {
                                recomputeBalances(currentUid, expenseList, new ArrayList<>());
                            }
                        });
                    }

                    @Override
                    public void onError(String errorMessage) {}
                });

                RentRepository.getInstance().getRentRecords(hhId, new RepositoryCallback<List<RentRecord>>() {
                    @Override
                    public void onSuccess(List<RentRecord> records) {
                        if (records != null && tvTotalRent != null) {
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

    private void recomputeBalances(String currentUid, List<Expense> expenses, List<PaymentRecord> payments) {
        long owedByMe = 0;
        long owedToMe = 0;

        for (Expense e : expenses) {
            long total = e.getTotalAmountInPaise();
            long myShare = (e.getParticipantShares() != null && e.getParticipantShares().containsKey(currentUid))
                    ? e.getParticipantShares().get(currentUid) : 0L;

            if (currentUid.equals(e.getCreatedBy())) {
                owedToMe += Math.max(0L, total - myShare);
            } else if (myShare > 0) {
                owedByMe += myShare;
            }
        }

        if (payments != null) {
            for (PaymentRecord p : payments) {
                if (currentUid.equals(p.getPayerId())) {
                    owedByMe = Math.max(0L, owedByMe - p.getAmountInPaise());
                } else if (currentUid.equals(p.getReceiverId())) {
                    owedToMe = Math.max(0L, owedToMe - p.getAmountInPaise());
                }
            }
        }

        netYouOwePaise = owedByMe;
        netOwedToYouPaise = owedToMe;

        if (tvYouOwe != null) {
            tvYouOwe.setText(CurrencyUtils.formatINR(CurrencyUtils.paiseToRupees(owedByMe)));
        }
        if (tvOwedToYou != null) {
            tvOwedToYou.setText(CurrencyUtils.formatINR(CurrencyUtils.paiseToRupees(owedToMe)));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }
}
