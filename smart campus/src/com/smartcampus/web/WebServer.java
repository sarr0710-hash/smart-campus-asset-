package com.smartcampus.web;

import com.smartcampus.manager.AssetManager;
import com.smartcampus.manager.AuditLogManager;
import com.smartcampus.model.*;
import com.smartcampus.service.AuthenticationService;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import com.sun.net.httpserver.*;

/**
 * Web server for Smart Campus Asset Tracker
 */
public class WebServer {
    private AssetManager assetManager;
    private AuthenticationService authService;
    private AuditLogManager auditLogManager;
    private HttpServer server;
    private Map<String, User> sessions;
    
    public WebServer(int port) throws IOException {
        this.auditLogManager = new AuditLogManager();
        this.assetManager = new AssetManager(auditLogManager);
        this.authService = new AuthenticationService();
        this.sessions = new HashMap<>();
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        initializeDemoData();
        setupRoutes();
    }
    
    private void initializeDemoData() {
        Department itDept = new Department("DEPT001", "IT Department", "Building A, Floor 2", "John Smith");
        Department financeDept = new Department("DEPT002", "Finance Department", "Building B, Floor 1", "Jane Doe");
        Department scienceDept = new Department("DEPT003", "Science Department", "Building C, Floor 3", "Dr. Brown");
        
        assetManager.addDepartment(itDept, "SYSTEM");
        assetManager.addDepartment(financeDept, "SYSTEM");
        assetManager.addDepartment(scienceDept, "SYSTEM");
        
        User admin = new User("USER001", "admin", "admin123", "admin@campus.edu", UserRole.ADMIN);
        User standardUser = new User("USER002", "user1", "user123", "user1@campus.edu", UserRole.STANDARD_USER);
        
        assetManager.addUser(admin, "SYSTEM");
        assetManager.addUser(standardUser, "SYSTEM");
        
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
        
        assetManager.assignAssetToDepartment("ASSET001", "DEPT001", "SYSTEM");
        assetManager.assignAssetToDepartment("ASSET004", "DEPT003", "SYSTEM");
        assetManager.assignAssetToUser("ASSET002", "USER002", "SYSTEM");
    }
    
    private void setupRoutes() {
        server.createContext("/", this::handleStatic);
        server.createContext("/api/login", this::handleLogin);
        server.createContext("/api/logout", this::handleLogout);
        server.createContext("/api/assets", this::handleAssets);
        server.createContext("/api/assets/search", this::handleSearchAssets);
        server.createContext("/api/maintenance", this::handleMaintenance);
        server.createContext("/api/warranty", this::handleWarranty);
        server.createContext("/api/reports", this::handleReports);
        server.createContext("/api/departments", this::handleDepartments);
        server.createContext("/api/users", this::handleUsers);
        server.createContext("/api/audit", this::handleAudit);
        server.setExecutor(null);
    }
    
