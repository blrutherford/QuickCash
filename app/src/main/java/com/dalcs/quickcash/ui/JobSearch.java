package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.SearchView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

import com.dalcs.quickcash.util.JobDataOperations;
import com.dalcs.quickcash.util.Job;

/**
 *
 */
public class JobSearch extends AppCompatActivity {

    private JobCRUD jobCRUD;

    //ui
    private Spinner categorySpinner;
    private Button back;
    private ArrayList<String> categoryList;
    private ArrayAdapter<String> categoryAdapter;
    private SearchView search_job;
    private RecyclerView search_list;
    private JobSearchAdapter jobSearchAdapter;


    List<Job> jobList = new ArrayList<>();
    private final List<Job> jobsFilteredByCategory = new ArrayList<>();


    /**
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains the data it most
     *                           recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jobsearch);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //initialise jobcrud
        jobCRUD = new JobCRUD();

        //initialise ui
        initViews();
        initRecyclerView();
        initCategorySpinner();

        //load jobs from firebase
        loadJobsFromFirebase();

        //adding listeners, back button
        setSearchListener();
        setBackButtonListener();
    }

    private void initViews() {
        // connect element.
        search_job = findViewById(R.id.search_job);
        search_job.setIconifiedByDefault(false);
        search_job.setIconified(false);
        search_job.clearFocus();
        search_list = findViewById(R.id.search_list);
        categorySpinner = findViewById(R.id.category_filter);
        back = findViewById(R.id.back);

        //make a list, initial value is Category
        categoryList = new ArrayList<>();
        categoryList.add("Category");
    }

    private void initRecyclerView() {
        search_list.setLayoutManager(new LinearLayoutManager(this));
        // make recyclerview to linearlayout.
        jobSearchAdapter = new JobSearchAdapter();
        search_list.setAdapter(jobSearchAdapter);
    }

    private void initCategorySpinner() {
        categoryAdapter = new ArrayAdapter<>(JobSearch.this, android.R.layout.simple_spinner_item, categoryList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
        categorySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            //it is filter, like spinner is service, it only has service jobs
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                //call this method instead
                filterByCategory(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                jobsFilteredByCategory.clear();
                Search("");
                Toast.makeText(JobSearch.this, "No jobs found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadJobsFromFirebase() {

        jobCRUD.getAllJobs(new JobCRUD.OnJobsReadListener() {

            //jobs found, slay
            @Override
            public void onJobsLoaded(List<Job> fetchedJobs) {

                //clear for reloading
                jobList.clear();
                jobList.addAll(fetchedJobs);

                //filtered list intially contains all jobs
                jobsFilteredByCategory.clear();
                jobsFilteredByCategory.addAll(jobList);

                //update ui
                jobSearchAdapter.update(jobList);
                Toast.makeText(JobSearch.this, "Jobs loaded successfully, slay.", Toast.LENGTH_LONG).show();

                //load categories from job list
                categoryList.clear();
                categoryList.add("Category");
                categoryList.addAll(JobDataOperations.getUniqueCategories(jobList));
                categoryAdapter.notifyDataSetChanged();
                categorySpinner.setSelection(0);

            }

            //database connected, but no jobs found
            public void onNoJobsFound() {
                jobList.clear();
                jobsFilteredByCategory.clear();
                jobSearchAdapter.update(jobList);

                Toast.makeText(JobSearch.this, "No jobs found.", Toast.LENGTH_LONG).show();
            }
        }, e -> Toast.makeText(JobSearch.this, "Firebase error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void setBackButtonListener() {
        back.setOnClickListener(v -> finish());
    }

    private void setSearchListener() {
        search_job.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String x) {
                if (x != null) {
                    x = x.trim().toLowerCase();
                } else {
                    x = "";
                }
                //Search without considering case and ignoring spaces
                Search(x);

                if (jobSearchAdapter.getItemCount() == 0 && !x.isEmpty()) {
                    Toast.makeText(JobSearch.this, "No Jobs Found for" + "'" + x + "'", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            //if no keyword in jobs when the user searching, they will be a toast message.

            @Override
            public boolean onQueryTextChange(String x) {
                return false;
            }
            // if user no press enter, it cannot search.
        });
    }

    private void filterByCategory(String selectedCategory) {
        // Debugging log
        Log.d("JobSearch", "Filtering by category: " + selectedCategory);

        //override the onitemselected, it to change the category_adapter from jobsearch.the <?> is can everything like String, int...
        String select = (selectedCategory != null) ? selectedCategory.trim().toLowerCase() : "";

        jobsFilteredByCategory.clear();
        jobsFilteredByCategory.addAll(JobDataOperations.filterJobsByCategory(jobList, select));
        Search("");
    }

    private void Search(String x) {
        String keyword = (x != null) ? x.trim().toLowerCase() : "";
        List<Job> filteredJobs = JobDataOperations.searchJobsByKeyword(jobsFilteredByCategory, keyword);
        jobSearchAdapter.update(filteredJobs);
    }
}

/*
References
https://firebase.google.com/docs/database/android/read-and-write?utm_source=chatgpt.com&hl=zh-cn
https://developer.android.com/develop/ui/views/layout/recyclerview?utm_source=chatgpt.com&hl=zh-tw
https://developer.android.com/develop/ui/views/components/spinner?utm_source=chatgpt.com&hl=zh-tw
https://developer.android.com/reference/android/widget/SearchView?utm_source=chatgpt.com
https://developer.android.com/reference/android/content/Intent
 */