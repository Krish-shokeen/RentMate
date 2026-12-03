package com.krish.rentmate.repositories;

import android.net.Uri;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class StorageRepository {

    private static StorageRepository instance;

    private StorageRepository() {}

    public static synchronized StorageRepository getInstance() {
        if (instance == null) {
            instance = new StorageRepository();
        }
        return instance;
    }

    public void uploadProfileImage(String uid, Uri imageUri, RepositoryCallback<String> callback) {
        try {
            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
            StorageReference imageRef = storageRef.child("users/" + uid + "/profile.jpg");

            imageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> 
                        imageRef.getDownloadUrl()
                                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()))
                    )
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase Storage is not configured.");
        }
    }

    public void uploadPropertyImage(String uid, String propertyId, Uri imageUri, RepositoryCallback<String> callback) {
        try {
            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
            String safePropId = (propertyId != null && !propertyId.isEmpty()) ? propertyId : ("draft_" + uid);
            StorageReference imageRef = storageRef.child("properties/" + safePropId + "/" + System.currentTimeMillis() + ".jpg");

            imageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> 
                        imageRef.getDownloadUrl()
                                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()))
                    )
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase Storage is not configured.");
        }
    }

    public void uploadVerificationDocument(String uid, Uri docUri, RepositoryCallback<String> callback) {
        try {
            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
            StorageReference docRef = storageRef.child("verifications/" + uid + "/" + System.currentTimeMillis() + ".jpg");

            docRef.putFile(docUri)
                    .addOnSuccessListener(taskSnapshot ->
                        docRef.getDownloadUrl()
                                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()))
                    )
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase Storage is not configured.");
        }
    }
}