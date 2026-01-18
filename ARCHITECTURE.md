# TMTSK Microservices - Architecture & Design Decisions

## 1. Architectural Pattern: Microservices

### Why Microservices?
- **Scalability**: Each service can scale independently
- **Flexibility**: Different technologies can be used for different services
- **Deployment**: Services can be deployed independently
- **Team Autonomy**: Different teams can work on different services
- **Fault Isolation**: Failure in one service doesn't affect others

### Service Decomposition
```
Authentication Domain
├── Login Service (JWT generation, user auth)
└── Session Management

Master Data Domain
├── Department Master
└── Designation Master

Administration Domain
├── User Management
├── Role Management
├── Group Management
└── Function/Permission Management
```

## 2. API Gateway Pattern

### Purpose
- Single entry point for all clients
- Cross-cutting concerns (logging, rate limiting)
- Service discovery and routing
- Security enforcement (authentication)
- Request/Response transformation

### Implemented Features
```yaml
Spring Cloud Gateway:
  Routes:
    - /api/v1/auth/** → Login Service
    - /api/v1/masters/** → Master Service
    - /api/v1/admin/** → Admin Service

Filters:
  - AuthenticationFilter: JWT validation
  - RateLimiterFilter: Request throttling
  - CORS: Cross-origin support
```

## 3. Authentication & Authorization

### JWT (JSON Web Token) Strategy

```
User Login
   ↓
Login Service validates credentials
   ↓
Generates JWT + Refresh Token
   ↓
Client stores token
   ↓
API Gateway validates token on each request
   ↓
Username passed in X-Username header to services
```

### JWT Token Structure
```
Header: {
  "alg": "HS256",
  "typ": "JWT"
}

Payload: {
  "sub": "username",
  "userId": 1,
  "iat": 1705491000,
  "exp": 1705577400
}

Signature: HMACSHA256(base64(header) + "." + base64(payload), secret)
```

### Security Considerations
- ✅ Tokens signed with HS256 algorithm
- ✅ 24-hour expiration for access tokens
- ✅ 7-day expiration for refresh tokens
- ✅ Passwords encrypted with BCrypt (strength 10)
- ✅ HTTPS should be enforced in production
- ✅ Tokens transmitted via Authorization header

## 4. Rate Limiting Strategy

### Bucket4j Algorithm
Token Bucket algorithm implementation:
- 100 tokens per minute per client
- Tokens refill at constant rate
- Burst traffic allowed up to limit
- Client identified by IP address or X-Client-Id header

### Request Flow
```
Incoming Request
    ↓
Extract Client ID (IP or X-Client-Id header)
    ↓
Check if client has available tokens
    ↓
YES: Consume 1 token, pass request
NO: Return 429 Too Many Requests
```

### Configuration
```yaml
Rate Limit: 100 requests/minute
Status Code: 429 Too Many Requests
Response: JSON error with rate limit details
```

## 5. Exception Handling Strategy

### Centralized Exception Handler
Located in `GlobalExceptionHandler`:
- Catches all exceptions at controller advice level
- Converts exceptions to standardized API response
- Logs exceptions appropriately
- Returns proper HTTP status codes

### Exception Hierarchy
```
Exception
├── ResourceNotFoundException (404)
├── BusinessException (400)
├── AuthenticationException (401)
├── BadCredentialsException (401)
├── MethodArgumentNotValidException (400)
└── Generic Exception (500)
```

### Response Format
```json
{
  "success": false,
  "message": "Human-readable error message",
  "errorCode": "ERROR_CODE",
  "data": null,
  "timestamp": "2024-01-17T10:30:00",
  "path": "/api/v1/endpoint"
}
```

## 6. Database Design

### Schema Design Principles
- **Separation of Concerns**: Each service has its own database
- **Audit Trail**: createdBy, createdAt, updatedBy, updatedAt fields
- **Soft Delete Support**: isActive flag for logical deletion
- **Referential Integrity**: Foreign keys for relationships
- **Indexing**: Unique constraints on business keys

