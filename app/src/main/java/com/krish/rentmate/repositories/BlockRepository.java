package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.krish.rentmate.models.BlockedUser;

import java.util.ArrayList;
import java.util.List;

public class BlockRepository {

    private static BlockRepository instance;

    private BlockRepository() {}

    public static synchronized BlockRepository getInstance() {
        if (instance == null) {
            instance = new BlockRepository();
        }
        return instance;
    }

    public void blockUser(String currentUid, String blockedUid, String blockedName, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            BlockedUser bu = new BlockedUser(blockedUid, blockedName);

            db.collection("users").document(currentUid).collection("blockedUsers").document(blockedUid)
                    .set(bu)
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

    public void unblockUser(String currentUid, String blockedUid, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(currentUid).collection("blockedUsers").document(blockedUid)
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

    public void getBlockedUsers(String currentUid, RepositoryCallback<List<BlockedUser>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(currentUid).collection("blockedUsers")
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<BlockedUser> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            BlockedUser bu = doc.toObject(BlockedUser.class);
                            if (bu != null) {
                                bu.setBlockedUid(doc.getId());
                                list.add(bu);
                            }
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void isUserBlocked(String currentUid, String otherUid, RepositoryCallback<Boolean> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(currentUid).collection("blockedUsers").document(otherUid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> callback.onSuccess(documentSnapshot.exists()))
                    .addOnFailureListener(e -> callback.onSuccess(false));
        } catch (Exception e) {
            callback.onSuccess(false);
        }
    }
}