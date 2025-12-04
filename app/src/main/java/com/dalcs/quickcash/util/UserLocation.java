package com.dalcs.quickcash.util;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.dalcs.quickcash.firebase.UserCRUD;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class UserLocation {

    public static final int LOCATION_PERMISSION_REQUEST = 101;

    private final Activity activity;

    private static UserCRUD userCRUD;
    private final FusedLocationProviderClient fusedLocationClient;

    /**
     * Cause location figuring out is asynchronous with UI
     */
    public interface LocationCallback {
        void onLocationResult(String cityName);
    }


    public UserLocation(Activity activity) {
        this.activity = activity;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity);
    }


    /**
     * Asks for permission if not already granted.
     * @param callback returns city string to EmployeeDashboard.java
     */
    public void requestLocation(LocationCallback callback) {
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    activity,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST
            );
        }
        else {
            getLocation(callback);
        }
    }


    /**
     * Checks if permission = granted or denied
     * @param requestCode
     * @param grantResults
     * @param callback
     */
    public void onRequestPermissionsResult(int requestCode, @NonNull int[] grantResults,
                                           LocationCallback callback) {

        if (requestCode == LOCATION_PERMISSION_REQUEST &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            getLocation(callback);
        }
        //if denied, unknown city
        else {
            callback.onLocationResult("Unknown");
        }
    }

    /**
     * If permission = granted, get location as a city and return
     * @param callback
     */
    private void getLocation(LocationCallback callback) {
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED)
            return;

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
        ).addOnSuccessListener(activity, location -> {
            if (location != null) {
                String city = getCityFromLocation(location);
                callback.onLocationResult(city != null ? city : "Unknown");
            }
            else {
                callback.onLocationResult("Unknown");
            }
        });
    }

    /**
     * Helper method that converts coordinates to city string
     * @param location
     * @return
     */
    private String getCityFromLocation(Location location) {
        Geocoder geocoder = new Geocoder(activity, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(
                    location.getLatitude(),
                    location.getLongitude(),
                    1
            );

            if (addresses != null && !addresses.isEmpty()) {
                //get city name
                return addresses.get(0).getLocality();
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void saveLocation(String location){
        userCRUD.saveUserLocation(location);
    }
}
