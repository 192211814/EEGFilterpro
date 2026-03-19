package com.simats.eegfilterpro.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.simats.eegfilterpro.R;

public class ProcessingAlertManager {

    private static final String CHANNEL_ID = "EEG_PROCESSING_CHANNEL";
    private static final String CHANNEL_NAME = "EEG Signal Processing Alerts";
    private static final String CHANNEL_DESC = "Notifications for EEG filtering, FFT, and file export status.";
    private static final int NOTIFICATION_ID = 101;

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

    public static void showStartAlert(Context context, String taskName) {
        showNotification(context, "Processing Started", taskName + " has been initiated.", 0, false);
    }

    public static void showProgressAlert(Context context, String taskName, int progress) {
        showNotification(context, "Processing: " + taskName, "Progress: " + progress + "%", progress, true);
    }

    public static void showCompletionAlert(Context context, String taskName) {
        showNotification(context, "Processing Complete", taskName + " completed successfully!", 100, false);
    }

    public static void showErrorAlert(Context context, String taskName, String errorMessage) {
        showNotification(context, "Processing Error", "Failed to complete " + taskName + ": " + errorMessage, 0, false);
    }

    private static void showNotification(Context context, String title, String message, int progress, boolean indeterminate) {
        createNotificationChannel(context);
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher) // Fallback icon
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true);

        if (progress > 0 && progress < 100) {
            builder.setProgress(100, progress, indeterminate);
        } else if (progress == 100) {
            builder.setProgress(0, 0, false);
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException e) {
            // Permission not granted on Android 13+
        }
    }
}
