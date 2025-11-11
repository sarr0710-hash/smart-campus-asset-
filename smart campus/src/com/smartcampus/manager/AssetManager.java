package com.smartcampus.manager;

import com.smartcampus.model.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages all asset-related operations
 */
public class AssetManager {
    private Map<String, Asset> assets;
    private Map<String, Department> departments;
    private Map<String, User> users;
    private List<MaintenanceRequest> maintenanceRequests;
    private AuditLogManager auditLogManager;
    
    /**
     * Constructor
     */
    public AssetManager(AuditLogManager auditLogManager) {
        this.assets = new HashMap<>();
        this.departments = new HashMap<>();
        this.users = new HashMap<>();
        this.maintenanceRequests = new ArrayList<>();
        this.auditLogManager = auditLogManager;
    }
    
    // ========== Asset Management ==========
    
    /**
     * Add a new asset
     */
    public boolean addAsset(Asset asset, String userId) {
        if (assets.containsKey(asset.getAssetId())) {
            return false; // Asset ID already exists
        }
        assets.put(asset.getAssetId(), asset);
        auditLogManager.logAction(userId, "CREATE", "ASSET", asset.getAssetId(), 
                "Asset created: " + asset.getName());
        return true;
    }
    
    /**
     * Update an existing asset
     */
    public boolean updateAsset(String assetId, Asset updatedAsset, String userId) {
        if (!assets.containsKey(assetId)) {
            return false; // Asset not found
        }
        Asset oldAsset = assets.get(assetId);
        assets.put(assetId, updatedAsset);
        auditLogManager.logAction(userId, "UPDATE", "ASSET", assetId, 
                "Asset updated: " + updatedAsset.getName());
        return true;
    }
    
    /**
     * Delete an asset
     */
    public boolean deleteAsset(String assetId, String userId) {
        Asset asset = assets.remove(assetId);
        if (asset != null) {
            auditLogManager.logAction(userId, "DELETE", "ASSET", assetId, 
                    "Asset deleted: " + asset.getName());
            return true;
        }
        return false;
    }
    
    /**
     * Get asset by ID
     */
    public Asset getAsset(String assetId) {
        return assets.get(assetId);
    }
    
    /**
     * Get all assets
     */
    public List<Asset> getAllAssets() {
        return new ArrayList<>(assets.values());
    }
    
    // ========== Asset Assignment ==========
    
    /**
     * Assign asset to a user
     */
    public boolean assignAssetToUser(String assetId, String userId, String currentUserId) {
        Asset asset = assets.get(assetId);
        User user = users.get(userId);
        
        if (asset == null || user == null) {
            return false;
        }
        
        if (asset.getStatus() != AssetStatus.AVAILABLE) {
            return false; // Asset not available
        }
        
        asset.setAssignedUser(user);
        asset.setAssignedDepartment(null);
        asset.setStatus(AssetStatus.CHECKED_OUT);
        
        auditLogManager.logAction(currentUserId, "ASSIGN", "ASSET", assetId, 
                "Asset assigned to user: " + user.getUsername());
        return true;
    }
    
    /**
     * Assign asset to a department
     */
    public boolean assignAssetToDepartment(String assetId, String departmentId, String currentUserId) {
        Asset asset = assets.get(assetId);
        Department department = departments.get(departmentId);
        
        if (asset == null || department == null) {
            return false;
        }
        
        asset.setAssignedDepartment(department);
        asset.setAssignedUser(null);
        asset.setStatus(AssetStatus.AVAILABLE);
        
        auditLogManager.logAction(currentUserId, "ASSIGN", "ASSET", assetId, 
                "Asset assigned to department: " + department.getName());
        return true;
    }
    
    /**
     * Return asset (make it available again)
     */
    public boolean returnAsset(String assetId, String currentUserId) {
        Asset asset = assets.get(assetId);
        if (asset == null) {
            return false;
        }
        
        asset.setAssignedUser(null);
        asset.setStatus(AssetStatus.AVAILABLE);
        
        auditLogManager.logAction(currentUserId, "RETURN", "ASSET", assetId, 
                "Asset returned and made available");
        return true;
    }
    
    // ========== Search Functionality ==========
    
