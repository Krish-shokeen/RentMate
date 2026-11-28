package com.krish.rentmate.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Conversation implements Serializable {
    private String conversationId;
    private List<String> participantIds;
    private Map<String, String> participantNames;
    private Map<String, String> participantImages;
    private String lastMessage;
    private String lastMessageSenderId;
    private long lastMessageTime;
    private long createdAt;
    private long updatedAt;
    private String conversationType; // "property", "roommate", "general"
    private String relatedPropertyId;
    private Map<String, Long> unreadCounts;
    private List<String> readBy;

    public Conversation() {
        // Required for Firestore
        this.participantIds = new ArrayList<>();
        this.participantNames = new HashMap<>();
        this.participantImages = new HashMap<>();
        this.unreadCounts = new HashMap<>();
        this.readBy = new ArrayList<>();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public Conversation(String conversationId, List<String> participantIds, String conversationType, String relatedPropertyId) {
        this();
        this.conversationId = conversationId;
        this.participantIds = participantIds;
        this.conversationType = conversationType;
        this.relatedPropertyId = relatedPropertyId;
    }

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }

    public List<String> getParticipantIds() { return participantIds; }
    public void setParticipantIds(List<String> participantIds) { this.participantIds = participantIds; }

    public Map<String, String> getParticipantNames() { return participantNames; }
    public void setParticipantNames(Map<String, String> participantNames) { this.participantNames = participantNames; }

    public Map<String, String> getParticipantImages() { return participantImages; }
    public void setParticipantImages(Map<String, String> participantImages) { this.participantImages = participantImages; }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public String getLastMessageSenderId() { return lastMessageSenderId; }
    public void setLastMessageSenderId(String lastMessageSenderId) { this.lastMessageSenderId = lastMessageSenderId; }

    public long getLastMessageTime() { return lastMessageTime; }
    public void setLastMessageTime(long lastMessageTime) { this.lastMessageTime = lastMessageTime; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public String getConversationType() { return conversationType; }
    public void setConversationType(String conversationType) { this.conversationType = conversationType; }

    public String getRelatedPropertyId() { return relatedPropertyId; }
    public void setRelatedPropertyId(String relatedPropertyId) { this.relatedPropertyId = relatedPropertyId; }

    public Map<String, Long> getUnreadCounts() { return unreadCounts; }
    public void setUnreadCounts(Map<String, Long> unreadCounts) { this.unreadCounts = unreadCounts; }

    public List<String> getReadBy() { return readBy; }
    public void setReadBy(List<String> readBy) { this.readBy = readBy; }

    // Helper to get the other participant's ID
    public String getOtherParticipantId(String currentUid) {
        if (participantIds != null) {
            for (String uid : participantIds) {
                if (!uid.equals(currentUid)) {
                    return uid;
                }
            }
        }
        return "";
    }

    // Helper to get the other participant's Name
    public String getOtherParticipantName(String currentUid) {
        String otherUid = getOtherParticipantId(currentUid);
        if (participantNames != null && participantNames.containsKey(otherUid)) {
            return participantNames.get(otherUid);
        }
        return "RentMate User";
    }

    // Helper to get the other participant's Image URL
    public String getOtherParticipantImage(String currentUid) {
        String otherUid = getOtherParticipantId(currentUid);
        if (participantImages != null && participantImages.containsKey(otherUid)) {
            return participantImages.get(otherUid);
        }
        return "";
    }
}