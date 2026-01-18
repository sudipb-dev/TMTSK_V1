# TMTSK — Quick Testing README

This file provides a condensed set of commands to bring up the development stack (Eureka, services, gateway) and test the main authentication and master endpoints using curl or Postman.

Prerequisites

- Java 21+ installed and JAVA_HOME set.
- Maven installed and on PATH.
- PostgreSQL running with databases created (run `setup-databases.bat`).

Start Eureka server

```cmd
cd "c:\My Use\STS_LATEST_WS_18012026\Micro-Service\TMTSK\eureka-server"
mvn spring-boot:run
```

Start services (in separate terminals) — order matters for discovery

```cmd
cd "c:\My Use\STS_LATEST_WS_18012026\Micro-Service\TMTSK\login-service"
mvn spring-boot:run

cd "c:\My Use\STS_LATEST_WS_18012026\Micro-Service\TMTSK\master-service"
mvn spring-boot:run

cd "c:\My Use\STS_LATEST_WS_18012026\Micro-Service\TMTSK\admin-service"
mvn spring-boot:run
```

Start API Gateway

```cmd
cd "c:\My Use\STS_LATEST_WS_18012026\Micro-Service\TMTSK\api-gateway"
mvn spring-boot:run
```

Quick test using curl (register -> login -> create department)

```bash
# 1) Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@example.com","password":"Admin@123","firstName":"Alice","lastName":"Admin"}'

# 2) Login (copy the token from response)
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"Admin@123"}'

# 3) Create Department (replace <TOKEN> with the JWT)
curl -X POST http://localhost:8080/api/v1/masters/departments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"code":"IT","name":"Information Technology","description":"IT Dept","isActive":true}'
```

Open Swagger UI (gateway):

- http://localhost:8080/swagger-ui.html

Postman

- Import `API_EXAMPLES.md` collection JSON or the `tmtsk.postman_collection.json` file in the repo (if you want me to add that export, say so).

Troubleshooting

- If a service fails to register with Eureka, ensure Eureka is running and reachable at `http://localhost:8761`.
- If DB connection errors occur, verify Postgres is running and `tmtsk_user` has access to the databases.

