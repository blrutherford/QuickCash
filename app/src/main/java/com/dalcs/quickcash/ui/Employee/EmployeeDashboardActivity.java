package com.dalcs.quickcash.ui.Employee;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.ui.Employee.Application.MyApplicationsActivity;
import com.dalcs.quickcash.ui.Employee.Search.JobSearch;
import com.dalcs.quickcash.ui.SettingActivity;

public class EmployeeDashboardActivity extends AppCompatActivity {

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

        boolean shouldShowToast = getIntent().getBooleanExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYEE", false);
        if (shouldShowToast){
            Toast.makeText(this, "Successfully changed to Employee", Toast.LENGTH_SHORT).show();
        }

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
}