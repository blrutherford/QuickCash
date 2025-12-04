package com.dalcs.quickcash.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.GeocoderTranslation;
import com.dalcs.quickcash.util.LocationPermissionManager;
import com.dalcs.quickcash.util.UserLocation;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private UserLocation userLocation;
    private LocationPermissionManager permissionManager;
    private GeocoderTranslation geocoder;
    private TextView cityNameTextView;
    private String currentCity = "";

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.employee), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        //location + dashboard display
        cityNameTextView = findViewById(R.id.cityName);
        cityNameTextView.setText("Finding your city...");

        //get location
        permissionManager = new LocationPermissionManager(this);
        userLocation = new UserLocation(this);
        geocoder = new GeocoderTranslation(this);
        requestCity();

        boolean shouldShowToast = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYEE", false);
        if (shouldShowToast){
            Toast.makeText(this, "Successfully changed to Employee", Toast.LENGTH_SHORT).show();
        }

        Button search = findViewById(R.id.search);
        search.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobSearch.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    private void requestCity() {

        //permission checking
        if (!permissionManager.hasPermission()) {
            permissionManager.requestPermission();
            return;
        }

        //permission given, getting location
        userLocation.requestLocation(location -> {
            if (location == null) {
                //location denied or failed
                updateCity("Location permission is required to show nearby jobs.");
            } else {
                //location slay
                geocoder.getCity(location, this::updateCity);
            }
        });
    }

    private void updateCity(String city) {
        runOnUiThread(() -> {
            currentCity = city;
            cityNameTextView.setText("You're in " + city + "!");
        });
    }


    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LocationPermissionManager.REQ_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                requestCity();
            } else {
                updateCity("Location permission is required to show nearby jobs.");
            }
        }
    }
}