package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.krish.rentmate.models.Review;

import java.util.ArrayList;
import java.util.List;

public class ReviewRepository {

    private static ReviewRepository instance;

    private ReviewRepository() {}

    public static synchronized ReviewRepository getInstance() {
        if (instance == null) {
            instance = new ReviewRepository();
        }
        return instance;
    }

    public void getPropertyReviews(String propertyId, RepositoryCallback<List<Review>> callback) {
        if (propertyId == null || propertyId.isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("properties").document(propertyId).collection("reviews")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<Review> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Review r = doc.toObject(Review.class);
                            if (r != null) {
                                r.setReviewId(doc.getId());
                                list.add(r);
                            }
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void addReview(Review review, RepositoryCallback<Void> callback) {
        if (review.getPropertyId() == null || review.getPropertyId().isEmpty()) {
            callback.onError("Invalid property ID.");
            return;
        }
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String id = review.getReviewId() != null ? review.getReviewId() : "rev_" + System.currentTimeMillis();
            review.setReviewId(id);

            db.collection("properties").document(review.getPropertyId())
                    .collection("reviews").document(id)
                    .set(review)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase error.");
        }
    }
}
