package com.smartcampus.model;

import java.time.LocalDateTime;

/**
 * Represents an audit log entry for tracking changes
 */
public class AuditLog {
    private String logId;
    private LocalDateTime timestamp;
    private String userId;
    private String action; // CREATE, UPDATE, DELETE, ASSIGN, CHECKOUT, MAINTENANCE
    private String entityType; // ASSET, USER, DEPARTMENT, MAINTENANCE
    private String entityId;
    private String details;
    
    /**
     * Constructor for AuditLog
     */
    public AuditLog(String logId, String userId, String action, String entityType, String entityId, String details) {
        this.logId = logId;
        this.timestamp = LocalDateTime.now();
        this.userId = userId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
    }
    
    // Getters and Setters
    public String getLogId() {
        return logId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getAction() {
        return action;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public String getDetails() {
        return details;
    }
    
    @Override
    public String toString() {
        return String.format("AuditLog{Timestamp=%s, User='%s', Action='%s', Entity='%s', ID='%s'}",
                timestamp, userId, action, entityType, entityId);
    }
}

