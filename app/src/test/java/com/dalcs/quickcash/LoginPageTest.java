package com.dalcs.quickcash;

import android.content.SharedPreferences;

import com.dalcs.quickcash.ui.loginActivity;
import org.junit.Before;


public class LoginPageTest {
    private loginActivity activity;
    private SharedPreferences testPrefs;
    private SharedPreferences.Editor testEditor;

    @Before
    public void setup(){
        activity = new loginActivity();
        testPrefs = activity.getSharedPreferences("UserPrefs", loginActivity.MODE_PRIVATE);
        testEditor = testPrefs.edit();

    }

}
