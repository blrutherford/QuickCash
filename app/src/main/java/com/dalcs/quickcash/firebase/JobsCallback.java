package com.dalcs.quickcash.firebase;

import com.dalcs.quickcash.util.Job;


/**
 * Interface for job instances in Firebase
 */
public interface JobsCallback {
    void onMatched(Job job);
}
