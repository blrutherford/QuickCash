package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.DoStuffWithJobData;
import com.dalcs.quickcash.util.UserLocation;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.List;

public class EmployeeDashboardActivity extends AppCompatActivity {

    //user location variables
    private UserLocation userLocation;
    private String currentCity = "";
    private TextView cityNameTextView;
    private JobCRUD jobCRUD;

    private RecyclerView jobsRecyclerView;
    private JobSearchAdapter jobsAdapter;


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

        boolean shouldShowToast = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYEE", false);
        if (shouldShowToast){
            Toast.makeText(this, "Successfully changed to Employee", Toast.LENGTH_SHORT).show();
        }

        Button search = findViewById(R.id.search);
        search.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobSearch.class);
            startActivity(intent);
        });

        cityNameTextView = findViewById(R.id.cityName);

        //set-up recycler
        jobsRecyclerView = findViewById(R.id.jobsUserCityRcylView);
        jobsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        jobsAdapter = new JobSearchAdapter();
        jobsRecyclerView.setAdapter(jobsAdapter);


        //placeholder while finding
        cityNameTextView.setText("Finding your city...");

        //get user location, display user location
        userLocation = new UserLocation(this);
        userLocation.requestLocation(this::updateCityName);

        FirebaseMessaging.getInstance().subscribeToTopic("jobs")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "Subscribed to jobs topic");
                    } else{
                        Log.e("FCM", "Failed to subscribe employee to jobs topic");
                    }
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

    private void updateCityName(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            cityNameTextView.setText("Unable to find your city");
            return;
        }

        currentCity = cityName.trim();
        SharedPreferences prefs = getSharedPreferences("quickcash", MODE_PRIVATE);
        prefs.edit().putString("user_city", currentCity).apply();

        cityNameTextView.setText("Your city is " + currentCity);

        jobCRUD.getAllJobs(new JobCRUD.OnJobsReadListener() {
            @Override
            public void onJobsLoaded(List<Job> fetchedJobs) {
                // TEMP TEST: force filtering for Halifax
                String testCity = "halifax"; // lowercase to match DoStuffWithJobData
                List<Job> jobsInTheUsersCity = DoStuffWithJobData.getJobsByMatching(fetchedJobs, "location", testCity);
                jobsAdapter.update(jobsInTheUsersCity);

                if (jobsInTheUsersCity.isEmpty()) {
                    Toast.makeText(EmployeeDashboardActivity.this, "No jobs found in your city", Toast.LENGTH_SHORT).show();
                }
                jobsAdapter.update(jobsInTheUsersCity);
            }

            @Override
            public void onNoJobsFound() {
                Toast.makeText(EmployeeDashboardActivity.this, "No jobs found in your city", Toast.LENGTH_SHORT).show();
                jobsAdapter.update(null);
            }
        }, e -> {
            Toast.makeText(EmployeeDashboardActivity.this, "Error fetching jobs: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (userLocation != null) {
            userLocation.onRequestPermissionsResult(requestCode, grantResults, this::updateCityName);
        }
    }
}