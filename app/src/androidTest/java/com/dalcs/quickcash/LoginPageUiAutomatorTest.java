package com.dalcs.quickcash;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class LoginPageUiAutomatorTest {

    private UiDevice device;
    private Context context;
    private final static String LOGIN_EMAIL = "testLogin@gmail.com";
    private final static String LOGIN_PASSWORD = "TestLogin3!";
    private static final int LAUNCH_TIMEOUT = 5000;

    @Before
    public void setup() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        context = ApplicationProvider.getApplicationContext();
        final Intent appIntent = context.getPackageManager().getLaunchIntentForPackage("com.dalcs.quickcash");
        appIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(appIntent);
        device.wait(Until.hasObject(By.pkg("com.dalcs.quickcash").depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void testRedirectOnLogin() throws UiObjectNotFoundException {
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText(LOGIN_EMAIL);

        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText(LOGIN_PASSWORD);

        UiObject loginButton = device.findObject(new UiSelector().resourceId("com.dalcs.quickcash:id/loginBtn"));
        loginButton.clickAndWaitForNewWindow();

        UiObject mainWelcome = device.findObject(new UiSelector().resourceId("com.dalcs.quickcash:id/welcomeView"));
        assertTrue(mainWelcome.exists());
    }
}