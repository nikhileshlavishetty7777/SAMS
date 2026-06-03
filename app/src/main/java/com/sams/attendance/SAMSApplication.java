package com.sams.attendance;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import androidx.multidex.MultiDexApplication;

import com.google.firebase.FirebaseApp;

public class SAMSApplication extends MultiDexApplication {

    public static final String CHANNEL_ID_ATTENDANCE = "attendance_alerts";
    public static final String CHANNEL_ID_GENERAL = "general_notifications";

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel attendanceChannel = new NotificationChannel(
                    CHANNEL_ID_ATTENDANCE,
                    "Attendance Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            attendanceChannel.setDescription("Low attendance warnings and alerts");
            attendanceChannel.enableVibration(true);

            NotificationChannel generalChannel = new NotificationChannel(
                    CHANNEL_ID_GENERAL,
                    "General Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            generalChannel.setDescription("General app notifications");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(attendanceChannel);
                manager.createNotificationChannel(generalChannel);
            }
        }
    }
}
