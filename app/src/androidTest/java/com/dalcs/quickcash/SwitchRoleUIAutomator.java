package com.dalcs.quickcash;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;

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

import com.dalcs.quickcash.firebase.UserCRUD;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class SwitchRoleUIAutomator {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.dalcs.quickcash";
    private UiDevice device;
    private static final String TEST_EMAIL = "testrole@gmail.com";
    private static final String TEST_PASSWORD = "password";

    @Before
    public void setup() throws InterruptedException {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        final CountDownLatch latch = new CountDownLatch(1);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(TEST_EMAIL, TEST_PASSWORD)
                .addOnCompleteListener(task -> {
                    latch.countDown();
                });
        latch.await(10, TimeUnit.SECONDS);
    }

    private void setUserRole(String role) throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(1);
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Map<String, Object> updates = new HashMap<>();
        updates.put("role", role);

        FirebaseDatabase.getInstance()
                .getReference("users")
                .child(userId)
                .updateChildren(updates)
                .addOnCompleteListener(task -> {
                    latch.countDown();
                });

        latch.await(5, TimeUnit.SECONDS);

        Thread.sleep(1000);
    }


    private void launchSettingActivity() {
        Context context = ApplicationProvider.getApplicationContext();
        Intent launcherIntent = new Intent();
        launcherIntent.setClassName("com.dalcs.quickcash", "com.dalcs.quickcash.ui.SettingActivity");
        launcherIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launcherIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }


    private void performRoleSwitch() throws UiObjectNotFoundException {
        UiObject submitBtn = device.findObject(new UiSelector().text("Switch Role"));
        assertTrue("Switch Role button not found", submitBtn.exists());
        submitBtn.clickAndWaitForNewWindow();
        device.wait(Until.hasObject(By.text("Email Verification")), 5000);
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        assertTrue("Email field not found", emailBox.exists());
        emailBox.setText(TEST_EMAIL);

        UiObject btn = device.findObject(new UiSelector().text("Submit"));
        assertTrue("Submit button not found", btn.exists());
        btn.clickAndWaitForNewWindow();
    }

    @Test
    public void setupToEmailValidation() throws UiObjectNotFoundException {
        launchSettingActivity();

        UiObject submitBtn = device.findObject(new UiSelector().text("Switch Role"));
        assertTrue("Switch Role button not found", submitBtn.exists());
        submitBtn.clickAndWaitForNewWindow();

        boolean labelFound = device.wait(
                Until.hasObject(By.text("Email Verification")),
                5000
        );
        assertTrue("Email Verification label not found", labelFound);
    }

    @Test
    public void emailValidationWindowEmployee() throws UiObjectNotFoundException, InterruptedException {
        setUserRole("Employer");
        launchSettingActivity();
        performRoleSwitch();
        boolean dashboardVisible = device.wait(
                Until.hasObject(By.text("Employee Dashboard")),
                15000
        );
        assertTrue("Employee Dashboard not displayed after role switch", dashboardVisible);
    }

    @Test
    public void emailValidationWindowEmployer() throws UiObjectNotFoundException, InterruptedException {
        setUserRole("Employee");
        launchSettingActivity();
        performRoleSwitch();

        boolean dashboardVisible = device.wait(
                Until.hasObject(By.text("Employer Dashboard")),
                15000
        );
        assertTrue("Employer Dashboard not displayed after role switch", dashboardVisible);
    }
}