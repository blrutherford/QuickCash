package com.dalcs.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
/*
Class to validate email for role switching

Used for a user switching from employee view to employer or vice versa
 */
public class EmailValidationActivity extends AppCompatActivity implements View.OnClickListener {
    //initialize variables
    UserCRUD crud = null;

    /*
    Set up validation page and UI components
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_email_validation);
        this.setupSubmitBtn();
        this.setUpEmailField();
        this.crud = new UserCRUD();
        setUpSwitchMessage();
    }

    /*
    Set up the submit button for email field
     */
    public void setupSubmitBtn(){
        Button submitBtn = findViewById(R.id.emailValidationButton);
        submitBtn.setOnClickListener(this);
    }

    /*
    Set up the email field box for user input
     */
    public void setUpEmailField(){
        EditText emailField = findViewById(R.id.inputEmailText);
        emailField.setOnClickListener(this);
    }

    /*
    Set up message for user switching roles
    Displays a different message depending on what role a user is switching from
     */
    public void setUpSwitchMessage(){
        TextView message = findViewById(R.id.roleMessage);
        crud.getRole(new UserCRUD.RoleCallback() { //get the users current role from Firebase
            @Override
            public void onRoleReceived(String role) {
                //display correct message corresponding to role
                if(role.equals(getString(R.string.employee))){
                    message.setText("You are now switching from Employee to Employer. Input your email to proceed");
                }
                else if (role.equals(getString(R.string.employer))){
                    message.setText("You are now switching from Employer to Employee. Input your email to proceed");
                }
            }
            @Override
            public void onError(Exception e) {
                //this should not happen, users must be assigned a role that is either "employer" or "employee"
            }
        });
    }

    /*
    Getter for user input in email field
     */
    private String getEmail(){
        EditText email = findViewById(R.id.inputEmailText);
        return email.getText().toString().trim();
    }

    /*
    Setter for status message
     */
    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(message.trim());
    }

    /*
    Sends the user to the corresponding dashboard and update users role in Firebase
     */
    protected void manageUserAccess(){
        crud.getRole(new UserCRUD.RoleCallback() {
            @Override
            public void onRoleReceived(String role) {
                //update role in firebase
                if(role.equals(getString(R.string.employee))){
                    role = getString(R.string.employer);
                    crud.updateRole(getEmail(), role);
                }
                else if(role.equals(getString(R.string.employer))){
                    role = getString(R.string.employee);
                    crud.updateRole(getEmail(), role);
                }
                //switch to the corresponding activity
                if (getString(R.string.employee).equals(role)){
                    showEmployeeView();
                }
                else if(getString(R.string.employer).equals(role)){
                    showEmployerView();
                }
            }

            @Override
            public void onError(Exception e) {
                //this should not happen, users must be assigned a role that is either "employer" or "employee"
            }
        });
    }

    /*
    When button is clicked check all fields are as expected
    First checks if user is logged in then calls manageUserAccess
     */
    public void onClick(View view){
        String email = getEmail();
        FirebaseUser currUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currUser != null){
            //check if user is logged in
            String loggedInEmail = currUser.getEmail();
            if (loggedInEmail != null && !loggedInEmail.equals(email)){
                //if email is incorrect, display error
                Toast.makeText(EmailValidationActivity.this, getString(R.string.INVALID_EMAIL), Toast.LENGTH_SHORT).show();
                setStatusMessage(getString(R.string.INVALID_EMAIL));
            } else {
                //if email is correct, move on
                setStatusMessage("");
                manageUserAccess();
            }
        }
    }

    /*
    move the user to employee page
     */
    private void showEmployeeView(){
        Intent intent = new Intent(EmailValidationActivity.this, EmployeeDashboardActivity.class);
        intent.putExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYEE", true);
        startActivity(intent);
    }

    /*
    Move the user to employer page
     */
    private void showEmployerView(){
        Intent intent = new Intent(EmailValidationActivity.this, EmployerDashboardActivity.class);
        intent.putExtra("SHOW_ROLE_SWITCH_TOAST_EMPLOYER", true);
        startActivity(intent);
    }
}