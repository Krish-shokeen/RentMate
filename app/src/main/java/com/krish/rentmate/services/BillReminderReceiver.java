package com.krish.rentmate.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.krish.rentmate.utils.NotificationHelper;

import java.util.Locale;

public class BillReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;

        String title = intent.getStringExtra("title");
        double amount = intent.getDoubleExtra("amount", 0.0);
        String reminderId = intent.getStringExtra("reminder_id");

        if (title == null || title.isEmpty()) {
            title = "Bill Payment Due";
        }

        String body = String.format(Locale.US, "Your bill '%s' for ₹%,.0f is due today! Tap to check.", title, amount);

        NotificationHelper.showNotification(
                context,
                "Bill Reminder: " + title,
                body,
                "bills",
                reminderId
        );
    }
}