package com.example.taskmanagerpro.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.taskmanagerpro.MainActivity;

public class ReminderNotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "silent_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        String taskTitle = intent.getStringExtra("TASK_TITLE");
        if (taskTitle == null) taskTitle = "Task Reminder";
        int taskId = intent.getIntExtra("TASK_ID", 0);

        showSilentNotification(context, taskTitle, taskId);
    }

    private void showSilentNotification(Context context, String title, int id) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create the notification channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT // High enough to show, but respects "No sound" settings
            );
            channel.setDescription("Silent task notifications");
            channel.setSound(null, null); // Disable sound at channel level
            channel.enableVibration(false); // Disable vibration at channel level
            notificationManager.createNotificationChannel(channel);
        }

        Intent activityIntent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 
                id, 
                activityIntent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Planner Reminder")
                .setContentText(title)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setSound(null) // No sound
                .setVibrate(new long[]{0L}); // No vibration

        notificationManager.notify(id, builder.build());
    }
}
