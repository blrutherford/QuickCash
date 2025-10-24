package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;


import static java.lang.Thread.sleep;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.RegistrationActivity;
import com.dalcs.quickcash.ui.loginActivity;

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
     * UI test that makes sure redirects to login upon successful registration
     * @author Lathika Kathiresan
     */
    @Test
    public void registrationNavigatesToLogin_onSuccess(){
        Intents.init();

        //Generate a random valid email
        String uniqueEmail = "testuser_" + System.currentTimeMillis() + "@gmail.com";

        //Enter valid email
        onView(withId(R.id.regEmailEditText))
                .perform(typeText(uniqueEmail), closeSoftKeyboard());

        //Enter valid password
        onView(withId(R.id.regPasswordEditText))
                .perform(typeText("pleasework234"), closeSoftKeyboard());

        //Click on register button
        onView(withId(R.id.regSubmitButton))
                .perform(click());

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        Intents.intended(hasComponent(com.dalcs.quickcash.ui.loginActivity.class.getName()));
        Intents.release();
    }
}
