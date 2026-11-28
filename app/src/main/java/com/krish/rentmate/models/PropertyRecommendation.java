package com.krish.rentmate.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PropertyRecommendation implements Serializable {
    private Property property;
    private int matchScore; // 0 to 100
    private List<String> explanations;

    public PropertyRecommendation() {
        this.explanations = new ArrayList<>();
    }

    public PropertyRecommendation(Property property, int matchScore, List<String> explanations) {
        this.property = property;
        this.matchScore = matchScore;
        this.explanations = explanations != null ? explanations : new ArrayList<>();
    }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public List<String> getExplanations() { return explanations; }
    public void setExplanations(List<String> explanations) { this.explanations = explanations; }

    public String getPrimaryExplanation() {
        if (explanations != null && !explanations.isEmpty()) {
            return String.join(" • ", explanations);
        }
        return "Recommended for you";
    }
}