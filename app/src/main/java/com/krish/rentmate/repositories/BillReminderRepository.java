package com.krish.rentmate.repositories;

import android.content.Context;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.krish.rentmate.models.BillReminder;
import com.krish.rentmate.utils.NotificationHelper;

import java.util.ArrayList;
import java.util.List;

public class BillReminderRepository {

    private static BillReminderRepository instance;

    private BillReminderRepository() {}

    public static synchronized BillReminderRepository getInstance() {
        if (instance == null) {
            instance = new BillReminderRepository();
        }
        return instance;
    }

    public void getReminders(String uid, RepositoryCallback<List<BillReminder>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).collection("reminders")
                    .orderBy("dueTimestamp", Query.Direction.ASCENDING)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<BillReminder> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            BillReminder r = doc.toObject(BillReminder.class);
                            r.setReminderId(doc.getId());
                            list.add(r);
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void addOrUpdateReminder(Context context, BillReminder reminder, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(reminder.getUserUid()).collection("reminders")
                    .document(reminder.getReminderId())
                    .set(reminder)
                    .addOnSuccessListener(aVoid -> {
                        if (reminder.isEnabled()) {
                            NotificationHelper.scheduleLocalBillReminder(context, reminder);
                        } else {
                            NotificationHelper.cancelLocalBillReminder(context, reminder.getReminderId());
                        }
                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getLocalizedMessage());
                    });
        } catch (Exception e) {
            if (callback != null) callback.onError("Firebase error.");
        }
    }

    public void deleteReminder(Context context, String uid, String reminderId, RepositoryCallback<Void> callback) {
        try {
            NotificationHelper.cancelLocalBillReminder(context, reminderId);
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).collection("reminders").document(reminderId)
                    .delete()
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