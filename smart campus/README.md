# Smart Campus Asset Tracker

A comprehensive Java application for managing campus assets using Object-Oriented Programming principles.

## Features

- **Asset Management**: Add, update, delete, and track campus assets
- **Asset Assignment**: Assign assets to users or departments
- **Maintenance Management**: Create and manage maintenance requests
- **Warranty Tracking**: Monitor warranty expiration dates with alerts
- **Reporting**: Generate reports by category, location, status, or department
- **User Authentication**: Role-based access control (Admin and Standard User)
- **Search Functionality**: Search assets by name, category, location, status, user, or department
- **Audit Logging**: Track all changes and maintenance history

## Project Structure

```
src/
├── com/
│   └── smartcampus/
│       ├── model/          # Data models
│       │   ├── Asset.java
│       │   ├── AssetStatus.java
│       │   ├── User.java
│       │   ├── UserRole.java
│       │   ├── Department.java
│       │   ├── MaintenanceRequest.java
│       │   └── AuditLog.java
│       ├── manager/        # Business logic managers
│       │   ├── AssetManager.java
│       │   └── AuditLogManager.java
│       ├── service/        # Services
│       │   └── AuthenticationService.java
│       ├── util/           # Utilities
│       │   └── ReportGenerator.java
│       └── SmartCampusAssetTracker.java  # Main application
```

## Asset Attributes

Each asset includes:
- Asset ID
- Name
- Category
- Purchase Date
- Warranty Period (in months)
- Location
- Current Status (Available, Checked Out, Under Maintenance, Retired)
- Assigned User or Department
- Cost

## User Roles

### Admin
- Full access to all features
- Create, update, delete assets
- Manage users and departments
- Manage maintenance requests
- View audit logs

### Standard User
- View and search assets
- View assigned assets
- Create maintenance requests
- View reports
- View warranty alerts

## Default Login Credentials
n
**Admin:**
- Username: `admin`
- Password: `admin123`

**Standard User:**
- Username: `user1`
- Password: `user123`

## Compilation and Execution

### Compile the project:
```bash
javac -d bin -sourcepath src src/com/smartcampus/SmartCampusAssetTracker.java
```

### Run the application:
```bash
java -cp bin com.smartcampus.SmartCampusAssetTracker
```

## Usage

1. Start the application
2. Login with your credentials
3. Navigate through the menu options based on your role
4. Use the various features to manage campus assets

## Demo Data

The application includes sample data:
- 3 departments (IT, Finance, Science)
- 2 users (admin and standard user)
- 6 assets (computers, projectors, furniture, lab equipment, vehicles, software licenses)

## Key Classes

- **Asset**: Represents a campus asset with all its attributes
- **AssetManager**: Manages all asset operations (CRUD, search, assignment, reporting)
- **User**: Represents system users with authentication
- **Department**: Represents campus departments
- **MaintenanceRequest**: Tracks maintenance requests and history
- **AuditLog**: Records all system changes for audit purposes
- **AuthenticationService**: Handles user authentication and authorization

## OOP Principles Used

- **Encapsulation**: All classes use private fields with getters/setters
- **Inheritance**: Ready for extension (e.g., specialized asset types)
- **Polymorphism**: Interface-based design for extensibility
- **Abstraction**: Clear separation of concerns across layers

