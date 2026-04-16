package com.example.pointtwo;

import com.example.pointtwo.Models.User;

public class SessionManager {

    private static SessionManager instance;

    private User currentUser;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }

        return instance;
    }

    public void loginUser(User user) {
        this.currentUser = user;
    }

    public void logOutUser() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
