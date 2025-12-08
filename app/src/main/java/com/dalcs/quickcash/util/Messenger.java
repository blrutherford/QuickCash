package com.dalcs.quickcash.util;

import android.app.Activity;
import android.view.View;

import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

/**
 * Utility class for creating and displaying standardized Android Snackbar messages.
 */
public class Messenger {

    /**
     * Creates and immediately shows a Snackbar
     *
     * @param message content to be displayed
     * @param view to anchor the Snackbar
     * @param duration for display time.
     * @return created Snackbar object, or null on failure.
     */
    public static Snackbar createSnackBar(String message, View view, int duration) {
        try {
            if (message == null || message.trim().isEmpty()) {
                return null;
            }
            if (view == null) {
                return null;
            }

            Snackbar snackbar = Snackbar.make(view, message, duration);
            snackbar.show();
            return snackbar;
        } catch (Exception e) {
            return null;
        }
    }

    public static Snackbar createSnackBar(String message, View view) {
        return createSnackBar(message, view, BaseTransientBottomBar.LENGTH_SHORT);
    }

    public static Snackbar createSnackBar(String message, Activity activity) {
        if (activity == null) {
            return null;
        }

        View view = activity.findViewById(android.R.id.content);
        return createSnackBar(message, view);
    }

    public static Snackbar createErrorSnackBar(String message, View view) {
        if (message == null || message.trim().isEmpty() || view == null) {
            return null;
        }
        return createSnackBar(message, view, BaseTransientBottomBar.LENGTH_LONG);
    }

    public static Snackbar createSuccessSnackBar(String message, View view) {
        if (message == null || message.trim().isEmpty() || view == null) {
            return null;
        }
        return createSnackBar(message, view, BaseTransientBottomBar.LENGTH_SHORT);
    }

    public static Snackbar createSnackBarWithAction(String message, View view,
                                                    String actionText, View.OnClickListener listener) {
        try {
            if (message == null || message.trim().isEmpty()) {
                return null;
            }

            if (view == null) {
                return null;
            }
            Snackbar snackbar = Snackbar.make(view, message, BaseTransientBottomBar.LENGTH_LONG);
            if (actionText != null && listener != null) {
                snackbar.setAction(actionText, listener);
            }
            snackbar.show();
            return snackbar;
        } catch (Exception e) {
            return null;
        }
    }
}