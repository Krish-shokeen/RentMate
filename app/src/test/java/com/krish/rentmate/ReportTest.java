package com.krish.rentmate;

import org.junit.Test;
import static org.junit.Assert.*;

import com.krish.rentmate.models.ReportModel;

public class ReportTest {

    @Test
    public void testReportInitialization() {
        ReportModel report = new ReportModel("rep_1", "user_reporter", "Reporter User", "user_bad", "prop_99", "Fake Property", "Listing does not exist at address.");

        assertEquals("rep_1", report.getReportId());
        assertEquals("user_reporter", report.getReporterId());
        assertEquals("Fake Property", report.getCategory());
        assertEquals("Submitted", report.getStatus());
        assertTrue(report.getCreatedAt() > 0);
    }

    @Test
    public void testReportResolution() {
        ReportModel report = new ReportModel("rep_2", "user_a", "User A", "user_b", "prop_10", "Spam", "Spam messages");
        report.setStatus("Resolved");
        report.setAdminNotes("User b warned.");

        assertEquals("Resolved", report.getStatus());
        assertEquals("User b warned.", report.getAdminNotes());
    }
}