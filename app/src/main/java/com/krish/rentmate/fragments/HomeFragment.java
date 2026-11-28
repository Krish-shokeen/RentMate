package com.krish.rentmate.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import com.krish.rentmate.R;
import com.krish.rentmate.activities.ChatListActivity;
import com.krish.rentmate.activities.MainDashboardActivity;
import com.krish.rentmate.activities.NotificationActivity;
import com.krish.rentmate.activities.PreferencesActivity;
import com.krish.rentmate.activities.PropertyDetailsActivity;
import com.krish.rentmate.activities.RoommateDetailsActivity;
import com.krish.rentmate.adapters.PropertyAdapter;
import com.krish.rentmate.adapters.RecommendedPropertyAdapter;
import com.krish.rentmate.adapters.RecommendedRoommateAdapter;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.models.PropertyRecommendation;
import com.krish.rentmate.models.Roommate;
import com.krish.rentmate.models.RoommateRecommendation;
import com.krish.rentmate.models.UserPreferences;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.NotificationRepository;
import com.krish.rentmate.repositories.PreferencesRepository;
import com.krish.rentmate.repositories.PropertyRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.RoommateRepository;
import com.krish.rentmate.utils.RecommendationEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment implements PropertyAdapter.OnPropertyClickListener {

    private PropertyAdapter propertyAdapter;
    private RecommendedPropertyAdapter recPropertyAdapter;
    private RecommendedRoommateAdapter recRoommateAdapter;

    private List<PropertyRecommendation> propertyRecList;
    private List<RoommateRecommendation> roommateRecList;

    private TextView tvGreeting, tvUnreadBadge;
    private UserPreferences currentPreferences;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {});

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvUnreadBadge = view.findViewById(R.id.tvUnreadBadge);
        ImageView ivNotification = view.findViewById(R.id.ivNotification);
        ImageView ivChat = view.findViewById(R.id.ivChat);

        TextView tvCustomizePrefs = view.findViewById(R.id.tvCustomizePrefs);
        MaterialCardView cvSearchBar = view.findViewById(R.id.cvSearchBar);
        MaterialCardView catApartments = view.findViewById(R.id.catApartments);
        MaterialCardView catPGs = view.findViewById(R.id.catPGs);
        MaterialCardView catShared = view.findViewById(R.id.catShared);
        MaterialCardView catStudios = view.findViewById(R.id.catStudios);
        TextView tvSeeAllFeatured = view.findViewById(R.id.tvSeeAllFeatured);

        MaterialButton btnViewRoommates = view.findViewById(R.id.btnViewRoommates);
        MaterialButton btnManageExpenses = view.findViewById(R.id.btnManageExpenses);

        // Recommended Properties Horizontal RV
        RecyclerView rvRecommendedProperties = view.findViewById(R.id.rvRecommendedProperties);
        rvRecommendedProperties.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        propertyRecList = new ArrayList<>();
        recPropertyAdapter = new RecommendedPropertyAdapter(propertyRecList, new RecommendedPropertyAdapter.OnRecommendedPropertyClickListener() {
            @Override
            public void onPropertyClick(Property property) {
                Intent intent = new Intent(getActivity(), PropertyDetailsActivity.class);
                intent.putExtra("property", property);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Property property, int position) {
                togglePropertyFavorite(property);
            }
        });
        rvRecommendedProperties.setAdapter(recPropertyAdapter);

        // Recommended Roommates Horizontal RV
        RecyclerView rvRecommendedRoommates = view.findViewById(R.id.rvRecommendedRoommates);
        rvRecommendedRoommates.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        roommateRecList = new ArrayList<>();
        recRoommateAdapter = new RecommendedRoommateAdapter(roommateRecList, new RecommendedRoommateAdapter.OnRecommendedRoommateClickListener() {
            @Override
            public void onViewProfileClick(Roommate roommate) {
                Intent intent = new Intent(getActivity(), RoommateDetailsActivity.class);
                intent.putExtra("roommate", roommate);
                startActivity(intent);
            }

            @Override
            public void onConnectClick(Roommate roommate, int position) {
                connectRoommate(roommate);
            }
        });
        rvRecommendedRoommates.setAdapter(recRoommateAdapter);

        // Featured Properties Vertical RV
        RecyclerView rvFeaturedProperties = view.findViewById(R.id.rvFeaturedProperties);
        rvFeaturedProperties.setLayoutManager(new LinearLayoutManager(getContext()));
        propertyAdapter = new PropertyAdapter(new ArrayList<>(), this);
        rvFeaturedProperties.setAdapter(propertyAdapter);

        loadGreeting();
        loadUserPreferencesAndRecommendations();
        checkNotificationPermission();

        // Customize Preferences
        tvCustomizePrefs.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PreferencesActivity.class);
            startActivity(intent);
        });

        // Notification & Chat clicks
        ivNotification.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NotificationActivity.class);
            startActivity(intent);
        });

        ivChat.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ChatListActivity.class);
            startActivity(intent);
        });

        // Navigation handlers
        View.OnClickListener goToExplore = v -> {
            if (getActivity() instanceof MainDashboardActivity) {
                ((MainDashboardActivity) getActivity()).navigateToTab(R.id.nav_explore);
            }
        };

        cvSearchBar.setOnClickListener(goToExplore);
        catApartments.setOnClickListener(goToExplore);
        catPGs.setOnClickListener(goToExplore);
        catShared.setOnClickListener(goToExplore);
        catStudios.setOnClickListener(goToExplore);
        tvSeeAllFeatured.setOnClickListener(goToExplore);

        btnViewRoommates.setOnClickListener(v -> {
            if (getActivity() instanceof MainDashboardActivity) {
                ((MainDashboardActivity) getActivity()).navigateToTab(R.id.nav_roommates);
            }
        });

        btnManageExpenses.setOnClickListener(v -> {
            if (getActivity() instanceof MainDashboardActivity) {
                ((MainDashboardActivity) getActivity()).navigateToTab(R.id.nav_expenses);
            }
        });

        return view;
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && getContext() != null) {
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void loadGreeting() {
        FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
        if (user != null) {
            if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
                tvGreeting.setText("Good morning, " + user.getDisplayName());
            } else {
                tvGreeting.setText("Good morning, Krish");
            }
            NotificationRepository.getInstance().fetchAndSaveToken(user.getUid());
        } else {
            tvGreeting.setText("Good morning, Krish");
        }
    }

    private void loadUserPreferencesAndRecommendations() {
        String uid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        PreferencesRepository.getInstance().getUserPreferences(uid, new RepositoryCallback<UserPreferences>() {
            @Override
            public void onSuccess(UserPreferences prefs) {
                currentPreferences = prefs != null ? prefs : new UserPreferences(uid);
                generatePropertyRecommendations();
                generateRoommateRecommendations();
            }

            @Override
            public void onError(String errorMessage) {
                currentPreferences = new UserPreferences(uid);
                generatePropertyRecommendations();
                generateRoommateRecommendations();
            }
        });
    }

    private void generatePropertyRecommendations() {
        PropertyRepository.getInstance().getProperties(new RepositoryCallback<List<Property>>() {
            @Override
            public void onSuccess(List<Property> result) {
                if (result != null) {
                    List<Property> featured = result.subList(0, Math.min(result.size(), 3));
                    propertyAdapter.updateList(featured);

                    // Score properties using Recommendation Engine
                    propertyRecList.clear();
                    for (Property p : result) {
                        PropertyRecommendation rec = RecommendationEngine.scoreProperty(p, currentPreferences);
                        propertyRecList.add(rec);
                    }

                    // Sort by match score descending
                    propertyRecList.sort((r1, r2) -> Integer.compare(r2.getMatchScore(), r1.getMatchScore()));
                    recPropertyAdapter.updateList(propertyRecList);
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    private void generateRoommateRecommendations() {
        RoommateRepository.getInstance().getRoommates(new RepositoryCallback<List<Roommate>>() {
            @Override
            public void onSuccess(List<Roommate> result) {
                if (result != null) {
                    roommateRecList.clear();
                    for (Roommate r : result) {
                        RoommateRecommendation rec = RecommendationEngine.scoreRoommate(r, currentPreferences);
                        roommateRecList.add(rec);
                    }

                    // Sort by match score descending
                    roommateRecList.sort((r1, r2) -> Integer.compare(r2.getMatchScore(), r1.getMatchScore()));
                    recRoommateAdapter.updateList(roommateRecList);
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    private void togglePropertyFavorite(Property property) {
        if (AuthRepository.getInstance().isUserAuthenticated()) {
            String uid = AuthRepository.getInstance().getCurrentUser().getUid();
            PropertyRepository.getInstance().toggleFavorite(uid, property.getId(), property.isFavorite(), new RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {}

                @Override
                public void onError(String errorMessage) {}
            });
        }
    }

    private void connectRoommate(Roommate roommate) {
        roommate.setConnected(true);
        recRoommateAdapter.notifyDataSetChanged();

        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";
        String currentName = AuthRepository.getInstance().isUserAuthenticated() && 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() != null ? 
                AuthRepository.getInstance().getCurrentUser().getDisplayName() : "Krish";

        RoommateRepository.getInstance().sendConnectionRequest(currentUid, currentName, roommate.getUid(), new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (getView() != null) {
                    Snackbar.make(getView(), "Connection request sent to " + roommate.getName() + "!", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (getView() != null) {
                    Snackbar.make(getView(), errorMessage, Snackbar.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadUnreadNotificationCount() {
        if (AuthRepository.getInstance().isUserAuthenticated() && tvUnreadBadge != null) {
            String uid = AuthRepository.getInstance().getCurrentUser().getUid();
            NotificationRepository.getInstance().getUnreadCount(uid, new RepositoryCallback<Integer>() {
                @Override
                public void onSuccess(Integer count) {
                    if (count != null && count > 0) {
                        tvUnreadBadge.setText(String.valueOf(count));
                        tvUnreadBadge.setVisibility(View.VISIBLE);
                    } else {
                        tvUnreadBadge.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    tvUnreadBadge.setVisibility(View.GONE);
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUnreadNotificationCount();
        loadUserPreferencesAndRecommendations();
    }

    @Override
    public void onPropertyClick(Property property) {
        Intent intent = new Intent(getActivity(), PropertyDetailsActivity.class);
        intent.putExtra("property", property);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Property property, int position) {
        togglePropertyFavorite(property);
    }
}