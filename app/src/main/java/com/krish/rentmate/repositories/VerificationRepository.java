package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.krish.rentmate.models.NotificationModel;
import com.krish.rentmate.models.PropertyVerification;

import java.util.ArrayList;
import java.util.List;

public class VerificationRepository {

    private static VerificationRepository instance;

    private VerificationRepository() {}

    public static synchronized VerificationRepository getInstance() {
        if (instance == null) {
            instance = new VerificationRepository();
        }
        return instance;
    }

    public void submitPropertyVerification(PropertyVerification verification, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String id = verification.getVerificationId() != null ? 
                    verification.getVerificationId() : "ver_" + System.currentTimeMillis();
            verification.setVerificationId(id);

            db.collection("propertyVerifications").document(id)
                    .set(verification)
                    .addOnSuccessListener(aVoid -> {
                        // Create notification for owner
                        NotificationModel notif = new NotificationModel(
                                "notif_" + System.currentTimeMillis(),
                                verification.getOwnerId(),
                                "Verification Submitted",
                                "Property verification for '" + verification.getPropertyTitle() + "' has been submitted for review.",
                                "property",
                                verification.getPropertyId()
                        );
                        NotificationRepository.getInstance().saveNotification(notif, null);

                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getLocalizedMessage());
                    });
        } catch (Exception e) {
            if (callback != null) callback.onError("Firebase error.");
        }
    }

    public void getPendingVerifications(RepositoryCallback<List<PropertyVerification>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("propertyVerifications")
                    .orderBy("submittedAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<PropertyVerification> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            PropertyVerification v = doc.toObject(PropertyVerification.class);
                            if (v != null) {
                                v.setVerificationId(doc.getId());
                                list.add(v);
                            }
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void updateVerificationStatus(String verificationId, String propertyId, String ownerId, String propertyTitle, String status, String adminNotes, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("propertyVerifications").document(verificationId)
                    .update("status", status, "adminNotes", adminNotes, "reviewedAt", System.currentTimeMillis())
                    .addOnSuccessListener(aVoid -> {
                        // If verified, update property document
                        if ("Verified".equalsIgnoreCase(status)) {
                            db.collection("properties").document(propertyId).update("verified", true);
                        }

                        // Create notification for owner
                        NotificationModel notif = new NotificationModel(
                                "notif_" + System.currentTimeMillis(),
                                ownerId,
                                "Verification Update: " + status,
                                "Verification status for '" + propertyTitle + "' is now: " + status + ".",
                                "property",
                                propertyId
                        );
                        NotificationRepository.getInstance().saveNotification(notif, null);

                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getLocalizedMessage());
                    });
        } catch (Exception e) {
            if (callback != null) callback.onError("Firebase error.");
        }
    }
}