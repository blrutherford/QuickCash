package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.UserLocation;
import com.google.firebase.messaging.FirebaseMessaging;

public class EmployeeDashboardActivity extends AppCompatActivity {

    //user location variables
    private UserLocation userLocation;
    private String currentCity = "";
    private TextView cityNameTextView;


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

        ImageView notifBell = findViewById(R.id.icon);
        notifBell.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeDashboardActivity.this, NotificationsActivity.class);
            startActivity(intent);
        });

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

        //placeholder while finding
        cityNameTextView.setText("Finding your city...");

        //get user location, display user location
        userLocation = new UserLocation(this);
        userLocation.requestLocation(new UserLocation.LocationCallback() {
            @Override
            public void onLocationResult(String cityName) {
                updateCityName(cityName);
            }
        });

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
        currentCity = cityName;
        cityNameTextView.setText("Your city is " + cityName);
        userLocation.saveLocation(cityName);

        //TO-DO #0 optional, but i can store longitude and latitude in addition to city name
        //TO-DO #1 fetch jobs that match the city
        //TO-DO #2 display those in a recycler view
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