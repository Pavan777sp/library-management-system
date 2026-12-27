# Library Management System — Full Stack

A migration of the supplied Core Java Library Management System into a React + Spring Boot + MySQL application.

## Stack
- Java 21, Spring Boot 3.5.7, Maven
- Spring Web, Spring Data JPA, Hibernate, Spring Security
- JWT (JJWT), BCrypt, Bean Validation
- MySQL 8+
- React 18, Vite, React Router, Axios, Bootstrap 5

## Features
- Book CRUD and search, with multiple-copy availability
- Library member registration and management
- Admin/user accounts and role-based API protection
- Issue and return transactions
- 14-day borrowing period and ₹5 per overdue day
- Borrowing history and pending fine view
- Centralized API errors and DTO validation

## Requirements
- JDK 21+
- Maven 3.9+
- Node.js 20+
- MySQL 8+

## 1. Create database
Run in MySQL Workbench:

```sql
CREATE DATABASE library_management
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

## 2. Configure backend
In `backend/src/main/resources/application.properties`, use environment variables or edit the local development defaults.

PowerShell:
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$env:JWT_SECRET = "replace-with-a-random-secret-at-least-32-bytes-long"
$env:ADMIN_EMAIL = "admin@library.local"
$env:ADMIN_PASSWORD = "ChangeThisAdminPassword123!"
```

Linux/macOS:
```bash
export DB_USERNAME=root
export DB_PASSWORD='YOUR_MYSQL_PASSWORD'
export JWT_SECRET='replace-with-a-random-secret-at-least-32-bytes-long'
export ADMIN_EMAIL='admin@library.local'
export ADMIN_PASSWORD='ChangeThisAdminPassword123!'
```

The backend creates tables on first startup using Hibernate `ddl-auto=update`. For production, replace this with Flyway/Liquibase migrations and set `ddl-auto=validate`.

## 3. Run backend
```bash
cd backend
mvn spring-boot:run
```
API base URL: `http://localhost:8080/api`

On first startup, an ADMIN account is created from `ADMIN_EMAIL` and `ADMIN_PASSWORD` if that email does not already exist. Change the default password immediately. Admin bootstrap is configurable and should not be exposed in production.

## 4. Run frontend
Open another terminal:
```bash
cd frontend
npm install
npm run dev
```
Open the Vite URL printed in the terminal (normally `http://localhost:5173`).

The frontend sends JWT in the Authorization header. For production deployment, prefer a carefully configured HTTP-only secure cookie/BFF architecture, HTTPS, strict CORS, rate limiting and secret management.

## API overview
| Method | Endpoint | Role |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/books` | ADMIN, USER |
| GET | `/api/books/{id}` | ADMIN, USER |
| POST/PUT/DELETE | `/api/books...` | ADMIN |
| GET/POST/PUT/DELETE | `/api/users...` | ADMIN |
| POST | `/api/issues` | ADMIN |
| PUT | `/api/issues/{id}/return` | ADMIN |
| GET | `/api/issues` | ADMIN |
| GET | `/api/users/{id}/issues` | ADMIN or that USER |
| GET | `/api/users/{id}/fines` | ADMIN or that USER |
| GET | `/api/dashboard` | ADMIN |

## Important business rules
- Due date = issue date + 14 days.
- Fine = overdue days × ₹5.
- No fine before or on the due date.
- Issue/return operations are transactional and book rows are pessimistically locked.
- A book record represents a title/edition and tracks total and available physical copies.
- User/member records with borrowing history are deactivated rather than physically deleted.

## Existing Core Java migration notes
The original archive's service classes and rules informed this application:
- `FineCalculator`: 14-day loan and ₹5/day rule retained.
- `BookService`: search and issued-book deletion restriction retained.
- `UserService`: safe deletion semantics strengthened to preserve history.
- `LibraryService`: issue/return flow retained and moved into transactional services.
- `FileRepository`: replaced at runtime by MySQL/JPA.

The supplied `library_data.dat` has not been automatically imported. Java serialization migration must be run as a separately verified one-time operation against a backup of the exact original classes and file. Do not deserialize untrusted files.

## Tests
```bash
cd backend
mvn test
```

## Security notes
This is a portfolio/development baseline, not a production security certification. Before production: use HTTPS, rotate secrets, add refresh-token/session revocation, rate limiting, audit logs, DB migrations, backups, CSP, monitoring, and review account lifecycle policies.
