package com.krish.rentmate.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Household implements Serializable {
    private String householdId;
    private String propertyId;
    private String name;
    private String inviteCode;
    private List<String> memberIds;
    private Map<String, String> memberNames;
    private String createdBy;
    private long createdAt;
    private long updatedAt;

    public Household() {
        // Required for Firestore
        this.memberIds = new ArrayList<>();
        this.memberNames = new HashMap<>();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public Household(String householdId, String name, String createdBy) {
        this();
        this.householdId = householdId;
        this.name = name;
        this.createdBy = createdBy;
        if (createdBy != null) {
            this.memberIds.add(createdBy);
        }
    }

    public String getHouseholdId() { return householdId; }
    public void setHouseholdId(String householdId) { this.householdId = householdId; }

    public String getPropertyId() { return propertyId; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public List<String> getMemberIds() { return memberIds; }
    public void setMemberIds(List<String> memberIds) { this.memberIds = memberIds; }

    public Map<String, String> getMemberNames() { return memberNames; }
    public void setMemberNames(Map<String, String> memberNames) { this.memberNames = memberNames; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}