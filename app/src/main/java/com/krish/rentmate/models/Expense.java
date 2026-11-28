package com.krish.rentmate.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Expense implements Serializable {
    private String expenseId;
    private String householdId;
    private String createdBy;
    private String title;
    private String category;
    private double totalAmount;
    private long totalAmountInPaise;
    private String paidBy;
    private String splitType;
    private List<String> participantIds;
    private Map<String, Long> participantShares; // UID -> share in Paise
    private String date;
    private long dueDate;
    private String notes;
    private String status; // "Paid" or "Pending"
    private int iconResId;
    private long createdAt;
    private long updatedAt;

    public Expense() {
        // Required for Firestore
        this.participantIds = new ArrayList<>();
        this.participantShares = new HashMap<>();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public Expense(String expenseId, String title, double totalAmount, String date, String category, 
                   String status, String paidBy, String splitType, int iconResId) {
        this();
        this.expenseId = expenseId;
        this.title = title;
        this.totalAmount = totalAmount;
        this.totalAmountInPaise = Math.round(totalAmount * 100);
        this.date = date;
        this.category = category;
        this.status = status;
        this.paidBy = paidBy;
        this.splitType = splitType;
        this.iconResId = iconResId;
    }

    public String getExpenseId() { return expenseId; }
    public void setExpenseId(String expenseId) { this.expenseId = expenseId; }

    public String getId() { return expenseId; }

    public String getHouseholdId() { return householdId; }
    public void setHouseholdId(String householdId) { this.householdId = householdId; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { 
        this.totalAmount = totalAmount; 
        this.totalAmountInPaise = Math.round(totalAmount * 100);
    }

    public long getTotalAmountInPaise() { 
        return totalAmountInPaise > 0 ? totalAmountInPaise : Math.round(totalAmount * 100); 
    }
    public void setTotalAmountInPaise(long totalAmountInPaise) { 
        this.totalAmountInPaise = totalAmountInPaise; 
        this.totalAmount = totalAmountInPaise / 100.0;
    }

    public double getAmount() { return totalAmount; }

    public String getPaidBy() { return paidBy; }
    public void setPaidBy(String paidBy) { this.paidBy = paidBy; }

    public String getSplitType() { return splitType; }
    public void setSplitType(String splitType) { this.splitType = splitType; }

    public String getSplitBetween() { return splitType; }

    public List<String> getParticipantIds() { return participantIds; }
    public void setParticipantIds(List<String> participantIds) { this.participantIds = participantIds; }

    public Map<String, Long> getParticipantShares() { return participantShares; }
    public void setParticipantShares(Map<String, Long> participantShares) { this.participantShares = participantShares; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public BigDecimal getAmountInRupees() {
        return BigDecimal.valueOf(getTotalAmountInPaise()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getUserShareInRupees(String uid) {
        if (participantShares != null && participantShares.containsKey(uid)) {
            Long paise = participantShares.get(uid);
            if (paise != null) {
                return BigDecimal.valueOf(paise).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
        }
        return BigDecimal.ZERO;
    }
}