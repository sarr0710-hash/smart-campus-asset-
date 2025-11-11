package com.smartcampus.model;

/**
 * Represents a user in the system
 */
public class User {
    private String userId;
    private String username;
    private String password;
    private String email;
    private UserRole role;
    private Department department;
    
    /**
     * Constructor for User
     */
    public User(String userId, String username, String password, String email, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.department = null;
    }
    
    // Getters and Setters
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role;
    }
    
    public Department getDepartment() {
        return department;
    }
    
    public void setDepartment(Department department) {
        this.department = department;
    }
    
    /**
     * Check if user is admin
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
    
    /**
     * Verify password
     */
    public boolean verifyPassword(String password) {
        return this.password.equals(password);
    }
    
    @Override
    public String toString() {
        return String.format("User{ID='%s', Username='%s', Role=%s, Email='%s'}",
                userId, username, role, email);
    }
}

