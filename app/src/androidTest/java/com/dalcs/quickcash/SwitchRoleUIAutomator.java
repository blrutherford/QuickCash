package com.dalcs.quickcash;

import static org.junit.Assert.assertTrue;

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

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;


@RunWith(AndroidJUnit4.class)
public class SwitchRoleUIAutomator {

    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.dalcs.quickcash";
    private UiDevice device;

    @Before
    public void setup() throws UiObjectNotFoundException {
        device  = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent launcherIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        Assert.assertNotNull(launcherIntent);
        launcherIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launcherIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        UiObject editLogin = device.findObject(new UiSelector().text("Email"));
        editLogin.setText("testrole@gmail.com");
        UiObject pswd = device.findObject(new UiSelector().text("Password"));
        pswd.setText("password");
        UiObject login = device.findObject(new UiSelector().text("Login"));
        login.clickAndWaitForNewWindow();

    }

    @Test
    public void setupToEmailValidation() throws  UiObjectNotFoundException {
        UiObject submitBtn = device.findObject(new UiSelector().text("Switch Role"));
        submitBtn.clickAndWaitForNewWindow();
        UiObject dbLabel = device.findObject(new UiSelector().text("Email Verification"));
        assertTrue(dbLabel.exists());
    }

    @Test
    public void emailValidationWindowEmployer() throws UiObjectNotFoundException {
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("testrole@gmail.com");
        UiObject submitBtn = device.findObject(new UiSelector().text("Submit"));
        submitBtn.clickAndWaitForNewWindow();
        UiObject dbLabel = device.findObject(new UiSelector().text("Employer Dashboard"));
        assertTrue(dbLabel.exists());
    }

    @Test
    public void emailValidationWindowEmployee() throws UiObjectNotFoundException {
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("test45@gmail.com");
        UiObject submitBtn = device.findObject(new UiSelector().text("Submit"));
        submitBtn.clickAndWaitForNewWindow();
        UiObject dbLabel = device.findObject(new UiSelector().text("Employee Dashboard"));
        assertTrue(dbLabel.exists());
    }

}