package com.krish.rentmate.repositories;

import com.google.firebase.firestore.FirebaseFirestore;
import com.krish.rentmate.models.UserPreferences;

public class PreferencesRepository {

    private static PreferencesRepository instance;

    private PreferencesRepository() {}

    public static synchronized PreferencesRepository getInstance() {
        if (instance == null) {
            instance = new PreferencesRepository();
        }
        return instance;
    }

    public void getUserPreferences(String uid, RepositoryCallback<UserPreferences> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(uid).collection("preferences").document("main")
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            UserPreferences prefs = documentSnapshot.toObject(UserPreferences.class);
                            callback.onSuccess(prefs != null ? prefs : new UserPreferences(uid));
                        } else {
                            callback.onSuccess(new UserPreferences(uid));
                        }
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new UserPreferences(uid)));
        } catch (Exception e) {
            callback.onSuccess(new UserPreferences(uid));
        }
    }

    public void saveUserPreferences(UserPreferences prefs, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            prefs.setUpdatedAt(System.currentTimeMillis());
            db.collection("users").document(prefs.getUid()).collection("preferences").document("main")
                    .set(prefs)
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