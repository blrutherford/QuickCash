package com.dalcs.quickcash.utilTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.util.Messenger;
import com.google.android.material.R;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MessengerInstrumentedTest {

    public static class TestActivity extends AppCompatActivity {
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            android.widget.FrameLayout layout = new android.widget.FrameLayout(this);
            layout.setId(android.R.id.content);
            setContentView(layout);
        }
    }

    @Test
    public void testCreateSnackBar_messageDisplayed() {
        ActivityScenario<TestActivity> scenario = ActivityScenario.launch(TestActivity.class);
        scenario.onActivity(activity -> Messenger.createSnackBar("Hello Snackbar!", activity));
        onView(withId(R.id.snackbar_text)).check(matches(withText("Hello Snackbar!")));
    }

    @Test
    public void testCreateSnackBar_withViewParameter() {
        ActivityScenario<TestActivity> scenario = ActivityScenario.launch(TestActivity.class);
        scenario.onActivity(activity -> {
            android.view.View v = activity.findViewById(android.R.id.content);
            Messenger.createSnackBar("Test View Snackbar", v);
        });
        onView(withId(R.id.snackbar_text)).check(matches(withText("Test View Snackbar")));
    }

    @Test
    public void testCreateSnackBar_withDuration() {
        ActivityScenario<TestActivity> scenario = ActivityScenario.launch(TestActivity.class);
        scenario.onActivity(activity -> {
            android.view.View v = activity.findViewById(android.R.id.content);
            Messenger.createSnackBar("Duration Snackbar", v, com.google.android.material.snackbar.BaseTransientBottomBar.LENGTH_LONG);
        });
        onView(withId(R.id.snackbar_text)).check(matches(withText("Duration Snackbar")));
    }

    @Test
    public void testCreateSnackBar_multipleCallsShowsLatest() {
        ActivityScenario<TestActivity> scenario = ActivityScenario.launch(TestActivity.class);
        scenario.onActivity(activity -> {
            android.view.View v = activity.findViewById(android.R.id.content);
            Messenger.createSnackBar("First Message", v);
            Messenger.createSnackBar("Second Message", v);
        });
        onView(withId(R.id.snackbar_text)).check(matches(withText("Second Message")));
    }
}
