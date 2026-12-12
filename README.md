
# PureDrop Dairy Reporting API — Task 2

A secure REST API for dairy delivery reporting, developed as
part of the EZITECH Java Backend Internship Trial.

This project extends Task 1 by introducing validated report
requests, structured error responses, JWT authentication,
role-based authorization and admin-only data refresh.

## This Step — Task 2

Validated report requests, clear ProblemDetail errors
and JWT roles.

### Implemented Features

- Date range filtering for delivery reports.
- Optional route ID filtering.
- Jakarta Bean Validation for request inputs.
- Custom ProblemDetail responses with field-specific errors.
- BCrypt password hashing.
- JWT-based authentication using HS256.
- USER and ADMIN roles.
- Admin-only delivery data refresh.
- Stateless Spring Security configuration.
- YAML-based application configuration.
- Environment variables for application secrets.
- 16 automated integration tests.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3.5.16 | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Spring Security | Authentication and authorization |
| OAuth2 JOSE | JWT encoding and decoding |
| BCrypt | Password hashing |
| Jakarta Bean Validation | Request validation |
| H2 Database | In-memory database |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| MockMvc | REST API integration testing |

## Dataset

The application automatically generates a reproducible
dataset on startup.

| Record | Count |
|---|---:|
| Routes | 5 |
| Customers | 500 |
| Deliveries | 10,000 |
| Customers per route | 100 |
| Deliveries per route | 2,000 |
| Delivery days | 20 |

The dataset starts on November 16, 2026.

A fixed random seed of 42 ensures reproducibility.

Weekday deliveries range from 1.50 to 2.50 litres,
while weekend deliveries range from 2.50 to 3.50 litres.

The planted weekend pattern demonstrates increased
milk demand on Saturdays and Sundays.

## Project Structure

```text
src/
├── main/
│   ├── java/com/puredrop/dairy/
│   │   ├── config/
│   │   │   ├── DataSeeder.java
│   │   │   └── SecurityConfig.java
│   │   ├── controller/
│   │   │   ├── AdminController.java
│   │   │   ├── AuthController.java
│   │   │   └── ReportController.java
│   │   ├── dto/
│   │   │   ├── LoginRequest.java
│   │   │   ├── LoginResponse.java
│   │   │   ├── RefreshResponse.java
│   │   │   ├── ReportRequest.java
│   │   │   └── RouteSummaryDto.java
│   │   ├── entity/
│   │   ├── exception/
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── repository/
│   │   ├── security/
│   │   │   └── JwtService.java
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   ├── DataRefreshService.java
│   │   │   └── ReportService.java
│   │   └── DairyApplication.java
│   └── resources/
│       └── application.yml
└── test/
    ├── java/com/puredrop/dairy/
    │   ├── DairyApplicationTests.java
    │   └── ReportIntegrationTest.java
    └── resources/
        └── application-test.yml
```

## Prerequisites

- JDK 21
- Git
- PowerShell or a compatible terminal
- curl
- Internet access for initial Maven dependency downloads

The Maven Wrapper is included in the repository.

## Getting Started

### 1. Clone the repository

```powershell
git clone https://github.com/Ali-Noor1/puredrop-dairy-task2.git
cd puredrop-dairy-task2
```

### 2. Configure environment variables

The application requires the following environment
variables:

| Variable | Description |
|---|---|
| JWT_SECRET | Base64-encoded signing key |
| USER_PASSWORD | Password for the USER account |
| ADMIN_PASSWORD | Password for the ADMIN account |

Generate a secure 256-bit JWT signing key:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Set local account passwords:

```powershell
$env:USER_PASSWORD = Read-Host "Choose a USER password"
$env:ADMIN_PASSWORD = Read-Host "Choose an ADMIN password"
```

Use different, strong passwords for the two accounts.
Do not commit passwords or signing keys to GitHub.

### 3. Run the application

In the same terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

Expected data seeding output:

```text
PureDrop Dairy Data Seeding Done
Routes: 5
Customers: 500
Deliveries: 10000
```

Keep this terminal running and open a separate terminal
for API testing.

## API Endpoints and Role Requirements

| Method | Endpoint | Required Role |
|---|---|---|
| POST | /api/auth/login | Public |
| GET | /api/reports/route-summary | USER or ADMIN |
| GET | /api/reports/filtered-summary | USER or ADMIN |
| POST | /api/admin/refresh | ADMIN |

## Role-Based Access Control

| Operation | USER | ADMIN |
|---|---|---|
| Login | Allowed | Allowed |
| View route summary | Allowed | Allowed |
| View filtered reports | Allowed | Allowed |
| Refresh delivery data | Denied | Allowed |

## JWT Authentication

