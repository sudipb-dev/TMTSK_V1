# TMTSK Microservices — Testing Guide (Postman & Swagger)

This document explains how to test the TMTSK microservices using Postman and Swagger UI. It covers the common flows you will use during development: register a user, login to obtain a JWT, and call protected endpoints (create/get/update/delete resources). The instructions include examples for calling the services via the API Gateway (recommended) and directly to each service.

Quick reference (default ports)

- API Gateway: http://localhost:8080
- Login Service: http://localhost:8081
- Master Service: http://localhost:8082
- Admin Service: http://localhost:8083
- Eureka (service discovery): http://localhost:8761

Checklist before testing

- [ ] PostgreSQL is running and databases/users are created (see `setup-databases.bat`).
- [ ] Eureka server is running at http://localhost:8761 and services are registered.
- [ ] Start services in this order (or run from STS): `eureka-server`, `login-service`, `master-service`, `admin-service`, `api-gateway`.
- [ ] Confirm each service is up (check console logs or Eureka UI).

Basic flow (summary)

1. Register a user (POST /api/v1/auth/register)
2. Login (POST /api/v1/auth/login) — receive JWT
3. Call protected endpoints with header: `Authorization: Bearer <JWT>`

1) Swagger UI — quick interactive testing

- Open the Gateway Swagger (if gateway registered and Swagger enabled):
  http://localhost:8080/swagger-ui.html

- If you prefer to test a single service directly (login, master, admin), open the service Swagger pages:
  - Login Service: http://localhost:8081/swagger-ui.html
  - Master Service: http://localhost:8082/swagger-ui.html
  - Admin Service: http://localhost:8083/swagger-ui.html

How to use Swagger UI

1. Open the Swagger UI URL.
2. Find the `Authentication` (or `Auth`) endpoints.
3. Use `POST /api/v1/auth/register` to create a user (fill the JSON body).
4. Use `POST /api/v1/auth/login` with the registered username/password to obtain `token` in the response.
5. Click the "Authorize" button (top-right in Swagger UI) and paste the token as:
   Bearer <token>
6. Use other endpoints (for example `POST /api/v1/masters/departments`) and hit "Try it out".

2) Postman — recommended for repeated/manual testing

A. Postman environment variables (example)

Create an environment (e.g., `TMTSK Local`) with these variables:

- baseUrl = http://localhost:8080
- loginUrl = http://localhost:8081
- masterUrl = http://localhost:8082
- adminUrl = http://localhost:8083
- token = (leave empty initially)

B. Postman collection (example requests)

Below are example request configurations you can add to Postman.

Register (via Gateway)

- Method: POST
- URL: {{baseUrl}}/api/v1/auth/register
- Headers: Content-Type: application/json
- Body (raw JSON):
  {
    "username": "alice",
    "email": "alice@example.com",
    "password": "Admin@123",
    "firstName": "Alice",
    "lastName": "Admin"
  }

Login (via Gateway)

- Method: POST
- URL: {{baseUrl}}/api/v1/auth/login
- Headers: Content-Type: application/json
- Body (raw JSON):
  {
    "username": "alice",
    "password": "Admin@123"
  }

- Example response contains: `data.token` and `data.refreshToken`.

Postman test script (automatically save token)

Add this script to the **Tests** tab of the Login request to save the bearer token to the environment:

```javascript
if (pm.response.code === 200) {
  try {
    const json = pm.response.json();
    if (json && json.data && json.data.token) {
      pm.environment.set('token', json.data.token);
      console.log('Saved token in environment');
    }
  } catch (e) {
    console.log('No token found in response');
  }
}
```

Use token in subsequent requests

Add an Authorization header to protected requests (Gateway or direct service):

- Header name: Authorization
- Header value: Bearer {{token}}

Create Department (via Gateway)

- Method: POST
- URL: {{baseUrl}}/api/v1/masters/departments
- Headers:
  - Content-Type: application/json
  - Authorization: Bearer {{token}}
- Body (raw JSON):
  {
    "code": "IT",
    "name": "Information Technology",
    "description": "IT Department",
    "isActive": true
  }

