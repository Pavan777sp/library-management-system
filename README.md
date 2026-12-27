# 📚 Library Management System

A full-stack **Library Management System** built by upgrading an existing Core Java application into a modern web application using **Java, Spring Boot, React, and MySQL**.

The application helps administrators manage books, library members, book issues, returns, and overdue fines. Library members can browse the catalogue, view their borrowing history, and track pending fines.

<p align="center">
  <strong>Java 21 • Spring Boot • React • MySQL • Spring Security • JWT</strong>
</p>

## 🔗 Repository

**GitHub:** https://github.com/Pavan777sp/library-management-system

## ✨ Features

### 👨‍💼 Admin Features
- Admin login with secure authentication.
- Dashboard displaying library statistics.
- Add, update, search, and manage books.
- Manage library members.
- Issue books to registered members.
- Process book returns.
- Automatically calculate overdue fines.
- View complete borrowing history.
- Track book availability and active issues.

### 👤 Member Features
- Register and log in to an account.
- Browse and search the book catalogue.
- View book availability.
- Access personal borrowing history.
- Check pending overdue fines.
- View issue dates, due dates, and return status.

### 🔐 Security Features
- Spring Security authentication and authorization.
- JWT-based authentication.
- BCrypt password hashing.
- Role-based access control (ADMIN and USER).
- Protected REST API endpoints.
- Input validation and centralized exception handling.

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React 18, JavaScript, Bootstrap 5, CSS |
| Build Tool | Vite |
| Backend | Java 21, Spring Boot 3.5.7 |
| API | Spring Web, REST API |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL 8+ |
| ORM | Spring Data JPA, Hibernate |
| Dependency Management | Maven |
| HTTP Client | Axios |
| Testing | JUnit, Spring Boot Test |

## 🏗️ Application Architecture

The application follows a layered architecture. React communicates with the Spring Boot REST API, which handles business logic, security, and database operations.

```mermaid
flowchart TD
    A[React Frontend] -->|HTTP / REST API| B[Spring Boot Backend]
    B --> C[Spring Security + JWT]
    C --> D[Controller Layer]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(MySQL Database)]
    E --> H[Fine Calculation]
```

### Backend Layers

- **Controller Layer:** Handles HTTP requests and API responses.
- **Service Layer:** Implements business logic and library operations.
- **Repository Layer:** Communicates with MySQL through Spring Data JPA.
- **Entity Layer:** Defines database entities.
- **Security Layer:** Handles JWT authentication and authorization.
- **DTO Layer:** Transfers validated request and response data.

## 📂 Project Structure

```text
library-management-system/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/library/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── security/
│   │   │   │   ├── service/
│   │   │   │   └── LibraryManagementApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── api.js
│   │   ├── main.jsx
│   │   └── styles.css
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── database/
│   └── schema.sql
│
├── migration-reference/
│   └── original-core-java-project.zip
│
├── .gitignore
└── README.md
```

## ⚙️ Installation and Setup

Follow these steps to run the project locally.

### 1. Prerequisites

Install the following software:

