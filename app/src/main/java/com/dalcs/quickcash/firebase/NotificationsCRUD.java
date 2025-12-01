package com.dalcs.quickcash.firebase;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class NotificationsCRUD extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token){

    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message){

    }
}
