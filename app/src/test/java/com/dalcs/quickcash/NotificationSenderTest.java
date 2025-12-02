package com.dalcs.quickcash;
import static com.google.common.base.CharMatcher.any;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import com.android.volley.*;
import com.android.volley.toolbox.JsonObjectRequest;
import androidx.core.app.NotificationCompat;

import com.dalcs.quickcash.firebase.NotificationsCRUD;
import com.dalcs.quickcash.util.NotificationSender;
import com.dalcs.quickcash.util.Validator;
import com.google.firebase.database.DatabaseReference;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class NotificationSenderTest {

    @Test
    public void testSend(){
        NotificationSender sender = new NotificationSender();
        RequestQueue queue = mock(RequestQueue.class);
        JSONObject payload = new JSONObject();
        sender.send(payload, "abc123");

        verify(queue, times(1)).add(ArgumentMatchers.any(JsonObjectRequest.class));
    }

}