The application provides two in-memory user accounts:

- `user` — ROLE_USER
- `admin` — ROLE_ADMIN

Passwords are supplied through environment variables
and hashed using BCrypt at application startup.

JWT tokens are signed using HS256 and expire after
3600 seconds (one hour).

Protected requests must include:

```http
Authorization: Bearer <JWT_TOKEN>
```

## API Testing with curl

The following examples use PowerShell and curl.exe.
Response examples illustrate the expected API behavior.

### 1. Login as USER — HTTP 200

Create the login request:

```powershell
$userPassword = Read-Host "Enter your USER password"

$body = @{
    username = "user"
    password = $userPassword
} | ConvertTo-Json -Compress

$loginFile = Join-Path $env:TEMP "puredrop-login.json"

[System.IO.File]::WriteAllText($loginFile, $body)
```

Send the login request and capture the JWT:

```powershell
$response = curl.exe -s -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" --data-binary "@$loginFile" | ConvertFrom-Json

$token = $response.token

Remove-Item $loginFile
```

Example response (token redacted):

```json
{
  "token": "<JWT_TOKEN_REDACTED>",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

### 2. Get Route Summary — HTTP 200

```powershell
curl.exe -i "http://localhost:8080/api/reports/route-summary" -H "Authorization: Bearer $token"
```

Example response:

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  {
    "routeName": "Route A",
    "totalLitres": 4487.61,
    "deliveryCount": 2000
  },
  {
    "routeName": "Route B",
    "totalLitres": 4502.77,
    "deliveryCount": 2000
  },
  {
    "routeName": "Route C",
    "totalLitres": 4496.16,
    "deliveryCount": 2000
  },
  {
    "routeName": "Route D",
    "totalLitres": 4493.66,
    "deliveryCount": 2000
  },
  {
    "routeName": "Route E",
    "totalLitres": 4507.42,
    "deliveryCount": 2000
  }
]
```

### 3. Filtered Route Summary — HTTP 200

```powershell
curl.exe -i "http://localhost:8080/api/reports/filtered-summary?startDate=2026-11-16&endDate=2026-11-20&routeId=1" -H "Authorization: Bearer $token"
```

Expected result:

- HTTP 200
- Route A
- 500 deliveries
- Total litres calculated from matching records

Both startDate and endDate are inclusive.

The routeId parameter is optional. When omitted,
the report includes all matching routes.

## Request Validation

| Field | Validation Rule |
|---|---|
| startDate | Required, YYYY-MM-DD format |
| endDate | Required, YYYY-MM-DD format |
| routeId | Optional, positive integer |
| Date range | End date must not precede start date |
| Route existence | Provided route ID must exist |
| username | Required, maximum 50 characters |
| password | Required, maximum 72 characters |

Validation is performed using annotations including:

- @NotNull
- @NotBlank
- @Positive
- @Size
- @AssertTrue
- @Valid

The service layer additionally validates route existence.

## ProblemDetail Error Responses

The application uses a centralized GlobalExceptionHandler
to provide structured validation errors.

The custom handler is prioritized using
@Order(Ordered.HIGHEST_PRECEDENCE).

### 4. Invalid Route ID — HTTP 400

```powershell
curl.exe -i "http://localhost:8080/api/reports/filtered-summary?startDate=2026-11-16&endDate=2026-11-20&routeId=-1" -H "Authorization: Bearer $token"
```

Example response:

```http
HTTP/1.1 400
Content-Type: application/problem+json
```

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid",
  "instance": "/api/reports/filtered-summary",
  "errors": {
    "routeId": "Route ID must be greater than zero"
  }
}
```

### 5. Invalid Date Range — HTTP 400

```powershell
curl.exe -i "http://localhost:8080/api/reports/filtered-summary?startDate=2026-12-05&endDate=2026-11-16" -H "Authorization: Bearer $token"
```

Example response:

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid",
  "instance": "/api/reports/filtered-summary",
  "errors": {
    "endDate": "End date must not be before start date"
  }
}
```

### 6. Missing Required Dates — HTTP 400

```powershell
curl.exe -i "http://localhost:8080/api/reports/filtered-summary" -H "Authorization: Bearer $token"
```

Example response:

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid",
  "instance": "/api/reports/filtered-summary",
  "errors": {
    "startDate": "Start date is required",
    "endDate": "End date is required"
  }
}
```

### 7. Missing Authentication — HTTP 401

```powershell
curl.exe -i "http://localhost:8080/api/reports/route-summary"
```

Example response:

```http
HTTP/1.1 401
WWW-Authenticate: Bearer
```

Unauthenticated clients cannot access protected reports.

### 8. Insufficient Permissions — HTTP 403

Attempt to refresh data using a USER token:

```powershell
curl.exe -i -X POST "http://localhost:8080/api/admin/refresh" -H "Authorization: Bearer $token"
```

Example response:

```http
HTTP/1.1 403
```

The authenticated USER account does not have the ADMIN role.

## Admin-Only Data Refresh

### 9. Login as ADMIN

```powershell
$adminPassword = Read-Host "Enter your ADMIN password"

