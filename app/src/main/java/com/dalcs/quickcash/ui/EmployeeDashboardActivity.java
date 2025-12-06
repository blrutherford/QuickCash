package com.dalcs.quickcash.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.GeocoderTranslation;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.JobDataFilter;
import com.dalcs.quickcash.util.LocationPermissionManager;
import com.dalcs.quickcash.util.UserLocation;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.List;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 *
 */
public class EmployeeDashboardActivity extends AppCompatActivity {

    //dashboard recycler with jobs stuff
    private RecyclerView jobRecyclerView;
    private JobSearchAdapter jobAdapter;
    private List<Job> allJobs = new ArrayList<>();

    private static final int NOTIF_PERMISSION_REQUEST = 1001;

    //location stuff
    /*
    Guide on how the location stuff works:

    Activity -> LocationPermissionManager
    Activity creates LocationPermissionManager object to deal with getting user's permission to stalk them

    Activity -> UserLocation (look at requestCity() in Activity file)
    -> GeocoderTranslation (second parameter of getCity() is method to run on callback)
    ->  second parameter method runs
    Then the Activity creates a UserLocation object that gets the user location in the form of a Geocoder object i.e.,
    latitude and longitude.
    Convert this to a city via GeocoderTranslation

    In this specific Activity the method that runs after return of city name is, it calls two methods
    updateCity() → saveUserCity() → filterJobsByLocation()

    Activity -> GPS → Location → Geocoder (City) → u
     */
    private UserLocation userLocation;
    private LocationPermissionManager permissionManager;
    private GeocoderTranslation geocoder;
    private TextView cityNameTextView;
    private String currentCity = "";
    private JobCRUD jobCRUD;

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

        jobCRUD = new JobCRUD();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        //location + dashboard display
        cityNameTextView = findViewById(R.id.cityName);
        cityNameTextView.setText("Finding your city...");

        //recycler set-up
        jobRecyclerView = findViewById(R.id.jobsUserCityRcylView);
        jobAdapter = new JobSearchAdapter();
        jobRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        jobRecyclerView.setAdapter(jobAdapter);

        //location set-up
        permissionManager = new LocationPermissionManager(this);
        userLocation = new UserLocation(this);
        geocoder = new GeocoderTranslation(this);

        //go crazy time
        requestCity();
        loadAllJobs();

        FirebaseMessaging.getInstance().subscribeToTopic("jobs")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "Subscribed to jobs topic");
                    } else{
                        Log.e("FCM", "Failed to subscribe employee to jobs topic");
                    }
                });

        boolean shouldShowToast = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYEE", false);
        if (shouldShowToast){
            Toast.makeText(this, "Successfully changed to Employee", Toast.LENGTH_SHORT).show();
        }

        Button search = findViewById(R.id.search);
        search.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobSearch.class);
            startActivity(intent);
        });

        checkAndRequestNotificationPermission();
        checkIfNotificationsDisabled();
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

    public void updateCity(String city) {
        runOnUiThread(() -> {
            currentCity = city;
            cityNameTextView.setText("Your city is Halifax");
            new UserCRUD().saveUserLocation(city);
            filterJobsByLocation(currentCity);
        });

        //code from retry-notif  branch
        currentCity = city.trim();
        SharedPreferences prefs = getSharedPreferences("quickcash", MODE_PRIVATE);
        prefs.edit().putString("user_city", currentCity).apply();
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
                jobAdapter.update(new ArrayList<>());
            }
        }
    }

    private void loadAllJobs() {
        new JobCRUD().getAllJobs(new JobCRUD.OnJobsReadListener() {
            @Override
            public void onJobsLoaded(List<Job> fetchedJobs) {
                allJobs.clear();
                allJobs.addAll(fetchedJobs);
                filterJobsByLocation(currentCity);
            }

            @Override
            public void onNoJobsFound() {
                allJobs.clear();
                jobAdapter.update(new ArrayList<>());
                Toast.makeText(EmployeeDashboardActivity.this, "No jobs available.", Toast.LENGTH_SHORT).show();
            }
        }, e -> Toast.makeText(EmployeeDashboardActivity.this, "Firebase error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void filterJobsByLocation(String city) {
        if (city == null || city.isEmpty()) return;

        List<Job> localJobs = JobDataFilter.getJobsByMatching(allJobs, "location", city);
        localJobs.sort((job1, job2) -> Long.compare(job2.getTimestamp(), job1.getTimestamp()));

        if (localJobs.isEmpty()) {
            Toast.makeText(this, "No jobs available in your area.", Toast.LENGTH_SHORT).show();
            jobAdapter.update(new ArrayList<>());
        } else {
            jobAdapter.update(localJobs);
        }
    }

    private void checkAndRequestNotificationPermission(){
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if(ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIF_PERMISSION_REQUEST
                );
            }
        }
    }

    private void checkIfNotificationsDisabled(){
        NotificationManagerCompat nm = NotificationManagerCompat.from(this);

        if (!nm.areNotificationsEnabled()){
            new AlertDialog.Builder(this)
                    .setTitle("Enable Notifications")
                    .setMessage("To receive job alerts, please enable notifications")
                    .setPositiveButton("Open Settings", (dialog, which) -> {
                        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }
}