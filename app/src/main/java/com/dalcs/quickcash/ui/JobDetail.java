package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;

import com.dalcs.quickcash.R;

public class JobDetail extends AppCompatActivity {
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activiy_jobdetail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView title_xml = findViewById(R.id.title);
        TextView category_xml = findViewById(R.id.Category);
        TextView employerId_xml = findViewById(R.id.employerId);
        TextView location_xml = findViewById(R.id.Location);
        TextView payRate_xml = findViewById(R.id.payRate);
        TextView timestamp_xml = findViewById(R.id.timestamp);
        TextView description_xml = findViewById(R.id.description);
        Button Application_xml = findViewById(R.id.application);
        Button Back_xml = findViewById(R.id.back);
        Button ViewOnMap_xml = findViewById(R.id.viewOnMap);
        // connect components

        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        String category = intent.getStringExtra("category");
        String employerId = intent.getStringExtra("employerId");
        String location = intent.getStringExtra("Location");
        String payRate = intent.getStringExtra("payRate");
        Long timestamp = intent.getLongExtra("timestamp", 0);
        String description = intent.getStringExtra("description");
        // get the information in firebase

        if(title == null || title.trim().isEmpty()){
            title_xml.setText("Title: N/A" );
        }else{
            title_xml.setText("Title: " + title);
        }
        if(category == null || category.trim().isEmpty()){
            category_xml.setText("Category: N/A" );
        }else {
            category_xml.setText("Category: " + category);
        }
        if(employerId == null || employerId.trim().isEmpty()){
            employerId_xml.setText("EmployerId: N/A" );
        }else{
            employerId_xml.setText("EmployerId: " + employerId);
        }
        if(location == null || location.trim().isEmpty()){
            location_xml.setText("Location: N/A" );
        }else{
            location_xml.setText("Location: " + location);
        }
        if(payRate == null || payRate.trim().isEmpty()){
            payRate_xml.setText("PayRate: N/A" );
        }else{
            payRate_xml.setText("PayRate: " + payRate);
        }
        if(timestamp <= 0){
            timestamp_xml.setText("Timestamp: N/A" );
        }else{
            timestamp_xml.setText("Timestamp: " + timestamp);
        }
        if(description == null || description.trim().isEmpty()){
            description_xml.setText("Description: N/A" );
        }else{
            description_xml.setText("Description: " + description);
        }
        // Upload different information to different components.

        Application_xml.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                Toast.makeText(JobDetail.this, "Application Successful!", Toast.LENGTH_SHORT).show();
            }
        });
        //use application button, it has a toast message

        Back_xml.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
               finish();
            }
        });
        //if use back button, go back search page
        ViewOnMap_xml.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String rawLocationText = location_xml.getText().toString(); // "Location: Halifax"
                String cleanedLocation = rawLocationText.replace("Location:", "").trim();

                if (cleanedLocation.isEmpty()) {
                    Toast.makeText(JobDetail.this, "No valid location for this job.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Constructing the geo URI for Google Maps
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(cleanedLocation));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");

                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    // Without Google Maps, do not setPackage and let the system choose the map application itself.
                    mapIntent.setPackage(null);
                    if (mapIntent.resolveActivity(getPackageManager()) != null) {
                        startActivity(mapIntent);
                    } else {
                        Toast.makeText(JobDetail.this, "No map application found.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}
