package com.krish.rentmate.models;

import java.io.Serializable;

public class ReportModel implements Serializable {
    private String reportId;
    private String reporterId;
    private String reporterName;
    private String reportedUserId;
    private String propertyId;
    private String category; // "Fake Property", "Incorrect Price", "Misleading Photos", "Harassment", "Spam", "Inappropriate Profile"
    private String description;
    private String status; // "Submitted", "Under Review", "Resolved", "Dismissed"
    private String adminNotes;
    private long createdAt;
    private long updatedAt;

    public ReportModel() {
        // Required for Firestore
        this.status = "Submitted";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public ReportModel(String reportId, String reporterId, String reporterName, String reportedUserId, 
                       String propertyId, String category, String description) {
        this();
        this.reportId = reportId;
        this.reporterId = reporterId;
        this.reporterName = reporterName;
        this.reportedUserId = reportedUserId;
        this.propertyId = propertyId;
        this.category = category;
        this.description = description;
    }

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getReporterId() { return reporterId; }
    public void setReporterId(String reporterId) { this.reporterId = reporterId; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }

    public String getReportedUserId() { return reportedUserId; }
    public void setReportedUserId(String reportedUserId) { this.reportedUserId = reportedUserId; }

    public String getPropertyId() { return propertyId; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}