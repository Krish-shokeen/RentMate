package com.krish.rentmate.services;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.krish.rentmate.models.NotificationModel;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.NotificationRepository;
import com.krish.rentmate.utils.NotificationHelper;

import java.util.Map;

public class RentMateMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        if (AuthRepository.getInstance().isUserAuthenticated()) {
            String uid = AuthRepository.getInstance().getCurrentUser().getUid();
            NotificationRepository.getInstance().saveDeviceToken(uid, token);
        }
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        String title = "RentMate Notification";
        String body = "";
        String type = "general";
        String relatedId = "";

        if (remoteMessage.getNotification() != null) {
            if (remoteMessage.getNotification().getTitle() != null) {
                title = remoteMessage.getNotification().getTitle();
            }
            if (remoteMessage.getNotification().getBody() != null) {
                body = remoteMessage.getNotification().getBody();
            }
        }

        Map<String, String> data = remoteMessage.getData();
        if (data != null && !data.isEmpty()) {
            if (data.containsKey("title")) title = data.get("title");
            if (data.containsKey("body")) body = data.get("body");
            if (data.containsKey("type")) type = data.get("type");
            if (data.containsKey("relatedId")) relatedId = data.get("relatedId");
        }

        NotificationHelper.showNotification(getApplicationContext(), title, body, type, relatedId);

        // Save notification record to user's Firestore notifications collection if user is logged in
        if (AuthRepository.getInstance().isUserAuthenticated()) {
            String uid = AuthRepository.getInstance().getCurrentUser().getUid();
            NotificationModel notification = new NotificationModel(
                    "notif_" + System.currentTimeMillis(),
                    uid,
                    title,
                    body,
                    type,
                    relatedId
            );
            NotificationRepository.getInstance().saveNotification(notification, null);
        }
    }
}