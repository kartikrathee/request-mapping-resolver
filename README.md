# Advanced Spring MVC Request Mapping Resolver

This Spring Boot application demonstrates advanced usage of the `@RequestMapping` annotation, showcasing sophisticated routing techniques including path variables, request parameters, and header-based routing.

## Features Demonstrated

1. **Path Variables** - Dynamic URL segments extraction
2. **Request Parameters** - Query string parameter handling
3. **Request Headers** - Header-based routing and conditional mapping
4. **Combined Mapping Techniques** - Multiple mapping strategies in single endpoints
5. **Conditional Header Mapping** - Specific header value matching
6. **Multiple Path Variables** - Complex URL patterns

## Project Structure

```
src/
├── main/
│   ├── java/com/example/requestmapping/
│   │   ├── RequestMappingResolverApplication.java  # Main application class
│   │   ├── controller/
│   │   │   └── AdvancedMappingController.java      # Main REST controller
│   │   └── model/
│   │       ├── User.java                           # User entity model
│   │       └── Order.java                          # Order entity model
│   └── resources/
│       └── application.properties                  # Application configuration
├── pom.xml                                         # Maven dependencies
└── README.md                                       # This file
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. Clone or download this project
2. Navigate to the project directory
3. Run the application:

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints and Examples

### 1. Path Variable Mapping

**Endpoint:** `GET /api/users/{id}`

**Description:** Retrieves user details by ID using path variables.

**Examples:**

```bash
# Get user with ID 1
curl -X GET http://localhost:8080/api/users/1

# Get user with ID 2
curl -X GET http://localhost:8080/api/users/2

# Try non-existent user
curl -X GET http://localhost:8080/api/users/999
```

**Sample Response:**

```json
{
  "success": true,
  "message": "User found successfully",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "role": "USER"
  },
  "requestType": "Path Variable Mapping"
}
```

### 2. Request Parameter Mapping

**Endpoint:** `GET /api/orders`

**Description:** Retrieves orders with optional sorting and filtering via query parameters.

**Parameters:**

- `sort` (optional): "asc" or "desc" (default: "asc")
- `status` (optional): Filter by order status

**Examples:**

```bash
# Get all orders (default ascending sort)
curl -X GET http://localhost:8080/api/orders

# Get orders sorted in descending order
curl -X GET "http://localhost:8080/api/orders?sort=desc"

# Get completed orders only
curl -X GET "http://localhost:8080/api/orders?status=completed"

# Get completed orders sorted in descending order
curl -X GET "http://localhost:8080/api/orders?sort=desc&status=completed"
```

**Sample Response:**

```json
{
  "success": true,
  "message": "Orders retrieved successfully",
  "data": [
    {
      "id": 1,
      "productName": "Laptop",
      "amount": 999.99,
      "status": "completed",
      "orderDate": "2025-01-08T12:00:00"
    }
  ],
  "sortOrder": "desc",
  "statusFilter": "completed",
  "requestType": "Request Parameter Mapping",
  "totalCount": 1
}
```

### 3. Request Header Mapping

**Endpoint:** `GET /api/status`

**Description:** Returns status information, requires `X-Client-Version` header.

**Required Headers:**

- `X-Client-Version`: Client version (e.g., "1.2")

**Examples:**

```bash
# Access with supported version
curl -X GET http://localhost:8080/api/status \
  -H "X-Client-Version: 1.2"

# Access with older version
curl -X GET http://localhost:8080/api/status \
  -H "X-Client-Version: 0.9"

