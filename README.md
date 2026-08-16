# RentVideo - Online Video Rental System RESTful API

A comprehensive, production-ready RESTful API service built with **Spring Boot 3**, **Spring Data JPA**, **Spring Security (JWT Stateless Authentication)**, and **MySQL** database persistence for managing an online video rental platform.

---

## Table of Contents
- [Key Features](#key-features)
- [Architecture & Tech Stack](#architecture--tech-stack)
- [Rental Business Rules](#rental-business-rules)
- [Security & Access Control Matrix](#security--access-control-matrix)
- [Default Seed Data](#default-seed-data)
- [API Endpoints Reference](#api-endpoints-reference)
  - [1. Authentication Endpoints (JWT & Registration)](#1-authentication-endpoints)
  - [2. Video Browsing Endpoints (Customer & Admin)](#2-video-browsing-endpoints)
  - [3. Rental Management Endpoints](#3-rental-management-endpoints)
  - [4. Video Catalog Management Endpoints (Admin Only)](#4-video-catalog-management-endpoints)
- [Error Handling & HTTP Status Codes](#error-handling--http-status-codes)
- [Database Configuration & Setup](#database-configuration--setup)
- [How to Run the Application](#how-to-run-the-application)
- [Running Automated Tests](#running-automated-tests)
- [Postman Collection](#postman-collection)

---

## Key Features

1. **JWT Stateless Authentication & Authorization**:
   - Secure stateless authentication using **JSON Web Tokens (JWT)** with HMAC-SHA256 signature.
   - User password hashing via **BCrypt**.
   - Two roles: `CUSTOMER` and `ADMIN`. Registration role defaults to `CUSTOMER` if omitted.
2. **Video Catalog Management**:
   - Store and manage video details: `title`, `director`, `genre`, `available` (availability status).
   - Any authenticated user (`CUSTOMER` or `ADMIN`) can browse the catalog and filter by genre, director, or search query.
   - Only `ADMIN` users can create, update, or delete videos.
3. **Rental Management**:
   - **Rent Video**: Users can rent available videos (`POST /videos/{videoId}/rent`).
   - **Active Rental Limit**: A user can have at most **2 active rentals** at any given time. The service throws `400 Bad Request` if a user attempts to rent more than 2 active videos.
   - **Return Video**: Users can return rented videos (`POST /books/{videoId}/return` or `POST /videos/{videoId}/return`), resetting the video availability status to `true`.
   - **Rental History**: View active rentals and full rental history.
4. **Robust Error Handling**:
   - Centralized `@RestControllerAdvice` global exception handler.
   - Consistent JSON error response payloads with timestamps, error codes, and field-level validation details.

---

## Architecture & Tech Stack

- **Java Version**: 17+ (Compatible with Java 17, 21, 26)
- **Framework**: Spring Boot 3.3.2
  - `spring-boot-starter-web` (REST controllers & MVC)
  - `spring-boot-starter-data-jpa` (Hibernate ORM & Repositories)
  - `spring-boot-starter-security` (Security Filter Chain & Role-Based Access Control)
  - `spring-boot-starter-validation` (Jakarta Bean Validation)
  - `io.jsonwebtoken` (JJWT 0.12.6 for JWT generation, signing, and verification)
- **Database**:
  - **MySQL 8.0+** (Production & Local persistence)
  - **H2 in-memory Database** (Automated testing profile)
- **Testing**: JUnit 5, Mockito, Spring Boot MockMvc

---

## Rental Business Rules

1. **Max Active Rentals**: Each user is restricted to a maximum of **2 active rentals** concurrently.
2. **Availability Check**: Only videos with `available: true` can be rented. When rented, the video's availability is set to `false`.
3. **Return Lifecycle**: When a video is returned, its active rental status transitions to `RETURNED`, a `returnDate` timestamp is recorded, and the video availability is restored to `true`.

---

## Security & Access Control Matrix

| Endpoint | Method | Role Allowed | Description |
| :--- | :--- | :--- | :--- |
| `/api/auth/register` | `POST` | **Public** (Anyone) | Register new user (default role: `CUSTOMER`) |
| `/api/auth/login` | `POST` | **Public** (Anyone) | Authenticate credentials & receive JWT token |
| `/api/auth/me` | `GET` | Authenticated | Fetch current user profile |
| `/api/videos` | `GET` | `CUSTOMER`, `ADMIN` | List all videos (with optional filters) |
| `/api/videos/available`| `GET` | `CUSTOMER`, `ADMIN` | List only available videos |
| `/api/videos/{id}` | `GET` | `CUSTOMER`, `ADMIN` | Get specific video by ID |
| `/videos/{id}/rent` | `POST` | Authenticated | Rent a video (Max 2 active rentals) |
| `/books/{id}/return`| `POST` | Authenticated | Return a rented video |
| `/api/rentals/active` | `GET` | Authenticated | View current active rentals for user |
| `/api/rentals/my-rentals` | `GET` | Authenticated | View user's rental history |
| `/api/rentals/all` | `GET` | `ADMIN` Only | View all rentals across platform |
| `/api/videos` | `POST` | `ADMIN` Only | Add a new video to catalog |
| `/api/videos/{id}` | `PUT` | `ADMIN` Only | Update video details |
| `/api/videos/{id}` | `DELETE`| `ADMIN` Only | Delete a video from catalog |

---

## Default Seed Data

On first startup, the database is automatically seeded with default accounts and sample catalog videos:

### Pre-configured Accounts
- **Admin**: `admin@rentvideo.com` / `Admin@123`
- **Customer**: `customer@rentvideo.com` / `Customer@123`

---

## API Endpoints Reference

### 1. Authentication Endpoints

#### Register User
`POST /api/auth/register` (Public)

```json
{
  "email": "sarah.connor@example.com",
  "password": "Password@123",
  "firstName": "Sarah",
  "lastName": "Connor"
}
```

---

#### User Login (Receive JWT Token)
`POST /api/auth/login` (Public)

**Request Body:**
```json
{
  "email": "customer@rentvideo.com",
  "password": "Customer@123"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "user": {
      "id": 2,
      "email": "customer@rentvideo.com",
      "firstName": "John",
      "lastName": "Doe",
      "role": "CUSTOMER",
      "createdAt": "2026-08-16T17:30:00"
    }
  },
  "timestamp": "2026-08-16T17:30:00"
}
```

**cURL Sample:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@rentvideo.com",
    "password": "Customer@123"
  }'
```

---

### 2. Video Browsing Endpoints

All video browsing endpoints require the header `Authorization: Bearer <JWT_TOKEN>`.

#### Get All Videos
`GET /api/videos`

Optional query parameters: `genre`, `director`, `available`, `search`.

**cURL Sample:**
```bash
curl -X GET "http://localhost:8080/api/videos?genre=Sci-Fi" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

---

### 3. Rental Management Endpoints

#### Rent Video
`POST /videos/{videoId}/rent` or `POST /api/videos/{videoId}/rent`

**cURL Sample:**
```bash
curl -X POST http://localhost:8080/videos/1/rent \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Response (`201 Created`):**
```json
{
  "success": true,
  "message": "Video rented successfully",
  "data": {
    "id": 1,
    "user": {
      "id": 2,
      "email": "customer@rentvideo.com",
      "firstName": "John",
      "lastName": "Doe",
      "role": "CUSTOMER"
    },
    "video": {
      "id": 1,
      "title": "Inception",
      "director": "Christopher Nolan",
      "genre": "Sci-Fi",
      "available": false
    },
    "rentalDate": "2026-08-16T17:40:00",
    "returnDate": null,
    "status": "ACTIVE"
  },
  "timestamp": "2026-08-16T17:40:00"
}
```

---

#### Return Video
`POST /books/{videoId}/return` or `POST /api/videos/{videoId}/return`

**cURL Sample:**
```bash
curl -X POST http://localhost:8080/books/1/return \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Video returned successfully",
  "data": {
    "id": 1,
    "user": {
      "id": 2,
      "email": "customer@rentvideo.com",
      "firstName": "John",
      "lastName": "Doe",
      "role": "CUSTOMER"
    },
    "video": {
      "id": 1,
      "title": "Inception",
      "director": "Christopher Nolan",
      "genre": "Sci-Fi",
      "available": true
    },
    "rentalDate": "2026-08-16T17:40:00",
    "returnDate": "2026-08-16T17:45:00",
    "status": "RETURNED"
  },
  "timestamp": "2026-08-16T17:45:00"
}
```

---

#### Get Active Rentals
`GET /api/rentals/active`

**cURL Sample:**
```bash
curl -X GET http://localhost:8080/api/rentals/active \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

---

### 4. Video Catalog Management Endpoints (ADMIN Only)

#### Create Video
`POST /api/videos`

**cURL Sample:**
```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Authorization: Bearer <ADMIN_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Blade Runner 2049",
    "director": "Denis Villeneuve",
    "genre": "Sci-Fi",
    "available": true
  }'
```

---

#### Update Video
`PUT /api/videos/{id}`

**cURL Sample:**
```bash
curl -X PUT http://localhost:8080/api/videos/1 \
  -H "Authorization: Bearer <ADMIN_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Inception (4K Remaster)",
    "director": "Christopher Nolan",
    "genre": "Sci-Fi",
    "available": true
  }'
```

---

#### Delete Video
`DELETE /api/videos/{id}`

**cURL Sample:**
```bash
curl -X DELETE http://localhost:8080/api/videos/1 \
  -H "Authorization: Bearer <ADMIN_JWT_TOKEN>"
```

---

## Error Handling & HTTP Status Codes

| HTTP Status | Error Type | Scenario |
| :--- | :--- | :--- |
| `400 Bad Request` | Constraint / Validation | Exceeding 2 active rentals, renting unavailable video, validation error |
| `401 Unauthorized` | Authentication Failure | Missing, expired, or invalid JWT Bearer token |
| `403 Forbidden` | Authorization Failure | `CUSTOMER` attempting to execute `ADMIN` operations |
| `404 Not Found` | Entity Not Found | Non-existent Video or User ID |
| `409 Conflict` | Resource Conflict | Registering an email that is already in use |
| `500 Internal Server Error`| Server Error | Unexpected internal server error |

---

## Database Configuration & Setup

### 1. MySQL Setup
```sql
CREATE DATABASE IF NOT EXISTS rentvideo;
```

### 2. Environment Variables (Optional)
| Environment Variable | Default Value | Description |
| :--- | :--- | :--- |
| `DB_HOST` | `localhost` | MySQL host address |
| `DB_PORT` | `3306` | MySQL port |
| `DB_NAME` | `rentvideo` | Database name |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | `root` | Database password |
| `JWT_SECRET` | `404E635266556...` | 256-bit secret key for signing JWTs |
| `PORT` | `8080` | Server HTTP port |

---

## How to Run the Application

```bash
# Run application
mvn spring-boot:run

# With custom MySQL credentials:
DB_USERNAME=your_username DB_PASSWORD=your_password mvn spring-boot:run
```

---

## Running Automated Tests

Run the full automated test suite (uses embedded in-memory H2 database):
```bash
mvn test
```

---

## Postman Collection

Import [`RentVideo_API.postman_collection.json`](file:///Users/yashverma/Desktop/rent-video/RentVideo_API.postman_collection.json) in Postman to test all JWT auth flows, rental lifecycles, and RBAC scenarios directly.
