package com.example.requestmapping.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Advanced REST controller demonstrating sophisticated @RequestMapping usage.
 * This controller showcases:
 * 1. Path Variables - Dynamic URL segments
 * 2. Request Parameters - Query string parameters
 * 3. Request Headers - Header-based routing
 * 4. Combined mapping techniques
 */
@RestController
@RequestMapping("/api")
public class AdvancedMappingController {

    // Sample data for demonstration
    private final Map<Long, User> users = new HashMap<>();
    private final List<Order> orders = new ArrayList<>();

    public AdvancedMappingController() {
        initializeSampleData();
    }

    /**
     * 1. PATH VARIABLE MAPPING
     * Maps requests like: GET /api/users/123
     * Demonstrates @PathVariable annotation to extract dynamic URL segments
     */
    @RequestMapping(value = "/users/{id}", method = RequestMethod.GET)
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable("id") Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        User user = users.get(userId);
        if (user != null) {
            response.put("success", true);
            response.put("message", "User found successfully");
            response.put("data", user);
            response.put("requestType", "Path Variable Mapping");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "User not found with ID: " + userId);
            response.put("requestType", "Path Variable Mapping");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * 2. REQUEST PARAMETER MAPPING
     * Maps requests like: GET /api/orders?sort=desc&status=completed
     * Demonstrates @RequestParam annotation for query string parameters
     */
    @RequestMapping(value = "/orders", method = RequestMethod.GET)
    public ResponseEntity<Map<String, Object>> getOrders(
            @RequestParam(value = "sort", defaultValue = "asc") String sortOrder,
            @RequestParam(value = "status", required = false) String status) {
        
        Map<String, Object> response = new HashMap<>();
        List<Order> filteredOrders = new ArrayList<>(orders);

        // Filter by status if provided
        if (status != null && !status.isEmpty()) {
            filteredOrders = filteredOrders.stream()
                    .filter(order -> order.getStatus().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }

        // Sort orders based on sort parameter
        if ("desc".equalsIgnoreCase(sortOrder)) {
            filteredOrders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));
        } else {
            filteredOrders.sort(Comparator.comparing(Order::getOrderDate));
        }

