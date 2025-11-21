package com.dalcs.quickcash;

import static org.junit.Assert.*;

import com.dalcs.quickcash.model.EmployerJobSummary;

import org.junit.Test;

public class EmployerJobSummaryTest {

    @Test
    public void constructor_setsFieldsCorrectly() {
        EmployerJobSummary job =
                new EmployerJobSummary("job123", "Baby sitt my kid", "Watch my kid");

        assertEquals("job123", job.getJobId());
        assertEquals("Baby sitt my kid", job.getJobTitle());
        assertEquals("Watch my kid", job.getDescription());
    }

    @Test
    public void setters_updateFields() {
        EmployerJobSummary job = new EmployerJobSummary();
        job.setJobId("id456");
        job.setJobTitle("XL");
        job.setEmployerName("user123");
        job.setApplicationCount(3);
        job.setDescription("Some description");

        assertEquals("id456", job.getJobId());
        assertEquals("XL", job.getJobTitle());
        assertEquals("user123", job.getEmployerName());
        assertEquals(3, job.getApplicationCount());
        assertEquals("Some description", job.getDescription());
    }
}
