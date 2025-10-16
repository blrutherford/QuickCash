package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dalcs.quickcash.R;
import com.google.firebase.auth.FirebaseAuth;

public class EmailValidationActivity extends AppCompatActivity implements View.OnClickListener {

    FirebaseAuth auth = FirebaseAuth.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_email_validation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void setupSubmitBtn(){
        Button submitBtn = findViewById(R.id.regSubmitButton);
        submitBtn.setOnClickListener(this);
    }

    private String getEmail(){
        EditText email = findViewById(R.id.inputEmailText);
        return email.getText().toString().trim();
    }


    private String getRole(String email){
        return null;
    }

    public boolean checkValidEmail(String email){
        return false;
    }

    public String swapRole(String email){
        return null;
    }

    public void onClick(View view){

    }


}