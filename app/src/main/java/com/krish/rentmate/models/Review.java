package com.krish.rentmate.models;

import java.io.Serializable;

public class Review implements Serializable {
    private String reviewId;
    private String propertyId;
    private String reviewerId;
    private String reviewerName;
    private float rating;
    private String comment;
    private long createdAt;

    public Review() {
        this.createdAt = System.currentTimeMillis();
    }

    public Review(String reviewId, String propertyId, String reviewerId, String reviewerName, float rating, String comment) {
        this();
        this.reviewId = reviewId;
        this.propertyId = propertyId;
        this.reviewerId = reviewerId;
        this.reviewerName = reviewerName;
        this.rating = rating;
        this.comment = comment;
    }

    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    public String getPropertyId() { return propertyId; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }

    public String getReviewerId() { return reviewerId; }
    public void setReviewerId(String reviewerId) { this.reviewerId = reviewerId; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
