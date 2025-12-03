package com.dalcs.quickcash.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.dalcs.quickcash.util.Job;
import java.util.ArrayList;
import java.util.List;



public class JobSearchAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private String employer;
    private String category_name;

    // every information of employment make a table.
    private final List<Job> data = new ArrayList<>();
    //get the jobsearch.job information to this list

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,int viewType) {
        // make table
        View a = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        //make a like text table to recyclerview, it has tow row.
        return new RecyclerView.ViewHolder(a) {};
        // return tables to recyclerview.
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder,int position){
        // take recyclerview data to before tables, like job1 info insert table1
        Job b = data.get(position);
        //take firebase job(position) information
        TextView title = holder.itemView.findViewById(android.R.id.text1);
        //take text1 content to title.
        if (b != null && b.title != null){
            title.setText(b.title);
        } else{
            title.setText("(NO TITLE)");
        }
        //if title no information, it show no title

        TextView detail = holder.itemView.findViewById(android.R.id.text2);
        //take text2 content to employer and category
        if(b != null && b.employerId != null){
            String e = b.employerId.trim().toLowerCase();
            if(! e.isEmpty()){
                employer =e;
            }else{
                employer = "UNKNOW EMPLOYER!";
            }
        }else{
            employer = "UNKNOW EMPLOYER!";
        }
        //if job, employer for job is null and the content is not space. so employer = content of job's employerId branch
        //else is unknow employer

        if(b != null && b.category != null){
            String f = b.category.trim().toLowerCase();
            if(! f.isEmpty()){
                category_name =f;
            }else{
                category_name = "UNKNOW CATEGORY!";
            }
        }else{
            category_name = "UNKNOW CATEGORY!";
        }
        // same for employer
        detail.setText("Employer: "+ employer + "           Category: " + category_name);

        holder.itemView.setOnClickListener(new View.OnClickListener(){
            //click the item in recyclerview
            @Override
            public void onClick(View v){
                Context context = holder.itemView.getContext();
                //it like a key
                Intent intent = new Intent(context, JobDetail.class);
                //it can be go to next page

                intent.putExtra("title", b.getTitle());
                intent.putExtra("category", b.getCategory());
                intent.putExtra("employerId", b.getEmployerId());
                intent.putExtra("location", b.getLocation());
                intent.putExtra("payRate", b.getLocation());
                intent.putExtra("description", b.getDescription());
                intent.putExtra("timestamp", b.getTimestamp());
                // it get some information in firebase

                context.startActivity(intent);
                //go to next page
            }
        });

    }




    @Override
    public int getItemCount() {
        return data.size();
    }
    //how many jobs.

    void update(List<Job>items){
        //update data
        data.clear();
        // clear data, easy to load and in case of mistake like repeated data
        if (items != null) {
            data.addAll(items);
            //add data
            notifyDataSetChanged();
            //reflash
        }
    }

}