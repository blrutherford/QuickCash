package com.dalcs.quickcash;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import androidx.core.app.NotificationCompat;

import com.dalcs.quickcash.util.Validator;
import com.google.firebase.database.DatabaseReference;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class NotificationsTest {

    @Mock
    DatabaseReference mockRoot;

    @Mock
    DatabaseReference mockUserNotifs;

}
