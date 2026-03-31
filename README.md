# hotel-management

- Designed and implemented a spring boot hotel-management application with jwt-based auth (access + refresh token)
- Implemented role-based access control
- Spring jpa auditing and email verified by user

# Modules
- Backend: Java 21, Spring Boot, Spring Security, JWT
- Security: JWT, Refresh Token, Role-Based Access Control
- Email: JavaMail (Brevo SMTP), thymeleaf
- Database: Postgresql
- Build Tool: Maven, Open Api Swagger for documentation
- Spring Jpa Pagination, Sorting and Filtering with Specification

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