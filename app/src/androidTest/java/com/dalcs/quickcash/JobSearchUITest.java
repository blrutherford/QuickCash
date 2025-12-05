package com.dalcs.quickcash;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.*;

import com.dalcs.quickcash.ui.Employee.Search.JobDetail;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobSearchUITest {
    private static final String x = "com.dalcs.quickcash";
    private static final String email = "asdf@dal.ca";
    private static final String password  = "123456";
    private UiDevice device;

    @Before
    public void setUp()throws Exception{
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(x);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
        openJobSearchScreen();
    }

    private void openJobSearchScreen() throws UiObjectNotFoundException {
        if (device.wait(Until.hasObject(By.res(x + ":id/search_job")), 10000)) {
            return;
        }
        //if in jobsearch page, it is not change.

        boolean Login = device.wait(Until.hasObject(By.res(x + ":id/etEmail")), 10000) ||
                        device.hasObject(By.res(x + ":id/etPassword")) ||
                        device.hasObject(By.res(x + ":id/loginBtn"));
        //find the all like button, text..., if all have, return ture.

        if (Login) {
            UiObject etEmail = device.findObject(new UiSelector().resourceId(x + ":id/etEmail"));
            UiObject etPass  = device.findObject(new UiSelector().resourceId(x + ":id/etPassword"));
            UiObject btnLogin= device.findObject(new UiSelector().resourceId(x + ":id/loginBtn"));

            etEmail.click(); etEmail.setText(email);
            etPass.click();  etPass.setText(password);
            btnLogin.click();
            //click all elements, and input email, password and click login.

            device.wait(Until.hasObject(By.res(x + ":id/search")), 10_000);
        }


        if (device.wait(Until.hasObject(By.res(x + ":id/search")), 2000)) {
            UiObject2 SearchJob_button = device.findObject(By.res(x + ":id/search"));
            if (SearchJob_button != null && SearchJob_button.isEnabled()) {
                SearchJob_button.click();
            } else {
                UiObject button = device.findObject(new UiSelector().resourceId(x + ":id/search"));
                if (button.exists()) button.click();
            }
            //find button in employee page, and click it tow times
        }

        boolean reached = device.wait(Until.hasObject(By.res(x + ":id/search_job")), 10_000)
                || device.hasObject(By.res(x + ":id/search_list"))
                || device.hasObject(By.res(x + ":id/category_filter"));
        assertTrue("it not go to job search page", reached);
        //if find elements for job search page, return true.
    }






    @Test
    public void checkIfLandingPageIsVisible()throws Exception{
        openJobSearchScreen();
        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/search_job")), 10000);
        // wait searchview 10s.

        UiObject search_view = device.findObject(new UiSelector().resourceId("com.dalcs.quickcash:id/search_job"));
        assertTrue("SearchView not found",search_view.exists());
        // find the searchview in search job page. if it is not in the page, then use assert.

        UiObject spinner = device.findObject(new UiSelector().resourceId("com.dalcs.quickcash:id/category_filter"));
        assertTrue("Spinner not found", spinner.exists());
        // same

        UiObject recycler_veiw = device.findObject(new UiSelector().resourceId("com.dalcs.quickcash:id/search_list"));
        assertTrue("RecyclerView not found", recycler_veiw.exists());
        //same
    }

    // the job search page can be find the searchview, spinner and recyclerveiw

    @Test
    public void checkSpinnerCanBeUsed()throws Exception{
        openJobSearchScreen();
        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/category_filter")), 10000);
        // wait sppiner in the job search page

        UiObject2 spinner = device.wait(Until.findObject(By.res("com.dalcs.quickcash:id/category_filter")), 10000);
        // find the spinner in search page, only 10s
        assertNotNull("No find Spinner", spinner);
        assertTrue("Spinner cannot be use", spinner.isClickable());
        assertTrue("Spinner cannot be click", spinner.isEnabled());
        spinner.click();
        // click spinner, and check that can be use, can be click and can be vision.
        device.waitForIdle(10000);
        // wait the test for 10s.

        UiObject2 category = device.wait(Until.findObject(By.textContains("Plumbing")), 10000);
        //find the pluming in spinner
        assertNotNull("No category", category);
        category.click();
        // if it is not that, it use assert. and click it
        device.waitForIdle(10000);
        //wait

        UiObject2 selected = device.wait(Until.findObject(By.textContains("Plumbing")), 10000);
        assertNotNull("No update job list", selected);
        //check that the recyclerview has plumbing job or not.
    }

    // check spinner can be vision, use and click. and if use spinner, the job list update

    @Test
    public void checkSearchNoResult() throws UiObjectNotFoundException{
        openJobSearchScreen();
        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/search_job")), 10000);
        //wait searchview

        UiObject search = device.findObject(new UiSelector().resourceId("com.dalcs.quickcash:id/search_job"));
        search.click();
        //find search view and click it

        UiObject input = device.findObject(new UiSelector().resourceId("android:id/search_src_text"));
        input.setText("ZZZZZZZZZZZZZZZ7654");
        // find search view text, input the "ZZZZZZZZZZZZZZZ7654"

        device.pressEnter();
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        device.pressEnter();
        //click enter two times, some time it cannot click enter.so two times is be fine.

        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/search_list")), 10000);
        // wait recycler view 10s

        UiObject2 recyclerView = device.findObject(By.res("com.dalcs.quickcash:id/search_list"));
        assertNotNull("No find recyclerview", recyclerView);
        // find recycler view, if not recycler view to use assert.

        device.waitForIdle(10000);
        //wait 10s

        int count = recyclerView.getChildren().size();
        assertTrue("Have some jobs in job list " , count == 0);
        // count get size of job list, if have jobs use assert.
    }

        //if keyword is Mutilated characters, recyclerview is empty, no any job.

    @Test
    public void checkFindKeyword() throws UiObjectNotFoundException{
        openJobSearchScreen();
        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/search_job")), 10000);
        //wait search view 10s
        UiObject search = device.findObject(new UiSelector().resourceId("com.dalcs.quickcash:id/search_job"));
        search.click();
        //find it and click

        UiObject input = device.findObject(new UiSelector().resourceId("android:id/search_src_text"));
        input.setText("Plumbing");
        //get search view text, and input plumbing

        device.pressEnter();
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        device.pressEnter();
        //click two times

        device.wait(Until.hasObject(By.textContains("Plumbing")), 10000);
        // wait input pluming 10s

        UiObject2 recyclerView = device.findObject(By.res("com.dalcs.quickcash:id/search_list"));
        assertNotNull("No find recyclerview", recyclerView);
        // find recycler view, if not recycler view to use assert.

        int count = recyclerView.getChildren().size();
        assertTrue("No any jobs in job list " , count != 0);
        //if cannot be find job in the job list, assert.
    }

    //Search for a real keyword, can be find it

    @Test
    public void checkNavigateJobDetailPage()throws Exception{
        openJobSearchScreen();
        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/search_list")), 10000);
        // wait recycler view 10s

        UiObject2 recyclerView = device.findObject(By.res("com.dalcs.quickcash:id/search_list"));
        assertNotNull("Cannot find recyclerview", recyclerView);
        //find recycler view, if not assert

        device.wait(Until.hasObject(By.res("android:id/text1")), 10000);
        UiObject2 firstjob = recyclerView.findObject(By.res("android:id/text1"));
        assertNotNull("Cannot find first job", firstjob);
        //wait recycler view load, and find first job in recycler view

        String jobTitle = firstjob.getText();
        firstjob.click();
        //get it title, and click it

        device.wait(Until.hasObject(By.textContains(jobTitle)), 10000);
        // wait title be show.

        UiObject2 detailTitle = device.findObject(By.textContains(jobTitle));
        assertNotNull("Cannot go to job detail page", detailTitle);
        // If not get the detail page, use assert
    }
        // test recyclerview can be vision, and find first job in recyclerview, check it that can be go to job detail page

    @Test
    public void checkJobDetailPage()throws Exception{
        openJobSearchScreen();
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, JobDetail.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        //switch the job detail page

        intent.putExtra("title", "123456");
        intent.putExtra("category", "Plumbing");
        intent.putExtra("employerId", "f5KjIlRjzkZOOQgn5pUhgW0hz7y1");
        intent.putExtra("location", "1585 Barrington St, Halifax, NS, B3J1Z8, Canada");
        intent.putExtra("payRate", "20");
        intent.putExtra("description", "asfadjngargdf");
        intent.putExtra("timestamp", 1763013241523L);
        // put some information in that.

        context.startActivity(intent);
        device.wait(Until.hasObject(By.textContains("Plumbing")), 10000);
        UiObject title = device.findObject(new UiSelector().textContains("Plumbing"));
        assertTrue("JobDetail page is fail", title.exists());
        //wait information inject, it can open the detail page
    }

    // test job detail page is vision or fail.

    @Test
    public void checkIfButtons()throws Exception{
        openJobSearchScreen();
        checkJobDetailPage();
        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/application")), 10000);
        device.wait(Until.hasObject(By.res("com.dalcs.quickcash:id/back")), 10000);
        //use before text go to job detail page, and wait application and back buttons

        UiObject2 apply = device.wait(Until.findObject(By.res("com.dalcs.quickcash:id/application")), 10000);
        assertNotNull("No find Spinner", apply);
        assertTrue("Apply cannot be use", apply.isEnabled());
        assertTrue("Apply cannot click ", apply.isClickable());

        apply.click();
        device.waitForIdle(10000);
        // find application button, and check it can be use, can be vision and can be click.

        UiObject2 back = device.wait(Until.findObject(By.res("com.dalcs.quickcash:id/back")), 10000);
        assertNotNull("No find Spinner", apply);
        assertTrue("Back cannot be use", back.isEnabled());
        assertTrue(" Back cannot click", back.isClickable());

        back.click();
        device.waitForIdle(10000);
        //same application

    }
    // test the buttons can vision, can be use and click
}

/*
References
https://developer.android.com/training/testing/other-components/ui-automator?hl=zh-tw
https://github.com/android/testing-samples/blob/main/ui/uiautomator/BasicSample/app/src/androidTest/java/com/example/android/testing/uiautomator/BasicSample/ChangeTextBehaviorTest.java
 */