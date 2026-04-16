# hotel-management

- Designed and implemented a spring boot hotel-management application with jwt-based auth (access + refresh token), blacklisted token
- Implemented role-based access control
- Spring jpa auditing with hibernate envers
- Email verified 
- Forgot password
- Booking confirmation in mail

# Modules

- Backend: Java 21, Spring Boot, Spring Security, JWT
- Security: JWT, Access Toke, Refresh Token, Role-Based Access Control, Rate limit with bucket4j + redis
- Email: JavaMail (Brevo SMTP), thymeleaf
- Database: PostgreSQL, Redis
- Build Tool: Maven, Open Api Swagger for documentation
- Spring Jpa Pagination, Sorting and Filtering with Specification
- Docker: Docker compose and docker file for application, postgres and redis

 ```json
    // User Registration: POST http://localhost:4040/api/v1/users/auth/register
  {
    "firstName": "Kishor",
    "lastName": "Pandey",
    "email": "kishorpandey981@gmail.com",
    "password": "Kishor@2233#",
    "phoneNumber": "9865434567"
  } 
    // User Login: POST http://localhost:4040/api/v1/users/auth/login
  {
    "username": "kishorpandey981@gmail.com",
    "password": "Kishor@2233#"
  }