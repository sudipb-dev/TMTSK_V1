# TMTSK Microservices Architecture

## Project Overview
TMTSK is a comprehensive microservices-based application built with Spring Boot 3.x and Java 21, featuring an enterprise-grade architecture with authentication, authorization, logging, monitoring, and rate limiting.

## Architecture Components

### 1. **API Gateway** (Port: 8080)
Central entry point for all client requests. Handles:
- JWT Token Validation
- Authentication and Authorization
- Rate Limiting (100 requests/minute per client)
- CORS Configuration
- Request Routing
- Cross-cutting concerns (logging, monitoring)

**Key Features:**
- Spring Cloud Gateway for routing
- Bucket4j for rate limiting
- JWT validation on all protected endpoints
- Public endpoints: `/api/v1/auth/login`, `/api/v1/auth/register`, `/api/v1/health`

### 2. **Login Service** (Port: 8081)
User authentication and registration.

**Features:**
- User registration with validation
- JWT token generation (24-hour expiration)
- Refresh token support (7-day expiration)
- Password encryption using BCrypt
- User account management

**Endpoints:**
- `POST /api/v1/auth/login` - User login
- `POST /api/v1/auth/register` - User registration
- `GET /api/v1/auth/health` - Health check

### 3. **Master Service** (Port: 8082)
Reference data management for various masters.

**Features:**
- Department management
- Designation management
- Audit trail (created/updated by)

**Endpoints:**
- `GET /api/v1/masters/departments` - Get all departments
- `GET /api/v1/masters/departments/{id}` - Get department by ID
- `POST /api/v1/masters/departments` - Create department
- `PUT /api/v1/masters/departments/{id}` - Update department
- `DELETE /api/v1/masters/departments/{id}` - Delete department

### 4. **Admin Service** (Port: 8083)
Administration and access control management.

**Features:**
- Role management
- Function/Permission management
- Group management
- User-Group assignment
- Role-Function assignment
- RBAC (Role-Based Access Control)

**Endpoints:**
- `GET /api/v1/admin/roles` - Get all roles
- `GET /api/v1/admin/roles/{id}` - Get role by ID
- `POST /api/v1/admin/roles` - Create role
- `PUT /api/v1/admin/roles/{id}` - Update role
- `DELETE /api/v1/admin/roles/{id}` - Delete role

### 5. **Common Module**
Shared utilities and configurations across all services.

**Components:**
- `ApiResponse` - Standard API response wrapper
- `GlobalExceptionHandler` - Centralized exception handling
- `BusinessException` - Custom business exceptions
- `ResourceNotFoundException` - Resource not found exceptions

## Technology Stack

| Component | Version |
|-----------|---------|
| Java | 21 |
| Spring Boot | 3.2.1 |
| Spring Cloud | 2023.0.0 |
| MySQL | 8.0+ |
| JWT (JJWT) | 0.12.3 |
| Bucket4j (Rate Limiting) | 7.6.0 |
| Lombok | 1.18.30 |
| SpringDoc OpenAPI (Swagger) | 2.1.0 |

## Project Structure

```
TMTSK/
├── pom.xml                     # Parent POM
├── common/                     # Common utilities module
│   ├── pom.xml
│   └── src/main/java/com/tmtsk/common/
│       ├── dto/
│       ├── exception/
│       └── util/
├── api-gateway/                # API Gateway service
│   ├── pom.xml
│   └── src/main/java/com/tmtsk/gateway/
│       ├── config/
│       ├── filter/
│       └── ApiGatewayApplication.java
├── login-service/              # Authentication service
│   ├── pom.xml
│   └── src/main/java/com/tmtsk/login/
│       ├── controller/
│       ├── service/
│       ├── entity/
│       ├── dto/
│       ├── repository/
│       ├── config/
│       └── LoginServiceApplication.java
├── master-service/             # Master data service
│   ├── pom.xml
│   └── src/main/java/com/tmtsk/master/
│       ├── controller/
│       ├── service/
│       ├── entity/
│       ├── dto/
│       ├── repository/
│       └── MasterServiceApplication.java
└── admin-service/              # Administration service
    ├── pom.xml
    └── src/main/java/com/tmtsk/admin/
        ├── controller/
        ├── service/
        ├── entity/
        ├── dto/
        ├── repository/
        └── AdminServiceApplication.java
```

