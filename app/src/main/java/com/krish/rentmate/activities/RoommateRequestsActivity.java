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
import com.google.android.material.snackbar.Snackbar;
import com.krish.rentmate.R;
import com.krish.rentmate.models.RoommateRequest;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.RoommateRepository;

import java.util.ArrayList;
import java.util.List;

public class RoommateRequestsActivity extends AppCompatActivity {

    private LinearLayout layoutEmpty;
    private RecyclerView rvItems;
    private final List<RoommateRequest> requests = new ArrayList<>();
    private RequestsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        TextView tvTitle = findViewById(R.id.tvScreenTitle);
        tvTitle.setText("Roommate Requests");

        TextView tvEmpty = findViewById(R.id.tvEmptyMessage);
        tvEmpty.setText("No roommate connection requests yet.");

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        layoutEmpty = findViewById(R.id.layoutEmpty);
        rvItems = findViewById(R.id.rvItems);
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestsAdapter();
        rvItems.setAdapter(adapter);

        loadRequests();
    }

    private void loadRequests() {
        String uid = AuthRepository.getInstance().isUserAuthenticated() ?
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        RoommateRepository.getInstance().getReceivedRequests(uid, new RepositoryCallback<List<RoommateRequest>>() {
            @Override
            public void onSuccess(List<RoommateRequest> result) {
                requests.clear();
                if (result != null) requests.addAll(result);
                adapter.notifyDataSetChanged();
                layoutEmpty.setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private class RequestsAdapter extends RecyclerView.Adapter<RequestsAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_action_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            RoommateRequest req = requests.get(position);
            String senderName = req.getSenderName() != null ? req.getSenderName() : "Student";
            h.tvTitle.setText(senderName);
            h.tvSubtitle.setText("Wants to connect with you as a flatmate");
            String status = req.getStatus() != null ? req.getStatus() : "pending";
            h.tvStatus.setText("Status: " + status.toUpperCase());

            boolean isPending = "pending".equalsIgnoreCase(status);
            h.layoutActions.setVisibility(isPending ? View.VISIBLE : View.GONE);
            h.btnPrimary.setText("Accept");
            h.btnSecondary.setText("Decline");

            h.btnPrimary.setOnClickListener(v -> updateStatus(req, "accepted", h.getBindingAdapterPosition()));
            h.btnSecondary.setOnClickListener(v -> updateStatus(req, "declined", h.getBindingAdapterPosition()));
        }

        private void updateStatus(RoommateRequest req, String newStatus, int pos) {
            RoommateRepository.getInstance().updateRequestStatus(req.getRequestId(), req.getSenderId(), newStatus, new RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    req.setStatus(newStatus);
                    if (pos != RecyclerView.NO_POSITION) adapter.notifyItemChanged(pos);
                    Snackbar.make(rvItems, "Request " + newStatus + ".", Snackbar.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String errorMessage) {
                    Snackbar.make(rvItems, errorMessage, Snackbar.LENGTH_SHORT).show();
                }
            });
        }

        @Override
        public int getItemCount() {
            return requests.size();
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
