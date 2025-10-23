package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;


import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.RegistrationActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class RegistrationActivityTest {

    @Rule
    public ActivityScenarioRule<RegistrationActivity> activityRule =
            new ActivityScenarioRule<>(RegistrationActivity.class);

    //ui test to make sure toast message shows up when local validation fails

    //ui test to make sure registration successful toast shows up when successful




    //ui test that displays firebase fail toast messages

    /**
     * ui test that makes sure redirects to login upon successful registration
     */
    @Test
    public void registrationNavigatesToLogin_onSuccess() throws InterruptedException {

        // Enter valid email
        onView(withId(R.id.regEmailEditText))
                .perform(typeText("idkwhy@gmail.com"), closeSoftKeyboard());

        // Enter valid password
        onView(withId(R.id.regPasswordEditText))
                .perform(typeText("pleasework234"), closeSoftKeyboard());

        //Click on register button
        onView(withId(R.id.regSubmitButton))
                .perform(click());

        //Check if LoginActivity is displayed by looking for login button
        onView(withId(R.id.loginBtn)).check(matches(isDisplayed()));

    }
}
