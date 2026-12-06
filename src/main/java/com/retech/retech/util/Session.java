package com.retech.retech.util;

import com.retech.retech.model.User;

/**
 * Holds the currently logged-in user for the lifetime of the application.
 */
public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }
}
