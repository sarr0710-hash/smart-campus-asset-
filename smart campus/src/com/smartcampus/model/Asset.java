package com.smartcampus.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a campus asset with all its attributes
 */
public class Asset {
    private String assetId;
    private String name;
    private String category;
    private LocalDate purchaseDate;
    private int warrantyPeriodMonths;
    private String location;
    private AssetStatus status;
    private User assignedUser;
    private Department assignedDepartment;
    private double cost;
    
    /**
     * Constructor for Asset
     */
    public Asset(String assetId, String name, String category, LocalDate purchaseDate,
                 int warrantyPeriodMonths, String location, double cost) {
        this.assetId = assetId;
        this.name = name;
        this.category = category;
        this.purchaseDate = purchaseDate;
        this.warrantyPeriodMonths = warrantyPeriodMonths;
        this.location = location;
        this.status = AssetStatus.AVAILABLE;
        this.cost = cost;
        this.assignedUser = null;
        this.assignedDepartment = null;
    }
    
    // Getters and Setters
    public String getAssetId() {
        return assetId;
    }
    
    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }
    
    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
    
    public int getWarrantyPeriodMonths() {
        return warrantyPeriodMonths;
    }
    
    public void setWarrantyPeriodMonths(int warrantyPeriodMonths) {
        this.warrantyPeriodMonths = warrantyPeriodMonths;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public AssetStatus getStatus() {
        return status;
    }
    
    public void setStatus(AssetStatus status) {
        this.status = status;
    }
    
    public User getAssignedUser() {
        return assignedUser;
    }
    
    public void setAssignedUser(User assignedUser) {
        this.assignedUser = assignedUser;
    }
    
    public Department getAssignedDepartment() {
        return assignedDepartment;
    }
    
    public void setAssignedDepartment(Department assignedDepartment) {
        this.assignedDepartment = assignedDepartment;
    }
    
    public double getCost() {
        return cost;
    }
    
    public void setCost(double cost) {
        this.cost = cost;
    }
    
    /**
     * Calculate warranty expiration date
     */
    public LocalDate getWarrantyExpirationDate() {
        return purchaseDate.plusMonths(warrantyPeriodMonths);
    }
    
    /**
     * Check if warranty is expired
     */
    public boolean isWarrantyExpired() {
        return LocalDate.now().isAfter(getWarrantyExpirationDate());
    }
    
    /**
     * Check if warranty is expiring soon (within 30 days)
     */
    public boolean isWarrantyExpiringSoon() {
        LocalDate expirationDate = getWarrantyExpirationDate();
        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        return daysUntilExpiration >= 0 && daysUntilExpiration <= 30;
    }
    
    /**
     * Get days until warranty expiration (negative if expired)
     */
    public long getDaysUntilWarrantyExpiration() {
        return ChronoUnit.DAYS.between(LocalDate.now(), getWarrantyExpirationDate());
    }
    
    @Override
    public String toString() {
        return String.format("Asset{ID='%s', Name='%s', Category='%s', Status=%s, Location='%s', Cost=%.2f}",
                assetId, name, category, status, location, cost);
    }
}

