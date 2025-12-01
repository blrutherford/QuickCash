package com.dalcs.quickcash.ui;

import android.content.Context;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.AccessTokenListener;

public class NotificationsActivity extends AppCompatActivity {

    private static final String CREDENTIALS_FILE_PATH = "quickcash-f0692-6c4ec3cc256c.json";
    private static final String PUSH_NOTIFICATION_ENDPOINT = "https://fcm.googleapis.com/vi/projects/quickcash-f0692/messages:send";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
        init();
        setListeners();


    }

    private void init(){

    }

    private void setListeners(){

    }

    private void getAccessToken(Context context, AccessTokenListener listener){

    }

    private void sendNotification(String authToken){

    }
}