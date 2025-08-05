package com.example.notesapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import androidx.core.app.NotificationCompat;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "notes_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        int noteId = intent.getIntExtra("noteId", -1);
        String noteText = intent.getStringExtra("noteText");

        if (noteId == -1 || noteText == null) {
            return; // Exit if no valid data
        }

        // Create notification channel for Android 8+ (Oreo and above)
        createNotificationChannel(context);

        // Define notification sound
        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        // Intent to open the note in NoteEditorActivity when tapped
        Intent openIntent = new Intent(context, NoteEditorActivity.class);
        openIntent.putExtra("noteId", noteId);
        openIntent.putExtra("noteText", noteText);
        openIntent.putExtra("reminderTime", intent.getLongExtra("reminderTime", 0)); // Pass reminder time
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, noteId, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Reminder for Your Note")
                .setContentText(noteText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri)
                .setAutoCancel(true) // Dismiss when tapped
                .setContentIntent(pendingIntent)
                .setVibrate(new long[]{1000, 1000}) // Vibrates for 1 second
                .setStyle(new NotificationCompat.BigTextStyle().bigText(noteText)); // Expand text if long

        // Show notification
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(noteId, builder.build());
    }

    // Create notification channel (needed for Android 8+)
    private void createNotificationChannel(Context context) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Notes Reminders", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Reminders for saved notes.");
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
