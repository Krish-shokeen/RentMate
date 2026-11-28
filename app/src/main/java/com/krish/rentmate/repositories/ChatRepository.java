package com.krish.rentmate.repositories;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.krish.rentmate.models.ChatMessage;
import com.krish.rentmate.models.Conversation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatRepository {

    public interface RealtimeCallback<T> {
        void onDataChanged(T data);
        void onError(String errorMessage);
    }

    private static ChatRepository instance;

    private ChatRepository() {}

    public static synchronized ChatRepository getInstance() {
        if (instance == null) {
            instance = new ChatRepository();
        }
        return instance;
    }

    public static String generateConversationId(String uid1, String uid2, String relatedPropertyId) {
        String minUid = uid1.compareTo(uid2) < 0 ? uid1 : uid2;
        String maxUid = uid1.compareTo(uid2) < 0 ? uid2 : uid1;
        if (relatedPropertyId != null && !relatedPropertyId.trim().isEmpty()) {
            return "conv_prop_" + relatedPropertyId + "_" + minUid + "_" + maxUid;
        }
        return "conv_" + minUid + "_" + maxUid;
    }

    public void getOrCreateConversation(String currentUid, String currentName, String currentImage,
                                       String otherUid, String otherName, String otherImage,
                                       String conversationType, String relatedPropertyId,
                                       RepositoryCallback<Conversation> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String convId = generateConversationId(currentUid, otherUid, relatedPropertyId);

            db.collection("conversations").document(convId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Conversation conv = documentSnapshot.toObject(Conversation.class);
                            if (conv != null) {
                                // Update participant details if changed
                                conv.getParticipantNames().put(currentUid, currentName);
                                conv.getParticipantNames().put(otherUid, otherName);
                                if (currentImage != null) conv.getParticipantImages().put(currentUid, currentImage);
                                if (otherImage != null) conv.getParticipantImages().put(otherUid, otherImage);
                                
                                db.collection("conversations").document(convId)
                                        .update("participantNames", conv.getParticipantNames(),
                                                "participantImages", conv.getParticipantImages());

                                callback.onSuccess(conv);
                            } else {
                                createNewConversation(db, convId, currentUid, currentName, currentImage, otherUid, otherName, otherImage, conversationType, relatedPropertyId, callback);
                            }
                        } else {
                            createNewConversation(db, convId, currentUid, currentName, currentImage, otherUid, otherName, otherImage, conversationType, relatedPropertyId, callback);
                        }
                    })
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase not initialized.");
        }
    }

    private void createNewConversation(FirebaseFirestore db, String convId,
                                       String currentUid, String currentName, String currentImage,
                                       String otherUid, String otherName, String otherImage,
                                       String conversationType, String relatedPropertyId,
                                       RepositoryCallback<Conversation> callback) {
        List<String> participants = Arrays.asList(currentUid, otherUid);
        Map<String, String> names = new HashMap<>();
        names.put(currentUid, currentName != null ? currentName : "User");
        names.put(otherUid, otherName != null ? otherName : "User");

        Map<String, String> images = new HashMap<>();
        images.put(currentUid, currentImage != null ? currentImage : "");
        images.put(otherUid, otherImage != null ? otherImage : "");

        Map<String, Long> unreads = new HashMap<>();
        unreads.put(currentUid, 0L);
        unreads.put(otherUid, 0L);

        Conversation conv = new Conversation(convId, participants, conversationType, relatedPropertyId);
        conv.setParticipantNames(names);
        conv.setParticipantImages(images);
        conv.setUnreadCounts(unreads);
        conv.setLastMessage("Conversation started");
        conv.setLastMessageSenderId(currentUid);
        conv.setLastMessageTime(System.currentTimeMillis());

        db.collection("conversations").document(convId)
                .set(conv)
                .addOnSuccessListener(aVoid -> callback.onSuccess(conv))
                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
    }

    public ListenerRegistration listenToConversations(String currentUid, RealtimeCallback<List<Conversation>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            return db.collection("conversations")
                    .whereArrayContains("participantIds", currentUid)
                    .addSnapshotListener((querySnapshots, error) -> {
                        if (error != null) {
                            callback.onError(error.getLocalizedMessage());
                            return;
                        }
                        if (querySnapshots != null) {
                            List<Conversation> list = new ArrayList<>();
                            for (QueryDocumentSnapshot doc : querySnapshots) {
                                Conversation c = doc.toObject(Conversation.class);
                                c.setConversationId(doc.getId());
                                list.add(c);
                            }
                            // Sort by lastMessageTime descending
                            list.sort((c1, c2) -> Long.compare(c2.getLastMessageTime(), c1.getLastMessageTime()));
                            callback.onDataChanged(list);
                        }
                    });
        } catch (Exception e) {
            callback.onError("Firebase not initialized.");
            return null;
        }
    }

    public ListenerRegistration listenToMessages(String conversationId, RealtimeCallback<List<ChatMessage>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            return db.collection("conversations").document(conversationId)
                    .collection("messages")
                    .orderBy("timestamp", Query.Direction.ASCENDING)
                    .addSnapshotListener((querySnapshots, error) -> {
                        if (error != null) {
                            callback.onError(error.getLocalizedMessage());
                            return;
                        }
                        if (querySnapshots != null) {
                            List<ChatMessage> messages = new ArrayList<>();
                            for (QueryDocumentSnapshot doc : querySnapshots) {
                                ChatMessage msg = doc.toObject(ChatMessage.class);
                                msg.setMessageId(doc.getId());
                                messages.add(msg);
                            }
                            callback.onDataChanged(messages);
                        }
                    });
        } catch (Exception e) {
            callback.onError("Firebase not initialized.");
            return null;
        }
    }

    public void sendMessage(String conversationId, ChatMessage message, String currentUid, String otherUid, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String msgId = message.getMessageId() != null ? message.getMessageId() : "msg_" + System.currentTimeMillis();
            message.setMessageId(msgId);

            db.collection("conversations").document(conversationId)
                    .collection("messages").document(msgId)
                    .set(message)
                    .addOnSuccessListener(aVoid -> {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("lastMessage", message.getMessageText());
                        updates.put("lastMessageSenderId", currentUid);
                        updates.put("lastMessageTime", message.getTimestamp());
                        updates.put("updatedAt", System.currentTimeMillis());
                        updates.put("readBy", Arrays.asList(currentUid));
                        updates.put("unreadCounts." + otherUid, FieldValue.increment(1));

                        db.collection("conversations").document(conversationId)
                                .update(updates);

                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getLocalizedMessage());
                    });
        } catch (Exception e) {
            if (callback != null) callback.onError("Firebase error.");
        }
    }

    public void markConversationAsRead(String conversationId, String currentUid, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> updates = new HashMap<>();
            updates.put("unreadCounts." + currentUid, 0L);

            db.collection("conversations").document(conversationId)
                    .update(updates)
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