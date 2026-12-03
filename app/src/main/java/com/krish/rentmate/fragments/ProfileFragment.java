package com.krish.rentmate.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import com.krish.rentmate.R;
import com.krish.rentmate.activities.AdminDashboardActivity;
import com.krish.rentmate.activities.BlockedUsersActivity;
import com.krish.rentmate.activities.ChatListActivity;
import com.krish.rentmate.activities.MainActivity;
import com.krish.rentmate.activities.MyListingsActivity;
import com.krish.rentmate.activities.NotificationActivity;
import com.krish.rentmate.activities.PaymentHistoryActivity;
import com.krish.rentmate.activities.PreferencesActivity;
import com.krish.rentmate.activities.PropertyVerificationActivity;
import com.krish.rentmate.activities.RoommateRequestsActivity;
import com.krish.rentmate.activities.SavedPropertiesActivity;
import com.krish.rentmate.models.User;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.StorageRepository;
import com.krish.rentmate.repositories.UserRepository;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    private ImageView ivProfileImage;
    private TextView tvName, tvEmail, tvStudentBadge;
    private User currentUserProfile;

    private final ActivityResultLauncher<String> pickProfilePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null || getContext() == null) return;
                FirebaseUser fbUser = AuthRepository.getInstance().getCurrentUser();
                if (fbUser == null) return;

                Glide.with(getContext()).load(uri).circleCrop().into(ivProfileImage);
                StorageRepository.getInstance().uploadProfileImage(fbUser.getUid(), uri, new RepositoryCallback<String>() {
                    @Override
                    public void onSuccess(String downloadUrl) {
                        User user = currentUserProfile != null ? currentUserProfile :
                                new User(fbUser.getUid(), tvName.getText().toString(), fbUser.getEmail(), "");
                        user.setProfileImageUrl(downloadUrl);
                        UserRepository.getInstance().updateUserProfile(user, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                currentUserProfile = user;
                                if (getView() != null) {
                                    Snackbar.make(getView(), "Profile photo updated!", Snackbar.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onError(String errorMessage) {}
                        });
                    }

                    @Override
                    public void onError(String errorMessage) {
                        if (getView() != null) {
                            Snackbar.make(getView(), "Upload failed: " + errorMessage, Snackbar.LENGTH_SHORT).show();
                        }
                    }
                });
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        ivProfileImage = view.findViewById(R.id.ivProfileImage);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvStudentBadge = view.findViewById(R.id.tvStudentBadge);
        MaterialButton btnEditProfile = view.findViewById(R.id.btnEditProfile);

        ivProfileImage.setOnClickListener(v -> pickProfilePhotoLauncher.launch("image/*"));
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        tvStudentBadge.setOnClickListener(v -> showStudentVerificationDialog());

        view.findViewById(R.id.optListings).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), MyListingsActivity.class)));

        view.findViewById(R.id.optSaved).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), SavedPropertiesActivity.class)));

        view.findViewById(R.id.optRequests).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), RoommateRequestsActivity.class)));

        view.findViewById(R.id.optExpenseHistory).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), PaymentHistoryActivity.class)));

        view.findViewById(R.id.optNotifications).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), NotificationActivity.class)));

        view.findViewById(R.id.optChats).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), ChatListActivity.class)));

        view.findViewById(R.id.optPreferences).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), PreferencesActivity.class)));

        view.findViewById(R.id.optVerification).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), PropertyVerificationActivity.class)));

        view.findViewById(R.id.optBlocked).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BlockedUsersActivity.class)));

        view.findViewById(R.id.optAdmin).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AdminDashboardActivity.class)));

        view.findViewById(R.id.optLogout).setOnClickListener(v -> showLogoutDialog());
        view.findViewById(R.id.optDeleteAccount).setOnClickListener(v -> showDeleteAccountDialog());

        loadUserProfile();

        return view;
    }

    private void loadUserProfile() {
        FirebaseUser fbUser = AuthRepository.getInstance().getCurrentUser();
        if (fbUser != null) {
            tvEmail.setText(fbUser.getEmail() != null ? fbUser.getEmail() : "");
            tvName.setText(fbUser.getDisplayName() != null && !fbUser.getDisplayName().isEmpty() ? fbUser.getDisplayName() : "Student");

            // Auto-detect if primary email is an academic domain
            String primaryEmail = fbUser.getEmail() != null ? fbUser.getEmail().toLowerCase(Locale.US) : "";
            boolean isAcademicPrimary = isAcademicEmail(primaryEmail) && fbUser.isEmailVerified();

            UserRepository.getInstance().getUserProfile(fbUser.getUid(), new RepositoryCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    if (user != null) {
                        currentUserProfile = user;
                        if (user.getName() != null && !user.getName().isEmpty()) {
                            tvName.setText(user.getName());
                        }
                        if (isAcademicPrimary && !user.isCollegeVerified()) {
                            user.setCollegeVerified(true);
                            user.setVerifiedCollegeEmail(primaryEmail);
                            UserRepository.getInstance().updateUserProfile(user, null);
                        }
                        updateStudentBadge(user);
                        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty() && getContext() != null) {
                            Glide.with(getContext()).load(user.getProfileImageUrl()).circleCrop().placeholder(R.drawable.ic_avatar_placeholder).into(ivProfileImage);
                        }
                    }
                }

                @Override
                public void onError(String errorMessage) {}
            });
        }
    }

    private void updateStudentBadge(User user) {
        if (tvStudentBadge == null || getContext() == null) return;
        if (user != null && user.isCollegeVerified()) {
            String collegeText = (user.getCollege() != null && !user.getCollege().isEmpty()) ? user.getCollege() : "Campus";
            tvStudentBadge.setText("Verified Student • " + collegeText + " ✓");
            tvStudentBadge.setTextColor(getContext().getColor(R.color.emerald));
        } else {
            tvStudentBadge.setText("Verify Student (.edu / .ac.in) Email");
            tvStudentBadge.setTextColor(getContext().getColor(R.color.primary));
        }
    }

    public static boolean isAcademicEmail(String email) {
        if (email == null) return false;
        String lower = email.trim().toLowerCase(Locale.US);
        return lower.contains("@") && (lower.endsWith(".edu") || lower.endsWith(".ac.in") || lower.endsWith(".edu.in") || lower.endsWith(".ac.uk"));
    }

    private void showStudentVerificationDialog() {
        if (getContext() == null) return;
        FirebaseUser fbUser = AuthRepository.getInstance().getCurrentUser();
        if (fbUser == null) return;

        final EditText input = new EditText(requireContext());
        input.setHint("e.g. name@iitd.ac.in or student@uni.edu");
        if (currentUserProfile != null && currentUserProfile.getVerifiedCollegeEmail() != null) {
            input.setText(currentUserProfile.getVerifiedCollegeEmail());
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Student Campus Verification")
                .setMessage("Enter your official university email (.edu, .ac.in, .edu.in) to earn the Verified Student badge.")
                .setView(input)
                .setPositiveButton("Verify", (d, w) -> {
                    String collegeEmail = input.getText().toString().trim();
                    if (!isAcademicEmail(collegeEmail)) {
                        if (getView() != null) {
                            Snackbar.make(getView(), "Please use a valid academic email (.edu / .ac.in / .edu.in).", Snackbar.LENGTH_LONG).show();
                        }
                        return;
                    }
                    User user = currentUserProfile != null ? currentUserProfile :
                            new User(fbUser.getUid(), tvName.getText().toString(), fbUser.getEmail(), "");
                    user.setCollegeVerified(true);
                    user.setVerifiedCollegeEmail(collegeEmail);
                    if (user.getCollege() == null || user.getCollege().isEmpty()) {
                        String domain = collegeEmail.substring(collegeEmail.indexOf('@') + 1);
                        user.setCollege(domain);
                    }
                    UserRepository.getInstance().updateUserProfile(user, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            currentUserProfile = user;
                            updateStudentBadge(user);
                            if (getView() != null) {
                                Snackbar.make(getView(), "Student badge verified!", Snackbar.LENGTH_SHORT).show();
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
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditProfileDialog() {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_profile, null);
        EditText etName = dialogView.findViewById(R.id.etEditName);
        EditText etPhone = dialogView.findViewById(R.id.etEditPhone);
        EditText etCollege = dialogView.findViewById(R.id.etEditCollege);
        EditText etLocation = dialogView.findViewById(R.id.etEditLocation);

        if (currentUserProfile != null) {
            etName.setText(currentUserProfile.getName());
            etPhone.setText(currentUserProfile.getPhone());
            etCollege.setText(currentUserProfile.getCollege());
            etLocation.setText(currentUserProfile.getLocation());
        } else {
            etName.setText(tvName.getText().toString());
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    FirebaseUser fbUser = AuthRepository.getInstance().getCurrentUser();
                    if (fbUser == null) {
                        if (getView() != null) Snackbar.make(getView(), "Saved locally.", Snackbar.LENGTH_SHORT).show();
                        return;
                    }

                    User user = currentUserProfile != null ? currentUserProfile : new User(fbUser.getUid(), etName.getText().toString(), fbUser.getEmail(), etPhone.getText().toString());
                    user.setName(etName.getText().toString().trim());
                    user.setPhone(etPhone.getText().toString().trim());
                    user.setCollege(etCollege.getText().toString().trim());
                    user.setLocation(etLocation.getText().toString().trim());

                    tvName.setText(user.getName());

                    UserRepository.getInstance().updateUserProfile(user, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            currentUserProfile = user;
                            updateStudentBadge(user);
                            if (getView() != null) Snackbar.make(getView(), "Profile updated successfully!", Snackbar.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getView() != null) Snackbar.make(getView(), "Failed to update: " + errorMessage, Snackbar.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    AuthRepository.getInstance().logout();
                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Account & Data")
                .setMessage("This action is permanent. All your profile information, preferences, and notifications will be deleted from RentMate. Are you sure?")
                .setPositiveButton("Delete Permanently", (dialog, which) -> {
                    AuthRepository.getInstance().deleteAccount(new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            if (getView() != null) {
                                Snackbar.make(getView(), "Account deleted successfully.", Snackbar.LENGTH_LONG).show();
                            }
                            Intent intent = new Intent(getActivity(), MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getView() != null) {
                                Snackbar.make(getView(), "Deletion failed: " + errorMessage, Snackbar.LENGTH_LONG).show();
                            }
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
