// src/androidTest/java/com/dalcs/quickcash/util/MessengerInstrumentedTest.java
package com.dalcs.quickcash.utilTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import android.app.Activity;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.util.Messenger;
import com.google.android.material.snackbar.Snackbar;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MessengerInstrumentedTest {

    private class TestActivity extends AppCompatActivity {
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
        }
    }


    @Test
    public void testCreateSnackBar_showsSnackbarMessage() {
        ActivityScenario<TestActivity> scenario =
                ActivityScenario.launch(TestActivity.class);
        scenario.onActivity(activity -> {
            Messenger.createSnackBar("Hello Snackbar!", activity);
        });

        onView(withText("Hello Snackbar!"))
                .check(matches(withText("Hello Snackbar!")));
    }

}
