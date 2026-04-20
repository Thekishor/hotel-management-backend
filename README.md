# Hotel Management System

A backend application built using spring Boot that provides secure user authentication, booking management, and email-based workflows. 
The system implements modern security practices including JWT authentication, token management, and rate limiting.

---

## Features
- JWT-based Authentication (Access + Refresh Token)
- Token Blacklisting (Logout Security)
- Role-Based Access Control (RBAC)
- Email Verification
- Forgot Password Flow
- Booking Confirmation via Email
- Rate Limiting using Bucket4j + Redis
- Spring JPA Auditing with Hibernate Envers
- Pagination, Sorting, and Filtering (JPA)

---

## Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA

### Security
- JWT (Access Token, Refresh Token)
- Role-Based Access Control
- Redis (Token Blacklisting + Rate Limiting)

### Database
- PostgreSQL
- Redis

### Email
- JavaMail (Brevo SMTP)
- Thymeleaf (Email Templates)

### Tools and Documentation
- Maven
- Swagger (OpenAPI)

### DevOps
- Docker
- Docker Compose

---

## Architecture

The application follows a layered architecture:

- Controller Layer -> Handles HTTP requests
- Service Layer -> Business logic
- Repository Layer -> Database interaction
- Security Layer -> JWT, filters, RBAC
- Cache Layer -> Redis (rate limiting, token store and blacklist)

---

## API Endpoints

### Register User
**POST** `{{base_url}}/api/v1/users/auth/register`

```json
{
    "fullName": "Kishor Pandey",
    "email": "example@gmail.com",
    "phoneNumber": "9865434567",
    "password": "Password@123"
}
```
---

### Login User
**POST** `{{base_url}}/api/v1/users/auth/login`

```json
{
  "username": "example@gmail.com",
  "password": "Password@123"
}
```

