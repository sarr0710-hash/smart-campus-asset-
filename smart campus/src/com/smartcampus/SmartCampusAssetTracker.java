package com.smartcampus;

import com.smartcampus.manager.AssetManager;
import com.smartcampus.manager.AuditLogManager;
import com.smartcampus.model.*;
import com.smartcampus.service.AuthenticationService;
import com.smartcampus.util.ReportGenerator;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main application class for Smart Campus Asset Tracker
 */
public class SmartCampusAssetTracker {
    private AssetManager assetManager;
    private AuthenticationService authService;
    private AuditLogManager auditLogManager;
    private Scanner scanner;
    
    /**
     * Constructor
     */
    public SmartCampusAssetTracker() {
        this.auditLogManager = new AuditLogManager();
        this.assetManager = new AssetManager(auditLogManager);
        this.authService = new AuthenticationService();
        this.scanner = new Scanner(System.in);
        initializeDemoData();
    }
    
    /**
     * Initialize demo data
     */
    private void initializeDemoData() {
        // Create demo departments
        Department itDept = new Department("DEPT001", "IT Department", "Building A, Floor 2", "John Smith");
        Department financeDept = new Department("DEPT002", "Finance Department", "Building B, Floor 1", "Jane Doe");
        Department scienceDept = new Department("DEPT003", "Science Department", "Building C, Floor 3", "Dr. Brown");
        
        assetManager.addDepartment(itDept, "SYSTEM");
        assetManager.addDepartment(financeDept, "SYSTEM");
        assetManager.addDepartment(scienceDept, "SYSTEM");
        
        // Create demo users
        User admin = new User("USER001", "admin", "admin123", "admin@campus.edu", UserRole.ADMIN);
        User standardUser = new User("USER002", "user1", "user123", "user1@campus.edu", UserRole.STANDARD_USER);
        
        assetManager.addUser(admin, "SYSTEM");
        assetManager.addUser(standardUser, "SYSTEM");
        
        // Create demo assets
        Asset computer1 = new Asset("ASSET001", "Dell Laptop", "Computer", 
                LocalDate.of(2023, 1, 15), 36, "Building A, Room 201", 1200.00);
        Asset projector1 = new Asset("ASSET002", "Epson Projector", "Projector", 
                LocalDate.of(2023, 3, 10), 24, "Building B, Room 305", 850.00);
        Asset furniture1 = new Asset("ASSET003", "Office Desk", "Furniture", 
                LocalDate.of(2022, 6, 20), 12, "Building A, Room 201", 350.00);
        Asset labEquipment1 = new Asset("ASSET004", "Microscope", "Lab Equipment", 
                LocalDate.of(2023, 5, 5), 24, "Building C, Lab 101", 2500.00);
        Asset vehicle1 = new Asset("ASSET005", "Campus Van", "Vehicle", 
                LocalDate.of(2022, 1, 10), 48, "Parking Lot A", 35000.00);
        Asset software1 = new Asset("ASSET006", "Microsoft Office License", "Software License", 
                LocalDate.of(2023, 8, 1), 12, "IT Department", 150.00);
        
        assetManager.addAsset(computer1, "SYSTEM");
        assetManager.addAsset(projector1, "SYSTEM");
        assetManager.addAsset(furniture1, "SYSTEM");
        assetManager.addAsset(labEquipment1, "SYSTEM");
        assetManager.addAsset(vehicle1, "SYSTEM");
        assetManager.addAsset(software1, "SYSTEM");
        
        // Assign some assets
        assetManager.assignAssetToDepartment("ASSET001", "DEPT001", "SYSTEM");
        assetManager.assignAssetToDepartment("ASSET004", "DEPT003", "SYSTEM");
        assetManager.assignAssetToUser("ASSET002", "USER002", "SYSTEM");
    }
    
    /**
     * Main method
     */
    public static void main(String[] args) {
        SmartCampusAssetTracker app = new SmartCampusAssetTracker();
        app.run();
    }
    
    /**
     * Main application loop
     */
    public void run() {
        System.out.println("========================================");
        System.out.println("  Smart Campus Asset Tracker");
        System.out.println("========================================\n");
        
        while (true) {
            if (!authService.isAuthenticated()) {
                showLoginMenu();
            } else {
                if (authService.isAdmin()) {
                    showAdminMenu();
                } else {
                    showUserMenu();
                }
            }
        }
    }
    
    /**
     * Show login menu
     */
    private void showLoginMenu() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        // Find user
        User user = assetManager.getAllUsers().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
        
