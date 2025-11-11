package com.smartcampus.model;

import java.time.LocalDate;

/**
 * Represents a maintenance request for an asset
 */
public class MaintenanceRequest {
    private String requestId;
    private Asset asset;
    private String description;
    private LocalDate requestedDate;
    private LocalDate scheduledDate;
    private LocalDate completedDate;
    private String status; // PENDING, SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
    private String assignedTechnician;
    private double cost;
    
    /**
     * Constructor for MaintenanceRequest
     */
    public MaintenanceRequest(String requestId, Asset asset, String description) {
        this.requestId = requestId;
        this.asset = asset;
        this.description = description;
        this.requestedDate = LocalDate.now();
        this.status = "PENDING";
        this.cost = 0.0;
    }
    
    // Getters and Setters
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public Asset getAsset() {
        return asset;
    }
    
    public void setAsset(Asset asset) {
        this.asset = asset;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDate getRequestedDate() {
        return requestedDate;
    }
    
    public void setRequestedDate(LocalDate requestedDate) {
        this.requestedDate = requestedDate;
    }
    
    public LocalDate getScheduledDate() {
        return scheduledDate;
    }
    
    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }
    
    public LocalDate getCompletedDate() {
        return completedDate;
    }
    
    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getAssignedTechnician() {
        return assignedTechnician;
    }
    
    public void setAssignedTechnician(String assignedTechnician) {
        this.assignedTechnician = assignedTechnician;
    }
    
    public double getCost() {
        return cost;
    }
    
    public void setCost(double cost) {
        this.cost = cost;
    }
    
    /**
     * Check if maintenance is completed
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }
    
    /**
     * Check if maintenance is pending
     */
    public boolean isPending() {
        return "PENDING".equals(status);
    }
    
    @Override
    public String toString() {
        return String.format("MaintenanceRequest{ID='%s', Asset='%s', Status='%s', RequestedDate=%s}",
                requestId, asset.getName(), status, requestedDate);
    }
}

