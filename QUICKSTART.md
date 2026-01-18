# TMTSK Microservices - Quick Start Guide

## 1. Database Setup

### Prerequisites
Ensure PostgreSQL 13 is installed and running on your system.

### Create Databases and User

#### On Linux/Mac
Run the provided setup script:
```bash
chmod +x setup-databases.sh
./setup-databases.sh
```

#### On Windows
Run the provided batch script:
```cmd
setup-databases.bat
```

#### Manual Setup (All Platforms)
```sql
-- Connect to PostgreSQL as superuser (postgres)
-- Create application user
CREATE USER tmtsk_user WITH PASSWORD 'tmtsk_password';

-- Login Service Database
CREATE DATABASE tmtsk_login_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';
GRANT ALL PRIVILEGES ON DATABASE tmtsk_login_db TO tmtsk_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tmtsk_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tmtsk_user;

-- Master Service Database  
CREATE DATABASE tmtsk_master_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';
GRANT ALL PRIVILEGES ON DATABASE tmtsk_master_db TO tmtsk_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tmtsk_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tmtsk_user;

-- Admin Service Database
CREATE DATABASE tmtsk_admin_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';
GRANT ALL PRIVILEGES ON DATABASE tmtsk_admin_db TO tmtsk_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tmtsk_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tmtsk_user;
```

**Connection Credentials:**
- Host: localhost
- Port: 5432
- User: tmtsk_user
- Password: tmtsk_password

## 2. Clone and Navigate

```bash
cd c:\My Use\VSCode_WS\Micro-Service\TMTSK
```

## 3. Build All Services

```bash
mvn clean install -DskipTests
```

## 4. Start Services (in separate terminals)

### Terminal 1 - Login Service
```bash
cd login-service
mvn spring-boot:run
# Service starts on port 8081
```

### Terminal 2 - Master Service
```bash
cd master-service
mvn spring-boot:run
# Service starts on port 8082
```

### Terminal 3 - Admin Service
```bash
cd admin-service
mvn spring-boot:run
# Service starts on port 8083
```

### Terminal 4 - API Gateway
```bash
cd api-gateway
mvn spring-boot:run
# Service starts on port 8080
```

## 5. Test the APIs

### Health Check
```bash
curl http://localhost:8080/api/v1/auth/health
```

### Register User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test@123"
  }'
```

Response will include JWT token:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 86400000,
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "username": "testuser",
      "email": "test@example.com",
      "firstName": "Test",
      "lastName": "User"
    }
  }
}
```

### Create Department (Using Token)
```bash
curl -X POST http://localhost:8080/api/v1/masters/departments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "code": "IT",
    "name": "Information Technology",
    "description": "IT Department",
    "isActive": true
  }'
```

### Get All Departments
```bash
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  http://localhost:8080/api/v1/masters/departments
```

## 6. Access Swagger Documentation

- API Gateway Swagger: `http://localhost:8080/swagger-ui.html`
- Login Service: `http://localhost:8081/swagger-ui.html`
- Master Service: `http://localhost:8082/swagger-ui.html`
- Admin Service: `http://localhost:8083/swagger-ui.html`

## 7. View Logs

Logs are stored in the logs directory:
```bash
# Follow logs in real-time
tail -f logs/api-gateway.log
tail -f logs/login-service.log
tail -f logs/master-service.log
tail -f logs/admin-service.log
```

## 8. Stop Services

Press `Ctrl+C` in each terminal to stop the services.

## Common Commands

### Clean Build
```bash
mvn clean
```

### Run Tests
```bash
mvn test
```

### Build JAR
```bash
mvn clean package
```

### Run JAR
```bash
java -jar target/login-service-1.0.0.jar
```

## Troubleshooting

### Port Already in Use
```bash
# Kill process on port 8080
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

### Database Connection Failed
- Ensure MySQL is running
- Check database credentials in `application.yml`
- Verify databases are created

### Maven Build Fails
```bash
# Clear Maven cache
rm -rf ~/.m2/repository
mvn clean install
```

---

**Tips**: 
- Modify JWT secret in `application.yml` for production
- Change database credentials
- Enable HTTPS in production
- Implement proper authentication for Eureka
