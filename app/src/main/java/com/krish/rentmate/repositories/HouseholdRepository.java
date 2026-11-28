package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.krish.rentmate.models.Household;

import java.util.List;

public class HouseholdRepository {

    private static HouseholdRepository instance;

    private HouseholdRepository() {}

    public static synchronized HouseholdRepository getInstance() {
        if (instance == null) {
            instance = new HouseholdRepository();
        }
        return instance;
    }

    public void getUserHousehold(String uid, RepositoryCallback<Household> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("households")
                    .whereArrayContains("memberIds", uid)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                            Household h = doc.toObject(Household.class);
                            if (h != null) h.setHouseholdId(doc.getId());
                            callback.onSuccess(h);
                        } else {
                            // Create default household for user if none exists
                            Household defaultHousehold = new Household("hh_" + uid, "My Household", uid);
                            createHousehold(defaultHousehold, new RepositoryCallback<Household>() {
                                @Override
                                public void onSuccess(Household result) {
                                    callback.onSuccess(result);
                                }

                                @Override
                                public void onError(String errorMessage) {
                                    callback.onSuccess(defaultHousehold);
                                }
                            });
                        }
                    })
                    .addOnFailureListener(e -> {
                        Household defaultHousehold = new Household("hh_" + uid, "My Household", uid);
                        callback.onSuccess(defaultHousehold);
                    });
        } catch (Exception e) {
            Household defaultHousehold = new Household("hh_" + uid, "My Household", uid);
            callback.onSuccess(defaultHousehold);
        }
    }

    public void createHousehold(Household household, RepositoryCallback<Household> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String hhId = household.getHouseholdId() != null ? household.getHouseholdId() : "hh_" + System.currentTimeMillis();
            household.setHouseholdId(hhId);

            db.collection("households").document(hhId)
                    .set(household)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(household))
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase not configured.");
        }
    }
}