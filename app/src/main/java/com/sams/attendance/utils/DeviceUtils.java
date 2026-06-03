package com.sams.attendance.utils;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

import java.security.MessageDigest;

public class DeviceUtils {

    /**
     * Returns a stable device fingerprint.
     * Combines ANDROID_ID with build info for stronger uniqueness.
     */
    public static String getDeviceId(Context context) {
        String androidId = Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ANDROID_ID
        );
        String raw = androidId + Build.MANUFACTURER + Build.MODEL + Build.SERIAL;
        return sha256(raw).substring(0, 16).toUpperCase();
    }

    public static String getDeviceInfo() {
        return Build.MANUFACTURER + " " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")";
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return input.hashCode() + "";
        }
    }
}
