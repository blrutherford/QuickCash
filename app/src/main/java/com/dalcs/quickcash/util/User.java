package com.dalcs.quickcash.util;

/**
 * This class represents an object in the "users" database and stores a user's email and role
 */
public class User {

    public String email;
    public String role;

    public User() {
    }

    public User(String email, String role){
        this.email = email;
        this.role = role;
    }

    public String swapRole(){
        return null;
    }
}
