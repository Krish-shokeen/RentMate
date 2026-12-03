package com.krish.rentmate.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import com.krish.rentmate.R;
import com.krish.rentmate.models.ChatMessage;
import com.krish.rentmate.models.Conversation;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.models.Review;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.ChatRepository;
import com.krish.rentmate.repositories.PropertyRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.ReviewRepository;
import com.krish.rentmate.utils.MapUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class PropertyDetailsActivity extends AppCompatActivity {

    private Property property;
    private TextView tvDetailRating, tvReviewsSummary;
    private MapView detailOsmMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_details);

        property = (Property) getIntent().getSerializableExtra("property");

        ImageView ivDetailImage = findViewById(R.id.ivDetailImage);
        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView btnDetailFavorite = findViewById(R.id.btnDetailFavorite);

        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        TextView tvDetailLocation = findViewById(R.id.tvDetailLocation);
        TextView tvVerifiedBadge = findViewById(R.id.tvVerifiedBadge);
        TextView tvDetailRent = findViewById(R.id.tvDetailRent);
        tvDetailRating = findViewById(R.id.tvDetailRating);
        TextView tvDetailBeds = findViewById(R.id.tvDetailBeds);
        TextView tvDetailBaths = findViewById(R.id.tvDetailBaths);
        TextView tvDetailFurnishing = findViewById(R.id.tvDetailFurnishing);
        TextView tvDetailDescription = findViewById(R.id.tvDetailDescription);
        TextView tvDetailAmenities = findViewById(R.id.tvDetailAmenities);
        TextView tvWriteReview = findViewById(R.id.tvWriteReview);
        tvReviewsSummary = findViewById(R.id.tvReviewsSummary);

        MaterialButton btnOpenMaps = findViewById(R.id.btnOpenMaps);
        MaterialButton btnGetDirections = findViewById(R.id.btnGetDirections);
        MaterialButton btnReportProperty = findViewById(R.id.btnReportProperty);
        MaterialButton btnScheduleVisit = findViewById(R.id.btnScheduleVisit);
        MaterialButton btnContactOwner = findViewById(R.id.btnContactOwner);

        btnBack.setOnClickListener(v -> finish());

        FrameLayout detailMapContainer = findViewById(R.id.detailMapContainer);
        detailOsmMap = MapUtils.createOsmMapView(this);
        detailMapContainer.removeAllViews();
        detailMapContainer.addView(detailOsmMap);

        if (property != null) {
            int fallbackRes = property.getImageResId() != 0 ? property.getImageResId() : R.drawable.ic_property_placeholder1;
            if (property.getImageUrls() != null && !property.getImageUrls().isEmpty()
                    && property.getImageUrls().get(0) != null && !property.getImageUrls().get(0).isEmpty()) {
                Glide.with(this)
                        .load(property.getImageUrls().get(0))
                        .placeholder(fallbackRes)
                        .error(fallbackRes)
                        .centerCrop()
                        .into(ivDetailImage);
            } else {
                ivDetailImage.setImageResource(fallbackRes);
            }

            tvDetailTitle.setText(property.getTitle());
            tvDetailLocation.setText(property.getLocation());
            tvVerifiedBadge.setVisibility(property.isVerified() ? View.VISIBLE : View.GONE);
            String depositSuffix = property.getDeposit() > 0
                    ? String.format(Locale.US, " (Dep: ₹%,d)", property.getDeposit()) : "";
            tvDetailRent.setText(String.format(Locale.US, "₹%,d / mo%s", property.getRent(), depositSuffix));
            tvDetailRating.setText(String.format(Locale.US, "%.1f", property.getRating()));
            tvDetailBeds.setText(String.format(Locale.US, "%d Bedroom%s", property.getBedrooms(), property.getBedrooms() > 1 ? "s" : ""));
            tvDetailBaths.setText(String.format(Locale.US, "%d Bathroom%s", property.getBathrooms(), property.getBathrooms() > 1 ? "s" : ""));
            tvDetailFurnishing.setText(property.getFurnishing());
            tvDetailDescription.setText(property.getDescription());
            tvDetailAmenities.setText(property.getAmenities());

            btnDetailFavorite.setImageResource(property.isFavorite() ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

            btnDetailFavorite.setOnClickListener(v -> {
                property.setFavorite(!property.isFavorite());
                btnDetailFavorite.setImageResource(property.isFavorite() ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
                if (AuthRepository.getInstance().isUserAuthenticated()) {
                    String uid = AuthRepository.getInstance().getCurrentUser().getUid();
                    PropertyRepository.getInstance().toggleFavorite(uid, property.getId(), property.isFavorite(), new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {}

                        @Override
                        public void onError(String errorMessage) {}
                    });
                }
                Snackbar.make(v, property.isFavorite() ? "Saved to favorites!" : "Removed from favorites", Snackbar.LENGTH_SHORT).show();
            });

            loadReviews();
            setupOsmMarker();
        }

        btnOpenMaps.setOnClickListener(v -> openInGoogleMaps());
        btnGetDirections.setOnClickListener(v -> openDirectionsInMaps());
        tvWriteReview.setOnClickListener(v -> showWriteReviewDialog());
        btnReportProperty.setOnClickListener(v -> {
            if (property == null) return;
            Intent intent = new Intent(this, ReportActivity.class);
            intent.putExtra("targetPropertyId", property.getId());
            intent.putExtra("targetUserId", property.getOwnerId());
            startActivity(intent);
        });
        btnScheduleVisit.setOnClickListener(v -> scheduleVisit());
        btnContactOwner.setOnClickListener(v -> messageOwner(null));
    }

    private void loadReviews() {
        if (property == null || property.getId() == null) return;
        ReviewRepository.getInstance().getPropertyReviews(property.getId(), new RepositoryCallback<List<Review>>() {
            @Override
            public void onSuccess(List<Review> result) {
                if (result == null || result.isEmpty()) {
                    tvReviewsSummary.setText("No reviews yet. Be the first student to review!");
                    return;
                }
                float sum = 0;
                StringBuilder sb = new StringBuilder();
                int count = 0;
                for (Review r : result) {
                    sum += r.getRating();
                    if (count < 3) {
                        sb.append(String.format(Locale.US, "• %s (%.1f★): %s\n",
                                r.getReviewerName() != null ? r.getReviewerName() : "Student",
                                r.getRating(),
                                r.getComment() != null ? r.getComment() : ""));
                    }
                    count++;
                }
                float avg = sum / result.size();
                tvDetailRating.setText(String.format(Locale.US, "%.1f", avg));
                tvReviewsSummary.setText(sb.toString().trim());
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    private void showWriteReviewDialog() {
        if (property == null) return;
        if (!AuthRepository.getInstance().isUserAuthenticated()) {
            Snackbar.make(tvReviewsSummary, "Please log in to write a review.", Snackbar.LENGTH_SHORT).show();
            return;
        }
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        RatingBar ratingBar = new RatingBar(this, null, android.R.attr.ratingBarStyleIndicator);
        ratingBar.setIsIndicator(false);
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(0.5f);
        ratingBar.setRating(5.0f);
        layout.addView(ratingBar);

        EditText etComment = new EditText(this);
        etComment.setHint("Share your experience (safety, landlord, Wi-Fi...)");
        layout.addView(etComment);

        new AlertDialog.Builder(this)
                .setTitle("Review " + property.getTitle())
                .setView(layout)
                .setPositiveButton("Submit", (d, w) -> {
                    FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
                    String name = user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                            ? user.getDisplayName() : "Student";
                    Review rev = new Review(
                            "rev_" + System.currentTimeMillis(),
                            property.getId(),
                            user.getUid(),
                            name,
                            ratingBar.getRating(),
                            etComment.getText().toString().trim()
                    );
                    ReviewRepository.getInstance().addReview(rev, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Snackbar.make(tvReviewsSummary, "Review posted!", Snackbar.LENGTH_SHORT).show();
                            loadReviews();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Snackbar.make(tvReviewsSummary, errorMessage, Snackbar.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void scheduleVisit() {
        if (property == null) return;
        Calendar cal = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String dateStr = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    String visitMsg = "Hi! I'd like to schedule a flat visit for '" + property.getTitle() + "' on " + dateStr + ". Is that slot available?";
                    messageOwner(visitMsg);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        picker.getDatePicker().setMinDate(System.currentTimeMillis());
        picker.show();
    }

    private void messageOwner(String initialMessage) {
        if (property == null) return;

        if (!AuthRepository.getInstance().isUserAuthenticated()) {
            Snackbar.make(findViewById(R.id.btnContactOwner), "Please log in to message the property owner.", Snackbar.LENGTH_LONG).show();
            return;
        }

        FirebaseUser currentUser = AuthRepository.getInstance().getCurrentUser();
        String currentUid = currentUser.getUid();
        String currentName = currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty() ?
                currentUser.getDisplayName() : "RentMate User";
        String currentImage = currentUser.getPhotoUrl() != null ? currentUser.getPhotoUrl().toString() : "";

        String ownerUid = property.getOwnerId() != null && !property.getOwnerId().isEmpty() ?
                property.getOwnerId() : "landlord_owner_1";

        if (currentUid.equals(ownerUid)) {
            Snackbar.make(findViewById(R.id.btnContactOwner), "You cannot message your own property listing.", Snackbar.LENGTH_LONG).show();
            return;
        }

        String ownerName = "Property Owner (" + property.getTitle() + ")";

        ChatRepository.getInstance().getOrCreateConversation(
                currentUid, currentName, currentImage,
                ownerUid, ownerName, "",
                "property", property.getId(),
                new RepositoryCallback<Conversation>() {
                    @Override
                    public void onSuccess(Conversation conversation) {
                        if (initialMessage != null && !initialMessage.isEmpty()) {
                            ChatMessage msg = new ChatMessage("msg_" + System.currentTimeMillis(), currentUid, initialMessage);
                            ChatRepository.getInstance().sendMessage(conversation.getConversationId(), msg, currentUid, ownerUid, null);
                        }
                        Intent intent = new Intent(PropertyDetailsActivity.this, ChatActivity.class);
                        intent.putExtra("conversation", conversation);
                        startActivity(intent);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Snackbar.make(findViewById(R.id.btnContactOwner), "Failed to start chat: " + errorMessage, Snackbar.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void setupOsmMarker() {
        if (detailOsmMap != null && property != null && (property.getLatitude() != 0.0 || property.getLongitude() != 0.0)) {
            GeoPoint pos = new GeoPoint(property.getLatitude(), property.getLongitude());
            Marker marker = new Marker(detailOsmMap);
            marker.setPosition(pos);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(property.getTitle());
            detailOsmMap.getOverlays().add(marker);
            detailOsmMap.getController().setZoom(15.0);
            detailOsmMap.getController().setCenter(pos);
            detailOsmMap.invalidate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (detailOsmMap != null) detailOsmMap.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (detailOsmMap != null) detailOsmMap.onPause();
    }

    private void openInGoogleMaps() {
        if (property != null && (property.getLatitude() != 0.0 || property.getLongitude() != 0.0)) {
            String uriStr = String.format(Locale.US, "geo:%f,%f?q=%f,%f(%s)",
                    property.getLatitude(), property.getLongitude(),
                    property.getLatitude(), property.getLongitude(),
                    Uri.encode(property.getTitle()));
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            intent.setPackage("com.google.android.apps.maps");
            try {
                startActivity(intent);
            } catch (Exception e) {
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + property.getLatitude() + "," + property.getLongitude()));
                startActivity(fallback);
            }
        } else if (property != null && property.getLocation() != null) {
            String uriStr = "geo:0,0?q=" + Uri.encode(property.getLocation());
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            startActivity(intent);
        }
    }

    private void openDirectionsInMaps() {
        if (property != null && (property.getLatitude() != 0.0 || property.getLongitude() != 0.0)) {
            String uriStr = String.format(Locale.US, "google.navigation:q=%f,%f", property.getLatitude(), property.getLongitude());
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            intent.setPackage("com.google.android.apps.maps");
            try {
                startActivity(intent);
            } catch (Exception e) {
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + property.getLatitude() + "," + property.getLongitude()));
                startActivity(fallback);
            }
        } else if (property != null && property.getLocation() != null) {
            String uriStr = "https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(property.getLocation());
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            startActivity(intent);
        }
    }
}
