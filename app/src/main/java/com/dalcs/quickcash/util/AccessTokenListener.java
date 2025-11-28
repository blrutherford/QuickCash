package com.dalcs.quickcash.util;

/*
Interface for notification access/bearer token listener
 */
public interface AccessTokenListener {
    void onAccessTokenReceived(String token);
    void onAccessTokenError(Exception exception);
}
