package com.krish.rentmate;

import org.junit.Test;
import static org.junit.Assert.*;

import com.krish.rentmate.utils.CurrencyUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class CurrencyUtilsTest {

    @Test
    public void testRupeesToPaise() {
        assertEquals(1200000L, CurrencyUtils.rupeesToPaise(12000.0));
        assertEquals(240050L, CurrencyUtils.rupeesToPaise(2400.50));
    }

    @Test
    public void testPaiseToRupees() {
        assertEquals(12000.0, CurrencyUtils.paiseToRupees(1200000L), 0.001);
    }

    @Test
    public void testSplitEquallyInPaiseZeroLoss() {
        // ₹2,400.00 split among 3 roommates = 800.00 each
        long totalInPaise = 240000L;
        List<String> roommates = Arrays.asList("userA", "userB", "userC");

        Map<String, Long> shares = CurrencyUtils.splitEquallyInPaise(totalInPaise, roommates);

        assertEquals(3, shares.size());
        assertEquals(80000L, (long) shares.get("userA"));
        assertEquals(80000L, (long) shares.get("userB"));
        assertEquals(80000L, (long) shares.get("userC"));

        // Verify exact sum equality
        assertTrue(CurrencyUtils.validateCustomSharesSum(totalInPaise, shares));
    }

    @Test
    public void testSplitUnequalPaiseRemainderHandled() {
        // ₹100.00 (10000 paise) split among 3 roommates = 3334, 3333, 3333 paise
        long totalInPaise = 10000L;
        List<String> roommates = Arrays.asList("userA", "userB", "userC");

        Map<String, Long> shares = CurrencyUtils.splitEquallyInPaise(totalInPaise, roommates);

        // Sum must strictly equal 10000 paise (no rounding loss)
        assertTrue(CurrencyUtils.validateCustomSharesSum(totalInPaise, shares));
    }
}