    /**
     * Search assets by name
     */
    public List<Asset> searchByName(String name) {
        return assets.values().stream()
                .filter(asset -> asset.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search assets by category
     */
    public List<Asset> searchByCategory(String category) {
        return assets.values().stream()
                .filter(asset -> asset.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }
    
    /**
     * Search assets by location
     */
    public List<Asset> searchByLocation(String location) {
        return assets.values().stream()
                .filter(asset -> asset.getLocation().equalsIgnoreCase(location))
                .collect(Collectors.toList());
    }
    
    /**
     * Search assets by status
     */
    public List<Asset> searchByStatus(AssetStatus status) {
        return assets.values().stream()
                .filter(asset -> asset.getStatus() == status)
                .collect(Collectors.toList());
    }
    
    /**
     * Search assets by assigned user
     */
    public List<Asset> searchByUser(String userId) {
        return assets.values().stream()
                .filter(asset -> asset.getAssignedUser() != null && 
                        asset.getAssignedUser().getUserId().equals(userId))
                .collect(Collectors.toList());
    }
    
    /**
     * Search assets by assigned department
     */
    public List<Asset> searchByDepartment(String departmentId) {
        return assets.values().stream()
                .filter(asset -> asset.getAssignedDepartment() != null && 
                        asset.getAssignedDepartment().getDepartmentId().equals(departmentId))
                .collect(Collectors.toList());
    }
    
    // ========== Department Management ==========
    
    /**
     * Add a department
     */
    public boolean addDepartment(Department department, String userId) {
        if (departments.containsKey(department.getDepartmentId())) {
            return false;
        }
        departments.put(department.getDepartmentId(), department);
        auditLogManager.logAction(userId, "CREATE", "DEPARTMENT", department.getDepartmentId(), 
                "Department created: " + department.getName());
        return true;
    }
    
    /**
     * Get department by ID
     */
    public Department getDepartment(String departmentId) {
        return departments.get(departmentId);
    }
    
    /**
     * Get all departments
     */
    public List<Department> getAllDepartments() {
        return new ArrayList<>(departments.values());
    }
    
    // ========== User Management ==========
    
    /**
     * Add a user
     */
    public boolean addUser(User user, String currentUserId) {
        if (users.containsKey(user.getUserId())) {
            return false;
        }
        users.put(user.getUserId(), user);
        auditLogManager.logAction(currentUserId, "CREATE", "USER", user.getUserId(), 
                "User created: " + user.getUsername());
        return true;
    }
    
    /**
     * Get user by ID
     */
    public User getUser(String userId) {
        return users.get(userId);
    }
    
    /**
     * Get all users
     */
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
    
    // ========== Maintenance Request Management ==========
    
    /**
     * Create a maintenance request
     */
    public boolean createMaintenanceRequest(MaintenanceRequest request, String userId) {
        Asset asset = request.getAsset();
        if (asset == null || !assets.containsKey(asset.getAssetId())) {
            return false;
        }
        
        maintenanceRequests.add(request);
        asset.setStatus(AssetStatus.UNDER_MAINTENANCE);
        
        auditLogManager.logAction(userId, "CREATE", "MAINTENANCE", request.getRequestId(), 
                "Maintenance request created for asset: " + asset.getName());
        return true;
    }
    
    /**
     * Schedule maintenance
     */
    public boolean scheduleMaintenance(String requestId, LocalDate scheduledDate, String technician, String userId) {
        MaintenanceRequest request = getMaintenanceRequest(requestId);
        if (request == null) {
            return false;
        }
        
        request.setScheduledDate(scheduledDate);
        request.setAssignedTechnician(technician);
        request.setStatus("SCHEDULED");
        
        auditLogManager.logAction(userId, "UPDATE", "MAINTENANCE", requestId, 
                "Maintenance scheduled for: " + scheduledDate);
        return true;
    }
    
    /**
     * Complete maintenance
     */
    public boolean completeMaintenance(String requestId, double cost, String userId) {
        MaintenanceRequest request = getMaintenanceRequest(requestId);
        if (request == null) {
            return false;
        }
        
        request.setStatus("COMPLETED");
        request.setCompletedDate(LocalDate.now());
        request.setCost(cost);
        
        Asset asset = request.getAsset();
        if (asset != null) {
            asset.setStatus(AssetStatus.AVAILABLE);
        }
        
        auditLogManager.logAction(userId, "UPDATE", "MAINTENANCE", requestId, 
                "Maintenance completed. Cost: " + cost);
        return true;
    }
    
    /**
     * Get maintenance request by ID
     */
    public MaintenanceRequest getMaintenanceRequest(String requestId) {
        return maintenanceRequests.stream()
                .filter(req -> req.getRequestId().equals(requestId))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get all maintenance requests
     */
    public List<MaintenanceRequest> getAllMaintenanceRequests() {
        return new ArrayList<>(maintenanceRequests);
    }
    
    /**
     * Get maintenance requests by asset
     */
    public List<MaintenanceRequest> getMaintenanceRequestsByAsset(String assetId) {
        return maintenanceRequests.stream()
                .filter(req -> req.getAsset().getAssetId().equals(assetId))
                .collect(Collectors.toList());
    }
    
    // ========== Warranty Tracking ==========
    
    /**
     * Get assets with expiring warranty (within 30 days)
     */
    public List<Asset> getAssetsWithExpiringWarranty() {
        return assets.values().stream()
                .filter(Asset::isWarrantyExpiringSoon)
                .collect(Collectors.toList());
    }
    
    /**
     * Get assets with expired warranty
     */
    public List<Asset> getAssetsWithExpiredWarranty() {
        return assets.values().stream()
                .filter(Asset::isWarrantyExpired)
                .collect(Collectors.toList());
    }
    
    // ========== Reporting ==========
    
    /**
     * Generate report by category
     */
    public Map<String, List<Asset>> generateReportByCategory() {
        return assets.values().stream()
                .collect(Collectors.groupingBy(Asset::getCategory));
    }
    
    /**
     * Generate report by location
     */
    public Map<String, List<Asset>> generateReportByLocation() {
        return assets.values().stream()
                .collect(Collectors.groupingBy(Asset::getLocation));
    }
    
    /**
     * Generate report by status
     */
    public Map<AssetStatus, List<Asset>> generateReportByStatus() {
        return assets.values().stream()
                .collect(Collectors.groupingBy(Asset::getStatus));
    }
    
    /**
     * Generate report by department
     */
    public Map<String, List<Asset>> generateReportByDepartment() {
        return assets.values().stream()
                .filter(asset -> asset.getAssignedDepartment() != null)
                .collect(Collectors.groupingBy(
                        asset -> asset.getAssignedDepartment().getName()));
    }
    
    /**
     * Get total asset value
     */
    public double getTotalAssetValue() {
        return assets.values().stream()
                .mapToDouble(Asset::getCost)
                .sum();
    }
    
    /**
     * Get total asset value by category
     */
    public Map<String, Double> getTotalAssetValueByCategory() {
        return assets.values().stream()
                .collect(Collectors.groupingBy(
                        Asset::getCategory,
                        Collectors.summingDouble(Asset::getCost)));
    }
}

