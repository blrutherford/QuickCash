package com.dalcs.quickcash.util;

/**
 * Listener for token generation
 */
public interface AccessTokenListener {
    void onAccessTokenReceived(String token);
    void onAccessTokenError(Exception exception);
}
