package com.krish.rentmate;

import org.junit.Test;
import static org.junit.Assert.*;

import com.krish.rentmate.models.Property;
import com.krish.rentmate.models.PropertyRecommendation;
import com.krish.rentmate.models.Roommate;
import com.krish.rentmate.models.RoommateRecommendation;
import com.krish.rentmate.models.UserPreferences;
import com.krish.rentmate.utils.RecommendationEngine;

import java.util.Arrays;

public class RecommendationEngineTest {

    @Test
    public void testPropertyScoringPerfectMatch() {
        UserPreferences prefs = new UserPreferences("user1");
        prefs.setMinBudget(5000);
        prefs.setMaxBudget(15000);
        prefs.setPreferredLocality("Sector 56");
        prefs.setPreferredPropertyType("Studio");
        prefs.setPreferredBedrooms(1);

        Property property = new Property("p1", "Modern Studio", "Sector 56, Gurugram", 12000, 4.8f, "Studio", 1, 1, "Fully Furnished", "Desc", "Wi-Fi, AC", false, 0);

        PropertyRecommendation rec = RecommendationEngine.scoreProperty(property, prefs);

        // High match score (> 80%) for matching budget, locality, type, bedrooms
        assertTrue(rec.getMatchScore() >= 80);
        assertNotNull(rec.getPrimaryExplanation());
        assertTrue(rec.getPrimaryExplanation().contains("Within budget"));
    }

    @Test
    public void testRoommateScoringMatchingHabits() {
        UserPreferences prefs = new UserPreferences("user1");
        prefs.setRoommateMinBudget(8000);
        prefs.setRoommateMaxBudget(12000);
        prefs.setRoommateLocation("Gurugram");
        prefs.setSleepSchedule("Night owl");
        prefs.setCleanliness("Clean");

        Roommate roommate = new Roommate("r1", "Aarav", 21, "Student", "Gurugram", 8000, 12000, 90, Arrays.asList("Clean", "Non-smoker", "Night owl"), "Bio", false, 0);

        RoommateRecommendation rec = RecommendationEngine.scoreRoommate(roommate, prefs);

        assertTrue(rec.getMatchScore() >= 80);
        assertNotNull(rec.getPrimaryExplanation());
        assertTrue(rec.getPrimaryExplanation().contains("Night owl"));
    }
}