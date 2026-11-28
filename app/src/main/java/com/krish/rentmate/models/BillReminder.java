package com.krish.rentmate.models;

import java.io.Serializable;

public class BillReminder implements Serializable {
    private String reminderId;
    private String userUid;
    private String title;
    private double amount;
    private String category; // "Rent", "Electricity", "Water", "Internet", "Maintenance", "Other"
    private String dueDate; // e.g. "2026-11-30" or "Oct 30, 2026"
    private long dueTimestamp;
    private boolean isEnabled;
    private String relatedExpenseId;
    private long createdAt;

    public BillReminder() {
        // Required for Firestore
        this.isEnabled = true;
        this.createdAt = System.currentTimeMillis();
    }

    public BillReminder(String reminderId, String userUid, String title, double amount, String category, String dueDate, long dueTimestamp) {
        this();
        this.reminderId = reminderId;
        this.userUid = userUid;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.dueDate = dueDate;
        this.dueTimestamp = dueTimestamp;
    }

    public String getReminderId() { return reminderId; }
    public void setReminderId(String reminderId) { this.reminderId = reminderId; }

    public String getUserUid() { return userUid; }
    public void setUserUid(String userUid) { this.userUid = userUid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public long getDueTimestamp() { return dueTimestamp; }
    public void setDueTimestamp(long dueTimestamp) { this.dueTimestamp = dueTimestamp; }

    public boolean isEnabled() { return isEnabled; }
    public void setEnabled(boolean enabled) { isEnabled = enabled; }

    public String getRelatedExpenseId() { return relatedExpenseId; }
    public void setRelatedExpenseId(String relatedExpenseId) { this.relatedExpenseId = relatedExpenseId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}