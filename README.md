# RentVideo - Online Video Rental System RESTful API

A robust, production-ready RESTful API backend service built with **Spring Boot 3**, **Spring Data JPA**, **Spring Security (HTTP Basic Auth)**, and **MySQL** database persistence for managing an online video rental platform.

---

## Table of Contents
- [Key Features](#key-features)
- [Architecture & Tech Stack](#architecture--tech-stack)
- [Security & Access Control Matrix](#security--access-control-matrix)
- [Default Seed Data](#default-seed-data)
- [API Endpoints Reference](#api-endpoints-reference)
  - [Authentication Endpoints (Public & Protected)](#1-authentication-endpoints)
  - [Video Browsing Endpoints (Customer & Admin)](#2-video-browsing-endpoints)
  - [Video Management Endpoints (Admin Only)](#3-video-management-endpoints)
- [Error Handling & HTTP Status Codes](#error-handling--http-status-codes)
- [Database Configuration & Setup](#database-configuration--setup)
- [How to Run the Application](#how-to-run-the-application)
- [Running Automated Tests](#running-automated-tests)
- [Postman Collection](#postman-collection)

---

## Key Features

1. **User Authentication & Authorization**:
   - **HTTP Basic Authentication** across all private endpoints.
   - Secure password hashing using **BCrypt**.
   - Two user roles: `CUSTOMER` and `ADMIN`.
   - Automatic default to `CUSTOMER` role during registration if not specified.
2. **Video Catalog Management**:
   - Store and manage video details: `title`, `director`, `genre`, `available` (availability status).
   - All newly added videos default to `available: true`.
   - Any authenticated user (`CUSTOMER` or `ADMIN`) can browse the catalog and filter by genre, director, or title search.
   - Only `ADMIN` users are authorized to create, update, or delete videos.
3. **Robust Error Handling**:
   - Centralized `@RestControllerAdvice` global exception handler.
   - Consistent JSON error response payloads with timestamps, error codes, and field-level validation details.
4. **Automated Testing Suite**:
   - Comprehensive unit and integration test coverage using **JUnit 5**, **Mockito**, and **Spring Security Test** with in-memory H2 database.

---

## Architecture & Tech Stack

- **Java Version**: 17+ (Compatible with Java 17, 21, 26)
- **Framework**: Spring Boot 3.3.2
  - `spring-boot-starter-web` (REST controllers & MVC)
  - `spring-boot-starter-data-jpa` (Hibernate ORM & Repositories)
  - `spring-boot-starter-security` (Basic Auth & Role-Based Access Control)
  - `spring-boot-starter-validation` (Jakarta Bean Validation)
- **Database**:
  - **MySQL 8.0+** (Production / Local persistence)
  - **H2 in-memory Database** (Automated testing profile)
- **Testing**: JUnit 5, Mockito, Spring Boot MockMvc

---

## Security & Access Control Matrix

| Endpoint | Method | Role Allowed | Description |
| :--- | :--- | :--- | :--- |
| `/api/auth/register` | `POST` | **Public** (Anyone) | Register new user (default role: `CUSTOMER`) |
| `/api/auth/login` | `POST` | `CUSTOMER`, `ADMIN` | Verify Basic Auth credentials |
| `/api/auth/me` | `GET` | `CUSTOMER`, `ADMIN` | Get authenticated user profile |
| `/api/videos` | `GET` | `CUSTOMER`, `ADMIN` | List all videos (with optional filters) |
| `/api/videos/available`| `GET` | `CUSTOMER`, `ADMIN` | List only available videos |
| `/api/videos/{id}` | `GET` | `CUSTOMER`, `ADMIN` | Get specific video by ID |
| `/api/videos` | `POST` | `ADMIN` Only | Add a new video to catalog |
| `/api/videos/{id}` | `PUT` | `ADMIN` Only | Update video details |
| `/api/videos/{id}` | `DELETE`| `ADMIN` Only | Delete a video from catalog |

---

## Default Seed Data

When the application boots for the first time, it automatically creates sample accounts and catalog data:

### Pre-configured Test Accounts
- **Admin Account**:
  - Email: `admin@rentvideo.com`
  - Password: `Admin@123`
  - Role: `ADMIN`
- **Customer Account**:
  - Email: `customer@rentvideo.com`
  - Password: `Customer@123`
  - Role: `CUSTOMER`

---

## API Endpoints Reference

### 1. Authentication Endpoints

#### Register User
`POST /api/auth/register` (Public)

**Request Body:**
```json
{
  "email": "sarah.connor@example.com",
  "password": "Password@123",
  "firstName": "Sarah",
  "lastName": "Connor",
  "role": "CUSTOMER"
}
```
*(Note: `role` is optional and defaults to `CUSTOMER` if omitted)*

**Response (`201 Created`):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 3,
    "email": "sarah.connor@example.com",
    "firstName": "Sarah",
    "lastName": "Connor",
    "role": "CUSTOMER",
    "createdAt": "2026-08-16T17:30:00"
  },
  "timestamp": "2026-08-16T17:30:00"
}
```

**cURL Sample:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "sarah.connor@example.com",
    "password": "Password@123",
    "firstName": "Sarah",
    "lastName": "Connor"
  }'
```

---

#### User Login / Verify Credentials
`POST /api/auth/login` (Basic Auth: Customer or Admin)

**cURL Sample:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -u customer@rentvideo.com:Customer@123
```

---

#### Get Current User Profile
`GET /api/auth/me` (Basic Auth: Customer or Admin)

**cURL Sample:**
```bash
curl -X GET http://localhost:8080/api/auth/me \
  -u customer@rentvideo.com:Customer@123
```

---

### 2. Video Browsing Endpoints

#### Get All Videos
`GET /api/videos` (Basic Auth: Customer or Admin)

Optional query parameters:
- `available`: `true` or `false`
- `genre`: e.g. `Sci-Fi`
- `director`: e.g. `Christopher Nolan`
- `search`: e.g. `Inception`

**cURL Sample:**
```bash
curl -X GET "http://localhost:8080/api/videos?genre=Sci-Fi" \
  -u customer@rentvideo.com:Customer@123
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Videos retrieved successfully",
  "data": [
    {
      "id": 1,
      "title": "Inception",
      "director": "Christopher Nolan",
      "genre": "Sci-Fi",
      "available": true,
      "createdAt": "2026-08-16T17:30:00",
      "updatedAt": "2026-08-16T17:30:00"
    }
  ],
  "timestamp": "2026-08-16T17:30:00"
}
```

---

#### Get Available Videos
`GET /api/videos/available` (Basic Auth: Customer or Admin)

**cURL Sample:**
```bash
curl -X GET http://localhost:8080/api/videos/available \
  -u customer@rentvideo.com:Customer@123
```

---

#### Get Video By ID
`GET /api/videos/{id}` (Basic Auth: Customer or Admin)

**cURL Sample:**
```bash
curl -X GET http://localhost:8080/api/videos/1 \
  -u customer@rentvideo.com:Customer@123
```

---

### 3. Video Management Endpoints

#### Create Video
`POST /api/videos` (**ADMIN Only**)

**Request Body:**
```json
{
  "title": "Blade Runner 2049",
  "director": "Denis Villeneuve",
  "genre": "Sci-Fi",
  "available": true
}
```

**cURL Sample:**
```bash
curl -X POST http://localhost:8080/api/videos \
  -u admin@rentvideo.com:Admin@123 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Blade Runner 2049",
    "director": "Denis Villeneuve",
    "genre": "Sci-Fi",
    "available": true
  }'
```

**Response (`201 Created`):**
```json
{
  "success": true,
  "message": "Video created successfully",
  "data": {
    "id": 7,
    "title": "Blade Runner 2049",
    "director": "Denis Villeneuve",
    "genre": "Sci-Fi",
    "available": true,
    "createdAt": "2026-08-16T17:35:00",
    "updatedAt": "2026-08-16T17:35:00"
  },
  "timestamp": "2026-08-16T17:35:00"
}
```

---

#### Update Video
`PUT /api/videos/{id}` (**ADMIN Only**)

**Request Body:**
```json
{
  "title": "Blade Runner 2049 (Director Cut)",
  "director": "Denis Villeneuve",
  "genre": "Sci-Fi",
  "available": false
}
```

**cURL Sample:**
```bash
curl -X PUT http://localhost:8080/api/videos/7 \
  -u admin@rentvideo.com:Admin@123 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Blade Runner 2049 (Director Cut)",
    "director": "Denis Villeneuve",
    "genre": "Sci-Fi",
    "available": false
  }'
```

---

#### Delete Video
`DELETE /api/videos/{id}` (**ADMIN Only**)

**cURL Sample:**
```bash
curl -X DELETE http://localhost:8080/api/videos/7 \
  -u admin@rentvideo.com:Admin@123
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Video deleted successfully with id: 7",
  "data": null,
  "timestamp": "2026-08-16T17:36:00"
}
```

---

## Error Handling & HTTP Status Codes

The application includes a centralized global exception handler mapping errors to standard HTTP status codes:

| HTTP Status | Error Type | Scenario |
| :--- | :--- | :--- |
| `400 Bad Request` | Validation Error / Bad Request | Missing required fields, invalid email format, malformed JSON |
| `401 Unauthorized` | Authentication Failure | Missing or invalid Basic Auth username/password |
| `403 Forbidden` | Authorization Failure | `CUSTOMER` attempting to `POST`, `PUT`, or `DELETE` videos |
| `404 Not Found` | Entity Not Found | Non-existent Video ID or User |
| `409 Conflict` | Resource Conflict | Attempting to register an email that already exists |
| `500 Internal Server Error`| Server Error | Unexpected internal server error |

### Sample Error Response:
```json
{
  "timestamp": "2026-08-16T17:32:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied: You do not have the required role/permissions to perform this action",
  "path": "/api/videos"
}
```

---

## Database Configuration & Setup

### 1. MySQL Setup
1. Ensure MySQL is running on your machine.
2. Create the MySQL database:
```sql
CREATE DATABASE IF NOT EXISTS rentvideo;
```

### 2. Environment Variables (Optional)
Configure credentials via environment variables or modify `src/main/resources/application.yml`:

| Environment Variable | Default Value | Description |
| :--- | :--- | :--- |
| `DB_HOST` | `localhost` | MySQL host address |
| `DB_PORT` | `3306` | MySQL port |
| `DB_NAME` | `rentvideo` | Database name |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | `root` | Database password |
| `PORT` | `8080` | Web server port |

---

## How to Run the Application

### Using Maven
```bash
# Clean and compile
mvn clean install

# Run application
mvn spring-boot:run
```

Once running, the application will be accessible at: `http://localhost:8080`.

---

## Running Automated Tests

Run the full automated test suite (uses embedded H2 database without requiring MySQL):
```bash
mvn test
```

---

## Postman Collection

A complete Postman Collection is included in the root directory: [`RentVideo_API.postman_collection.json`](file:///Users/yashverma/Desktop/rent-video/RentVideo_API.postman_collection.json).

### How to Import:
1. Open **Postman**.
2. Click **Import** (top left).
3. Select `RentVideo_API.postman_collection.json`.
4. Run individual requests or run the entire collection runner.
# rent-video
