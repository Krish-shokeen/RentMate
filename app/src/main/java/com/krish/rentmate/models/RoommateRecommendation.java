package com.krish.rentmate.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RoommateRecommendation implements Serializable {
    private Roommate roommate;
    private int matchScore; // 0 to 100
    private List<String> explanations;

    public RoommateRecommendation() {
        this.explanations = new ArrayList<>();
    }

    public RoommateRecommendation(Roommate roommate, int matchScore, List<String> explanations) {
        this.roommate = roommate;
        this.matchScore = matchScore;
        this.explanations = explanations != null ? explanations : new ArrayList<>();
    }

    public Roommate getRoommate() { return roommate; }
    public void setRoommate(Roommate roommate) { this.roommate = roommate; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public List<String> getExplanations() { return explanations; }
    public void setExplanations(List<String> explanations) { this.explanations = explanations; }

    public String getPrimaryExplanation() {
        if (explanations != null && !explanations.isEmpty()) {
            return String.join(" • ", explanations);
        }
        return "Compatible roommate";
    }
}