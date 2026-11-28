package com.krish.rentmate.utils;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.krish.rentmate.R;
import com.krish.rentmate.activities.MainDashboardActivity;
import com.krish.rentmate.activities.NotificationActivity;
import com.krish.rentmate.models.BillReminder;
import com.krish.rentmate.services.BillReminderReceiver;

import java.util.Locale;

public class NotificationHelper {

    public static final String CHANNEL_RENT = "rentmate_rent_channel";
    public static final String CHANNEL_BILLS = "rentmate_bills_channel";
    public static final String CHANNEL_ROOMMATES = "rentmate_roommates_channel";
    public static final String CHANNEL_GENERAL = "rentmate_general_channel";

    public static void createNotificationChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && context != null) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;

            NotificationChannel rentChannel = new NotificationChannel(
                    CHANNEL_RENT, "Rent Reminders", NotificationManager.IMPORTANCE_HIGH);
            rentChannel.setDescription("Notifications for upcoming rent payments");

            NotificationChannel billsChannel = new NotificationChannel(
                    CHANNEL_BILLS, "Bill Reminders", NotificationManager.IMPORTANCE_HIGH);
            billsChannel.setDescription("Notifications for utility and shared bills");

            NotificationChannel roommateChannel = new NotificationChannel(
                    CHANNEL_ROOMMATES, "Roommate Requests", NotificationManager.IMPORTANCE_DEFAULT);
            roommateChannel.setDescription("Notifications for roommate connection requests");

            NotificationChannel generalChannel = new NotificationChannel(
                    CHANNEL_GENERAL, "General Notifications", NotificationManager.IMPORTANCE_DEFAULT);
            generalChannel.setDescription("General updates and announcements");

            manager.createNotificationChannel(rentChannel);
            manager.createNotificationChannel(billsChannel);
            manager.createNotificationChannel(roommateChannel);
            manager.createNotificationChannel(generalChannel);
        }
    }

    @SuppressLint("MissingPermission")
    public static void showNotification(Context context, String title, String body, String type, String relatedId) {
        if (context == null) return;
        createNotificationChannels(context);

        String channelId = CHANNEL_GENERAL;
        if ("rent".equalsIgnoreCase(type)) channelId = CHANNEL_RENT;
        else if ("bills".equalsIgnoreCase(type)) channelId = CHANNEL_BILLS;
        else if ("roommates".equalsIgnoreCase(type)) channelId = CHANNEL_ROOMMATES;

        Intent intent;
        if ("rent".equalsIgnoreCase(type) || "bills".equalsIgnoreCase(type)) {
            intent = new Intent(context, MainDashboardActivity.class);
            intent.putExtra("target_tab", R.id.nav_expenses);
        } else if ("roommates".equalsIgnoreCase(type)) {
            intent = new Intent(context, MainDashboardActivity.class);
            intent.putExtra("target_tab", R.id.nav_roommates);
        } else {
            intent = new Intent(context, NotificationActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, (int) System.currentTimeMillis(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    public static void scheduleLocalBillReminder(Context context, BillReminder reminder) {
        if (context == null || reminder == null || !reminder.isEnabled()) return;

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, BillReminderReceiver.class);
        intent.putExtra("reminder_id", reminder.getReminderId());
        intent.putExtra("title", reminder.getTitle());
        intent.putExtra("amount", reminder.getAmount());

        int requestCode = reminder.getReminderId() != null ? reminder.getReminderId().hashCode() : (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long time = reminder.getDueTimestamp();
        if (time > System.currentTimeMillis()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent);
            }
        }
    }

    public static void cancelLocalBillReminder(Context context, String reminderId) {
        if (context == null || reminderId == null) return;

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, BillReminderReceiver.class);
        int requestCode = reminderId.hashCode();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        alarmManager.cancel(pendingIntent);
    }
}