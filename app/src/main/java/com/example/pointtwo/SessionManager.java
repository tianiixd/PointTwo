package com.example.pointtwo;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.pointtwo.Models.User;

public class SessionManager {
    private static final String PREF_NAME = "PointTwoSession";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_ROLE = "user_role";

    private static SessionManager instance;
    private User currentUser;
    private Context context;

    private SessionManager(Context context) {
        this.context = context.getApplicationContext();
        loadUserFromPrefs();
    }

    public static SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void loginUser(User user) {
        this.currentUser = user;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_ROLE, user.getRole())
                .apply();
    }

    public void logOutUser() {
        this.currentUser = null;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    private void loadUserFromPrefs() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String email = prefs.getString(KEY_EMAIL, null);
        String role = prefs.getString(KEY_ROLE, null);

        if (email != null && role != null) {
            // You can fetch full user details from DB if needed
            this.currentUser = new User(null, null, null, email, null, role);
        }
    }
}
