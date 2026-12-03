package com.krish.rentmate.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;
import com.krish.rentmate.R;
import com.krish.rentmate.models.PropertyVerification;
import com.krish.rentmate.models.ReportModel;
import com.krish.rentmate.repositories.ReportRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.VerificationRepository;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private LinearLayout layoutEmpty;
    private RecyclerView rvAdminItems;
    private final List<PropertyVerification> verifications = new ArrayList<>();
    private final List<ReportModel> reports = new ArrayList<>();
    private boolean showingVerifications = true;
    private AdminAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        layoutEmpty = findViewById(R.id.layoutEmpty);
        rvAdminItems = findViewById(R.id.rvAdminItems);
        rvAdminItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminAdapter();
        rvAdminItems.setAdapter(adapter);

        MaterialButtonToggleGroup toggle = findViewById(R.id.toggleAdminTabs);
        toggle.check(R.id.tabVerifications);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.tabVerifications) {
                showingVerifications = true;
                loadVerifications();
            } else if (checkedId == R.id.tabReports) {
                showingVerifications = false;
                loadReports();
            }
        });

        loadVerifications();
    }

    private void loadVerifications() {
        VerificationRepository.getInstance().getPendingVerifications(new RepositoryCallback<List<PropertyVerification>>() {
            @Override
            public void onSuccess(List<PropertyVerification> result) {
                verifications.clear();
                if (result != null) verifications.addAll(result);
                adapter.notifyDataSetChanged();
                layoutEmpty.setVisibility(verifications.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void loadReports() {
        ReportRepository.getInstance().getPendingReports(new RepositoryCallback<List<ReportModel>>() {
            @Override
            public void onSuccess(List<ReportModel> result) {
                reports.clear();
                if (result != null) reports.addAll(result);
                adapter.notifyDataSetChanged();
                layoutEmpty.setVisibility(reports.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private class AdminAdapter extends RecyclerView.Adapter<AdminAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_action_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            if (showingVerifications) {
                PropertyVerification pv = verifications.get(position);
                h.tvTitle.setText(pv.getPropertyTitle() != null ? pv.getPropertyTitle() : "Property Verification");
                String docs = (pv.getDocumentUrls() != null && !pv.getDocumentUrls().isEmpty())
                        ? "Doc: " + pv.getDocumentUrls().get(0) : "No doc URL attached";
                h.tvSubtitle.setText("Owner: " + pv.getOwnerName() + "\n" + docs);
                String status = pv.getStatus() != null ? pv.getStatus() : "Pending";
                h.tvStatus.setText("Status: " + status);

                boolean isPending = "Pending".equalsIgnoreCase(status);
                h.layoutActions.setVisibility(isPending ? View.VISIBLE : View.GONE);
                h.btnPrimary.setText("Verify");
                h.btnSecondary.setText("Reject");

                h.btnPrimary.setOnClickListener(v -> VerificationRepository.getInstance().updateVerificationStatus(
                        pv.getVerificationId(), pv.getPropertyId(), pv.getOwnerId(), pv.getPropertyTitle(),
                        "Verified", "Approved by Admin", new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                pv.setStatus("Verified");
                                adapter.notifyItemChanged(h.getBindingAdapterPosition());
                                Snackbar.make(rvAdminItems, "Property verified!", Snackbar.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String errorMessage) {
                                Snackbar.make(rvAdminItems, "Admin permission required: " + errorMessage, Snackbar.LENGTH_LONG).show();
                            }
                        }));

                h.btnSecondary.setOnClickListener(v -> VerificationRepository.getInstance().updateVerificationStatus(
                        pv.getVerificationId(), pv.getPropertyId(), pv.getOwnerId(), pv.getPropertyTitle(),
                        "Rejected", "Documents insufficient", new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                pv.setStatus("Rejected");
                                adapter.notifyItemChanged(h.getBindingAdapterPosition());
                                Snackbar.make(rvAdminItems, "Verification rejected.", Snackbar.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String errorMessage) {
                                Snackbar.make(rvAdminItems, "Admin permission required: " + errorMessage, Snackbar.LENGTH_LONG).show();
                            }
                        }));
            } else {
                ReportModel rep = reports.get(position);
                h.tvTitle.setText("Report: " + (rep.getCategory() != null ? rep.getCategory() : "Safety"));
                h.tvSubtitle.setText("By " + rep.getReporterName() + ": " + (rep.getDescription() != null ? rep.getDescription() : ""));
                String status = rep.getStatus() != null ? rep.getStatus() : "Open";
                h.tvStatus.setText("Status: " + status);

                boolean isOpen = "Open".equalsIgnoreCase(status) || "Pending".equalsIgnoreCase(status);
                h.layoutActions.setVisibility(isOpen ? View.VISIBLE : View.GONE);
                h.btnPrimary.setText("Resolve");
                h.btnSecondary.setText("Dismiss");

                h.btnPrimary.setOnClickListener(v -> ReportRepository.getInstance().updateReportStatus(
                        rep.getReportId(), rep.getReporterId(), "Resolved", "Action taken by Safety Team", new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                rep.setStatus("Resolved");
                                adapter.notifyItemChanged(h.getBindingAdapterPosition());
                                Snackbar.make(rvAdminItems, "Report resolved.", Snackbar.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String errorMessage) {
                                Snackbar.make(rvAdminItems, "Admin permission required: " + errorMessage, Snackbar.LENGTH_LONG).show();
                            }
                        }));

                h.btnSecondary.setOnClickListener(v -> ReportRepository.getInstance().updateReportStatus(
                        rep.getReportId(), rep.getReporterId(), "Dismissed", "No violation found", new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                rep.setStatus("Dismissed");
                                adapter.notifyItemChanged(h.getBindingAdapterPosition());
                                Snackbar.make(rvAdminItems, "Report dismissed.", Snackbar.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String errorMessage) {
                                Snackbar.make(rvAdminItems, "Admin permission required: " + errorMessage, Snackbar.LENGTH_LONG).show();
                            }
                        }));
            }
        }

        @Override
        public int getItemCount() {
            return showingVerifications ? verifications.size() : reports.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSubtitle, tvStatus;
            LinearLayout layoutActions;
            MaterialButton btnPrimary, btnSecondary;

            VH(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvItemTitle);
                tvSubtitle = itemView.findViewById(R.id.tvItemSubtitle);
                tvStatus = itemView.findViewById(R.id.tvItemStatus);
                layoutActions = itemView.findViewById(R.id.layoutActions);
                btnPrimary = itemView.findViewById(R.id.btnActionPrimary);
                btnSecondary = itemView.findViewById(R.id.btnActionSecondary);
            }
        }
    }
}