$adminBody = @{
    username = "admin"
    password = $adminPassword
} | ConvertTo-Json -Compress

$adminLoginFile = Join-Path $env:TEMP "puredrop-admin.json"

[System.IO.File]::WriteAllText($adminLoginFile, $adminBody)

$adminResponse = curl.exe -s -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" --data-binary "@$adminLoginFile" | ConvertFrom-Json

$adminToken = $adminResponse.token

Remove-Item $adminLoginFile
```

### 10. Refresh Delivery Data — HTTP 200

```powershell
curl.exe -i -X POST "http://localhost:8080/api/admin/refresh" -H "Authorization: Bearer $adminToken"
```

Example response:

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "message": "Delivery data refreshed successfully",
  "deliveryCount": 10000
}
```

The refresh operation:

- Preserves existing routes and customers.
- Removes existing delivery records.
- Regenerates 10,000 delivery records.
- Preserves the deterministic random seed.
- Preserves the planted weekend delivery pattern.
- Performs deletion and insertion in a transaction.
- Prevents duplicate accumulation during sequential refreshes.

## Automated Integration Testing

The project includes 16 automated tests covering:

- Application context initialization.
- Correct seeded record counts.
- Successful authentication.
- Incorrect password rejection.
- Missing JWT rejection.
- Valid JWT authentication.
- Invalid JWT rejection.
- Date and route filtering.
- Negative route ID validation.
- Invalid date range validation.
- Missing date validation.
- USER access denial for data refresh.
- ADMIN access to data refresh.
- Repeated refresh duplicate prevention.
- Report calculation accuracy.
- Weekend delivery pattern.

Run the tests:

```powershell
.\mvnw.cmd clean test
```

Latest reported test results:

```text
Tests run: 16
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

The tests use a separate test profile and isolated H2
database with test-only credentials.

## Build the Application

```powershell
.\mvnw.cmd clean package
```

## Security Considerations

- BCrypt is used for password hashing.
- JWT signing keys are provided through environment variables.
- Application passwords are not hardcoded.
- JWT signature and expiration are validated.
- Authentication is stateless.
- Protected endpoints require Bearer tokens.
- Admin operations require ROLE_ADMIN.
- H2 browser console is disabled.
- Unauthorized endpoints are denied by default.
- Real application secrets are excluded from version control.

This project is intended for local development and
internship evaluation. Production deployment would
require HTTPS, stronger operational security, persistent
identity management and additional concurrency controls.

## Task 2 Completion Checklist

- [x] Date range and route filtering
- [x] Bean Validation
- [x] ProblemDetail validation responses
- [x] JWT login
- [x] BCrypt password hashing
- [x] USER and ADMIN roles
- [x] Admin-only data refresh
- [x] YAML configuration
- [x] Environment variable secrets
- [x] Automated integration testing
- [x] API endpoint documentation
- [x] curl request examples

## Previous Task

Task 1 repository:

https://github.com/Ali-Noor1/puredrop-dairy

## Author

Ali Noor

Java Backend Development — EZITECH Internship Trial



## API Testing and Response Examples

### API Endpoints and Role Requirements

| Method | Endpoint | Required Role |
|---|---|---|
| POST | /api/auth/login | Public |
| GET | /api/reports/route-summary | USER or ADMIN |
| GET | /api/reports/filtered-summary | USER or ADMIN |
| POST | /api/admin/refresh | ADMIN |

### 1. JWT Login — HTTP 200 OK

The user logs in with credentials that are verified
against BCrypt-hashed passwords.

Request:

```powershell
$password = Read-Host "Enter USER password"

$body = @{
    username = "user"
    password = $password
} | ConvertTo-Json -Compress

$loginFile = Join-Path $env:TEMP "puredrop-login.json"

[System.IO.File]::WriteAllText($loginFile, $body)

$response = curl.exe -s -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" --data-binary "@$loginFile" | ConvertFrom-Json

$token = $response.token

Remove-Item $loginFile
```

Expected response:

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
    "token": "<JWT_TOKEN_REDACTED>",
    "tokenType": "Bearer",
    "expiresIn": 3600
}
```

The returned JWT is stored in the $token variable and
used in the Authorization header of protected requests.

### 2. Successful Protected Report — HTTP 200 OK

Request:

