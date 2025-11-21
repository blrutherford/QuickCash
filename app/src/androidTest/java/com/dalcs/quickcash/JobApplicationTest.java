package com.dalcs.quickcash;

import static org.junit.Assert.*;

import com.dalcs.quickcash.model.JobApplication;

import org.junit.Test;

public class JobApplicationTest {

    @Test
    public void constructor_setsFieldsCorrectly() {
        JobApplication app = new JobApplication("Baby sitt my kid", "user123", "APPLIED");

        assertEquals("Baby sitt my kid", app.getJobTitle());
        assertEquals("user123", app.getEmployerName());
        assertEquals("APPLIED", app.getStatus());
    }
}
