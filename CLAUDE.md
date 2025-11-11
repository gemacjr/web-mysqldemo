# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 3.5.7 application for managing Users and their Todos using Java 17 with REST API endpoints. The project demonstrates MySQL integration and includes support for both MySQL (via Docker) and H2 (in-memory) databases. It follows a layered architecture with entity, DAO, service, and controller layers.

**Base Package:** `com.swiftbeard.web_mysqldemo`
**Note:** Original package name 'com.swiftbeard.web-mysqldemo' is invalid; the underscore version is used instead.

## Application Architecture

The application follows Spring Boot best practices with a clear separation of concerns:

- **Entity Layer** (`entity/`): Plain POJOs representing domain objects (User, Todo)
- **DAO Layer** (`dao/`): JDBC data access using JdbcTemplate and RowMapper
- **Service Layer** (`service/`): Business logic and transaction management
- **Controller Layer** (`controller/`): REST API endpoints and request handling

### Data Model
- **User**: Has firstName, lastName, email (unique), department
- **Todo**: Has title, description, completed status, and userId (foreign key)
- **Relationship**: One User can have many Todos (one-to-many)

The application uses Spring JDBC instead of JPA/Hibernate:
- `UserRowMapper` and `TodoRowMapper` implement `org.springframework.jdbc.core.RowMapper` for mapping result sets
- `UserDao` and `TodoDao` use `JdbcTemplate` for database operations
- Timestamps (createdAt, updatedAt) are managed in the DAO layer
- SQL schema files define the database structure with foreign key constraints
- Email validation and uniqueness checking in UserService

## Build and Run Commands

### Building the Application
```bash
# Build using Maven wrapper
./mvnw clean package

# Build without running tests
./mvnw clean package -DskipTests
```

### Running the Application
```bash
# Run with H2 (default, in-memory database)
./mvnw spring-boot:run

# Run with MySQL (requires Docker)
docker-compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql

# Access H2 Console (when using H2 profile)
# URL: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:tododb
# Username: sa
# Password: (empty)
```

### Testing
```bash
# Run all tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=WebMysqldemoApplicationTests

# Run tests with coverage
./mvnw clean test jacoco:report
```

### Cleaning Build Artifacts
```bash
# Clean target directory
./mvnw clean
```

## Project Structure

- **Main Application:** `src/main/java/com/swiftbeard/web_mysqldemo/WebMysqldemoApplication.java`
- **Entity Layer:** `src/main/java/com/swiftbeard/web_mysqldemo/entity/`
- **DAO Layer:** `src/main/java/com/swiftbeard/web_mysqldemo/dao/` (JdbcTemplate & RowMapper)
- **Service Layer:** `src/main/java/com/swiftbeard/web_mysqldemo/service/`
- **Controller Layer:** `src/main/java/com/swiftbeard/web_mysqldemo/controller/`
- **Configuration:** `src/main/resources/application.yaml`
- **SQL Schemas:** `src/main/resources/schema-h2.sql` and `schema-mysql.sql`
- **Seed Data:** `src/main/resources/data-h2.sql` and `data-mysql.sql` (sample users and todos)
- **Tests:** `src/test/java/com/swiftbeard/web_mysqldemo/`

## REST API Endpoints

### User Endpoints (`/api/users`)
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create new user (requires JSON body with firstName, lastName, email, department)
- `PUT /api/users/{id}` - Update user (requires JSON body)
- `DELETE /api/users/{id}` - Delete user
- `GET /api/users/email/{email}` - Get user by email
- `GET /api/users/department/{department}` - Get users by department
- `GET /api/users/{id}/todos` - Get all todos for a user
- `GET /api/users/{id}/todos/status/{completed}` - Get user's todos by completion status

### Todo Endpoints (`/api/todos`)
- `GET /api/todos` - Get all todos
- `GET /api/todos/{id}` - Get todo by ID
- `POST /api/todos` - Create new todo (requires JSON body with title, optional userId)
- `PUT /api/todos/{id}` - Update todo (requires JSON body)
- `DELETE /api/todos/{id}` - Delete todo
- `PATCH /api/todos/{id}/toggle` - Toggle todo completion status
- `GET /api/todos/status/{completed}` - Get todos by completion status (true/false)
- `GET /api/todos/search?title={term}` - Search todos by title

## Database Configuration

The project includes dependencies for both MySQL and H2 databases:
- **MySQL Connector** (runtime scope) - for production/development with actual MySQL database
- **H2 Database** (runtime scope) - for testing and rapid prototyping

### Database Profiles

Two profiles are configured in `application.yaml`:

1. **h2** (default): In-memory H2 database
   - JDBC URL: `jdbc:h2:mem:tododb`
   - Console enabled at `/h2-console`
   - Ideal for development and testing

2. **mysql**: MySQL database via Docker
   - JDBC URL: `jdbc:mysql://localhost:3306/tododb`
   - Credentials: `todouser` / `todopassword`
   - Managed via `docker-compose.yml`

### Docker MySQL Setup

Start MySQL: `docker-compose up -d`
Stop MySQL: `docker-compose down`
Remove data: `docker-compose down -v`

## Spring Boot Configuration

- **Spring Boot Version:** 3.5.7
- **Java Version:** 17
- **Web Framework:** Spring Web (MVC/REST)
- **Data Access:** Spring JDBC with JdbcTemplate

Configuration is managed through `application.yaml` in `src/main/resources/`. Use Spring profiles to manage different environments.

SQL schema initialization is configured via `spring.sql.init` properties and uses platform-specific schema files.

### Seed Data for Testing
The application automatically loads sample data on startup from `data-h2.sql` or `data-mysql.sql`:
- 5 users across different departments (Engineering, Marketing, Sales, HR)
- 16 todos with various completion states
- Demonstrates one-to-many relationship with some todos assigned to users and some unassigned

## Development Notes

### Adding New Dependencies
Add dependencies to `pom.xml` and run `./mvnw dependency:resolve` to download them.

### Creating New Components
Follow Spring Boot conventions:
- Controllers in `com.swiftbeard.web_mysqldemo.controller`
- Services in `com.swiftbeard.web_mysqldemo.service`
- DAOs in `com.swiftbeard.web_mysqldemo.dao` (using JdbcTemplate)
- Entities in `com.swiftbeard.web_mysqldemo.entity` (Plain POJOs)
- RowMappers in `com.swiftbeard.web_mysqldemo.dao` (implementing `RowMapper<T>`)
- DTOs in `com.swiftbeard.web_mysqldemo.dto`

### Important Notes

- Input validation is performed at the service layer
- All operations are transactional via `@Transactional` annotation
- Timestamps (createdAt, updatedAt) are managed in the DAO layer
- DAO layer uses JdbcTemplate for all database operations
- TodoRowMapper implements `org.springframework.jdbc.core.RowMapper` for result set mapping
- Database schema is managed via SQL files (schema-h2.sql, schema-mysql.sql)
- Error handling returns appropriate HTTP status codes (400, 404, etc.)
- No JPA/Hibernate annotations - using pure JDBC approach
