package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;

public class ViewPushNotificationActivity extends AppCompatActivity {

    private TextView titleTV;
    private TextView bodyTV;
    private  TextView jobIDTV;
    private TextView jobLocationTV;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_push_notification);
        init();
        setData();
    }

    private void init(){
        titleTV = findViewById(R.id.titleTV);
        bodyTV = findViewById(R.id.bodyTV);
        jobIDTV = findViewById(R.id.jobIdTV);
        jobLocationTV = findViewById(R.id.jobLocationTV);
    }

    private void setData(){
        final Bundle extras = getIntent().getExtras();
        if(extras == null)return;
        final String title = extras.getString("title", "");
        final String body = extras.getString("body", "");
        final String jobId = extras.getString("jobId", "");
        final String jobLocation = extras.getString("jobLocation", "");

        titleTV.setText(title);
        bodyTV.setText(body);
        jobIDTV.setText(jobId);
        jobLocationTV.setText(jobLocation);
    }


}