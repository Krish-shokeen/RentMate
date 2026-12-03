package com.krish.rentmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.PropertyRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyListingsActivity extends AppCompatActivity {

    private LinearLayout layoutEmpty;
    private RecyclerView rvItems;
    private final List<Property> myProperties = new ArrayList<>();
    private MyListingsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        TextView tvTitle = findViewById(R.id.tvScreenTitle);
        tvTitle.setText("My Listings");

        TextView tvEmpty = findViewById(R.id.tvEmptyMessage);
        tvEmpty.setText("You haven't posted any properties yet.");

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        layoutEmpty = findViewById(R.id.layoutEmpty);
        rvItems = findViewById(R.id.rvItems);
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyListingsAdapter();
        rvItems.setAdapter(adapter);

        loadMyListings();
    }

    private void loadMyListings() {
        String uid = AuthRepository.getInstance().isUserAuthenticated() ?
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        PropertyRepository.getInstance().getPropertiesByOwner(uid, new RepositoryCallback<List<Property>>() {
            @Override
            public void onSuccess(List<Property> result) {
                myProperties.clear();
                if (result != null) myProperties.addAll(result);
                adapter.notifyDataSetChanged();
                layoutEmpty.setVisibility(myProperties.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private class MyListingsAdapter extends RecyclerView.Adapter<MyListingsAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_action_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Property p = myProperties.get(position);
            h.tvTitle.setText(p.getTitle());
            h.tvSubtitle.setText(String.format(Locale.US, "₹%,d/mo • %s • %s", p.getRent(), p.getType(), p.getLocation()));
            String badge = (p.isAvailable() ? "Vacant" : "Occupied") + (p.isVerified() ? " • Verified" : "");
            h.tvStatus.setText(badge);

            h.btnPrimary.setText(p.isAvailable() ? "Mark Occupied" : "Mark Vacant");
            h.btnSecondary.setText("Delete");

            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(MyListingsActivity.this, PropertyDetailsActivity.class);
                i.putExtra("property", p);
                startActivity(i);
            });

            h.btnPrimary.setOnClickListener(v -> {
                p.setAvailable(!p.isAvailable());
                PropertyRepository.getInstance().updateProperty(p, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        adapter.notifyItemChanged(h.getBindingAdapterPosition());
                        Snackbar.make(rvItems, "Availability updated.", Snackbar.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Snackbar.make(rvItems, errorMessage, Snackbar.LENGTH_SHORT).show();
                    }
                });
            });

            h.btnSecondary.setOnClickListener(v -> new AlertDialog.Builder(MyListingsActivity.this)
                    .setTitle("Delete Listing")
                    .setMessage("Remove '" + p.getTitle() + "' permanently?")
                    .setPositiveButton("Delete", (d, w) -> PropertyRepository.getInstance().deleteProperty(p.getId(), new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            int pos = h.getBindingAdapterPosition();
                            if (pos != RecyclerView.NO_POSITION) {
                                myProperties.remove(pos);
                                adapter.notifyItemRemoved(pos);
                                layoutEmpty.setVisibility(myProperties.isEmpty() ? View.VISIBLE : View.GONE);
                            }
                            Snackbar.make(rvItems, "Listing deleted.", Snackbar.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Snackbar.make(rvItems, errorMessage, Snackbar.LENGTH_SHORT).show();
                        }
                    }))
                    .setNegativeButton("Cancel", null)
                    .show());
        }

        @Override
        public int getItemCount() {
            return myProperties.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSubtitle, tvStatus;
            MaterialButton btnPrimary, btnSecondary;

            VH(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvItemTitle);
                tvSubtitle = itemView.findViewById(R.id.tvItemSubtitle);
                tvStatus = itemView.findViewById(R.id.tvItemStatus);
                btnPrimary = itemView.findViewById(R.id.btnActionPrimary);
                btnSecondary = itemView.findViewById(R.id.btnActionSecondary);
            }
        }
    }
}