# This will fail (no header)
curl -X GET http://localhost:8080/api/status
```

**Sample Response:**

```json
{
  "success": true,
  "message": "Status endpoint accessed with client version",
  "clientVersion": "1.2",
  "versionSupported": true,
  "serverTime": "2025-01-13T12:00:00",
  "requestType": "Request Header Mapping",
  "features": ["advanced-search", "real-time-updates", "analytics"],
  "apiLevel": "v2"
}
```

### 4. Combined Mapping Techniques

**Endpoint:** `GET /api/users/{userId}/orders`

**Description:** Combines path variables, request parameters, and headers.

**Path Variables:**

- `userId`: User ID

**Parameters:**

- `sort` (optional): "asc" or "desc" (default: "asc")
- `limit` (optional): Number of orders to return (default: 10)

**Required Headers:**

- `X-Client-Version`: Client version

**Examples:**

```bash
# Get user orders with all features
curl -X GET "http://localhost:8080/api/users/1/orders?sort=desc&limit=5" \
  -H "X-Client-Version: 1.2"

# Simple request with just required header
curl -X GET http://localhost:8080/api/users/2/orders \
  -H "X-Client-Version: 1.0"
```

**Sample Response:**

```json
{
  "success": true,
  "message": "User orders retrieved successfully",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "role": "USER"
  },
  "orders": [...],
  "sortOrder": "desc",
  "limit": 5,
  "clientVersion": "1.2",
  "requestType": "Combined Mapping (Path Variable + Request Param + Header)",
  "totalOrders": 5
}
```

### 5. Conditional Header Mapping

**Endpoint:** `GET /api/admin/status`

**Description:** Admin-only endpoint requiring specific header value.

**Required Headers:**

- `X-Admin-Token: admin123` (exact value required)

**Examples:**

```bash
# Correct admin token
curl -X GET http://localhost:8080/api/admin/status \
  -H "X-Admin-Token: admin123"

# Wrong token (will fail)
curl -X GET http://localhost:8080/api/admin/status \
  -H "X-Admin-Token: wrongtoken"
```

### 6. Multiple Path Variables

**Endpoint:** `GET /api/users/{userId}/profile/{section}`

**Description:** Demonstrates multiple path variables in a single endpoint.

**Path Variables:**

- `userId`: User ID
- `section`: Profile section ("settings" or "preferences")

**Examples:**

```bash
# Get user settings
curl -X GET http://localhost:8080/api/users/1/profile/settings

# Get user preferences
curl -X GET http://localhost:8080/api/users/2/profile/preferences

# Try invalid section
curl -X GET http://localhost:8080/api/users/1/profile/invalid
```

## Sample Data

The application comes with pre-loaded sample data:

**Users:**

- ID 1: John Doe (USER)
- ID 2: Jane Smith (ADMIN)
- ID 3: Bob Johnson (USER)

**Orders:**

- Various orders with different statuses (completed, pending, shipped)
- Different products and amounts
- Recent timestamps for testing sorting

## Testing with Different Tools

### Using curl (Command Line)

All examples above use curl commands.

### Using Postman

1. Import the endpoints into Postman
2. Set appropriate headers for each request
3. Test different parameter combinations

### Using Browser (for GET requests without headers)

- `http://localhost:8080/api/users/1`
- `http://localhost:8080/api/orders?sort=desc`

## Key Learning Points

1. **@PathVariable**: Extracts values from URL path segments
2. **@RequestParam**: Handles query string parameters with defaults and validation
3. **@RequestHeader**: Processes HTTP headers for routing and data extraction
4. **@RequestMapping**: Flexible mapping with method, path, header, and parameter constraints
5. **Combined Techniques**: Real-world scenarios often require multiple mapping strategies

## Error Handling

The application includes proper error handling:

- 404 for non-existent resources
- 400 for missing required headers
- Descriptive error messages in JSON format

## Configuration

Key configuration in `application.properties`:

- Server port: 8080
- JSON formatting: Pretty-printed
- Logging: Debug level for request mapping
- Management endpoints: Health and info available

## Next Steps

To extend this project, consider adding:

- Request body mapping with @RequestBody
- Form data handling
- File upload capabilities
- Custom validation
- Exception handling with @ControllerAdvice
- API documentation with Swagger/OpenAPI
