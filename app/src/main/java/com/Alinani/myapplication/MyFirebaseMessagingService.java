package com.Alinani.myapplication;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        String title = remoteMessage.getNotification() != null ? remoteMessage.getNotification().getTitle() : "Bus Tracker";
        String body = remoteMessage.getNotification() != null ? remoteMessage.getNotification().getBody() : "You have a new notification.";
        // Advanced notification: open dashboard on tap
        Intent intent = new Intent(this, PassengerDashboardActivity.class);
        if (body != null && body.contains("driver")) {
            intent = new Intent(this, DriverDashboardActivity.class);
        }
        showAdvancedNotification(this, title, body, "Open App", intent);
    }

    private void showNotification(String title, String message) {
        String channelId = "bus_tracker_channel";
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Bus Tracker Notifications", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setAutoCancel(true);
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    public static void showAdvancedNotification(Context context, String title, String message, String actionText, Intent actionIntent) {
        String channelId = "bus_tracker_advanced";
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Bus Tracker Advanced", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, actionIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setAutoCancel(true)
                .addAction(new NotificationCompat.Action(0, actionText, pendingIntent))
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
