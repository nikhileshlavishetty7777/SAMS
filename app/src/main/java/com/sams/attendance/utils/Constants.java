package com.sams.attendance.utils;

public class Constants {
    // User Roles
    public static final String ROLE_STUDENT = "student";
    public static final String ROLE_TEACHER = "teacher";
    public static final String ROLE_ADMIN = "admin";

    // Intent Keys
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_CLASS_ID = "classId";
    public static final String KEY_CLASS_NAME = "className";
    public static final String KEY_DATE = "date";
    public static final String KEY_ROLE = "role";
    public static final String KEY_QR_DATA = "qrData";

    // Request Codes
    public static final int REQUEST_CAMERA = 100;
    public static final int REQUEST_LOCATION = 101;
    public static final int REQUEST_QR_SCAN = 102;
    public static final int REQUEST_STORAGE = 103;

    // Campus Geofence (Configure with your college coordinates)
    public static final double CAMPUS_LATITUDE = 21.1702;  // Example: Surat coords
    public static final double CAMPUS_LONGITUDE = 72.8311;
    public static final float CAMPUS_RADIUS_METERS = 500f; // 500 meter radius

    // Attendance Thresholds
    public static final double LOW_ATTENDANCE_THRESHOLD = 75.0;
    public static final double CRITICAL_ATTENDANCE_THRESHOLD = 60.0;

    // Date Formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DISPLAY_DATE_FORMAT = "dd MMM yyyy";
    public static final String MONTH_FORMAT = "MMM yyyy";

    // QR Code expiry (in milliseconds) - 5 minutes
    public static final long QR_EXPIRY_MS = 5 * 60 * 1000;

    // Notification IDs
    public static final int NOTIF_LOW_ATTENDANCE = 1001;
    public static final int NOTIF_NEW_CLASS = 1002;
    public static final int NOTIF_ATTENDANCE_MARKED = 1003;

    // Export Types
    public static final String EXPORT_PDF = "pdf";
    public static final String EXPORT_EXCEL = "excel";

    // Animation Durations
    public static final long ANIM_SPLASH = 2500;
    public static final long ANIM_FADE = 300;
    public static final long ANIM_SLIDE = 400;
    public static final long ANIM_STAGGER = 100;
}
