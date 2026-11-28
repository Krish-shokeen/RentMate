package com.krish.rentmate.models;

import java.io.Serializable;

public class NotificationModel implements Serializable {
    private String notificationId;
    private String recipientId;
    private String senderId;
    private String title;
    private String body;
    private String type; // "rent", "bills", "roommates", "properties", "general"
    private String relatedId;
    private boolean isRead;
    private long createdAt;

    public NotificationModel() {
        // Required for Firestore
        this.createdAt = System.currentTimeMillis();
        this.isRead = false;
    }

    public NotificationModel(String notificationId, String recipientId, String title, String body, String type, String relatedId) {
        this();
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.title = title;
        this.body = body;
        this.type = type;
        this.relatedId = relatedId;
    }

    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getRecipientId() { return recipientId; }
    public void setRecipientId(String recipientId) { this.recipientId = recipientId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRelatedId() { return relatedId; }
    public void setRelatedId(String relatedId) { this.relatedId = relatedId; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}