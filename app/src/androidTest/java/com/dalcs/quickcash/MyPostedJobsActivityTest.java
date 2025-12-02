package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.MyPostedJobsActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MyPostedJobsActivityTest {

    @Test
    public void myPostedJobs_showsRecyclerView() {
        try (ActivityScenario<MyPostedJobsActivity> scenario =
                     ActivityScenario.launch(MyPostedJobsActivity.class)) {

            onView(withId(R.id.recyclerMyPostedJobs))
                    .check(matches(isDisplayed()));
        }
    }
}
