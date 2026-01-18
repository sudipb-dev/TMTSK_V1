# TMTSK Microservices - Configuration Guide

## Service Ports

| Service | Port | Context Path |
|---------|------|--------------|
| API Gateway | 8080 | / |
| Login Service | 8081 | / |
| Master Service | 8082 | / |
| Admin Service | 8083 | / |
| Eureka Server | 8761 | / (Optional) |

## Database Configuration

### PostgreSQL Connection Details
```yaml
Host: localhost
Port: 5432
Username: tmtsk_user
Password: tmtsk_password
```

### Database Names
- `tmtsk_login_db` - Login Service
- `tmtsk_master_db` - Master Service
- `tmtsk_admin_db` - Admin Service

### JDBC Connection Strings
```
Login Service: jdbc:postgresql://localhost:5432/tmtsk_login_db
Master Service: jdbc:postgresql://localhost:5432/tmtsk_master_db
Admin Service: jdbc:postgresql://localhost:5432/tmtsk_admin_db
```

### Hibernate Configuration
```yaml
spring.jpa.properties.hibernate.dialect: org.hibernate.dialect.PostgreSQLDialect
```

### Setup Scripts
Run the appropriate script for your OS to create databases and user:

**Linux/Mac:**
```bash
chmod +x setup-databases.sh
./setup-databases.sh
# Enter the PostgreSQL superuser password when prompted
```

**Windows:**
```cmd
setup-databases.bat
REM Enter the PostgreSQL password when prompted
```

## JWT Configuration

### Secret Key
```yaml
jwt:
  secret: "MyVerySecureSecretKeyForJWTTokenValidationThisShould32Chars"
```

**Important**: Change this to a secure random value in production!

Generate a secure secret:
```bash
# Using OpenSSL
openssl rand -base64 32

# Using Java
java -cp . -Djavax.net.debug=ssl:handshake
```

### Token Expiration
```yaml
jwt:
  expiration: 86400000        # 24 hours (in milliseconds)
  refresh-expiration: 604800000  # 7 days
```

## CORS Configuration

### Allowed Origins
```yaml
cors:
  allowed-origins: "http://localhost:3000,http://localhost:8080"
  allowed-methods: "GET,POST,PUT,DELETE,PATCH,OPTIONS"
  allowed-headers: "*"
  max-age: 3600
```

### Update for Production
```yaml
cors:
  allowed-origins: "https://yourdomain.com,https://app.yourdomain.com"
  allowed-methods: "GET,POST,PUT,DELETE,PATCH,OPTIONS"
  allowed-headers: "Content-Type,Authorization,X-Requested-With"
  max-age: 86400
```

## Rate Limiting Configuration

### Current Settings
```yaml
Rate Limit: 100 requests per minute
Identified by: Client IP address or X-Client-Id header
Status Code: 429 Too Many Requests
```

### Modify Rate Limiting
Edit `RateLimiterConfig.java`:

```java
private Bucket createNewBucket() {
    // Change from 100 to desired limit
    Bandwidth limit = Bandwidth.classic(100, Refill.intervally(100, Duration.ofMinutes(1)));
    return Bucket4j.builder()
            .addLimit(limit)
            .build();
}
```

## Logging Configuration

### Log Levels
```yaml
logging:
  level:
    root: INFO              # Production level
    com.tmtsk: DEBUG        # Application code
    org.hibernate.SQL: DEBUG # SQL queries (remove in prod)
```

### Log File Settings
```yaml
logging:
  file:
    name: logs/service-name.log
    max-size: 10MB
    max-history: 30
```

## Spring Boot Properties

### JPA/Hibernate Configuration
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update           # Options: validate, update, create, create-drop
    show-sql: false              # Set true only for debugging
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true
        use_sql_comments: true
```

### Connection Pool
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 20000
      idle-timeout: 300000
      max-lifetime: 1200000
```

## API Documentation (Swagger)

