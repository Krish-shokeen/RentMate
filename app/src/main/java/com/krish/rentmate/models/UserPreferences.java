package com.krish.rentmate.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserPreferences implements Serializable {
    private String uid;

    // Property Preferences
    private String preferredCity;
    private String preferredLocality;
    private int minBudget;
    private int maxBudget;
    private String preferredPropertyType; // "Any", "Apartment", "PG", "Shared", "Studio"
    private int preferredBedrooms;
    private String preferredFurnishing; // "Any", "Fully Furnished", "Semi-Furnished", "Unfurnished"
    private List<String> preferredAmenities;
    private int maxDistanceKm;

    // Roommate Preferences
    private int roommateMinBudget;
    private int roommateMaxBudget;
    private String roommateLocation;
    private String sleepSchedule; // "Night owl", "Early bird", "Any"
    private String cleanliness; // "Clean", "Moderate", "Any"
    private String foodPreference; // "Vegetarian", "Non-Vegetarian", "Any"
    private String smokingPreference; // "Non-smoker", "Any"
    private String petPreference; // "Pet friendly", "No pets", "Any"
    private String preferredOccupation; // "Student", "Working Professional", "Any"

    private long updatedAt;

    public UserPreferences() {
        // Required for Firestore & Default Values
        this.preferredCity = "Gurugram";
        this.preferredLocality = "Sector 56";
        this.minBudget = 5000;
        this.maxBudget = 15000;
        this.preferredPropertyType = "Any";
        this.preferredBedrooms = 1;
        this.preferredFurnishing = "Any";
        this.preferredAmenities = new ArrayList<>();
        this.preferredAmenities.add("Wi-Fi");
        this.preferredAmenities.add("AC");
        this.maxDistanceKm = 10;

        this.roommateMinBudget = 6000;
        this.roommateMaxBudget = 14000;
        this.roommateLocation = "Gurugram";
        this.sleepSchedule = "Night owl";
        this.cleanliness = "Clean";
        this.foodPreference = "Any";
        this.smokingPreference = "Non-smoker";
        this.petPreference = "Pet friendly";
        this.preferredOccupation = "Student";

        this.updatedAt = System.currentTimeMillis();
    }

    public UserPreferences(String uid) {
        this();
        this.uid = uid;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getPreferredCity() { return preferredCity; }
    public void setPreferredCity(String preferredCity) { this.preferredCity = preferredCity; }

    public String getPreferredLocality() { return preferredLocality; }
    public void setPreferredLocality(String preferredLocality) { this.preferredLocality = preferredLocality; }

    public int getMinBudget() { return minBudget; }
    public void setMinBudget(int minBudget) { this.minBudget = minBudget; }

    public int getMaxBudget() { return maxBudget; }
    public void setMaxBudget(int maxBudget) { this.maxBudget = maxBudget; }

    public String getPreferredPropertyType() { return preferredPropertyType; }
    public void setPreferredPropertyType(String preferredPropertyType) { this.preferredPropertyType = preferredPropertyType; }

    public int getPreferredBedrooms() { return preferredBedrooms; }
    public void setPreferredBedrooms(int preferredBedrooms) { this.preferredBedrooms = preferredBedrooms; }

    public String getPreferredFurnishing() { return preferredFurnishing; }
    public void setPreferredFurnishing(String preferredFurnishing) { this.preferredFurnishing = preferredFurnishing; }

    public List<String> getPreferredAmenities() { return preferredAmenities; }
    public void setPreferredAmenities(List<String> preferredAmenities) { this.preferredAmenities = preferredAmenities; }

    public int getMaxDistanceKm() { return maxDistanceKm; }
    public void setMaxDistanceKm(int maxDistanceKm) { this.maxDistanceKm = maxDistanceKm; }

    public int getRoommateMinBudget() { return roommateMinBudget; }
    public void setRoommateMinBudget(int roommateMinBudget) { this.roommateMinBudget = roommateMinBudget; }

    public int getRoommateMaxBudget() { return roommateMaxBudget; }
    public void setRoommateMaxBudget(int roommateMaxBudget) { this.roommateMaxBudget = roommateMaxBudget; }

    public String getRoommateLocation() { return roommateLocation; }
    public void setRoommateLocation(String roommateLocation) { this.roommateLocation = roommateLocation; }

    public String getSleepSchedule() { return sleepSchedule; }
    public void setSleepSchedule(String sleepSchedule) { this.sleepSchedule = sleepSchedule; }

    public String getCleanliness() { return cleanliness; }
    public void setCleanliness(String cleanliness) { this.cleanliness = cleanliness; }

    public String getFoodPreference() { return foodPreference; }
    public void setFoodPreference(String foodPreference) { this.foodPreference = foodPreference; }

    public String getSmokingPreference() { return smokingPreference; }
    public void setSmokingPreference(String smokingPreference) { this.smokingPreference = smokingPreference; }

    public String getPetPreference() { return petPreference; }
    public void setPetPreference(String petPreference) { this.petPreference = petPreference; }

    public String getPreferredOccupation() { return preferredOccupation; }
    public void setPreferredOccupation(String preferredOccupation) { this.preferredOccupation = preferredOccupation; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}