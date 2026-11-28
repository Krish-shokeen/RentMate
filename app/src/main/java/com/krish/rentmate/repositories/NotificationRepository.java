package com.krish.rentmate.repositories;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.messaging.FirebaseMessaging;
import com.krish.rentmate.models.NotificationModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationRepository {

    private static NotificationRepository instance;

    private NotificationRepository() {}

    public static synchronized NotificationRepository getInstance() {
        if (instance == null) {
            instance = new NotificationRepository();
        }
        return instance;
    }

    public void fetchAndSaveToken(String uid) {
        try {
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    saveDeviceToken(uid, task.getResult());
                }
            });
        } catch (Exception ignored) {}
    }

    public void saveDeviceToken(String uid, String token) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> device = new HashMap<>();
            device.put("token", token);
            device.put("platform", "android");
            device.put("updatedAt", System.currentTimeMillis());

            db.collection("users").document(uid).collection("devices").document(token)
                    .set(device);
        } catch (Exception ignored) {}
    }

    public void saveNotification(NotificationModel notification, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(notification.getRecipientId()).collection("notifications")
                    .document(notification.getNotificationId())
                    .set(notification)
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

    public void getNotifications(String uid, RepositoryCallback<List<NotificationModel>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).collection("notifications")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<NotificationModel> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            NotificationModel n = doc.toObject(NotificationModel.class);
                            n.setNotificationId(doc.getId());
                            list.add(n);
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void markAsRead(String uid, String notificationId, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).collection("notifications").document(notificationId)
                    .update("read", true)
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

    public void markAllAsRead(String uid, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).collection("notifications")
                    .whereEqualTo("read", false)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        for (QueryDocumentSnapshot doc : snapshots) {
                            doc.getReference().update("read", true);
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

    public void getUnreadCount(String uid, RepositoryCallback<Integer> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).collection("notifications")
                    .whereEqualTo("read", false)
                    .get()
                    .addOnSuccessListener(snapshots -> callback.onSuccess(snapshots.size()))
                    .addOnFailureListener(e -> callback.onSuccess(0));
        } catch (Exception e) {
            callback.onSuccess(0);
        }
    }
}