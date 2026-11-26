# Digital Banking

A full-stack educational banking application with five functional areas: Authentication & Security, Customer Profile, Account Management, Transactions, and Admin Dashboard & Integration.

## Technology
Java 17, Spring Boot 3.5.6, Maven, Spring Security, BCrypt, JWT for REST API authentication, Spring Data JPA/Hibernate, MySQL, Thymeleaf, Bean Validation and Swagger/OpenAPI.

## Run locally
1. Install JDK 17+ and MySQL 8+.
2. Create database (or let `createDatabaseIfNotExist=true` create it).
3. Edit `src/main/resources/application.properties` and set `spring.datasource.password`.
4. From the directory containing `pom.xml`, run `mvn clean install`.
5. Run `mvn spring-boot:run`.
6. Open http://localhost:8080/register.

## Admin
Register a normal account, then run:
```sql
UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';
```
Sign out and sign in again. Admin pages are under `/admin/dashboard`.

## Forgot password demo
The recovery flow returns a one-time demo token on screen. This is intentionally for local demonstration only. A real deployment must send a short-lived reset link through email, store hashed tokens with expiry in the database, and never expose tokens in an API response.

## REST API
- POST `/api/auth/register`
- POST `/api/auth/login` (returns JWT)
- POST `/api/auth/forgot-password` (demo only)
- POST `/api/auth/reset-password`
- POST `/api/accounts` and GET `/api/accounts`
- POST `/api/transfers`
- Swagger UI: `/swagger-ui/index.html`

The browser UI uses Spring Security form login and Thymeleaf session authentication. REST APIs accept Bearer JWTs. Swagger can be used to test the API endpoints.

## Important
This is a learning/demo project, not a production banking system. Before production use, add email delivery and persisted expiring reset tokens, robust audit trails, database row locking/optimistic locking for concurrent balances, rate limiting, stronger account-number generation, comprehensive tests, monitoring, secrets management, and a security review.
