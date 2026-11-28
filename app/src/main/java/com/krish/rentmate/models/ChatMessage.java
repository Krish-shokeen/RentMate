package com.krish.rentmate.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ChatMessage implements Serializable {
    private String messageId;
    private String senderId;
    private String messageText;
    private String messageType; // "text"
    private long timestamp;
    private List<String> readBy;

    public ChatMessage() {
        // Required for Firestore
        this.messageType = "text";
        this.readBy = new ArrayList<>();
        this.timestamp = System.currentTimeMillis();
    }

    public ChatMessage(String messageId, String senderId, String messageText) {
        this();
        this.messageId = messageId;
        this.senderId = senderId;
        this.messageText = messageText;
        if (senderId != null) {
            this.readBy.add(senderId);
        }
    }

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public List<String> getReadBy() { return readBy; }
    public void setReadBy(List<String> readBy) { this.readBy = readBy; }
}