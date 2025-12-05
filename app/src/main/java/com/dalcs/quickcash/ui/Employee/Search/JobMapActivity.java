package com.dalcs.quickcash.ui.Employee.Search;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.dalcs.quickcash.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class JobMapActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private String jobLocation;
    private String jobTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_map);

        jobLocation = getIntent().getStringExtra("location");
        jobTitle = getIntent().getStringExtra("title");
        if (jobTitle == null || jobTitle.trim().isEmpty()) {
            jobTitle = "Job Location";
        }

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Toast.makeText(this, "Map fragment not found.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        if (jobLocation == null || jobLocation.trim().isEmpty()) {
            Toast.makeText(this, "No valid location for this job.", Toast.LENGTH_LONG).show();
            return;
        }

        LatLng latLng = geocodeAddress(jobLocation);
        if (latLng == null) {
            Toast.makeText(this, "Could not find this address on the map.", Toast.LENGTH_LONG).show();
            return;
        }

        mMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title(jobTitle));

        // Zoom in to the street level, approximately 15
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f));
    }

    private LatLng geocodeAddress(String address) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> results = geocoder.getFromLocationName(address, 1);
            if (results == null || results.isEmpty()) return null;

            Address a = results.get(0);
            return new LatLng(a.getLatitude(), a.getLongitude());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
