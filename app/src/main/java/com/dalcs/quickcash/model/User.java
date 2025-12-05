package com.dalcs.quickcash.model;

/**
 * This class represents an object in the "users" database and stores a user's name, email and role
 */
public class User {


    public String firstName;
    public String lastName;
    public String email;
    public String role;

    public User(String firstName, String lastName, String email, String role){
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
    }
    public User(){

    }

    public String swapRole(){
        return null;
    }
    public String getFirstName(){
        return firstName;
    }
    public String getLastName(){
        return lastName;
    }
    public String getEmail(){
        return email;
    }
    public String getRole(){
        return role;
    }
}
