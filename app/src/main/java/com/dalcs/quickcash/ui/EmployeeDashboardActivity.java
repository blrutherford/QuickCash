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
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.List;

import java.util.ArrayList;

/**
 *
 */
public class EmployeeDashboardActivity extends AppCompatActivity {

    //dashboard recycler with jobs stuff
    private RecyclerView jobRecyclerView;
    private JobSearchAdapter jobAdapter;
    private List<Job> allJobs = new ArrayList<>();

    private static final int NOTIF_PERMISSION_REQUEST = 1001;
    private UserLocation userLocation;
    private LocationPermissionManager permissionManager;
    private GeocoderTranslation geocoder;
    private TextView cityNameTextView;
    private String currentCity = "";
    private JobCRUD jobCRUD;

    /**
     * Sets up the activity to run
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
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

        setupToolbar();
        setupRecyclerView();
        setupLocationHelpers();

        //go crazy time
        requestCity();
        loadAllJobs();

        setupSearchButton();
        subscribeToJobTopic();

        boolean shouldShowToast = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYEE", false);
        if (shouldShowToast){
            Toast.makeText(this, "Successfully changed to Employee", Toast.LENGTH_SHORT).show();
        }

        //set up notification permissions
        checkAndRequestNotificationPermission();
        checkIfNotificationsDisabled();
    }

    /**
     * subscribes the user to jobs in FCM so they can get notifications
     */
    private void subscribeToJobTopic() {
        //make user subscribe to jobs so they can receive notifications
        FirebaseMessaging.getInstance().subscribeToTopic("jobs")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "Subscribed to jobs topic");
                    } else{
                        Log.e("FCM", "Failed to subscribe employee to jobs topic");
                    }
                });
    }

    /**
     * Setting up search button UI
     */
    private void setupSearchButton() {
        Button search = findViewById(R.id.search);
        search.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobSearch.class);
            startActivity(intent);
        });

        Button myAppsButton = findViewById(R.id.buttonMyApplications);
        myAppsButton.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeDashboardActivity.this, MyApplicationsActivity.class);
            startActivity(intent);
        });
    }

    /**
     * setting up location
     */
    private void setupLocationHelpers() {
        //location set-up
        permissionManager = new LocationPermissionManager(this);
        userLocation = new UserLocation(this);
        geocoder = new GeocoderTranslation(this);
    }

    /**
     * set up toolbar
     */
    private void setupToolbar(){
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    /**
     * set up recycler view for job postings
     */
    private void setupRecyclerView(){
        //location + dashboard display
        cityNameTextView = findViewById(R.id.cityName);
        cityNameTextView.setText("Finding your city...");

        //recycler set-up
        jobRecyclerView = findViewById(R.id.jobsUserCityRcylView);
        jobAdapter = new JobSearchAdapter();
        jobRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        jobRecyclerView.setAdapter(jobAdapter);
    }

    /**
     * creates the settings menu
     * @param menu The options menu in which you place your items.
     *
     * @return boolean if it worked or not
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    /**
     * Changes activities once settings is selected
     * @param item The menu item that was selected.
     *
     * @return boolean
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Request user location
     */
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

    /**
     * Update the location to the users location
     * @param city
     */
    public void updateCity(String city) {
        runOnUiThread(() -> {
            currentCity = city;
            cityNameTextView.setText("Your city is " + currentCity);
            new UserCRUD().saveUserLocation(city);
            filterJobsByLocation(currentCity);
        });

        //code from retry-notif  branch
        currentCity = city.trim();
        SharedPreferences prefs = getSharedPreferences("quickcash", MODE_PRIVATE);
        prefs.edit().putString("user_city", currentCity).apply();
    }

    /**
     * Requests location from the users device
     * @param requestCode The request code passed in permissions
     * @param permissions The requested permissions. Never null.
     * @param grantResults The grant results for the corresponding permissions
     *     which is either {@link android.content.pm.PackageManager#PERMISSION_GRANTED}
     *     or {@link android.content.pm.PackageManager#PERMISSION_DENIED}. Never null.
     *
     */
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

    /**
     * load jobs for recycler
     */
    /**
     * load jobs for recycler
     */
    private void loadAllJobs() {
        jobCRUD.getAllJobs(
                fetchedJobs -> {
                    allJobs.clear();
                    allJobs.addAll(fetchedJobs);
                    filterJobsByLocation(currentCity);

                    if (fetchedJobs.isEmpty()) {
                        Toast.makeText(EmployeeDashboardActivity.this, "No jobs available.", Toast.LENGTH_SHORT).show();
                    }
                },
                e -> Toast.makeText(EmployeeDashboardActivity.this, "Firebase error: " + e.getMessage(), Toast.LENGTH_LONG).show()
        );
    }


    /**
     * filter jobs so only ones in users location appear
     * @param city
     */
    private void filterJobsByLocation(String city) {
        if (city == null || city.isEmpty()) return;

        List<Job> localJobs = JobDataFilter.getJobsByMatching(allJobs, "location", city);
        //order them by most recent
        localJobs.sort((job1, job2) -> Long.compare(job2.getTimestamp(), job1.getTimestamp()));

        if (localJobs.isEmpty()) {
            Toast.makeText(this, "No jobs available in your area.", Toast.LENGTH_SHORT).show();
            jobAdapter.update(new ArrayList<>());
        } else {
            jobAdapter.update(localJobs);
        }
    }

    /**
     * Get notification permissions from users device
     */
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

    /**
     * Check if notifications are enabled in settings
     * reroutes to settings if not
     */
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

    /**
     * Reloading user location and job data
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            requestCity();
        } else {
            updateCity("Location permission is required to show nearby jobs.");
            jobAdapter.update(new ArrayList<>());
        }
    }
}