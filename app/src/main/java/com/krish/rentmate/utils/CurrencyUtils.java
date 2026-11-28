package com.krish.rentmate.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CurrencyUtils {

    public static long rupeesToPaise(double rupees) {
        return Math.round(rupees * 100);
    }

    public static double paiseToRupees(long paise) {
        return paise / 100.0;
    }

    public static String formatINR(double rupees) {
        return String.format(Locale.US, "₹%,.0f", rupees);
    }

    public static String formatINRFromPaise(long paise) {
        return String.format(Locale.US, "₹%,.2f", paise / 100.0);
    }

    /**
     * Splits totalInPaise equally among participants without rounding loss.
     * Guarantees sum of shares == totalInPaise!
     */
    public static Map<String, Long> splitEquallyInPaise(long totalInPaise, List<String> participantUids) {
        Map<String, Long> shares = new HashMap<>();
        if (participantUids == null || participantUids.isEmpty()) return shares;

        int numParticipants = participantUids.size();
        long baseShare = totalInPaise / numParticipants;
        long remainder = totalInPaise % numParticipants;

        for (int i = 0; i < numParticipants; i++) {
            long share = baseShare + (i < remainder ? 1 : 0);
            shares.put(participantUids.get(i), share);
        }

        return shares;
    }

    public static boolean validateCustomSharesSum(long totalInPaise, Map<String, Long> shares) {
        if (shares == null || shares.isEmpty()) return false;
        long sum = 0;
        for (Long s : shares.values()) {
            if (s != null) sum += s;
        }
        return sum == totalInPaise;
    }
}