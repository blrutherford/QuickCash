package com.dalcs.quickcash.util;

import android.app.Activity;
import android.view.View;

import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

public class Messenger {
    // Create methods to help display error or success bars into the app
    public static void createSnackBar(String message, View view, int duration){
        Snackbar.make(view, message, duration).show();
    }

    public static void createSnackBar(String message, View view){
        createSnackBar(message, view, BaseTransientBottomBar.LENGTH_SHORT);
    }

    public static void createSnackBar(String message, Activity activity){
        // Grab the view from activity
        View view = activity.findViewById(android.R.id.content);
        createSnackBar(message, view);
    }
}
