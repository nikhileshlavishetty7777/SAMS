package com.sams.attendance.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Looper;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class LocationHelper {

    public interface LocationCallback2 {
        void onLocationReceived(double latitude, double longitude);
        void onLocationError(String error);
    }

    private final Context context;
    private final FusedLocationProviderClient fusedLocationClient;

    public LocationHelper(Context context) {
        this.context = context;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }

    public void getCurrentLocation(LocationCallback2 callback) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            callback.onLocationError("Location permission not granted");
            return;
        }

        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(500)
                .setMaxUpdates(1)
                .build();

        fusedLocationClient.requestLocationUpdates(request, new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                fusedLocationClient.removeLocationUpdates(this);
                if (locationResult != null && !locationResult.getLocations().isEmpty()) {
                    Location loc = locationResult.getLocations().get(0);
                    callback.onLocationReceived(loc.getLatitude(), loc.getLongitude());
                } else {
                    callback.onLocationError("Could not get location");
                }
            }
        }, Looper.getMainLooper());
    }

    public static boolean isWithinCampus(double userLat, double userLon) {
        float[] results = new float[1];
        Location.distanceBetween(
                userLat, userLon,
                Constants.CAMPUS_LATITUDE, Constants.CAMPUS_LONGITUDE,
                results
        );
        return results[0] <= Constants.CAMPUS_RADIUS_METERS;
    }

    public static double distanceToCampus(double userLat, double userLon) {
        float[] results = new float[1];
        Location.distanceBetween(
                userLat, userLon,
                Constants.CAMPUS_LATITUDE, Constants.CAMPUS_LONGITUDE,
                results
        );
        return results[0];
    }
}
