package com.sams.attendance.utils;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;

import androidx.core.app.NotificationCompat;

import com.sams.attendance.R;
import com.sams.attendance.SAMSApplication;
import com.sams.attendance.activities.NotificationsActivity;

import java.util.concurrent.atomic.AtomicInteger;

public class NotificationHelper {

    private static final AtomicInteger notifId = new AtomicInteger(2000);

    public static void showLowAttendanceNotif(Context ctx, String className, double percentage) {
        Intent intent = new Intent(ctx, NotificationsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        boolean isCritical = percentage < Constants.CRITICAL_ATTENDANCE_THRESHOLD;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                ctx, SAMSApplication.CHANNEL_ID_ATTENDANCE)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(isCritical ? "🚨 Critical Attendance!" : "⚠️ Low Attendance")
                .setContentText(String.format("Your attendance in %s is %.1f%%. Min required: 75%%",
                        className, percentage))
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(String.format(
                                "Your attendance in %s is %.1f%%.\nMinimum required is 75%%.\n%s",
                                className, percentage,
                                isCritical ? "You may be debarred from exams!" :
                                        "Please attend more classes.")))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setContentIntent(pi);

        NotificationManager mgr = (NotificationManager)
                ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (mgr != null) mgr.notify(notifId.getAndIncrement(), builder.build());
    }

    public static void showAttendanceMarked(Context ctx, String className, String status) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                ctx, SAMSApplication.CHANNEL_ID_GENERAL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Attendance Recorded")
                .setContentText(String.format("Marked %s for %s", status, className))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManager mgr = (NotificationManager)
                ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (mgr != null) mgr.notify(notifId.getAndIncrement(), builder.build());
    }
}
