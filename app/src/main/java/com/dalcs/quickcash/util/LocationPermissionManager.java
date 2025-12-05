package com.dalcs.quickcash.util;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;

public class LocationPermissionManager {

    private final Activity activity;
    public static final int REQ_CODE = 1001;

    public LocationPermissionManager(Activity activity) {
        this.activity = activity;
    }

    public boolean hasPermission() {
        return ActivityCompat.checkSelfPermission(
                activity,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    public void requestPermission() {
        ActivityCompat.requestPermissions(
                activity,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                REQ_CODE
        );
    }
}
