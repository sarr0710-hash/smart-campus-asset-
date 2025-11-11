package com.smartcampus.service;

import com.smartcampus.model.User;
import com.smartcampus.model.UserRole;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles user authentication and authorization
 */
public class AuthenticationService {
    private Map<String, User> authenticatedUsers;
    private User currentUser;
    
    /**
     * Constructor
     */
    public AuthenticationService() {
        this.authenticatedUsers = new HashMap<>();
        this.currentUser = null;
    }
    
    /**
     * Login a user
     */
    public boolean login(String username, String password, User user) {
        if (user != null && user.getUsername().equals(username) && user.verifyPassword(password)) {
            this.currentUser = user;
            authenticatedUsers.put(user.getUserId(), user);
            return true;
        }
        return false;
    }
    
    /**
     * Logout current user
     */
    public void logout() {
        if (currentUser != null) {
            authenticatedUsers.remove(currentUser.getUserId());
        }
        this.currentUser = null;
    }
    
    /**
     * Get current logged-in user
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if user is authenticated
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }
    
    /**
     * Check if current user is admin
     */
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
    
    /**
     * Check if user has permission to perform an action
     * Admin can do everything, standard users have limited permissions
     */
    public boolean hasPermission(String action) {
        if (!isAuthenticated()) {
            return false;
        }
        
        if (isAdmin()) {
            return true; // Admin has all permissions
        }
        
        // Standard user permissions
        switch (action) {
            case "VIEW_ASSETS":
            case "SEARCH_ASSETS":
            case "VIEW_REPORTS":
            case "CREATE_MAINTENANCE_REQUEST":
                return true;
            case "CREATE_ASSET":
            case "UPDATE_ASSET":
            case "DELETE_ASSET":
            case "ASSIGN_ASSET":
            case "MANAGE_USERS":
            case "MANAGE_DEPARTMENTS":
                return false; // Only admin can do these
            default:
                return false;
        }
    }
    
    /**
     * Require authentication - throws exception if not authenticated
     */
    public void requireAuthentication() throws SecurityException {
        if (!isAuthenticated()) {
            throw new SecurityException("User must be authenticated to perform this action");
        }
    }
    
    /**
     * Require admin role - throws exception if not admin
     */
    public void requireAdmin() throws SecurityException {
        requireAuthentication();
        if (!isAdmin()) {
            throw new SecurityException("Admin privileges required for this action");
        }
    }
}

