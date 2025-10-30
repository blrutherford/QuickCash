package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.matcher.RootMatchers;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.ui.LoginActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginPageEspressoTest {

    UserCRUD crud;
    private ActivityScenario<LoginActivity> activityScenario;
    private final static String loginEmail = "testLogin@gmail.com";
    private final static String loginPassword = "TestLogin3!";

    @Before
    public void setup(){
        crud = new UserCRUD();
        activityScenario = ActivityScenario.launch(LoginActivity.class);

    }

    @Test
    public void testValidLogin() throws InterruptedException{
        onView(withId(R.id.etEmail)).perform(typeText(loginEmail), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(typeText(loginPassword), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());

        Thread.sleep(2000);

        onView(withId(com.google.android.material.R.id.snackbar_text))
                .check(matches(withText("Successfully Logged In")));
    }

    @Test
    public void testEmptyLoginShowsToast(){
        onView(withId(R.id.loginBtn)).perform(click());
        onView(withId(com.google.android.material.R.id.snackbar_text))
                .check(matches(withText("Please Enter Credentials")));
    }

    @Test
    public void testInvalidEmail(){
        onView(withId(R.id.etEmail)).perform(typeText("invalidEmail"), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(typeText("randomPassword"), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());
        onView(withId(com.google.android.material.R.id.snackbar_text))
                .check(matches(withText("The email address is badly formatted.")));
    }
}