### SpringDoc OpenAPI Configuration
```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    operations-sorter: method
    tags-sorter: alpha
    display-request-duration: true
    url: /v3/api-docs
```

## Service Discovery (Eureka)

### Enable Eureka Client
```yaml
eureka:
  client:
    enabled: true
    service-url:
      defaultZone: http://localhost:8761/eureka
  instance:
    prefer-ip-address: true
    instance-id: ${spring.application.name}:${server.port}
```

### Disable Eureka (Default)
```yaml
eureka:
  client:
    enabled: false
```

## Security Configuration

### HTTPS/SSL Setup
```yaml
server:
  ssl:
    key-store: classpath:keystore.jks
    key-store-password: changeit
    key-store-type: JKS
    key-alias: tomcat
    port: 8443
```

### Generate Self-Signed Certificate
```bash
keytool -genkey -alias tomcat -storetype PKCS12 \
  -keyalg RSA -keysize 2048 \
  -keystore keystore.p12 \
  -validity 365
```

## Environment Variables

### Linux/Mac
```bash
# Add to ~/.bashrc or ~/.zshrc
export JAVA_HOME=/path/to/jdk21
export MAVEN_HOME=/path/to/maven
export PATH=$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH
export SPRING_DATASOURCE_PASSWORD=your_db_password
export JWT_SECRET=your_secret_key
```

### Windows
```cmd
REM Add to System Environment Variables
JAVA_HOME=C:\Program Files\openjdk-21
MAVEN_HOME=C:\tools\maven
PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%
SPRING_DATASOURCE_PASSWORD=your_db_password
JWT_SECRET=your_secret_key
```

## Production Checklist

### Security
- [ ] Change JWT secret to secure random value
- [ ] Change database passwords
- [ ] Enable HTTPS/TLS
- [ ] Disable SQL logging (set show-sql: false)
- [ ] Update CORS allowed origins
- [ ] Implement request signing
- [ ] Enable audit logging

### Performance
- [ ] Configure connection pool (HikariCP)
- [ ] Set appropriate log levels
- [ ] Enable caching (Redis)
- [ ] Configure read replicas for database
- [ ] Set up load balancing
- [ ] Monitor application metrics

### Operations
- [ ] Setup centralized logging (ELK/Splunk)
- [ ] Configure monitoring and alerting
- [ ] Setup automated backups
- [ ] Configure service discovery
- [ ] Setup CI/CD pipeline
- [ ] Document deployment procedures

### Code Quality
- [ ] Run security scans (OWASP, Sonarqube)
- [ ] Perform load testing
- [ ] Run integration tests
- [ ] Code review checklist

## Troubleshooting Configuration Issues

### Issue: Connection timeout
```yaml
spring.datasource.hikari.connection-timeout: 30000
spring.datasource.hikari.idle-timeout: 600000
```

### Issue: Hibernate mapping errors
```yaml
spring.jpa.hibernate.use-new-id-generator-mappings: false
spring.jpa.properties.hibernate.jdbc.batch_size: 20
spring.jpa.properties.hibernate.order_inserts: true
spring.jpa.properties.hibernate.order_updates: true
```

### Issue: Slow queries
```yaml
spring.jpa.properties.hibernate.generate_statistics: true
logging.level.org.hibernate.stat: DEBUG
```

## Configuration Files Location

```
TMTSK/
├── api-gateway/src/main/resources/application.yml
├── login-service/src/main/resources/application.yml
├── master-service/src/main/resources/application.yml
└── admin-service/src/main/resources/application.yml
```

## Override Properties

### Command Line
```bash
java -jar service.jar --spring.datasource.password=newpass
```

### Environment Variables
```bash
export SPRING_DATASOURCE_PASSWORD=newpass
java -jar service.jar
```

### Configuration File
Edit `application.yml` in each service's resources folder.

---

**Always verify configuration changes in non-production environments first!**
