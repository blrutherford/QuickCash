package com.dalcs.quickcash;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import androidx.core.app.NotificationCompat;

import com.dalcs.quickcash.firebase.NotificationsCRUD;
import com.dalcs.quickcash.util.Validator;
import com.google.firebase.database.DatabaseReference;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class NotificationsTest {

    NotificationsCRUD notifsCRUD;

    @Before
    public void setup(){
        notifsCRUD = Mockito.mock(NotificationsCRUD.class);
    }

}
