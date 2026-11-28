package com.krish.rentmate.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class RentRecord implements Serializable {
    private String rentId;
    private String householdId;
    private String propertyId;
    private String ownerId;
    private String propertyTitle;
    private long monthlyAmountInPaise;
    private Map<String, Long> participantShares; // UID -> share in Paise
    private int dueDayOfMonth; // e.g., 5 for 5th of every month
    private long startDate;
    private long endDate;
    private String status; // "Active", "Completed", "Archived"
    private long createdAt;
    private long updatedAt;

    public RentRecord() {
        // Required for Firestore
        this.participantShares = new HashMap<>();
        this.dueDayOfMonth = 1;
        this.status = "Active";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public RentRecord(String rentId, String householdId, String propertyId, String ownerId, 
                      String propertyTitle, long monthlyAmountInPaise, int dueDayOfMonth) {
        this();
        this.rentId = rentId;
        this.householdId = householdId;
        this.propertyId = propertyId;
        this.ownerId = ownerId;
        this.propertyTitle = propertyTitle;
        this.monthlyAmountInPaise = monthlyAmountInPaise;
        this.dueDayOfMonth = dueDayOfMonth;
    }

    public String getRentId() { return rentId; }
    public void setRentId(String rentId) { this.rentId = rentId; }

    public String getHouseholdId() { return householdId; }
    public void setHouseholdId(String householdId) { this.householdId = householdId; }

    public String getPropertyId() { return propertyId; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getPropertyTitle() { return propertyTitle; }
    public void setPropertyTitle(String propertyTitle) { this.propertyTitle = propertyTitle; }

    public long getMonthlyAmountInPaise() { return monthlyAmountInPaise; }
    public void setMonthlyAmountInPaise(long monthlyAmountInPaise) { this.monthlyAmountInPaise = monthlyAmountInPaise; }

    public Map<String, Long> getParticipantShares() { return participantShares; }
    public void setParticipantShares(Map<String, Long> participantShares) { this.participantShares = participantShares; }

    public int getDueDayOfMonth() { return dueDayOfMonth; }
    public void setDueDayOfMonth(int dueDayOfMonth) { this.dueDayOfMonth = dueDayOfMonth; }

    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }

    public long getEndDate() { return endDate; }
    public void setEndDate(long endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    // Helpers using BigDecimal to avoid floating point issues
    public BigDecimal getMonthlyAmountInRupees() {
        return BigDecimal.valueOf(monthlyAmountInPaise).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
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