- [Java JDK 21](https://www.oracle.com/java/technologies/downloads/)
- [Apache Maven 3.9+](https://maven.apache.org/download.cgi)
- [Node.js 20+](https://nodejs.org/)
- [MySQL 8+](https://dev.mysql.com/downloads/installer/)
- [Git](https://git-scm.com/downloads)

Verify the installations:

```bash
java -version
mvn -version
node -v
npm -v
git --version
```

### 2. Clone the Repository

```bash
git clone https://github.com/Pavan777sp/library-management-system.git
```

Navigate into the project:

```bash
cd library-management-system
```

### 3. Configure MySQL Database

Open MySQL Workbench or MySQL Command Line and execute:

```sql
CREATE DATABASE library_management
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

The database schema reference is available in:

`database/schema.sql`

Hibernate creates or updates the application tables automatically during development.

### 4. Configure Backend Environment Variables

The backend uses environment variables for database credentials, JWT configuration, and administrator account setup.

**Windows PowerShell:**

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"

$env:JWT_SECRET = "YOUR_BASE64_ENCODED_SECRET"

$env:ADMIN_EMAIL = "admin@library.local"
$env:ADMIN_PASSWORD = "YOUR_STRONG_ADMIN_PASSWORD"
```

Replace the example values with your own credentials. Generate a strong Base64-encoded JWT secret before starting the application.

**Linux / macOS:**

```bash
export DB_USERNAME=root
export DB_PASSWORD='YOUR_MYSQL_PASSWORD'
export JWT_SECRET='YOUR_BASE64_ENCODED_SECRET'
export ADMIN_EMAIL='admin@library.local'
export ADMIN_PASSWORD='YOUR_STRONG_ADMIN_PASSWORD'
```

Do not commit real passwords, JWT secrets, or other credentials to GitHub.

### 5. Run the Spring Boot Backend

Open a terminal in the project root:

```bash
cd backend
```

Start the application:

```bash
mvn spring-boot:run
```

Backend API:

```text
http://localhost:8080/api
```

On startup, the application can create an administrator account using the configured `ADMIN_EMAIL` and `ADMIN_PASSWORD` if the account does not already exist.

### 6. Run the React Frontend

Open another terminal in the project root:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open the URL printed by Vite. The default is:

```text
http://localhost:5173
```

The frontend uses the backend URL `http://localhost:8080/api` by default. To change it, create a `frontend/.env` file:

```env
VITE_API_URL=http://localhost:8080/api
```

Restart the Vite server after changing environment variables.

## 📋 API Endpoints

The backend exposes REST APIs for authentication, books, members, borrowing operations, and dashboard information.

| HTTP Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/books` | ADMIN / USER |
| GET | `/api/books/{id}` | ADMIN / USER |
| POST | `/api/books` | ADMIN |
| PUT | `/api/books/{id}` | ADMIN |
| DELETE | `/api/books/{id}` | ADMIN |
| GET | `/api/users` | ADMIN |
| POST | `/api/users` | ADMIN |
| PUT | `/api/users/{id}` | ADMIN |
| DELETE | `/api/users/{id}` | ADMIN |
| POST | `/api/issues` | ADMIN |
| GET | `/api/issues` | ADMIN |
| PUT | `/api/issues/{id}/return` | ADMIN |
| GET | `/api/users/{id}/issues` | ADMIN / Own USER |
| GET | `/api/users/{id}/fines` | ADMIN / Own USER |
| GET | `/api/dashboard` | ADMIN |

**Note:** Protected endpoints require a valid JWT access token in the Authorization header:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

## 📖 Library Business Rules

The application implements the following borrowing and fine calculation rules:

| Rule | Description |
|---|---|
| Borrowing Period | 14 days |
| Fine Per Day | ₹5 |
| Fine Before Due Date | ₹0 |
| Fine On Due Date | ₹0 |
| Fine After Due Date | ₹5 × Overdue Days |

### Fine Calculation Example

Suppose a member borrows a book and the due date is 15 January.

If the book is returned on 18 January:

```text
Overdue Days = 3

Fine = 3 × ₹5

Total Fine = ₹15
```

The fine is calculated based on the actual overdue period.

### Additional Business Rules

- Book availability is tracked using total and available copies.
- A book cannot be issued when no copies are available.
- Issue and return operations use transactional database operations.
- Book records with borrowing history are deactivated instead of physically deleted.
- Member records with borrowing history are deactivated to preserve historical records.

## 🧪 Testing

The backend includes a unit test for the fine calculation logic.

Run the backend tests:

```bash
cd backend
mvn test
```

Build the React frontend:

```bash
cd frontend
npm run build
```

## 🔄 Migration from Core Java

This project started as a Core Java Library Management System and was upgraded into a full-stack web application.

| Original Implementation | Updated Implementation |
|---|---|
| Core Java | Java 21 + Spring Boot |
| Console-based interaction | React web interface |
| File-based persistence | MySQL database |
| FileRepository | Spring Data JPA |
| Service classes | Spring Boot service layer |
| Java exception handling | Centralized REST exception handling |
| Manual user operations | JWT authentication and role-based access |

The original Core Java project is preserved in:

`migration-reference/original-core-java-project.zip`

**Data migration note:** The original serialized `library_data.dat` file has not been automatically imported into MySQL. Existing records require a separately verified migration process.

## 🔒 Security Considerations

This project implements JWT authentication, BCrypt password hashing, and role-based API access.

For production deployment, additional security measures should be implemented, including:

- HTTPS configuration.
- Secure secret management and secret rotation.
- Refresh-token/session revocation.
- API rate limiting.
- Database backup and recovery.
- Audit logging and monitoring.
- Production database migrations using Flyway or Liquibase.
- Secure HTTP-only cookie or BFF-based authentication architecture.

The current configuration is intended as a development and portfolio baseline, not a production security certification.

## 🚀 Future Enhancements

Potential improvements for future versions:

- Book reservation functionality.
- Email notifications for due dates and overdue books.
- Advanced search and filtering.
- Pagination and sorting.
- Fine payment integration.
- Export borrowing reports to PDF or Excel.
- Docker-based deployment.
- Cloud deployment using AWS.
- Automated CI/CD pipeline.

## 👨‍💻 Author

**Pavan S P**

- GitHub: [Pavan777sp](https://github.com/Pavan777sp)
- LinkedIn: [Pavan S P](https://www.linkedin.com/in/pavan-s-p77)
- LeetCode: [Pavan S P](https://leetcode.com/u/Pavan_S_P/)

## ⭐ Support

If you find this project useful or interesting, consider giving the repository a ⭐ on GitHub.

---

**Built with Java, Spring Boot, React, and MySQL.**
