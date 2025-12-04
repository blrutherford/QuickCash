package com.dalcs.quickcash;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import com.dalcs.quickcash.ui.EmployeeDashboardActivity;
import com.dalcs.quickcash.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;

/**
 * Tests for checking that location is detected and displayed
 */
@RunWith(AndroidJUnit4.class)
public class EmployeeLocationDetectionEspresso {

    @Rule
    public ActivityTestRule<EmployeeDashboardActivity> rule =
            new ActivityTestRule<>(EmployeeDashboardActivity.class);

    @Test
    public void testCityDisplayedCorrectly() {
        rule.getActivity().runOnUiThread(() ->
                rule.getActivity().updateCity("Halifax")
        );

        onView(withId(R.id.cityName))
                .check(matches(withText("Your city is Halifax")));
    }

    @Test
    public void testUnknownCityDisplayed() {
        rule.getActivity().runOnUiThread(() ->
                rule.getActivity().updateCity("Unknown")
        );

        onView(withId(R.id.cityName))
                .check(matches(withText("Your city is Unknown")));
    }

}
