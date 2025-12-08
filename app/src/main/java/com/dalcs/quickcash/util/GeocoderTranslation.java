package com.dalcs.quickcash.util;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;

import java.util.List;
import java.util.Locale;

/**
 * Class that converts geographic coordinates (latitude and longitude) into a human-readable city name.
 */
public class GeocoderTranslation {

    private final Geocoder geocoder;

    public interface Callback {
        void onResult(String city);
    }

    public GeocoderTranslation(Context context) {
        geocoder = new Geocoder(context, Locale.getDefault());
    }

    /**
     * Converts geographic coordinates from a {Location} object to a city name asynchronously.
     * @param location object containing the latitude and longitude coordinates.
     * @param callback callback to handle the final result
     */
    public void getCity(Location location, Callback callback) {
        new Thread(() -> {
            try {
                List<Address> addresses = geocoder.getFromLocation(
                        location.getLatitude(),
                        location.getLongitude(),
                        1
                );

                if (addresses != null && !addresses.isEmpty() && addresses.get(0).getLocality() != null) {
                    callback.onResult(addresses.get(0).getLocality());
                } else {
                    callback.onResult("Unknown. City could not be determined from location.");
                }

            } catch (Exception e) {
                callback.onResult("Unknown. Error getting specific location.");
            }
        }).start();
    }
}