        if (user != null && authService.login(username, password, user)) {
            System.out.println("\nLogin successful! Welcome, " + user.getUsername() + ".");
        } else {
            System.out.println("\nInvalid username or password!");
        }
    }
    
    /**
     * Show admin menu
     */
    private void showAdminMenu() {
        System.out.println("\n=== ADMIN MENU ===");
        System.out.println("1. View All Assets");
        System.out.println("2. Add Asset");
        System.out.println("3. Update Asset");
        System.out.println("4. Delete Asset");
        System.out.println("5. Assign Asset to User/Department");
        System.out.println("6. Search Assets");
        System.out.println("7. Create Maintenance Request");
        System.out.println("8. Manage Maintenance Requests");
        System.out.println("9. View Warranty Alerts");
        System.out.println("10. Generate Reports");
        System.out.println("11. Manage Users");
        System.out.println("12. Manage Departments");
        System.out.println("13. View Audit Logs");
        System.out.println("14. Logout");
        System.out.println("0. Exit");
        System.out.print("\nSelect option: ");
        
        int choice = Integer.parseInt(scanner.nextLine());
        
        switch (choice) {
            case 1: viewAllAssets(); break;
            case 2: addAsset(); break;
            case 3: updateAsset(); break;
            case 4: deleteAsset(); break;
            case 5: assignAsset(); break;
            case 6: searchAssets(); break;
            case 7: createMaintenanceRequest(); break;
            case 8: manageMaintenanceRequests(); break;
            case 9: viewWarrantyAlerts(); break;
            case 10: generateReports(); break;
            case 11: manageUsers(); break;
            case 12: manageDepartments(); break;
            case 13: viewAuditLogs(); break;
            case 14: authService.logout(); System.out.println("Logged out."); break;
            case 0: System.exit(0); break;
            default: System.out.println("Invalid option!"); break;
        }
    }
    
    /**
     * Show standard user menu
     */
    private void showUserMenu() {
        System.out.println("\n=== USER MENU ===");
        System.out.println("1. View All Assets");
        System.out.println("2. Search Assets");
        System.out.println("3. View My Assigned Assets");
        System.out.println("4. Create Maintenance Request");
        System.out.println("5. View Reports");
        System.out.println("6. View Warranty Alerts");
        System.out.println("7. Logout");
        System.out.println("0. Exit");
        System.out.print("\nSelect option: ");
        
        int choice = Integer.parseInt(scanner.nextLine());
        
        switch (choice) {
            case 1: viewAllAssets(); break;
            case 2: searchAssets(); break;
            case 3: viewMyAssignedAssets(); break;
            case 4: createMaintenanceRequest(); break;
            case 5: generateReports(); break;
            case 6: viewWarrantyAlerts(); break;
            case 7: authService.logout(); System.out.println("Logged out."); break;
            case 0: System.exit(0); break;
            default: System.out.println("Invalid option!"); break;
        }
    }
    
    // ========== Asset Operations ==========
    
    private void viewAllAssets() {
        List<Asset> assets = assetManager.getAllAssets();
        System.out.println("\n" + ReportGenerator.generateTextReport("ALL ASSETS", assets));
    }
    
    private void addAsset() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== ADD ASSET ===");
            System.out.print("Asset ID: ");
            String assetId = scanner.nextLine();
            System.out.print("Name: ");
            String name = scanner.nextLine();
            System.out.print("Category: ");
            String category = scanner.nextLine();
            System.out.print("Purchase Date (YYYY-MM-DD): ");
            LocalDate purchaseDate = LocalDate.parse(scanner.nextLine());
            System.out.print("Warranty Period (months): ");
            int warrantyPeriod = Integer.parseInt(scanner.nextLine());
            System.out.print("Location: ");
            String location = scanner.nextLine();
            System.out.print("Cost: ");
            double cost = Double.parseDouble(scanner.nextLine());
            
            Asset asset = new Asset(assetId, name, category, purchaseDate, warrantyPeriod, location, cost);
            if (assetManager.addAsset(asset, authService.getCurrentUser().getUserId())) {
                System.out.println("Asset added successfully!");
            } else {
                System.out.println("Failed to add asset. Asset ID may already exist.");
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void updateAsset() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== UPDATE ASSET ===");
            System.out.print("Asset ID: ");
            String assetId = scanner.nextLine();
            Asset asset = assetManager.getAsset(assetId);
            if (asset == null) {
                System.out.println("Asset not found!");
                return;
            }
            
            System.out.println("Current asset: " + asset);
            System.out.print("New Name (press Enter to keep current): ");
            String name = scanner.nextLine();
            if (!name.isEmpty()) asset.setName(name);
            
            System.out.print("New Location (press Enter to keep current): ");
            String location = scanner.nextLine();
            if (!location.isEmpty()) asset.setLocation(location);
            
            System.out.print("New Status (AVAILABLE/CHECKED_OUT/UNDER_MAINTENANCE/RETIRED, press Enter to skip): ");
            String statusStr = scanner.nextLine();
            if (!statusStr.isEmpty()) {
                asset.setStatus(AssetStatus.valueOf(statusStr));
            }
            
            if (assetManager.updateAsset(assetId, asset, authService.getCurrentUser().getUserId())) {
                System.out.println("Asset updated successfully!");
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void deleteAsset() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== DELETE ASSET ===");
            System.out.print("Asset ID: ");
            String assetId = scanner.nextLine();
            if (assetManager.deleteAsset(assetId, authService.getCurrentUser().getUserId())) {
                System.out.println("Asset deleted successfully!");
            } else {
                System.out.println("Asset not found!");
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void assignAsset() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== ASSIGN ASSET ===");
            System.out.print("Asset ID: ");
            String assetId = scanner.nextLine();
            System.out.println("Assign to (1) User or (2) Department? ");
            int choice = Integer.parseInt(scanner.nextLine());
            
            if (choice == 1) {
                System.out.print("User ID: ");
                String userId = scanner.nextLine();
                if (assetManager.assignAssetToUser(assetId, userId, authService.getCurrentUser().getUserId())) {
                    System.out.println("Asset assigned to user successfully!");
                } else {
                    System.out.println("Failed to assign asset.");
                }
            } else if (choice == 2) {
                System.out.print("Department ID: ");
                String deptId = scanner.nextLine();
                if (assetManager.assignAssetToDepartment(assetId, deptId, authService.getCurrentUser().getUserId())) {
                    System.out.println("Asset assigned to department successfully!");
                } else {
                    System.out.println("Failed to assign asset.");
                }
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void searchAssets() {
        System.out.println("\n=== SEARCH ASSETS ===");
        System.out.println("Search by: (1) Name (2) Category (3) Location (4) Status");
        int choice = Integer.parseInt(scanner.nextLine());
        List<Asset> results;
        
        switch (choice) {
            case 1:
                System.out.print("Enter name: ");
                results = assetManager.searchByName(scanner.nextLine());
                break;
            case 2:
                System.out.print("Enter category: ");
                results = assetManager.searchByCategory(scanner.nextLine());
                break;
            case 3:
                System.out.print("Enter location: ");
                results = assetManager.searchByLocation(scanner.nextLine());
                break;
            case 4:
                System.out.print("Enter status (AVAILABLE/CHECKED_OUT/UNDER_MAINTENANCE/RETIRED): ");
                results = assetManager.searchByStatus(AssetStatus.valueOf(scanner.nextLine()));
                break;
            default:
                System.out.println("Invalid option!");
                return;
        }
        
        System.out.println("\n" + ReportGenerator.generateTextReport("SEARCH RESULTS", results));
    }
    
    // ========== Maintenance Operations ==========
    
    private void createMaintenanceRequest() {
        System.out.println("\n=== CREATE MAINTENANCE REQUEST ===");
        System.out.print("Asset ID: ");
        String assetId = scanner.nextLine();
        Asset asset = assetManager.getAsset(assetId);
        if (asset == null) {
            System.out.println("Asset not found!");
            return;
        }
        
        System.out.print("Description: ");
        String description = scanner.nextLine();
        String requestId = "MREQ" + System.currentTimeMillis();
        
        MaintenanceRequest request = new MaintenanceRequest(requestId, asset, description);
        if (assetManager.createMaintenanceRequest(request, authService.getCurrentUser().getUserId())) {
            System.out.println("Maintenance request created successfully! Request ID: " + requestId);
        } else {
            System.out.println("Failed to create maintenance request.");
        }
    }
    
    private void manageMaintenanceRequests() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== MANAGE MAINTENANCE REQUESTS ===");
            List<MaintenanceRequest> requests = assetManager.getAllMaintenanceRequests();
            System.out.println(ReportGenerator.generateMaintenanceHistoryReport(requests));
            
            System.out.println("\nOptions: (1) Schedule Maintenance (2) Complete Maintenance");
            int choice = Integer.parseInt(scanner.nextLine());
            
            if (choice == 1) {
                System.out.print("Request ID: ");
                String requestId = scanner.nextLine();
                System.out.print("Scheduled Date (YYYY-MM-DD): ");
                LocalDate scheduledDate = LocalDate.parse(scanner.nextLine());
                System.out.print("Technician Name: ");
                String technician = scanner.nextLine();
                
                if (assetManager.scheduleMaintenance(requestId, scheduledDate, technician, 
                        authService.getCurrentUser().getUserId())) {
                    System.out.println("Maintenance scheduled successfully!");
                } else {
                    System.out.println("Failed to schedule maintenance.");
                }
            } else if (choice == 2) {
                System.out.print("Request ID: ");
                String requestId = scanner.nextLine();
                System.out.print("Maintenance Cost: ");
                double cost = Double.parseDouble(scanner.nextLine());
                
                if (assetManager.completeMaintenance(requestId, cost, authService.getCurrentUser().getUserId())) {
                    System.out.println("Maintenance completed successfully!");
                } else {
                    System.out.println("Failed to complete maintenance.");
                }
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    // ========== Warranty Operations ==========
    
    private void viewWarrantyAlerts() {
        List<Asset> expiring = assetManager.getAssetsWithExpiringWarranty();
        List<Asset> expired = assetManager.getAssetsWithExpiredWarranty();
        System.out.println("\n" + ReportGenerator.generateWarrantyAlertReport(expiring, expired));
    }
    
    // ========== Reporting ==========
    
    private void generateReports() {
        System.out.println("\n=== GENERATE REPORTS ===");
        System.out.println("(1) By Category (2) By Location (3) By Status (4) By Department");
        int choice = Integer.parseInt(scanner.nextLine());
        
        switch (choice) {
            case 1:
                Map<String, List<Asset>> categoryMap = assetManager.generateReportByCategory();
                System.out.println("\n" + ReportGenerator.generateCategoryReport(categoryMap));
                break;
            case 2:
                Map<String, List<Asset>> locationMap = assetManager.generateReportByLocation();
                System.out.println("\n" + ReportGenerator.generateLocationReport(locationMap));
                break;
            case 3:
                Map<AssetStatus, List<Asset>> statusMap = assetManager.generateReportByStatus();
                System.out.println("\n" + ReportGenerator.generateStatusReport(statusMap));
                break;
            case 4:
                Map<String, List<Asset>> deptMap = assetManager.generateReportByDepartment();
                System.out.println("\n" + ReportGenerator.generateCategoryReport(deptMap));
                break;
            default:
                System.out.println("Invalid option!");
        }
    }
    
    // ========== User Management ==========
    
    private void manageUsers() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== MANAGE USERS ===");
            List<User> users = assetManager.getAllUsers();
            System.out.println("\nAll Users:");
            for (User user : users) {
                System.out.println(user);
            }
            
            System.out.println("\n(1) Add User");
            int choice = Integer.parseInt(scanner.nextLine());
            
            if (choice == 1) {
                System.out.print("User ID: ");
                String userId = scanner.nextLine();
                System.out.print("Username: ");
                String username = scanner.nextLine();
                System.out.print("Password: ");
                String password = scanner.nextLine();
                System.out.print("Email: ");
                String email = scanner.nextLine();
                System.out.print("Role (ADMIN/STANDARD_USER): ");
                UserRole role = UserRole.valueOf(scanner.nextLine());
                
                User newUser = new User(userId, username, password, email, role);
                if (assetManager.addUser(newUser, authService.getCurrentUser().getUserId())) {
                    System.out.println("User added successfully!");
                } else {
                    System.out.println("Failed to add user. User ID may already exist.");
                }
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    // ========== Department Management ==========
    
    private void manageDepartments() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== MANAGE DEPARTMENTS ===");
            List<Department> departments = assetManager.getAllDepartments();
            System.out.println("\nAll Departments:");
            for (Department dept : departments) {
                System.out.println(dept);
            }
            
            System.out.println("\n(1) Add Department");
            int choice = Integer.parseInt(scanner.nextLine());
            
            if (choice == 1) {
                System.out.print("Department ID: ");
                String deptId = scanner.nextLine();
                System.out.print("Name: ");
                String name = scanner.nextLine();
                System.out.print("Location: ");
                String location = scanner.nextLine();
                System.out.print("Contact Person: ");
                String contactPerson = scanner.nextLine();
                
                Department newDept = new Department(deptId, name, location, contactPerson);
                if (assetManager.addDepartment(newDept, authService.getCurrentUser().getUserId())) {
                    System.out.println("Department added successfully!");
                } else {
                    System.out.println("Failed to add department. Department ID may already exist.");
                }
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    // ========== Audit Log ==========
    
    private void viewAuditLogs() {
        try {
            authService.requireAdmin();
            System.out.println("\n=== AUDIT LOGS ===");
            List<com.smartcampus.model.AuditLog> logs = auditLogManager.getRecentLogs(20);
            System.out.println("\nRecent Audit Logs (Last 20):");
            System.out.println("-".repeat(100));
            for (com.smartcampus.model.AuditLog log : logs) {
                System.out.println(log);
            }
        } catch (SecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    // ========== User-specific operations ==========
    
    private void viewMyAssignedAssets() {
        User currentUser = authService.getCurrentUser();
        List<Asset> myAssets = assetManager.searchByUser(currentUser.getUserId());
        System.out.println("\n" + ReportGenerator.generateTextReport("MY ASSIGNED ASSETS", myAssets));
    }
}

