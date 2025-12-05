package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.SearchView;


import com.dalcs.quickcash.R;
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
import com.dalcs.quickcash.model.Job;
import com.dalcs.quickcash.firebase.JobCRUD;


/**
 *
 */
public class JobSearch extends AppCompatActivity{

    private SearchView search_job;
    private RecyclerView search_list;
    private Spinner category_filter;
    private Button back;

    private JobCRUD JobCRUD;

    private ArrayList<String> categorylist;

    private ArrayAdapter<String> categoryAdapter;

    private JobSearchAdapter Jobadapter;
    private List<Job> jobsFilteredByCategory = new ArrayList<>();
    List <Job> joblist = new ArrayList<>();

    /**
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        JobCRUD = new JobCRUD();
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jobsearch);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //initialisations
        initViews(); //done
        initRecyclerView(); //done
        initCategorySpinner(); //done

        loadJobsFromFirebase();

        //adding listeners
        setSearchListener(); //done
        setBackButtonListener(); //done
    }

    private void initViews() {
        // connect element.
        search_job = findViewById(R.id.search_job);
        search_job.setIconifiedByDefault(false);
        search_job.setIconified(false);
        search_job.clearFocus();
        search_list = findViewById(R.id.search_list);
        category_filter = findViewById(R.id.category_filter);
        back = findViewById(R.id.back);

        //make a list, initial value is Category
        categorylist = new ArrayList<>();
    }

    private void initRecyclerView() {
        search_list.setLayoutManager(new LinearLayoutManager(this));
        // make recyclerview to linearlayout.
        Jobadapter = new JobSearchAdapter();
        search_list.setAdapter(Jobadapter);
    }

    private void initCategorySpinner() {
        String[] categories = getResources().getStringArray(R.array.job_categories);

        categorylist.clear();
        categorylist.add("Category");
        categorylist.addAll(java.util.Arrays.asList(categories));

        categoryAdapter = new ArrayAdapter<>(JobSearch.this, android.R.layout.simple_spinner_item, categorylist);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category_filter.setAdapter(categoryAdapter);

        category_filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                filterByCategory(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                jobsFilteredByCategory.clear();
                jobsFilteredByCategory.addAll(joblist);
                Search("");
            }
        });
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
                Search(x);

                if(Jobadapter.getItemCount() == 0 && !x.isEmpty()){
                    Toast.makeText(JobSearch.this, "No Jobs Found for" + "'" + x + "'" ,Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String x) {
                return false;
            }
        });
    }

    private void loadJobsFromFirebase() {
        JobCRUD.getAllJobs(
                loadedJobs -> {
                    joblist.clear();
                    joblist.addAll(loadedJobs);

                    Jobadapter.update(joblist);

                    jobsFilteredByCategory.clear();
                    jobsFilteredByCategory.addAll(joblist);
                },
                // OnErrorListener
                error -> {
                    Log.e("JobSearch", "Failed to load jobs via JobCRUD", error);
                    Toast.makeText(this, "Failed to load jobs: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        );
    }



    private void filterByCategory(String selectedCategory) {
        Log.d("JobSearch", "Filtering by category: " + selectedCategory);
        String select = (selectedCategory != null) ? selectedCategory.trim().toLowerCase() : "";

        jobsFilteredByCategory.clear();

        if ("Category".equalsIgnoreCase(select)) {
            jobsFilteredByCategory.addAll(joblist);
        } else {
            for (Job job : joblist) {
                if (job != null && job.getCategory() != null) {
                    String jobCategory = job.getCategory().trim().toLowerCase();
                    if (jobCategory.equals(select)) {
                        jobsFilteredByCategory.add(job);
                    }
                }
            }
        }
        Search("");
    }

    private void Search(String x) {
        String keyword = (x != null) ? x.trim().toLowerCase() : "";

        if (keyword.isEmpty()) {
            Jobadapter.update(jobsFilteredByCategory);
            return;
        }

        List<Job> filter = new ArrayList<>();
        for (Job j : jobsFilteredByCategory) {
            if (j != null) {
                // USE GETTERS for safer access
                String title = (j.getTitle() != null) ? j.getTitle().trim().toLowerCase() : "";
                String employerId = (j.getEmployerId() != null) ? j.getEmployerId().trim().toLowerCase() : "";
                String category = (j.getCategory() != null) ? j.getCategory().trim().toLowerCase() : "";

                if (title.contains(keyword) || employerId.contains(keyword) || category.contains(keyword)) {
                    filter.add(j);
                }
            }
        }
        Jobadapter.update(filter);
    }


    // make a adapter for recyclerview. it need to receive firebase information.
    @androidx.annotation.VisibleForTesting
    void injectTestData(java.util.List<Job> items){
        joblist.clear();
        jobsFilteredByCategory.clear();
        if (items != null) {
            joblist.addAll(items);
            jobsFilteredByCategory.addAll(items);
        }
        Jobadapter.update(jobsFilteredByCategory);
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