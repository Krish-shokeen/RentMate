package com.krish.rentmate.utils;

import com.krish.rentmate.models.Property;
import com.krish.rentmate.models.PropertyRecommendation;
import com.krish.rentmate.models.Roommate;
import com.krish.rentmate.models.RoommateRecommendation;
import com.krish.rentmate.models.UserPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecommendationEngine {

    public static PropertyRecommendation scoreProperty(Property property, UserPreferences prefs) {
        if (property == null || prefs == null) {
            return new PropertyRecommendation(property, 50, Collections.singletonList("General match"));
        }

        int score = 0;
        List<String> explanations = new ArrayList<>();

        // 1. Budget Compatibility (Max 30 pts)
        int rent = property.getRent();
        if (rent >= prefs.getMinBudget() && rent <= prefs.getMaxBudget()) {
            score += 30;
            explanations.add("Within budget (₹" + rent + "/mo)");
        } else if (rent <= (int) (prefs.getMaxBudget() * 1.15)) {
            score += 15;
            explanations.add("Slightly above budget");
        } else {
            score += 5;
        }

        // 2. Location Proximity & Match (Max 25 pts)
        String location = property.getLocation() != null ? property.getLocation().toLowerCase() : "";
        String prefLocality = prefs.getPreferredLocality() != null ? prefs.getPreferredLocality().toLowerCase() : "";
        String prefCity = prefs.getPreferredCity() != null ? prefs.getPreferredCity().toLowerCase() : "";

        if (!prefLocality.isEmpty() && location.contains(prefLocality)) {
            score += 25;
            explanations.add("In preferred locality (" + prefs.getPreferredLocality() + ")");
        } else if (!prefCity.isEmpty() && location.contains(prefCity)) {
            score += 15;
            explanations.add("In preferred city (" + prefs.getPreferredCity() + ")");
        } else {
            score += 5;
        }

        // 3. Property Type & Bedroom Count (Max 20 pts)
        String pType = property.getType() != null ? property.getType() : "";
        String prefType = prefs.getPreferredPropertyType() != null ? prefs.getPreferredPropertyType() : "Any";

        if ("Any".equalsIgnoreCase(prefType) || pType.equalsIgnoreCase(prefType)) {
            score += 10;
            if (!"Any".equalsIgnoreCase(prefType)) {
                explanations.add("Matches " + pType);
            }
        }

        if (prefs.getPreferredBedrooms() <= 0 || property.getBedrooms() == prefs.getPreferredBedrooms()) {
            score += 10;
            explanations.add(property.getBedrooms() + " Bedroom(s)");
        }

        // 4. Amenities Match (Max 15 pts)
        String propertyAmenities = property.getAmenities() != null ? property.getAmenities().toLowerCase() : "";
        List<String> prefAmenities = prefs.getPreferredAmenities();
        if (prefAmenities != null && !prefAmenities.isEmpty()) {
            int matchedCount = 0;
            List<String> matchedNames = new ArrayList<>();
            for (String am : prefAmenities) {
                if (propertyAmenities.contains(am.toLowerCase())) {
                    matchedCount++;
                    matchedNames.add(am);
                }
            }
            float ratio = (float) matchedCount / prefAmenities.size();
            score += (int) (15 * ratio);
            if (!matchedNames.isEmpty()) {
                explanations.add("Has " + String.join(", ", matchedNames));
            }
        } else {
            score += 10;
        }

        // 5. Furnishing & Availability (Max 10 pts)
        String furnishing = property.getFurnishing() != null ? property.getFurnishing() : "";
        String prefFurnishing = prefs.getPreferredFurnishing() != null ? prefs.getPreferredFurnishing() : "Any";

        if ("Any".equalsIgnoreCase(prefFurnishing) || furnishing.equalsIgnoreCase(prefFurnishing)) {
            score += 5;
        }

        if (property.isAvailable()) {
            score += 5;
        }

        int finalScore = Math.min(100, Math.max(10, score));
        return new PropertyRecommendation(property, finalScore, explanations);
    }

    public static RoommateRecommendation scoreRoommate(Roommate roommate, UserPreferences prefs) {
        if (roommate == null || prefs == null) {
            return new RoommateRecommendation(roommate, 50, Collections.singletonList("Compatible roommate"));
        }

        int score = 0;
        List<String> explanations = new ArrayList<>();

        // 1. Budget Range Compatibility (Max 30 pts)
        if (roommate.getMinBudget() <= prefs.getRoommateMaxBudget() && roommate.getMaxBudget() >= prefs.getRoommateMinBudget()) {
            score += 30;
            explanations.add("Matching budget range (₹" + (roommate.getMinBudget()/1000) + "k–₹" + (roommate.getMaxBudget()/1000) + "k)");
        } else {
            score += 10;
        }

        // 2. Preferred Location Match (Max 25 pts)
        String rLoc = roommate.getLocation() != null ? roommate.getLocation().toLowerCase() : "";
        String prefLoc = prefs.getRoommateLocation() != null ? prefs.getRoommateLocation().toLowerCase() : "";

        if (!prefLoc.isEmpty() && rLoc.contains(prefLoc)) {
            score += 25;
            explanations.add("Location match (" + roommate.getLocation() + ")");
        } else {
            score += 10;
        }

        // 3. Lifestyle & Habits Match (Max 30 pts)
        List<String> rTags = roommate.getTags();
        if (rTags != null) {
            String sleep = prefs.getSleepSchedule();
            if (sleep != null && !"Any".equalsIgnoreCase(sleep)) {
                for (String t : rTags) {
                    if (t.equalsIgnoreCase(sleep)) {
                        score += 8;
                        explanations.add("Shares sleep schedule (" + sleep + ")");
                        break;
                    }
                }
            } else {
                score += 5;
            }

            String clean = prefs.getCleanliness();
            if (clean != null && !"Any".equalsIgnoreCase(clean)) {
                for (String t : rTags) {
                    if (t.equalsIgnoreCase(clean)) {
                        score += 8;
                        explanations.add("Matching cleanliness (" + clean + ")");
                        break;
                    }
                }
            } else {
                score += 5;
            }

            String smoking = prefs.getSmokingPreference();
            if ("Non-smoker".equalsIgnoreCase(smoking)) {
                for (String t : rTags) {
                    if ("Non-smoker".equalsIgnoreCase(t)) {
                        score += 7;
                        explanations.add("Non-smoker");
                        break;
                    }
                }
            } else {
                score += 5;
            }

            String pet = prefs.getPetPreference();
            if (pet != null && !"Any".equalsIgnoreCase(pet)) {
                score += 7;
            } else {
                score += 5;
            }
        } else {
            score += 15;
        }

        // 4. Occupation / Student Status Match (Max 15 pts)
        String rProf = roommate.getProfession() != null ? roommate.getProfession() : "";
        String prefOcc = prefs.getPreferredOccupation() != null ? prefs.getPreferredOccupation() : "Any";

        if ("Any".equalsIgnoreCase(prefOcc) || rProf.toLowerCase().contains(prefOcc.toLowerCase())) {
            score += 15;
            if (!"Any".equalsIgnoreCase(prefOcc)) {
                explanations.add("Matching occupation (" + prefOcc + ")");
            }
        } else {
            score += 5;
        }

        int finalScore = Math.min(100, Math.max(10, score));
        return new RoommateRecommendation(roommate, finalScore, explanations);
    }
}