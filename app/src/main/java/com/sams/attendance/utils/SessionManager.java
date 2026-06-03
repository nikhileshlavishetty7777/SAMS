package com.sams.attendance.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "SAMS_SESSION";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_ROLE = "userRole";
    private static final String KEY_ROLL_NO = "rollNo";
    private static final String KEY_DEPARTMENT = "department";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_DARK_MODE = "darkMode";
    private static final String KEY_FCM_TOKEN = "fcmToken";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    private static SessionManager instance;

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }

    private SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveSession(String userId, String name, String email, String role) {
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_ROLE, role);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public void setRollNo(String rollNo) {
        editor.putString(KEY_ROLL_NO, rollNo);
        editor.apply();
    }

    public void setDepartment(String dept) {
        editor.putString(KEY_DEPARTMENT, dept);
        editor.apply();
    }

    public void setFcmToken(String token) {
        editor.putString(KEY_FCM_TOKEN, token);
        editor.apply();
    }

    public String getUserId() { return prefs.getString(KEY_USER_ID, ""); }
    public String getUserName() { return prefs.getString(KEY_USER_NAME, ""); }
    public String getUserEmail() { return prefs.getString(KEY_USER_EMAIL, ""); }
    public String getUserRole() { return prefs.getString(KEY_USER_ROLE, ""); }
    public String getRollNo() { return prefs.getString(KEY_ROLL_NO, ""); }
    public String getDepartment() { return prefs.getString(KEY_DEPARTMENT, ""); }
    public String getFcmToken() { return prefs.getString(KEY_FCM_TOKEN, ""); }
    public boolean isLoggedIn() { return prefs.getBoolean(KEY_IS_LOGGED_IN, false); }

    public boolean isDarkMode() { return prefs.getBoolean(KEY_DARK_MODE, false); }
    public void setDarkMode(boolean enabled) {
        editor.putBoolean(KEY_DARK_MODE, enabled);
        editor.apply();
    }

    public boolean isStudent() { return "student".equals(getUserRole()); }
    public boolean isTeacher() { return "teacher".equals(getUserRole()); }
    public boolean isAdmin() { return "admin".equals(getUserRole()); }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