Get All Departments (via Gateway)

- Method: GET
- URL: {{baseUrl}}/api/v1/masters/departments
- Headers: Authorization: Bearer {{token}}

Example direct-service calls

If you want to bypass the gateway and call a service directly use the service URL variables (loginUrl, masterUrl, adminUrl), e.g.:

- Register directly: POST {{loginUrl}}/api/v1/auth/register
- Login directly: POST {{loginUrl}}/api/v1/auth/login
- Create Department: POST {{masterUrl}}/api/v1/masters/departments

3) cURL quick examples (same flows)

Register (gateway):

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@example.com","password":"Admin@123","firstName":"Alice","lastName":"Admin"}'
```

Login (gateway):

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"Admin@123"}'
```

Create department (gateway) — replace <TOKEN> with the JWT token:

```bash
curl -X POST http://localhost:8080/api/v1/masters/departments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"code":"IT","name":"Information Technology","description":"IT Dept","isActive":true}'
```

4) Postman collection JSON (small example snippet)

You can import the following as a minimal Postman collection (save as `tmtsk.postman_collection.json` and import into Postman):

```json
{
  "info": {
    "name": "TMTSK Microservices",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Auth - Register",
      "request": {
        "method": "POST",
        "header": [{ "key": "Content-Type", "value": "application/json" }],
        "body": { "mode": "raw", "raw": "{\"username\":\"alice\",\"email\":\"alice@example.com\",\"password\":\"Admin@123\",\"firstName\":\"Alice\",\"lastName\":\"Admin\"}" },
        "url": { "raw": "{{baseUrl}}/api/v1/auth/register", "host": ["{{baseUrl}}"], "path": ["api","v1","auth","register"] }
      }
    },
    {
      "name": "Auth - Login",
      "request": {
        "method": "POST",
        "header": [{ "key": "Content-Type", "value": "application/json" }],
        "body": { "mode": "raw", "raw": "{\"username\":\"alice\",\"password\":\"Admin@123\"}" },
        "url": { "raw": "{{baseUrl}}/api/v1/auth/login", "host": ["{{baseUrl}}"], "path": ["api","v1","auth","login"] }
      },
      "event": [
        {
          "listen": "test",
          "script": {
            "exec": [
              "if (pm.response.code === 200) {",
              "  var json = pm.response.json();",
              "  if (json && json.data && json.data.token) { pm.environment.set('token', json.data.token); }",
              "}"
            ]
          }
        }
      ]
    }
  ]
}
```

5) Common error responses and troubleshooting

- 401 Unauthorized / Missing or invalid Authorization header
  - Ensure the `Authorization` header is set to: `Bearer <JWT>`.
  - Verify the token is not expired.
  - Use the Login endpoint to obtain a fresh token.

- 400 Bad Request / Validation errors
  - Check request body against the DTO constraints. The response contains a `data` object with field-specific messages.

- 404 Not Found
  - Verify the path and HTTP method.

- 429 Too Many Requests / Rate limiting
  - Respect configured rate limits. Use fewer requests or adjust the rate limiter configuration.

- Services not appearing in Eureka
  - Ensure the Eureka server is running at http://localhost:8761
  - Confirm each service has `eureka.client.enabled: true` and correct `service-url.defaultZone`.

6) Additional tips

- When testing via the Gateway you get the gateway-level filters (authentication, rate-limiter) applied. For debugging a single service, call the service directly.
- If you need an always-available admin user, create it once via the registration endpoint or add a small startup data loader (CommandLineRunner).
- Keep Postman environment `token` variable empty before the first login.

7) Advanced: Automate testing with Newman (Postman CLI)

Install Newman and run your exported collection:

```bash
npm install -g newman
newman run tmtsk.postman_collection.json -e tmtsk.postman_environment.json
```

---

If you want, I can also:

- (A) Export a complete Postman collection that includes all key endpoints (Auth, Master, Admin) with tests and environment file and add it to the repository, or
- (B) Add a small `README_TESTING.md` in the project root with quick commands to bring up Eureka + services and test the endpoints with curl/Postman.

Tell me which extra artifact you prefer and I'll add it to the repository.