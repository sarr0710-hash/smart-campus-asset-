package com.smartcampus.manager;

import com.smartcampus.model.AuditLog;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages audit logging for all system changes
 */
public class AuditLogManager {
    private List<AuditLog> auditLogs;
    private int logCounter;
    
    /**
     * Constructor
     */
    public AuditLogManager() {
        this.auditLogs = new ArrayList<>();
        this.logCounter = 1;
    }
    
    /**
     * Log an action
     */
    public void logAction(String userId, String action, String entityType, String entityId, String details) {
        String logId = "LOG" + String.format("%06d", logCounter++);
        AuditLog log = new AuditLog(logId, userId, action, entityType, entityId, details);
        auditLogs.add(log);
    }
    
    /**
     * Get all audit logs
     */
    public List<AuditLog> getAllLogs() {
        return new ArrayList<>(auditLogs);
    }
    
    /**
     * Get audit logs by user
     */
    public List<AuditLog> getLogsByUser(String userId) {
        return auditLogs.stream()
                .filter(log -> log.getUserId().equals(userId))
                .collect(Collectors.toList());
    }
    
    /**
     * Get audit logs by action
     */
    public List<AuditLog> getLogsByAction(String action) {
        return auditLogs.stream()
                .filter(log -> log.getAction().equals(action))
                .collect(Collectors.toList());
    }
    
    /**
     * Get audit logs by entity type
     */
    public List<AuditLog> getLogsByEntityType(String entityType) {
        return auditLogs.stream()
                .filter(log -> log.getEntityType().equals(entityType))
                .collect(Collectors.toList());
    }
    
    /**
     * Get audit logs for a specific asset
     */
    public List<AuditLog> getLogsByAsset(String assetId) {
        return auditLogs.stream()
                .filter(log -> log.getEntityType().equals("ASSET") && log.getEntityId().equals(assetId))
                .collect(Collectors.toList());
    }
    
    /**
     * Get recent audit logs (last N entries)
     */
    public List<AuditLog> getRecentLogs(int count) {
        int size = auditLogs.size();
        int start = Math.max(0, size - count);
        return auditLogs.subList(start, size);
    }
}

