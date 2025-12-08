package com.dalcs.quickcash.util;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;

/**
 * Manages checking and requesting fine location permissions for the current activity.
 */
public class LocationPermissionManager {

    private final Activity activity;
    public static final int REQ_CODE = 1001;

    /**
     * Constructs the manager with the hosting activity for permission stuff.
     * @param activity The requesting activity for permission checks and requests.
     */
    public LocationPermissionManager(Activity activity) {
        this.activity = activity;
    }

    /**
     * Checks if the app currently holds the ACCESS_FINE_LOCATION permission.
     * @return True if permission is granted; false otherwise.
     */
    public boolean hasPermission() {
        return ActivityCompat.checkSelfPermission(
                activity,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Triggers the standard Android runtime permission request dialog.
     */
    public void requestPermission() {
        ActivityCompat.requestPermissions(
                activity,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                REQ_CODE
        );
    }
}
