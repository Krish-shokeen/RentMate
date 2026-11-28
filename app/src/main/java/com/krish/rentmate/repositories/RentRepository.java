package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.krish.rentmate.models.RentRecord;

import java.util.ArrayList;
import java.util.List;

public class RentRepository {

    private static RentRepository instance;

    private RentRepository() {}

    public static synchronized RentRepository getInstance() {
        if (instance == null) {
            instance = new RentRepository();
        }
        return instance;
    }

    public void getRentRecords(String householdId, RepositoryCallback<List<RentRecord>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("households").document(householdId).collection("rentRecords")
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<RentRecord> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            RentRecord r = doc.toObject(RentRecord.class);
                            if (r != null) {
                                r.setRentId(doc.getId());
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

    public void saveRentRecord(RentRecord record, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String id = record.getRentId() != null ? record.getRentId() : "rent_" + System.currentTimeMillis();
            record.setRentId(id);
            record.setUpdatedAt(System.currentTimeMillis());

            db.collection("households").document(record.getHouseholdId()).collection("rentRecords")
                    .document(id)
                    .set(record)
                    .addOnSuccessListener(aVoid -> {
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