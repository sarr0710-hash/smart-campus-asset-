package com.smartcampus.model;

/**
 * Represents a department in the campus
 */
public class Department {
    private String departmentId;
    private String name;
    private String location;
    private String contactPerson;
    
    /**
     * Constructor for Department
     */
    public Department(String departmentId, String name, String location, String contactPerson) {
        this.departmentId = departmentId;
        this.name = name;
        this.location = location;
        this.contactPerson = contactPerson;
    }
    
    // Getters and Setters
    public String getDepartmentId() {
        return departmentId;
    }
    
    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getContactPerson() {
        return contactPerson;
    }
    
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }
    
    @Override
    public String toString() {
        return String.format("Department{ID='%s', Name='%s', Location='%s'}",
                departmentId, name, location);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Department that = (Department) obj;
        return departmentId != null ? departmentId.equals(that.departmentId) : that.departmentId == null;
    }
    
    @Override
    public int hashCode() {
        return departmentId != null ? departmentId.hashCode() : 0;
    }
}