### Login Service Schema
```sql
users
├── id (PK)
├── username (UNIQUE)
├── email (UNIQUE)
├── password (encrypted)
├── firstName
├── lastName
├── isActive
├── createdAt
├── updatedAt
└── lastLogin
```

### Master Service Schema
```sql
departments
├── id (PK)
├── code (UNIQUE)
├── name
├── description
├── isActive
├── createdAt/updatedAt
└── createdBy/updatedBy

designations
├── id (PK)
├── code (UNIQUE)
├── name
├── department_id (FK)
├── isActive
└── audit fields
```

### Admin Service Schema
```sql
roles
├── id (PK)
├── code (UNIQUE)
├── name
├── description
└── audit fields

functions
├── id (PK)
├── code (UNIQUE)
├── name
├── module
└── audit fields

groups
├── id (PK)
├── code (UNIQUE)
├── name
└── audit fields

user_groups
├── id (PK)
├── userId (FK)
└── group_id (FK)

role_functions
├── id (PK)
├── role_id (FK)
└── function_id (FK)
```

## 7. Logging Strategy

### Logging Levels
- **ERROR**: Exceptional conditions (exceptions, failed operations)
- **WARN**: Potentially harmful situations (auth failures, data issues)
- **INFO**: General informational messages (service start, operations)
- **DEBUG**: Detailed information for debugging (method entry/exit)

### Log Pattern
```
[Timestamp] [Thread] [Level] [Logger] - Message
2024-01-17 10:30:45.123 [main] INFO  com.tmtsk.login.LoginServiceApplication - Started LoginServiceApplication
```

### Log Locations
```
logs/
├── api-gateway.log (10MB, 30-day retention)
├── login-service.log
├── master-service.log
└── admin-service.log
```

## 8. API Versioning

### Strategy: URI Versioning
```
/api/v1/auth/login      (Current)
/api/v2/auth/login      (Future)
```

### Advantages
- Backward compatibility
- Clear API version in URL
- Easy to support multiple versions
- Client can choose version explicitly

## 9. REST API Design Principles

### Resource-Oriented Endpoints
```
GET    /api/v1/masters/departments       → List all
GET    /api/v1/masters/departments/{id}  → Get specific
POST   /api/v1/masters/departments       → Create
PUT    /api/v1/masters/departments/{id}  → Update
DELETE /api/v1/masters/departments/{id}  → Delete
```

### HTTP Status Codes
```
200 OK              → Successful read
201 Created         → Successful creation
204 No Content      → Successful delete
400 Bad Request     → Validation error
401 Unauthorized    → Authentication required
403 Forbidden       → Authorization denied
404 Not Found       → Resource doesn't exist
409 Conflict        → Data conflict
429 Too Many Req    → Rate limit exceeded
500 Server Error    → Unexpected error
```

## 10. Security Best Practices

### Implemented
- ✅ Password hashing (BCrypt)
- ✅ JWT token validation
- ✅ CORS configuration
- ✅ Input validation
- ✅ Exception handling (no stack traces exposed)
- ✅ Rate limiting
- ✅ HTTPS ready (configuration)

### Recommended for Production
- Add HTTPS/TLS
- Implement refresh token rotation
- Add request signing
- Implement API key authentication
- Add audit logging for sensitive operations
- Implement OAuth2/OpenID Connect
- Add API request signing
- Implement DDoS protection
- Add Web Application Firewall (WAF)
- Regular security audits

## 11. Data Flow Diagrams

