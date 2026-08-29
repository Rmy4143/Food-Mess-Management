package com.example.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.R;
import com.example.ui.MainActivity;

public class NotificationHelper {
    public static final String CHANNEL_ID = "food_mess_channel_notifications";
    public static final String CHANNEL_NAME = "Mess Operations & Payments";
    public static final String CHANNEL_DESC = "Notifications for payments, student alerts, and backups";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESC);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void showNotification(Context context, int notificationId, String title, String message) {
        if (context == null) return;
        SessionManager sessionManager = SessionManager.getInstance(context);
        if (!sessionManager.areNotificationsEnabled()) return;

        createNotificationChannel(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, "android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_food_dish)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
            notificationManager.notify(notificationId, builder.build());
        } catch (SecurityException ignored) {
        }
    }

    public static void notifyPaymentRecorded(Context context, String studentName, double amount) {
        String msg = String.format("Payment of %s recorded for %s.", ImageUtils.formatCurrency(amount), studentName);
        showNotification(context, (int) System.currentTimeMillis(), "Payment Received", msg);
    }

    public static void notifyStudentEnrolled(Context context, String studentName) {
        String msg = String.format("%s has been enrolled in the mess.", studentName);
        showNotification(context, (int) System.currentTimeMillis(), "Student Enrolled", msg);
    }

    public static void notifyWelcome(Context context, String ownerName, String messName) {
        String msg = String.format("Welcome %s! %s is ready for operations.", ownerName, messName);
        showNotification(context, (int) System.currentTimeMillis(), "Welcome to Food Mess Manager", msg);
    }

    public static void notifyBackupCompleted(Context context, int studentCount, int paymentCount) {
        String msg = String.format("Cloud backup synced successfully. %d students & %d payment records secured.", studentCount, paymentCount);
        showNotification(context, (int) System.currentTimeMillis(), "Cloud Backup Complete", msg);
    }
}
