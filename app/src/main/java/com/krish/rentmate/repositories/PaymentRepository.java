package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.krish.rentmate.models.PaymentRecord;

import java.util.ArrayList;
import java.util.List;

public class PaymentRepository {

    private static PaymentRepository instance;

    private PaymentRepository() {}

    public static synchronized PaymentRepository getInstance() {
        if (instance == null) {
            instance = new PaymentRepository();
        }
        return instance;
    }

    public void getHouseholdPayments(String householdId, RepositoryCallback<List<PaymentRecord>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("households").document(householdId).collection("payments")
                    .orderBy("paymentDate", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<PaymentRecord> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            PaymentRecord p = doc.toObject(PaymentRecord.class);
                            if (p != null) {
                                p.setPaymentId(doc.getId());
                                list.add(p);
                            }
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void recordPayment(PaymentRecord record, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String id = record.getPaymentId() != null ? record.getPaymentId() : "pay_" + System.currentTimeMillis();
            record.setPaymentId(id);

            db.collection("households").document(record.getHouseholdId()).collection("payments")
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