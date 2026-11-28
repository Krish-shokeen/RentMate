package com.krish.rentmate.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class PaymentRecord implements Serializable {
    private String paymentId;
    private String householdId;
    private String payerId;
    private String payerName;
    private String receiverId;
    private String receiverName;
    private String relatedRecordId;
    private String relatedRecordType; // "Rent" or "Expense"
    private long amountInPaise;
    private String paymentMethod; // "Cash", "UPI / Net Banking", "Bank Transfer", "Other Offline"
    private String referenceId; // Transaction ref or note
    private String status; // "Completed", "Pending", "Failed", "Cancelled"
    private long paymentDate;
    private long createdAt;

    public PaymentRecord() {
        // Required for Firestore
        this.status = "Completed"; // Explicitly recorded offline payment
        this.paymentDate = System.currentTimeMillis();
        this.createdAt = System.currentTimeMillis();
    }

    public PaymentRecord(String paymentId, String householdId, String payerId, String payerName, 
                         String receiverId, String receiverName, String relatedRecordId, 
                         String relatedRecordType, long amountInPaise, String paymentMethod, String referenceId) {
        this();
        this.paymentId = paymentId;
        this.householdId = householdId;
        this.payerId = payerId;
        this.payerName = payerName;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.relatedRecordId = relatedRecordId;
        this.relatedRecordType = relatedRecordType;
        this.amountInPaise = amountInPaise;
        this.paymentMethod = paymentMethod;
        this.referenceId = referenceId;
    }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getHouseholdId() { return householdId; }
    public void setHouseholdId(String householdId) { this.householdId = householdId; }

    public String getPayerId() { return payerId; }
    public void setPayerId(String payerId) { this.payerId = payerId; }

    public String getPayerName() { return payerName; }
    public void setPayerName(String payerName) { this.payerName = payerName; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getRelatedRecordId() { return relatedRecordId; }
    public void setRelatedRecordId(String relatedRecordId) { this.relatedRecordId = relatedRecordId; }

    public String getRelatedRecordType() { return relatedRecordType; }
    public void setRelatedRecordType(String relatedRecordType) { this.relatedRecordType = relatedRecordType; }

    public long getAmountInPaise() { return amountInPaise; }
    public void setAmountInPaise(long amountInPaise) { this.amountInPaise = amountInPaise; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getPaymentDate() { return paymentDate; }
    public void setPaymentDate(long paymentDate) { this.paymentDate = paymentDate; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public BigDecimal getAmountInRupees() {
        return BigDecimal.valueOf(amountInPaise).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}