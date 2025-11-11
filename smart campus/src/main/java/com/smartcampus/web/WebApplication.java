package com.smartcampus.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import com.smartcampus.manager.AssetManager;
import com.smartcampus.manager.AuditLogManager;
import com.smartcampus.service.AuthenticationService;
import com.smartcampus.model.*;
import java.time.LocalDate;

@SpringBootApplication
@ComponentScan(basePackages = "com.smartcampus")
public class WebApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(WebApplication.class, args);
    }
    
    @Bean
    public AuditLogManager auditLogManager() {
        return new AuditLogManager();
    }
    
    @Bean
    public AssetManager assetManager(AuditLogManager auditLogManager) {
        AssetManager manager = new AssetManager(auditLogManager);
        initializeDemoData(manager);
        return manager;
    }
    
    @Bean
    public AuthenticationService authenticationService() {
        return new AuthenticationService();
    }
    
    private void initializeDemoData(AssetManager assetManager) {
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
}

