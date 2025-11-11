package com.smartcampus.util;

import com.smartcampus.model.*;
import java.util.List;
import java.util.Map;

/**
 * Utility class for generating formatted reports
 */
public class ReportGenerator {
    
    /**
     * Generate a formatted text report
     */
    public static String generateTextReport(String title, List<Asset> assets) {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append(String.format("%s\n", title)).append("\n");
        report.append("=".repeat(80)).append("\n");
        
        if (assets.isEmpty()) {
            report.append("No assets found.\n");
        } else {
            report.append(String.format("%-15s %-25s %-15s %-15s %-10s %-10s\n",
                    "Asset ID", "Name", "Category", "Location", "Status", "Cost"));
            report.append("-".repeat(80)).append("\n");
            
            for (Asset asset : assets) {
                report.append(String.format("%-15s %-25s %-15s %-15s %-10s $%.2f\n",
                        asset.getAssetId(),
                        asset.getName(),
                        asset.getCategory(),
                        asset.getLocation(),
                        asset.getStatus(),
                        asset.getCost()));
            }
            
            double totalValue = assets.stream().mapToDouble(Asset::getCost).sum();
            report.append("-".repeat(80)).append("\n");
            report.append(String.format("Total Assets: %d | Total Value: $%.2f\n", assets.size(), totalValue));
        }
        
        report.append("=".repeat(80)).append("\n");
        return report.toString();
    }
    
    /**
     * Generate report by category
     */
    public static String generateCategoryReport(Map<String, List<Asset>> categoryMap) {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("ASSET REPORT BY CATEGORY\n");
        report.append("=".repeat(80)).append("\n\n");
        
        for (Map.Entry<String, List<Asset>> entry : categoryMap.entrySet()) {
            String category = entry.getKey();
            List<Asset> assets = entry.getValue();
            double totalValue = assets.stream().mapToDouble(Asset::getCost).sum();
            
            report.append(String.format("Category: %s\n", category));
            report.append(String.format("  Count: %d | Total Value: $%.2f\n", assets.size(), totalValue));
            report.append("\n");
        }
        
        report.append("=".repeat(80)).append("\n");
        return report.toString();
    }
    
    /**
     * Generate report by location
     */
    public static String generateLocationReport(Map<String, List<Asset>> locationMap) {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("ASSET REPORT BY LOCATION\n");
        report.append("=".repeat(80)).append("\n\n");
        
        for (Map.Entry<String, List<Asset>> entry : locationMap.entrySet()) {
            String location = entry.getKey();
            List<Asset> assets = entry.getValue();
            double totalValue = assets.stream().mapToDouble(Asset::getCost).sum();
            
            report.append(String.format("Location: %s\n", location));
            report.append(String.format("  Count: %d | Total Value: $%.2f\n", assets.size(), totalValue));
            report.append("\n");
        }
        
        report.append("=".repeat(80)).append("\n");
        return report.toString();
    }
    
    /**
     * Generate report by status
     */
    public static String generateStatusReport(Map<AssetStatus, List<Asset>> statusMap) {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("ASSET REPORT BY STATUS\n");
        report.append("=".repeat(80)).append("\n\n");
        
        for (Map.Entry<AssetStatus, List<Asset>> entry : statusMap.entrySet()) {
            AssetStatus status = entry.getKey();
            List<Asset> assets = entry.getValue();
            double totalValue = assets.stream().mapToDouble(Asset::getCost).sum();
            
            report.append(String.format("Status: %s\n", status));
            report.append(String.format("  Count: %d | Total Value: $%.2f\n", assets.size(), totalValue));
            report.append("\n");
        }
        
        report.append("=".repeat(80)).append("\n");
        return report.toString();
    }
    
    /**
     * Generate warranty alert report
     */
    public static String generateWarrantyAlertReport(List<Asset> expiringAssets, List<Asset> expiredAssets) {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("WARRANTY ALERT REPORT\n");
        report.append("=".repeat(80)).append("\n\n");
        
        report.append("EXPIRING SOON (within 30 days):\n");
        report.append("-".repeat(80)).append("\n");
        if (expiringAssets.isEmpty()) {
            report.append("No assets with expiring warranty.\n");
        } else {
            for (Asset asset : expiringAssets) {
                long daysLeft = asset.getDaysUntilWarrantyExpiration();
                report.append(String.format("%s - %s | Expires in %d days | Location: %s\n",
                        asset.getAssetId(), asset.getName(), daysLeft, asset.getLocation()));
            }
        }
        
        report.append("\nEXPIRED:\n");
        report.append("-".repeat(80)).append("\n");
        if (expiredAssets.isEmpty()) {
            report.append("No assets with expired warranty.\n");
        } else {
            for (Asset asset : expiredAssets) {
                long daysExpired = Math.abs(asset.getDaysUntilWarrantyExpiration());
                report.append(String.format("%s - %s | Expired %d days ago | Location: %s\n",
                        asset.getAssetId(), asset.getName(), daysExpired, asset.getLocation()));
            }
        }
        
        report.append("=".repeat(80)).append("\n");
        return report.toString();
    }
    
    /**
     * Generate maintenance history report
     */
    public static String generateMaintenanceHistoryReport(List<com.smartcampus.model.MaintenanceRequest> requests) {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("MAINTENANCE HISTORY REPORT\n");
        report.append("=".repeat(80)).append("\n\n");
        
        if (requests.isEmpty()) {
            report.append("No maintenance requests found.\n");
        } else {
            report.append(String.format("%-15s %-20s %-15s %-12s %-10s\n",
                    "Request ID", "Asset", "Status", "Requested", "Cost"));
            report.append("-".repeat(80)).append("\n");
            
            for (com.smartcampus.model.MaintenanceRequest request : requests) {
                report.append(String.format("%-15s %-20s %-15s %-12s $%.2f\n",
                        request.getRequestId(),
                        request.getAsset().getName(),
                        request.getStatus(),
                        request.getRequestedDate(),
                        request.getCost()));
            }
            
            double totalCost = requests.stream().mapToDouble(com.smartcampus.model.MaintenanceRequest::getCost).sum();
            report.append("-".repeat(80)).append("\n");
            report.append(String.format("Total Requests: %d | Total Maintenance Cost: $%.2f\n",
                    requests.size(), totalCost));
        }
        
        report.append("=".repeat(80)).append("\n");
        return report.toString();
    }
}

