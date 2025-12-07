package com.dalcs.quickcash;

import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.dalcs.quickcash.ui.RegistrationActivity;

import org.junit.Before;
import org.junit.Test;

public class RegistrationActivityUIAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.dalcs.quickcash";
    private UiDevice device;

    @Before
    public void setUp() {

        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, RegistrationActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.pkg("launcherPackage").depth(0)), 5000);
    }

    @Test
    public void registrationNavigatesToLogin_OnSuccessful() throws UiObjectNotFoundException {

        //wait bit
        device.wait(Until.hasObject(By.res(launcherPackage, "regEmailEditText")), LAUNCH_TIMEOUT);

        //email bit
        String uniqueEmail = "test" + System.currentTimeMillis() + "@example.com";
        UiObject emailField = device.findObject(new UiSelector().text("example@email.com"));
        emailField.setText(uniqueEmail);

        //password bit
        UiObject passwordField = device.findObject(new UiSelector().text("pwd hint"));
        passwordField.setText("password123");

        //click register button
        UiObject registerButton = device.findObject(new UiSelector().text("Register"));
        registerButton.clickAndWaitForNewWindow();

        //wait for login page
        UiObject loginLabel = device.findObject(new UiSelector().text("Login"));
        assertTrue(loginLabel.exists());
    }
}