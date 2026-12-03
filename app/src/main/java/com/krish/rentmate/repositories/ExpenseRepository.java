package com.krish.rentmate.repositories;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.krish.rentmate.models.Expense;

import java.util.ArrayList;
import java.util.List;

public class ExpenseRepository {

    private static ExpenseRepository instance;

    private ExpenseRepository() {}

    public static synchronized ExpenseRepository getInstance() {
        if (instance == null) {
            instance = new ExpenseRepository();
        }
        return instance;
    }

    public void getHouseholdExpenses(String householdId, RepositoryCallback<List<Expense>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("households").document(householdId).collection("expenses")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<Expense> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            Expense e = doc.toObject(Expense.class);
                            if (e != null) {
                                e.setExpenseId(doc.getId());
                                list.add(e);
                            }
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void addHouseholdExpense(String householdId, Expense expense, RepositoryCallback<String> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            expense.setHouseholdId(householdId);
            expense.setCreatedAt(System.currentTimeMillis());
            expense.setUpdatedAt(System.currentTimeMillis());
            db.collection("households").document(householdId).collection("expenses")
                    .add(expense)
                    .addOnSuccessListener(docRef -> {
                        expense.setExpenseId(docRef.getId());
                        callback.onSuccess(docRef.getId());
                    })
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase not configured.");
        }
    }

    public void getExpenses(RepositoryCallback<List<Expense>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("expenses")
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<Expense> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            Expense e = doc.toObject(Expense.class);
                            if (e != null) {
                                e.setExpenseId(doc.getId());
                                list.add(e);
                            }
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void addExpense(Expense expense, RepositoryCallback<String> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            expense.setCreatedAt(System.currentTimeMillis());
            expense.setUpdatedAt(System.currentTimeMillis());
            db.collection("expenses")
                    .add(expense)
                    .addOnSuccessListener(docRef -> {
                        expense.setExpenseId(docRef.getId());
                        callback.onSuccess(docRef.getId());
                    })
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase not configured.");
        }
    }

    public void deleteExpense(String householdId, String expenseId, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("households").document(householdId).collection("expenses").document(expenseId)
                    .delete()
                    .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                    .addOnFailureListener(e -> callback.onError(e.getLocalizedMessage()));
        } catch (Exception e) {
            callback.onError("Firebase not configured.");
        }
    }
}
