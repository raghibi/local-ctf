package com.localctf.model;

import java.sql.Timestamp;

public class User {
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private Role role;
    private boolean isActive;
    private Integer teamId;
    private Timestamp createdAt;
    private int score; // computed/transient, not a DB column on users table

    public User() {
    }

    public User(int id, String username, String email, String passwordHash, Role role, boolean isActive, Integer teamId,
            Timestamp createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = isActive;
        this.teamId = teamId;
        this.createdAt = createdAt;
    }

    public void setPassword(String rawPassword) {
        // This is usually done by a hashing algorithm in a real app (like BCrypt).
        // For now, setting it directly or keeping the signature required by diagram.
        this.passwordHash = rawPassword;
    }

    public boolean verifyPassword(String rawPassword) {
        // Note: use BCrypt.checkpw in the actual implementation within AuthService
        return this.passwordHash != null && this.passwordHash.equals(rawPassword);
    }

    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getTeamId() {
        return teamId;
    }

    public void setTeamId(Integer teamId) {
        this.teamId = teamId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
