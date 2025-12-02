package com.dalcs.quickcash;
import static com.google.common.base.CharMatcher.any;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.android.volley.*;
import com.android.volley.toolbox.JsonObjectRequest;
import androidx.core.app.NotificationCompat;

import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.JobsCallback;
import com.dalcs.quickcash.firebase.NotificationsCRUD;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.NotificationSender;
import com.dalcs.quickcash.util.Validator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class NotificationSenderTest {

    DatabaseReference mockRef;
    Query mockQuery;
    DataSnapshot snapshot;
    DataSnapshot mockChild1;
    DataSnapshot mockChild2;
    JobsCallback callback;

    private JobCRUD crud;

    @Before
    public void setup(){
        MockitoAnnotations.openMocks(this);
        crud = spy(new JobCRUD());
        doReturn(mockRef).when(crud).getJobsRef();

        when(mockRef.orderByChild("location")).thenReturn(mockQuery);
    }

    @Test
    public void testGetJobsSuccess(){
        when(mockQuery.equalTo("Halifax")).thenReturn(mockQuery);

        ArgumentCaptor<ValueEventListener> listenerCaptor =
                ArgumentCaptor.forClass(ValueEventListener.class);

        crud.getJobsByLocation("Halifax", callback);

        verify(mockQuery).addListenerForSingleValueEvent(listenerCaptor.capture());
        ValueEventListener listener = listenerCaptor.getValue();

        when(snapshot.getChildren()).thenReturn(Arrays.asList(mockChild1, mockChild2));

        Job job1 = new Job();
        when(mockChild1.getValue(Job.class)).thenReturn(job1);

        Job job2 = new Job();
        when(mockChild2.getValue(Job.class)).thenReturn(job2);

        listener.onDataChange(snapshot);

        ArgumentCaptor<List<Job>> jobListCaptor = ArgumentCaptor.forClass(List.class);
        verify(callback).onJobsLoaded(jobListCaptor.capture());

        List<Job> jobs = jobListCaptor.getValue();

        assert(jobs.size() == 2);
        //assert(jobs.get(0).getTimestamp().equals());
        //assert(jobs.get(1).getTimestamp().equals());


    }

    @Test
    public void testSend(){
        NotificationSender sender = new NotificationSender();
        RequestQueue queue = mock(RequestQueue.class);
        JSONObject payload = new JSONObject();
        sender.send(payload, "abc123");

        verify(queue, times(1)).add(ArgumentMatchers.any(JsonObjectRequest.class));
    }

    @Test
    public void testGetJobFromLocation(){

        String location = "Halifax";
    }

}