    private void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        
        try {
            String filePath = "web" + path;
            File file = new File(filePath);
            
            if (!file.exists() || file.isDirectory()) {
                sendResponse(exchange, 404, "text/plain", "File not found");
                return;
            }
            
            String contentType = getContentType(filePath);
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            sendResponse(exchange, 200, contentType, new String(fileBytes));
        } catch (Exception e) {
            sendResponse(exchange, 500, "text/plain", "Error: " + e.getMessage());
        }
    }
    
    private String getContentType(String filePath) {
        if (filePath.endsWith(".html")) return "text/html";
        if (filePath.endsWith(".css")) return "text/css";
        if (filePath.endsWith(".js")) return "application/javascript";
        if (filePath.endsWith(".json")) return "application/json";
        return "text/plain";
    }
    
    private void handleLogin(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405, "application/json", "{\"error\":\"Method not allowed\"}");
            return;
        }
        
        String body = new String(exchange.getRequestBody().readAllBytes());
        Map<String, String> credentials = parseJson(body);
        
        String username = credentials.get("username");
        String password = credentials.get("password");
        
        User user = assetManager.getAllUsers().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
        
        if (user != null && user.verifyPassword(password)) {
            String sessionId = UUID.randomUUID().toString();
            sessions.put(sessionId, user);
            
            String response = "{\"success\":true,\"sessionId\":\"" + sessionId + 
                    "\",\"user\":" + userToJson(user) + "}";
            
            Headers headers = exchange.getResponseHeaders();
            headers.set("Set-Cookie", "sessionId=" + sessionId + "; Path=/");
            sendResponse(exchange, 200, "application/json", response);
        } else {
            sendResponse(exchange, 401, "application/json", "{\"error\":\"Invalid credentials\"}");
        }
    }
    
    private void handleLogout(HttpExchange exchange) throws IOException {
        String sessionId = getSessionId(exchange);
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
        sendResponse(exchange, 200, "application/json", "{\"success\":true}");
    }
    
    private void handleAssets(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null) {
            sendResponse(exchange, 401, "application/json", "{\"error\":\"Unauthorized\"}");
            return;
        }
        
        String method = exchange.getRequestMethod();
        
        if (method.equals("GET")) {
            List<Asset> assets = assetManager.getAllAssets();
            sendResponse(exchange, 200, "application/json", assetsToJson(assets));
        } else if (method.equals("POST")) {
            if (!user.isAdmin()) {
                sendResponse(exchange, 403, "application/json", "{\"error\":\"Forbidden\"}");
                return;
            }
            
            String body = new String(exchange.getRequestBody().readAllBytes());
            Map<String, Object> assetData = parseJsonObject(body);
            
            Asset asset = createAssetFromMap(assetData);
            boolean success = assetManager.addAsset(asset, user.getUserId());
            
            if (success) {
                sendResponse(exchange, 201, "application/json", assetToJson(asset));
            } else {
                sendResponse(exchange, 400, "application/json", "{\"error\":\"Asset ID already exists\"}");
            }
        } else if (method.equals("DELETE")) {
            if (!user.isAdmin()) {
                sendResponse(exchange, 403, "application/json", "{\"error\":\"Forbidden\"}");
                return;
            }
            
            String query = exchange.getRequestURI().getQuery();
            String assetId = query != null && query.contains("=") ? query.split("=")[1] : null;
            
            boolean success = assetManager.deleteAsset(assetId, user.getUserId());
            if (success) {
                sendResponse(exchange, 200, "application/json", "{\"success\":true}");
            } else {
                sendResponse(exchange, 404, "application/json", "{\"error\":\"Asset not found\"}");
            }
        }
    }
    
    private void handleSearchAssets(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null) {
            sendResponse(exchange, 401, "application/json", "{\"error\":\"Unauthorized\"}");
            return;
        }
        
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = parseQuery(query);
        
        List<Asset> results = new ArrayList<>();
        if (params.containsKey("name")) {
            results = assetManager.searchByName(params.get("name"));
        } else if (params.containsKey("category")) {
            results = assetManager.searchByCategory(params.get("category"));
        } else if (params.containsKey("location")) {
            results = assetManager.searchByLocation(params.get("location"));
        } else if (params.containsKey("status")) {
            results = assetManager.searchByStatus(AssetStatus.valueOf(params.get("status")));
        }
        
        sendResponse(exchange, 200, "application/json", assetsToJson(results));
    }
    
    private void handleMaintenance(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null) {
            sendResponse(exchange, 401, "application/json", "{\"error\":\"Unauthorized\"}");
            return;
        }
        
        String method = exchange.getRequestMethod();
        
        if (method.equals("GET")) {
            List<MaintenanceRequest> requests = assetManager.getAllMaintenanceRequests();
            sendResponse(exchange, 200, "application/json", maintenanceRequestsToJson(requests));
        } else if (method.equals("POST")) {
            String body = new String(exchange.getRequestBody().readAllBytes());
            Map<String, Object> requestData = parseJsonObject(body);
            
            String assetId = (String) requestData.get("assetId");
            String description = (String) requestData.get("description");
            
            Asset asset = assetManager.getAsset(assetId);
            if (asset == null) {
                sendResponse(exchange, 404, "application/json", "{\"error\":\"Asset not found\"}");
                return;
            }
            
            String requestId = "MREQ" + System.currentTimeMillis();
            MaintenanceRequest request = new MaintenanceRequest(requestId, asset, description);
            boolean success = assetManager.createMaintenanceRequest(request, user.getUserId());
            
            if (success) {
                sendResponse(exchange, 201, "application/json", maintenanceRequestToJson(request));
            } else {
                sendResponse(exchange, 400, "application/json", "{\"error\":\"Failed to create request\"}");
            }
        }
    }
    
    private void handleWarranty(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null) {
            sendResponse(exchange, 401, "application/json", "{\"error\":\"Unauthorized\"}");
            return;
        }
        
        List<Asset> expiring = assetManager.getAssetsWithExpiringWarranty();
        List<Asset> expired = assetManager.getAssetsWithExpiredWarranty();
        
        String response = "{\"expiring\":" + assetsToJson(expiring) + 
                ",\"expired\":" + assetsToJson(expired) + "}";
        sendResponse(exchange, 200, "application/json", response);
    }
    
    private void handleReports(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null) {
            sendResponse(exchange, 401, "application/json", "{\"error\":\"Unauthorized\"}");
            return;
        }
        
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = parseQuery(query);
        String type = params.get("type");
        
        String reportJson = "[]";
        
        if ("category".equals(type)) {
            Map<String, List<Asset>> categoryMap = assetManager.generateReportByCategory();
            reportJson = categoryMapToJson(categoryMap);
        } else if ("location".equals(type)) {
            Map<String, List<Asset>> locationMap = assetManager.generateReportByLocation();
            reportJson = categoryMapToJson(locationMap);
        } else if ("status".equals(type)) {
            Map<AssetStatus, List<Asset>> statusMap = assetManager.generateReportByStatus();
            reportJson = statusMapToJson(statusMap);
        } else if ("department".equals(type)) {
            Map<String, List<Asset>> deptMap = assetManager.generateReportByDepartment();
            reportJson = categoryMapToJson(deptMap);
        }
        
        sendResponse(exchange, 200, "application/json", "{\"data\":" + reportJson + "}");
    }
    
    private void handleDepartments(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null) {
            sendResponse(exchange, 401, "application/json", "{\"error\":\"Unauthorized\"}");
            return;
        }
        
        List<Department> departments = assetManager.getAllDepartments();
        sendResponse(exchange, 200, "application/json", departmentsToJson(departments));
    }
    
    private void handleUsers(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null || !user.isAdmin()) {
            sendResponse(exchange, 403, "application/json", "{\"error\":\"Forbidden\"}");
            return;
        }
        
        List<User> users = assetManager.getAllUsers();
        sendResponse(exchange, 200, "application/json", usersToJson(users));
    }
    
    private void handleAudit(HttpExchange exchange) throws IOException {
        User user = getCurrentUser(exchange);
        if (user == null || !user.isAdmin()) {
            sendResponse(exchange, 403, "application/json", "{\"error\":\"Forbidden\"}");
            return;
        }
        
        List<AuditLog> logs = auditLogManager.getRecentLogs(50);
        sendResponse(exchange, 200, "application/json", auditLogsToJson(logs));
    }
    
    // Helper methods
    private User getCurrentUser(HttpExchange exchange) {
        String sessionId = getSessionId(exchange);
        return sessionId != null ? sessions.get(sessionId) : null;
    }
    
    private String getSessionId(HttpExchange exchange) {
        List<String> cookies = exchange.getRequestHeaders().get("Cookie");
        if (cookies != null) {
            for (String cookie : cookies) {
                if (cookie.startsWith("sessionId=")) {
                    return cookie.split("=")[1].split(";")[0];
                }
            }
        }
        return null;
    }
    
    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2) {
                    params.put(pair[0], pair[1]);
                }
            }
        }
        return params;
    }
    
    private Map<String, String> parseJson(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.replaceAll("[{}\"]", "").trim();
        for (String pair : json.split(",")) {
            String[] keyValue = pair.split(":");
            if (keyValue.length == 2) {
                map.put(keyValue[0].trim(), keyValue[1].trim());
            }
        }
        return map;
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJsonObject(String json) {
        Map<String, Object> map = new HashMap<>();
        json = json.trim();
        if (json.startsWith("{")) {
            json = json.substring(1, json.length() - 1);
        }
        String[] pairs = json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":", 2);
            if (keyValue.length == 2) {
                String key = keyValue[0].trim().replaceAll("[\"{}]", "");
                String value = keyValue[1].trim();
                value = value.replaceAll("^\"|\"$", "");
                
                try {
                    if (value.matches("^-?\\d+\\.\\d+$")) {
                        map.put(key, Double.parseDouble(value));
                    } else if (value.matches("^-?\\d+$")) {
                        map.put(key, Integer.parseInt(value));
                    } else {
                        map.put(key, value);
                    }
                } catch (NumberFormatException e) {
                    map.put(key, value);
                }
            }
        }
        return map;
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String contentType, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] responseBytes = response.getBytes("UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(responseBytes);
        os.close();
    }
    
    private Asset createAssetFromMap(Map<String, Object> data) {
        String assetId = (String) data.get("assetId");
        String name = (String) data.get("name");
        String category = (String) data.get("category");
        LocalDate purchaseDate = LocalDate.parse((String) data.get("purchaseDate"));
        int warrantyPeriod = ((Number) data.get("warrantyPeriodMonths")).intValue();
        String location = (String) data.get("location");
        double cost = ((Number) data.get("cost")).doubleValue();
        
        Asset asset = new Asset(assetId, name, category, purchaseDate, warrantyPeriod, location, cost);
        if (data.containsKey("status")) {
            asset.setStatus(AssetStatus.valueOf((String) data.get("status")));
        }
        return asset;
    }
    
    // JSON conversion methods
    private String assetsToJson(List<Asset> assets) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < assets.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(assetToJson(assets.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String assetToJson(Asset asset) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"assetId\":\"").append(escape(asset.getAssetId())).append("\",");
        sb.append("\"name\":\"").append(escape(asset.getName())).append("\",");
        sb.append("\"category\":\"").append(escape(asset.getCategory())).append("\",");
        sb.append("\"purchaseDate\":\"").append(asset.getPurchaseDate()).append("\",");
        sb.append("\"warrantyPeriodMonths\":").append(asset.getWarrantyPeriodMonths()).append(",");
        sb.append("\"warrantyExpirationDate\":\"").append(asset.getWarrantyExpirationDate()).append("\",");
        sb.append("\"location\":\"").append(escape(asset.getLocation())).append("\",");
        sb.append("\"status\":\"").append(asset.getStatus()).append("\",");
        sb.append("\"cost\":").append(asset.getCost());
        if (asset.getAssignedUser() != null) {
            sb.append(",\"assignedUser\":").append(userToJson(asset.getAssignedUser()));
        }
        if (asset.getAssignedDepartment() != null) {
            sb.append(",\"assignedDepartment\":").append(departmentToJson(asset.getAssignedDepartment()));
        }
        sb.append("}");
        return sb.toString();
    }
    
    private String userToJson(User user) {
        return "{\"userId\":\"" + escape(user.getUserId()) + 
                "\",\"username\":\"" + escape(user.getUsername()) + 
                "\",\"email\":\"" + escape(user.getEmail()) + 
                "\",\"role\":\"" + user.getRole() + "\"}";
    }
    
    private String departmentToJson(Department dept) {
        return "{\"departmentId\":\"" + escape(dept.getDepartmentId()) + 
                "\",\"name\":\"" + escape(dept.getName()) + 
                "\",\"location\":\"" + escape(dept.getLocation()) + 
                "\",\"contactPerson\":\"" + escape(dept.getContactPerson()) + "\"}";
    }
    
    private String usersToJson(List<User> users) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < users.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(userToJson(users.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String departmentsToJson(List<Department> departments) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < departments.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(departmentToJson(departments.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String maintenanceRequestsToJson(List<MaintenanceRequest> requests) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < requests.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(maintenanceRequestToJson(requests.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String maintenanceRequestToJson(MaintenanceRequest request) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"requestId\":\"").append(escape(request.getRequestId())).append("\",");
        sb.append("\"asset\":").append(assetToJson(request.getAsset())).append(",");
        sb.append("\"description\":\"").append(escape(request.getDescription())).append("\",");
        sb.append("\"requestedDate\":\"").append(request.getRequestedDate()).append("\",");
        sb.append("\"status\":\"").append(request.getStatus()).append("\"");
        if (request.getScheduledDate() != null) {
            sb.append(",\"scheduledDate\":\"").append(request.getScheduledDate()).append("\"");
        }
        if (request.getCompletedDate() != null) {
            sb.append(",\"completedDate\":\"").append(request.getCompletedDate()).append("\"");
        }
        sb.append(",\"assignedTechnician\":\"").append(request.getAssignedTechnician() != null ? escape(request.getAssignedTechnician()) : "").append("\"");
        sb.append(",\"cost\":").append(request.getCost());
        sb.append("}");
        return sb.toString();
    }
    
    private String auditLogsToJson(List<AuditLog> logs) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < logs.size(); i++) {
            if (i > 0) sb.append(",");
            AuditLog log = logs.get(i);
            sb.append("{\"logId\":\"").append(escape(log.getLogId())).append("\",");
            sb.append("\"timestamp\":\"").append(log.getTimestamp()).append("\",");
            sb.append("\"userId\":\"").append(escape(log.getUserId())).append("\",");
            sb.append("\"action\":\"").append(escape(log.getAction())).append("\",");
            sb.append("\"entityType\":\"").append(escape(log.getEntityType())).append("\",");
            sb.append("\"entityId\":\"").append(escape(log.getEntityId())).append("\",");
            sb.append("\"details\":\"").append(escape(log.getDetails())).append("\"}");
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String categoryMapToJson(Map<String, List<Asset>> map) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Map.Entry<String, List<Asset>> entry : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"key\":\"").append(escape(entry.getKey())).append("\",");
            sb.append("\"count\":").append(entry.getValue().size()).append(",");
            double totalValue = entry.getValue().stream().mapToDouble(Asset::getCost).sum();
            sb.append("\"totalValue\":").append(totalValue).append(",");
            sb.append("\"assets\":").append(assetsToJson(entry.getValue())).append("}");
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String statusMapToJson(Map<AssetStatus, List<Asset>> map) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Map.Entry<AssetStatus, List<Asset>> entry : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"key\":\"").append(entry.getKey()).append("\",");
            sb.append("\"count\":").append(entry.getValue().size()).append(",");
            double totalValue = entry.getValue().stream().mapToDouble(Asset::getCost).sum();
            sb.append("\"totalValue\":").append(totalValue).append(",");
            sb.append("\"assets\":").append(assetsToJson(entry.getValue())).append("}");
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String escape(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
    
    public void start() {
        server.start();
        int port = server.getAddress().getPort();
        System.out.println("Web server started on http://localhost:" + port);
        System.out.println("Open your browser and navigate to http://localhost:" + port);
    }
    
    public void stop() {
        server.stop(0);
    }
    
    public static void main(String[] args) throws IOException {
        int port = 8081; // Changed from 8080 to 8081
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number, using default: 8081");
            }
        }
        WebServer server = new WebServer(port);
        server.start();
    }
}