```powershell
curl.exe -i "http://localhost:8080/api/reports/route-summary" -H "Authorization: Bearer $token"
```

Expected response:

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
    {
        "routeName": "Route A",
        "totalLitres": 4487.61,
        "deliveryCount": 2000
    },
    {
        "routeName": "Route B",
        "totalLitres": 4502.77,
        "deliveryCount": 2000
    },
    {
        "routeName": "Route C",
        "totalLitres": 4496.16,
        "deliveryCount": 2000
    },
    {
        "routeName": "Route D",
        "totalLitres": 4493.66,
        "deliveryCount": 2000
    },
    {
        "routeName": "Route E",
        "totalLitres": 4507.42,
        "deliveryCount": 2000
    }
]
```

### 3. Invalid Route ID — HTTP 400 Bad Request

Request:

```powershell
curl.exe -i "http://localhost:8080/api/reports/filtered-summary?startDate=2026-11-16&endDate=2026-11-20&routeId=-1" -H "Authorization: Bearer $token"
```

Expected response:

```http
HTTP/1.1 400
Content-Type: application/problem+json
```

```json
{
    "type": "about:blank",
    "title": "Validation failed",
    "status": 400,
    "detail": "One or more request fields are invalid",
    "instance": "/api/reports/filtered-summary",
    "errors": {
        "routeId": "Route ID must be greater than zero"
    }
}
```

### 4. Invalid Date Range — HTTP 400 Bad Request

Request:

```powershell
curl.exe -i "http://localhost:8080/api/reports/filtered-summary?startDate=2026-12-05&endDate=2026-11-16" -H "Authorization: Bearer $token"
```

Expected response:

```json
{
    "type": "about:blank",
    "title": "Validation failed",
    "status": 400,
    "detail": "One or more request fields are invalid",
    "instance": "/api/reports/filtered-summary",
    "errors": {
        "endDate": "End date must not be before start date"
    }
}
```

### 5. Missing Required Dates — HTTP 400 Bad Request

Request:

```powershell
curl.exe -i "http://localhost:8080/api/reports/filtered-summary" -H "Authorization: Bearer $token"
```

Expected response:

```json
{
    "type": "about:blank",
    "title": "Validation failed",
    "status": 400,
    "detail": "One or more request fields are invalid",
    "instance": "/api/reports/filtered-summary",
    "errors": {
        "startDate": "Start date is required",
        "endDate": "End date is required"
    }
}
```

### 6. Missing JWT — HTTP 401 Unauthorized

Request:

```powershell
curl.exe -i "http://localhost:8080/api/reports/route-summary"
```

Expected response:

```http
HTTP/1.1 401
WWW-Authenticate: Bearer
Content-Length: 0
```

The request is rejected because no authentication
token was provided.

### 7. Insufficient Role — HTTP 403 Forbidden

Request using a normal USER token:

```powershell
curl.exe -i -X POST "http://localhost:8080/api/admin/refresh" -H "Authorization: Bearer $token"
```

Expected response:

```http
HTTP/1.1 403
Content-Length: 0
```

The USER is authenticated but does not have the
required ADMIN role.

### 8. Admin Login

```powershell
$adminPassword = Read-Host "Enter ADMIN password"

$adminBody = @{
    username = "admin"
    password = $adminPassword
} | ConvertTo-Json -Compress

$adminLoginFile = Join-Path $env:TEMP "puredrop-admin.json"

[System.IO.File]::WriteAllText($adminLoginFile, $adminBody)

$adminResponse = curl.exe -s -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" --data-binary "@$adminLoginFile" | ConvertFrom-Json

$adminToken = $adminResponse.token

Remove-Item $adminLoginFile
```

### 9. Admin Data Refresh — HTTP 200 OK

Request:

```powershell
curl.exe -i -X POST "http://localhost:8080/api/admin/refresh" -H "Authorization: Bearer $adminToken"
```

Expected response:

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
    "message": "Delivery data refreshed successfully",
    "deliveryCount": 10000
}
```

Only ADMIN users can refresh delivery data.
Repeated refresh operations maintain exactly
10,000 delivery records.

## Implementation Verification

| Requirement | Implementation |
|---|---|
| Bean Validation | ReportRequest.java |
| ProblemDetail errors | GlobalExceptionHandler.java |
| BCrypt password hashing | SecurityConfig.java |
| JWT authentication | AuthService.java and JwtService.java |
| Role-based authorization | SecurityConfig.java |
| Admin-only refresh | AdminController.java and DataRefreshService.java |
| Automated verification | ReportIntegrationTest.java |

## Automated Test Results

Run:

```powershell
.\mvnw.cmd clean test
```

Latest reported results:

```text
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```
