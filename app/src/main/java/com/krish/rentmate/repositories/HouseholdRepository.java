package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.krish.rentmate.models.Household;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HouseholdRepository {

    private static HouseholdRepository instance;
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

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

    public void getOrCreateInviteCode(Household household, String creatorUid, RepositoryCallback<String> callback) {
        if (household.getInviteCode() != null && !household.getInviteCode().isEmpty()) {
            callback.onSuccess(household.getInviteCode());
            return;
        }
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String code = generateCode();
            Map<String, Object> invite = new HashMap<>();
            invite.put("householdId", household.getHouseholdId());
            invite.put("householdName", household.getName());
            invite.put("createdBy", creatorUid);
            invite.put("createdAt", System.currentTimeMillis());

            db.collection("householdInvites").document(code)
                    .set(invite)
                    .addOnSuccessListener(aVoid -> {
                        household.setInviteCode(code);
                        db.collection("households").document(household.getHouseholdId())
                                .update("inviteCode", code);
                        callback.onSuccess(code);
                    })
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase not configured.");
        }
    }

    public void joinHouseholdByCode(String rawCode, String uid, String displayName, RepositoryCallback<Household> callback) {
        String code = rawCode != null ? rawCode.trim().toUpperCase(Locale.US) : "";
        if (code.length() < 4) {
            callback.onError("Enter a valid invite code.");
            return;
        }
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("householdInvites").document(code)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (!doc.exists()) {
                            callback.onError("Invite code not found.");
                            return;
                        }
                        String targetHouseholdId = doc.getString("householdId");
                        if (targetHouseholdId == null || targetHouseholdId.isEmpty()) {
                            callback.onError("Invalid invite.");
                            return;
                        }
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("memberIds", FieldValue.arrayUnion(uid));
                        updates.put("memberNames." + uid, displayName != null && !displayName.isEmpty() ? displayName : "Roommate");
                        updates.put("updatedAt", System.currentTimeMillis());

                        db.collection("households").document(targetHouseholdId)
                                .update(updates)
                                .addOnSuccessListener(aVoid -> db.collection("households").document(targetHouseholdId)
                                        .get()
                                        .addOnSuccessListener(hhDoc -> {
                                            Household joined = hhDoc.toObject(Household.class);
                                            if (joined != null) joined.setHouseholdId(hhDoc.getId());
                                            callback.onSuccess(joined);
                                        })
                                        .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage())))
                                .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
                    })
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase not configured.");
        }
    }

    private String generateCode() {
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder("RM");
        for (int i = 0; i < 4; i++) {
            sb.append(CODE_CHARS.charAt(rnd.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