## Getting Started

### Prerequisites
- Java 21
- Maven 3.8+
- PostgreSQL 13+
- Git

### Database Setup

PostgreSQL 13+ is required. Run the setup script appropriate for your OS:

**Linux/Mac:**
```bash
chmod +x setup-databases.sh
./setup-databases.sh
# Enter PostgreSQL superuser (postgres) password when prompted
```

**Windows:**
```cmd
setup-databases.bat
REM Enter PostgreSQL password when prompted
```

This will create:
- Three databases: `tmtsk_login_db`, `tmtsk_master_db`, `tmtsk_admin_db`
- Application user: `tmtsk_user` (password: `tmtsk_password`)
- Appropriate privileges for each database

### Configuration

Database configuration is automatically managed through `application.yml` files in each service:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/tmtsk_login_db
    username: tmtsk_user
    password: tmtsk_password
    driver-class-name: org.postgresql.Driver
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

### Building the Project

```bash
# From root directory
mvn clean install

# Or build individual services
cd login-service
mvn clean package
```

### Running Services

#### Option 1: Run from IDE
1. Open each service's main application class in your IDE
2. Right-click and select "Run"

#### Option 2: Run from Command Line

```bash
# Terminal 1 - API Gateway
cd api-gateway
mvn spring-boot:run

# Terminal 2 - Login Service
cd login-service
mvn spring-boot:run

# Terminal 3 - Master Service
cd master-service
mvn spring-boot:run

# Terminal 4 - Admin Service
cd admin-service
mvn spring-boot:run
```

## API Documentation

### Swagger UI
Access Swagger documentation at:
- API Gateway: `http://localhost:8080/swagger-ui.html`
- Individual Services:
  - Login: `http://localhost:8081/swagger-ui.html`
  - Master: `http://localhost:8082/swagger-ui.html`
  - Admin: `http://localhost:8083/swagger-ui.html`

### Authentication Flow

1. **Register User**
   ```
   POST /api/v1/auth/register
   Content-Type: application/json
   
   {
     "username": "john.doe",
     "email": "john@example.com",
     "password": "password123",
     "firstName": "John",
     "lastName": "Doe"
   }
   ```

2. **Login**
   ```
   POST /api/v1/auth/login
   Content-Type: application/json
   
   {
     "username": "john.doe",
     "password": "password123"
   }
   ```

3. **Use Token**
   ```
   GET /api/v1/masters/departments
   Authorization: Bearer {jwt_token}
   ```

## Cross-Cutting Concerns

### 1. **Logging**
- Configured using SLF4J with Logback
- Log files stored in `logs/` directory
- Log rotation: 10MB files, 30-day history
- Log levels configurable per service

### 2. **Exception Handling**
- Global exception handler in `GlobalExceptionHandler`
- Standardized API response format
- Custom exceptions: `BusinessException`, `ResourceNotFoundException`
- Validation error details included

### 3. **Rate Limiting**
- Bucket4j implementation in API Gateway
- 100 requests per minute per client
- Identified by client IP or X-Client-Id header
- Proper HTTP 429 response on limit exceeded

### 4. **Authentication & Authorization**
- JWT-based authentication
- Token validation in API Gateway
- Username passed to downstream services
- Future: Role-based authorization

### 5. **API Documentation**
- SpringDoc OpenAPI integration
- Swagger UI for interactive testing
- Tagged endpoints for organization
- Schema documentation for requests/responses

## Best Practices Implemented

### Code Quality
- ✅ Lombok for reducing boilerplate
- ✅ Proper separation of concerns (Controller-Service-Repository)
- ✅ DTOs for request/response mapping
- ✅ Entity-DTO conversion pattern
- ✅ Transaction management with `@Transactional`

### Database
- ✅ Audit fields (createdAt, updatedAt, createdBy, updatedBy)
- ✅ Proper indexing (unique constraints)
- ✅ Relationships with proper fetch strategies
- ✅ JPA/Hibernate best practices

