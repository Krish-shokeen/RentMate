package com.krish.rentmate.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PropertyVerification implements Serializable {
    private String verificationId;
    private String propertyId;
    private String propertyTitle;
    private String ownerId;
    private String ownerName;
    private List<String> documentUrls;
    private String status; // "Pending Review", "Under Review", "Verified", "Rejected", "More Info Required"
    private String adminNotes;
    private long submittedAt;
    private long reviewedAt;

    public PropertyVerification() {
        // Required for Firestore
        this.documentUrls = new ArrayList<>();
        this.status = "Pending Review";
        this.submittedAt = System.currentTimeMillis();
    }

    public PropertyVerification(String verificationId, String propertyId, String propertyTitle, 
                                String ownerId, String ownerName) {
        this();
        this.verificationId = verificationId;
        this.propertyId = propertyId;
        this.propertyTitle = propertyTitle;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
    }

    public String getVerificationId() { return verificationId; }
    public void setVerificationId(String verificationId) { this.verificationId = verificationId; }

    public String getPropertyId() { return propertyId; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }

    public String getPropertyTitle() { return propertyTitle; }
    public void setPropertyTitle(String propertyTitle) { this.propertyTitle = propertyTitle; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public List<String> getDocumentUrls() { return documentUrls; }
    public void setDocumentUrls(List<String> documentUrls) { this.documentUrls = documentUrls; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }

    public long getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(long submittedAt) { this.submittedAt = submittedAt; }

    public long getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(long reviewedAt) { this.reviewedAt = reviewedAt; }
}