### Authentication Flow
```
┌─────────┐                          ┌──────────────┐
│ Client  │                          │ API Gateway  │
└────┬────┘                          └──────┬───────┘
     │                                       │
     │ 1. POST /auth/register                │
     ├──────────────────────────────────────>│
     │                                       │
     │                           ┌───────────▼──────────┐
     │                           │  Login Service       │
     │                           │ - Validate input     │
     │                           │ - Hash password      │
     │                           │ - Save user          │
     │                           │ - Generate token     │
     │                           └───────────┬──────────┘
     │                                       │
     │ 2. JWT Token + User Info              │
     │<──────────────────────────────────────┤
     │                                       │
     │ 3. Store token in browser             │
     │                                       │
     │ 4. GET /masters/departments           │
     │    Header: Authorization: Bearer ...  │
     ├──────────────────────────────────────>│
     │                                       │
     │ 5. Validate JWT token                 │
     │    Extract username                   │
     │                                       │
     │                           ┌───────────▼──────────┐
     │                           │ Master Service       │
     │                           │ - Fetch data         │
     │                           │ - X-Username header  │
     │                           └───────────┬──────────┘
     │                                       │
     │ 6. Department data                    │
     │<──────────────────────────────────────┤
     │                                       │
```

### Service to Service Communication (Future)
```
┌──────────────┐
│ API Gateway  │
└──────┬───────┘
       │
       ├─────────────────────────────┬──────────────────────┐
       │                             │                      │
       ▼                             ▼                      ▼
┌────────────────┐         ┌─────────────────┐    ┌──────────────┐
│ Login Service  │         │ Master Service  │    │Admin Service │
│                │         │                 │    │              │
│ (8081)         │         │ (8082)          │    │ (8083)       │
└────────────────┘         └─────────────────┘    └──────────────┘
       │                             │                      │
       └─────────────────────────────┼──────────────────────┘
                                     │
                                     ▼
                            ┌──────────────────┐
                            │ MySQL Databases  │
                            │ (3 instances)    │
                            └──────────────────┘
```

## 12. Configuration Management

### Environment-Specific Configuration
```
application.yml           (Default)
application-dev.yml       (Development)
application-prod.yml      (Production)
```

### Key Configurations
```yaml
# Security
jwt.secret: Keep safe, minimum 32 characters
jwt.expiration: 24 hours = 86400000ms

# Database
spring.datasource.url: Connection string
spring.datasource.username: DB user
spring.datasource.password: DB password

# Logging
logging.level.root: INFO
logging.level.com.tmtsk: DEBUG
logging.file.name: logs/service.log

# CORS
cors.allowed-origins: Client URLs
cors.max-age: Preflight cache time
```

## 13. Testing Strategy (Recommended)

### Unit Testing
- Service layer tests
- DTO validation tests
- Utility method tests

### Integration Testing
- Controller-Service integration
- Database interaction tests
- End-to-end API tests

### Security Testing
- JWT validation tests
- Authentication flow tests
- Authorization tests

## 14. Deployment Architecture

### Production Deployment
```
┌─────────────────────────────────────────────────┐
│ Load Balancer (HAProxy/Nginx)                   │
└────────────────┬────────────────────────────────┘
                 │
      ┌──────────┼──────────┐
      │          │          │
      ▼          ▼          ▼
┌──────────┐ ┌──────────┐ ┌──────────┐
│  API GW  │ │  API GW  │ │  API GW  │
│ Instance │ │ Instance │ │ Instance │
└────┬─────┘ └────┬─────┘ └────┬─────┘
     │            │            │
     └────────────┼────────────┘
                  │
      ┌───────────┼───────────┐
      │           │           │
      ▼           ▼           ▼
┌─────────┐ ┌─────────┐ ┌─────────┐
│ Service │ │ Service │ │ Service │
│ Replica │ │ Replica │ │ Replica │
└────┬────┘ └────┬────┘ └────┬────┘
     │           │           │
     └───────────┼───────────┘
                 │
              ┌──┴──┐
              │ RDS │
              │MySQL│
              └─────┘
```

---

This architecture provides a scalable, maintainable, and secure microservices platform.
