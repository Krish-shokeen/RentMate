package com.krish.rentmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.krish.rentmate.R;
import com.krish.rentmate.adapters.PropertyAdapter;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.PropertyRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SavedPropertiesActivity extends AppCompatActivity implements PropertyAdapter.OnPropertyClickListener {

    private LinearLayout layoutEmpty;
    private PropertyAdapter adapter;
    private final List<Property> savedList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        TextView tvTitle = findViewById(R.id.tvScreenTitle);
        tvTitle.setText("Saved Properties");

        TextView tvEmpty = findViewById(R.id.tvEmptyMessage);
        tvEmpty.setText("No saved properties yet.");

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        layoutEmpty = findViewById(R.id.layoutEmpty);
        RecyclerView rvItems = findViewById(R.id.rvItems);
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PropertyAdapter(savedList, this);
        rvItems.setAdapter(adapter);

        loadSavedProperties();
    }

    private void loadSavedProperties() {
        if (!AuthRepository.getInstance().isUserAuthenticated()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            return;
        }

        String uid = AuthRepository.getInstance().getCurrentUser().getUid();
        PropertyRepository.getInstance().getFavoritePropertyIds(uid, new RepositoryCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> favIds) {
                if (favIds == null || favIds.isEmpty()) {
                    savedList.clear();
                    adapter.updateList(savedList);
                    layoutEmpty.setVisibility(View.VISIBLE);
                    return;
                }
                Set<String> idSet = new HashSet<>(favIds);
                PropertyRepository.getInstance().getProperties(new RepositoryCallback<List<Property>>() {
                    @Override
                    public void onSuccess(List<Property> allProps) {
                        savedList.clear();
                        if (allProps != null) {
                            for (Property p : allProps) {
                                if (idSet.contains(p.getId())) {
                                    p.setFavorite(true);
                                    savedList.add(p);
                                }
                            }
                        }
                        adapter.updateList(savedList);
                        layoutEmpty.setVisibility(savedList.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onPropertyClick(Property property) {
        Intent intent = new Intent(this, PropertyDetailsActivity.class);
        intent.putExtra("property", property);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Property property, int position) {
        if (!AuthRepository.getInstance().isUserAuthenticated()) return;
        String uid = AuthRepository.getInstance().getCurrentUser().getUid();
        PropertyRepository.getInstance().toggleFavorite(uid, property.getId(), property.isFavorite(), new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (!property.isFavorite() && position >= 0 && position < savedList.size()) {
                    savedList.remove(position);
                    adapter.notifyItemRemoved(position);
                    layoutEmpty.setVisibility(savedList.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }
}
