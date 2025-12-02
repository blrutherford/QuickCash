package com.dalcs.quickcash;

import static org.junit.Assert.assertEquals;

import com.dalcs.quickcash.util.NotificationPayloadBuilder;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;


public class NotificationPayloadBuilderTest {

    @Test
    public void buildJSONNotif() throws Exception {
        NotificationPayloadBuilder notifs = new NotificationPayloadBuilder();
        JSONObject result = notifs.buildJobNotif("New job created", "A new job was created in your city");

        assertEquals("jobs", result.getJSONObject("message").getString("topic"));
        assertEquals("New job created", result.getJSONObject("message").getJSONObject("notification").getString("title"));
        assertEquals("Halifax", result.getJSONObject("message").getJSONObject("data").getString("jobLocation"));
    }
}