        response.put("success", true);
        response.put("message", "Orders retrieved successfully");
        response.put("data", filteredOrders);
        response.put("sortOrder", sortOrder);
        response.put("statusFilter", status);
        response.put("requestType", "Request Parameter Mapping");
        response.put("totalCount", filteredOrders.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 3. REQUEST HEADER MAPPING
     * Maps requests like: GET /api/status with header "X-Client-Version: 1.2"
     * Demonstrates @RequestHeader annotation for header-based routing
     */
    @RequestMapping(value = "/status", method = RequestMethod.GET, headers = "X-Client-Version")
    public ResponseEntity<Map<String, Object>> getStatusWithVersion(
            @RequestHeader("X-Client-Version") String clientVersion) {
        
        Map<String, Object> response = new HashMap<>();
        
        // Check if client version is supported
        boolean isSupported = isVersionSupported(clientVersion);
        
        response.put("success", true);
        response.put("message", "Status endpoint accessed with client version");
        response.put("clientVersion", clientVersion);
        response.put("versionSupported", isSupported);
        response.put("serverTime", LocalDateTime.now());
        response.put("requestType", "Request Header Mapping");
        
        if (isSupported) {
            response.put("features", Arrays.asList("advanced-search", "real-time-updates", "analytics"));
            response.put("apiLevel", "v2");
        } else {
            response.put("features", Arrays.asList("basic-search"));
            response.put("apiLevel", "v1");
            response.put("upgradeRecommended", true);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 4. COMBINED MAPPING TECHNIQUES
     * Maps requests like: GET /api/users/123/orders?sort=desc with header "X-Client-Version: 1.2"
     * Demonstrates combination of path variables, request parameters, and headers
     */
    @RequestMapping(value = "/users/{userId}/orders", method = RequestMethod.GET, headers = "X-Client-Version")
    public ResponseEntity<Map<String, Object>> getUserOrdersAdvanced(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "sort", defaultValue = "asc") String sortOrder,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit,
            @RequestHeader("X-Client-Version") String clientVersion) {
        
        Map<String, Object> response = new HashMap<>();
        
        // Check if user exists
        User user = users.get(userId);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found with ID: " + userId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Filter orders for the specific user (simplified - in real app, orders would have userId)
        List<Order> userOrders = orders.stream()
                .limit(limit)
                .collect(Collectors.toList());

        // Sort orders
        if ("desc".equalsIgnoreCase(sortOrder)) {
            userOrders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));
        } else {
            userOrders.sort(Comparator.comparing(Order::getOrderDate));
        }

        response.put("success", true);
        response.put("message", "User orders retrieved successfully");
        response.put("user", user);
        response.put("orders", userOrders);
        response.put("sortOrder", sortOrder);
        response.put("limit", limit);
        response.put("clientVersion", clientVersion);
        response.put("requestType", "Combined Mapping (Path Variable + Request Param + Header)");
        response.put("totalOrders", userOrders.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 5. ADDITIONAL HEADER-BASED ROUTING
     * Maps requests only when specific header value matches
     * Demonstrates conditional header mapping
     */
    @RequestMapping(value = "/admin/status", method = RequestMethod.GET, headers = "X-Admin-Token=admin123")
    public ResponseEntity<Map<String, Object>> getAdminStatus(
            @RequestHeader("X-Admin-Token") String adminToken) {
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Admin status accessed successfully");
        response.put("adminToken", adminToken);
        response.put("serverStatus", "healthy");
        response.put("activeUsers", users.size());
        response.put("totalOrders", orders.size());
        response.put("requestType", "Conditional Header Mapping");
        response.put("accessLevel", "ADMIN");

        return ResponseEntity.ok(response);
    }

    /**
     * 6. MULTIPLE PATH VARIABLES
     * Maps requests like: GET /api/users/123/profile/settings
     * Demonstrates multiple path variables in a single mapping
     */
    @RequestMapping(value = "/users/{userId}/profile/{section}", method = RequestMethod.GET)
    public ResponseEntity<Map<String, Object>> getUserProfileSection(
            @PathVariable("userId") Long userId,
            @PathVariable("section") String section) {
        
        Map<String, Object> response = new HashMap<>();
        
        User user = users.get(userId);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found with ID: " + userId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Map<String, Object> profileData = new HashMap<>();
        switch (section.toLowerCase()) {
            case "settings":
                profileData.put("theme", "dark");
                profileData.put("notifications", true);
                profileData.put("language", "en");
                break;
            case "preferences":
                profileData.put("timezone", "UTC");
                profileData.put("dateFormat", "yyyy-MM-dd");
                profileData.put("currency", "USD");
                break;
            default:
                profileData.put("message", "Section not found: " + section);
        }

        response.put("success", true);
        response.put("message", "Profile section retrieved successfully");
        response.put("user", user);
        response.put("section", section);
        response.put("profileData", profileData);
        response.put("requestType", "Multiple Path Variables");

        return ResponseEntity.ok(response);
    }

    // Helper method to initialize sample data
    private void initializeSampleData() {
        // Initialize users
        users.put(1L, new User(1L, "John Doe", "john.doe@example.com", "USER"));
        users.put(2L, new User(2L, "Jane Smith", "jane.smith@example.com", "ADMIN"));
        users.put(3L, new User(3L, "Bob Johnson", "bob.johnson@example.com", "USER"));

        // Initialize orders
        orders.add(new Order(1L, "Laptop", 999.99, "completed", LocalDateTime.now().minusDays(5)));
        orders.add(new Order(2L, "Mouse", 29.99, "pending", LocalDateTime.now().minusDays(3)));
        orders.add(new Order(3L, "Keyboard", 79.99, "completed", LocalDateTime.now().minusDays(1)));
        orders.add(new Order(4L, "Monitor", 299.99, "shipped", LocalDateTime.now().minusHours(12)));
        orders.add(new Order(5L, "Headphones", 149.99, "completed", LocalDateTime.now().minusHours(6)));
    }

    // Helper method to check version support
    private boolean isVersionSupported(String version) {
        try {
            double versionNumber = Double.parseDouble(version);
            return versionNumber >= 1.0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * User model class representing a user entity.
     * Implemented as inner class within the controller.
     */
    public static class User {
        private Long id;
        private String name;
        private String email;
        private String role;

        public User() {}

        public User(Long id, String name, String email, String role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        @Override
        public String toString() {
            return "User{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", email='" + email + '\'' +
                    ", role='" + role + '\'' +
                    '}';
        }
    }

    /**
     * Order model class representing an order entity.
     * Implemented as inner class within the controller.
     */
    public static class Order {
        private Long id;
        private String productName;
        private Double amount;
        private String status;
        private LocalDateTime orderDate;

        public Order() {}

        public Order(Long id, String productName, Double amount, String status, LocalDateTime orderDate) {
            this.id = id;
            this.productName = productName;
            this.amount = amount;
            this.status = status;
            this.orderDate = orderDate;
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Double getAmount() {
            return amount;
        }

        public void setAmount(Double amount) {
            this.amount = amount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getOrderDate() {
            return orderDate;
        }

        public void setOrderDate(LocalDateTime orderDate) {
            this.orderDate = orderDate;
        }

        @Override
        public String toString() {
            return "Order{" +
                    "id=" + id +
                    ", productName='" + productName + '\'' +
                    ", amount=" + amount +
                    ", status='" + status + '\'' +
                    ", orderDate=" + orderDate +
                    '}';
        }
    }
}
