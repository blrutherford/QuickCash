package com.dalcs.quickcash.util;
import android.content.Context;

import com.google.auth.oauth2.GoogleCredentials;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.concurrent.Executors;

public class AccessTokenProvider {
    private final Context context;
    private static final String CREDENTIALS_FILE_PATH = "quickcash-f0692-6c4ec3cc256c.json";

    /**
     * Constructir
     * @param context current app context
     */
    public AccessTokenProvider(Context context) {
        this.context = context;
    }

    /**
     * Interface for Tokens
     */
    public interface TokenCallback {
        void onToken(String token);
    }

    /**
     * get access token for FCM notifications
     * @param callback interface object
     */
    public void getAccessToken(TokenCallback callback){
        Executors.newSingleThreadExecutor().execute(()-> {
            try {
                InputStream stream = context.getAssets().open(CREDENTIALS_FILE_PATH);
                GoogleCredentials creds = GoogleCredentials.fromStream(stream)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));
                creds.refreshIfExpired();
                callback.onToken(creds.getAccessToken().getTokenValue());
            } catch (Exception e){
                e.printStackTrace();
            }
        });

    }
}
