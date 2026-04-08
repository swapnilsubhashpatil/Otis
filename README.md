# RIWI Platform - Library and Digital Resource Subscription

RIWI is a full-stack platform for managing library operations and digital resource subscriptions.

It includes:

- JWT-based authentication
- Membership plans and renewals
- Book borrow/return/reservation workflows
- Digital resource access logging
- Transaction and dashboard modules

## Tech Stack

- Frontend: React, Vite, TypeScript, Tailwind CSS
- Backend: Spring Boot 3, Java 17, Spring Security, JWT, Flyway
- Database: PostgreSQL

## Project Structure

```text
FSD/
  backend/
  frontend/
  plan.md
  README.md
```

## Prerequisites

Install these before running:

- Node.js 18+
- npm 9+
- Java 17
- Maven 3.9+
- PostgreSQL 16+ (18 also works)

## 1. Database Setup (PostgreSQL)

Open a terminal and create the database:

```powershell
"C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -U postgres -d postgres -c "CREATE DATABASE fsd"
```

If your PostgreSQL is installed in a different version folder, adjust the path accordingly.

Backend database configuration currently used:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fsd
spring.datasource.username=postgres
spring.datasource.password=swapnilpatil
spring.jpa.properties.hibernate.default_schema=public
```

Equivalent URI form:

```text
postgresql://postgres:swapnilpatil@localhost:5432/fsd?schema=public
```

## 2. Backend Setup and Run

From the workspace root:

```powershell
cd backend
mvn -v
mvn spring-boot:run
```

If `mvn` is not recognized in the current terminal, run Maven with absolute path:

```powershell
& "C:\Users\patil\tools\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
```

Backend will run at:

```text
http://localhost:8080
```

Flyway migrations are applied automatically on startup.

## 3. Frontend Setup and Run

In a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Frontend will run at:

```text
http://localhost:5173
```

## 4. How to Use

1. Start PostgreSQL.
2. Start backend (`backend` folder).
3. Start frontend (`frontend` folder).
4. Open the frontend URL.
5. Register a user or login with existing credentials.
6. Use modules: dashboard, memberships, books, resources, transactions.

## 5. Common Issues

### Maven not found

Use:

```powershell
& "C:\Users\patil\tools\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
```

Then restart terminal after updating PATH.

### Port 8080 already in use

Find process:

```powershell
netstat -ano | findstr :8080
```

Kill process:

```powershell
taskkill /PID <PID> /F
```

Or run backend on another port:

```powershell
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Database does not exist

Error example: `FATAL: database "fsd" does not exist`

Fix: create database `fsd` and start backend again.

## 6. API Base Paths

- `/api/auth`
- `/api/memberships`
- `/api/books`
- `/api/resources`
- `/api/transactions`
- `/api/dashboard`

## 7. Implementation Plan

Detailed architecture, schema, and milestones are in [plan.md](plan.md).
