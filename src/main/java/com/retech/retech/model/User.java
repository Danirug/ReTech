package com.retech.retech.model;

/**
 * A staff account that can log in to the system.
 */
public class User {

    private final int userId;
    private final String username;
    private final String passwordHash;
    private final String fullName;

    public User(int userId, String username, String passwordHash, String fullName) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }
}