### Security
- ✅ Password encryption (BCrypt)
- ✅ JWT token validation
- ✅ Input validation with Jakarta Validation
- ✅ CORS configuration
- ✅ CSRF protection

### API Design
- ✅ RESTful endpoint design
- ✅ Standardized response format
- ✅ Proper HTTP status codes
- ✅ Comprehensive error handling
- ✅ API versioning (/api/v1/)

### Scalability
- ✅ Microservices architecture
- ✅ Service discovery (Eureka)
- ✅ API Gateway pattern
- ✅ Rate limiting
- ✅ Stateless design

## Response Format

All API responses follow a standard format:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": {},
  "errorCode": null,
  "timestamp": "2024-01-17T10:30:00",
  "path": "/api/v1/endpoint"
}
```

## Error Handling

Common error responses:

### 400 Bad Request
```json
{
  "success": false,
  "message": "Validation failed",
  "errorCode": "VALIDATION_ERROR",
  "data": {
    "username": "Username is required",
    "email": "Email should be valid"
  }
}
```

### 401 Unauthorized
```json
{
  "success": false,
  "message": "Invalid username or password",
  "errorCode": "BAD_CREDENTIALS",
  "timestamp": "2024-01-17T10:30:00"
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "User not found with username: john.doe",
  "errorCode": "RESOURCE_NOT_FOUND",
  "timestamp": "2024-01-17T10:30:00"
}
```

### 429 Too Many Requests
```json
{
  "success": false,
  "message": "Rate limit exceeded. Maximum 100 requests per minute allowed.",
  "errorCode": "RATE_LIMIT_EXCEEDED"
}
```

## Configuration Properties

### JWT Configuration
```yaml
jwt:
  secret: MyVerySecureSecretKeyForJWTTokenValidationThisShould32Chars
  expiration: 86400000        # 24 hours in milliseconds
  refresh-expiration: 604800000  # 7 days in milliseconds
```

### CORS Configuration
```yaml
cors:
  allowed-origins: http://localhost:3000,http://localhost:8080
  allowed-methods: GET,POST,PUT,DELETE,PATCH,OPTIONS
  allowed-headers: "*"
  max-age: 3600
```

### Database Configuration
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # Change to 'validate' in production
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true
    show-sql: false     # Set to true for development debugging
```

## Logging Configuration

Log files are created in the `logs/` directory:
- `api-gateway.log`
- `login-service.log`
- `master-service.log`
- `admin-service.log`

Configure logging in `application.yml`:
```yaml
logging:
  level:
    root: INFO
    com.tmtsk: DEBUG
  file:
    name: logs/service-name.log
    max-size: 10MB
    max-history: 30
```

## Future Enhancements

1. **Service Discovery**: Integrate Eureka Server for service registration
2. **Circuit Breaker**: Add Resilience4j for fault tolerance
3. **Distributed Tracing**: Implement Spring Cloud Sleuth with Zipkin
4. **Message Queue**: Add Kafka/RabbitMQ for async operations
5. **Caching**: Implement Redis for distributed caching
6. **Metrics**: Add Micrometer and Prometheus for monitoring
7. **API Gateway Authorization**: Implement fine-grained authorization
8. **Database**: Add read replicas and connection pooling optimization
9. **Testing**: Add integration and end-to-end tests
10. **CI/CD**: Setup automated testing and deployment pipeline

## Troubleshooting

### Database Connection Issues
```
Error: com.mysql.cj.jdbc.exceptions.CommunicationsException
Solution: Ensure MySQL is running and credentials are correct
```

### Port Already in Use
```
Error: Address already in use
Solution: Change port in application.yml or kill process on that port
```

### JWT Token Expired
```
Error: 401 Unauthorized
Solution: Request new token using refresh endpoint (to be implemented)
```

## Contributing Guidelines

1. Follow the established project structure
2. Use Lombok annotations for entity/DTO classes
3. Add proper logging in services
4. Implement comprehensive exception handling
5. Write DTOs for all request/response objects
6. Update API documentation (Swagger)
7. Follow RESTful principles

## License

This project is proprietary and confidential.

## Contact & Support

For issues and questions, please contact the development team.

---

**Version**: 1.0.0  
**Last Updated**: January 17, 2024
