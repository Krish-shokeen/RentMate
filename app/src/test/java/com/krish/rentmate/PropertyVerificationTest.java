package com.krish.rentmate;

import org.junit.Test;
import static org.junit.Assert.*;

import com.krish.rentmate.models.PropertyVerification;

public class PropertyVerificationTest {

    @Test
    public void testVerificationInitialization() {
        PropertyVerification pv = new PropertyVerification("ver_1", "prop_101", "Sector 56 Studio", "user_1", "Landlord John");

        assertEquals("ver_1", pv.getVerificationId());
        assertEquals("prop_101", pv.getPropertyId());
        assertEquals("Pending Review", pv.getStatus());
        assertTrue(pv.getSubmittedAt() > 0);
    }

    @Test
    public void testStatusUpdate() {
        PropertyVerification pv = new PropertyVerification("ver_2", "prop_102", "Cyber City Apt", "user_2", "Owner Mary");
        pv.setStatus("Verified");
        pv.setAdminNotes("Documents verified cleanly.");

        assertEquals("Verified", pv.getStatus());
        assertEquals("Documents verified cleanly.", pv.getAdminNotes());
    }
}