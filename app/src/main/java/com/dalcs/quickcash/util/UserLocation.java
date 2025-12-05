package com.dalcs.quickcash.util;

import android.Manifest;
import android.content.Context;
import android.location.Location;

import androidx.annotation.RequiresPermission;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class UserLocation {

    private final FusedLocationProviderClient fusedClient;

    public interface Callback {
        void onResult(Location location);
    }

    public UserLocation(Context context) {
        fusedClient = LocationServices.getFusedLocationProviderClient(context);
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    public void requestLocation(Callback callback) {
        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        callback.onResult(location);
                    } else {
                        requestFallback(callback);
                    }
                });
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    private void requestFallback(Callback callback) {
        fusedClient.getLastLocation()
                .addOnSuccessListener(callback::onResult);
    }
}
