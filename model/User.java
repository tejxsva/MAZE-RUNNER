package com.mazerunner.model;

/**
 * Plain data class representing a logged-in user.
 * Encapsulates id, username, and the current saved level.
 */
public class User {

    private final int id;
    private final String username;
    private int currentLevel;

    public User(int id, String username, int currentLevel) {
        this.id = id;
        this.username = username;
        this.currentLevel = currentLevel;
    }

    public int getId() { return id; }

    public String getUsername() { return username; }

    public int getCurrentLevel() { return currentLevel; }

    public void setCurrentLevel(int level) { this.currentLevel = level; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', level=" + currentLevel + "}";
    }
}