# Todo CRUD Application

A Spring Boot REST API for managing users and their todos with support for both H2 (in-memory) and MySQL databases. Built using Spring JDBC with JdbcTemplate and RowMapper pattern instead of JPA/Hibernate.

## Features

- Complete CRUD operations for users and todos
- One-to-many relationship: Users can have multiple todos
- Spring JDBC with JdbcTemplate (no JPA/Hibernate)
- Custom RowMapper for result set mapping
- H2 database for local development
- MySQL database support via Docker
- RESTful API endpoints
- Email validation and duplicate checking
- Input validation and error handling
- Comprehensive unit tests (29 tests)

## Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use included Maven wrapper)
- Docker and Docker Compose (for MySQL)

## Quick Start

### Running with H2 (Default)

The application uses H2 in-memory database by default and includes sample seed data:

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080` with pre-loaded test data:
- **5 sample users** (John Doe, Jane Smith, Bob Johnson, Alice Williams, Charlie Brown)
- **16 sample todos** (assigned to various users, including some unassigned)

Access H2 Console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:tododb`
- Username: `sa`
- Password: (leave empty)

### Running with MySQL (Docker)

1. Start MySQL container:
```bash
docker-compose up -d
```

2. Run the application with MySQL profile:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

To stop MySQL:
```bash
docker-compose down
```

To remove MySQL data:
```bash
docker-compose down -v
```

## API Endpoints

### User Endpoints

#### Get All Users
```bash
GET /api/users
```

#### Get User by ID
```bash
GET /api/users/{id}
```

#### Create User
```bash
POST /api/users
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "department": "Engineering"
}
```

#### Update User
```bash
PUT /api/users/{id}
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@example.com",
  "department": "Sales"
}
```

#### Delete User
```bash
DELETE /api/users/{id}
```

#### Get User by Email
```bash
GET /api/users/email/{email}
```

#### Get Users by Department
```bash
GET /api/users/department/{department}
```

#### Get All Todos for a User
```bash
GET /api/users/{id}/todos
```

#### Get User Todos by Status
```bash
GET /api/users/{id}/todos/status/{completed}
# Example: GET /api/users/1/todos/status/false (get incomplete todos)
```

### Todo Endpoints

#### Get All Todos
```bash
GET /api/todos
```

### Get Todo by ID
```bash
GET /api/todos/{id}
```

### Create Todo
```bash
POST /api/todos
Content-Type: application/json

{
  "title": "My Todo",
  "description": "Todo description",
  "completed": false
}
```

### Update Todo
```bash
PUT /api/todos/{id}
Content-Type: application/json

{
  "title": "Updated Title",
  "description": "Updated description",
  "completed": true
}
```

### Delete Todo
```bash
DELETE /api/todos/{id}
```

### Toggle Todo Completion
```bash
PATCH /api/todos/{id}/toggle
```

### Get Todos by Status
```bash
GET /api/todos/status/{completed}
# Example: GET /api/todos/status/true (get completed todos)
```

### Search Todos by Title
```bash
GET /api/todos/search?title={searchTerm}
# Example: GET /api/todos/search?title=meeting
```

## Example Usage with curl

### User Operations

#### Create a user
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john.doe@example.com","department":"Engineering"}'
```

#### Get all users
```bash
curl http://localhost:8080/api/users
```

#### Get user's todos
```bash
curl http://localhost:8080/api/users/1/todos
```

#### Update a user
```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Smith","email":"john.smith@example.com","department":"Sales"}'
```

### Todo Operations

#### Create a todo
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy groceries","description":"Milk, eggs, bread"}'
```

### Get all todos
```bash
curl http://localhost:8080/api/todos
```

### Update a todo
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy groceries","description":"Milk, eggs, bread, cheese","completed":true}'
```

### Toggle completion
```bash
curl -X PATCH http://localhost:8080/api/todos/1/toggle
```

### Delete a todo
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

## Running Tests

### Run all tests
```bash
./mvnw test
```

### Run specific test class
```bash
./mvnw test -Dtest=TodoServiceTest
```

## Building the Application

### Build JAR file
```bash
./mvnw clean package
```

### Run the built JAR
```bash
java -jar target/web-mysqldemo-0.0.1-SNAPSHOT.jar
```

### Run with MySQL profile
```bash
java -jar target/web-mysqldemo-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql
```

## Project Structure

```
src/
├── main/
│   ├── java/com/swiftbeard/web_mysqldemo/
│   │   ├── controller/     # REST controllers (UserController, TodoController)
│   │   ├── dao/            # DAOs using JdbcTemplate & RowMapper
│   │   ├── entity/         # Plain POJOs (User, Todo)
│   │   ├── service/        # Business logic (UserService, TodoService)
│   │   └── WebMysqldemoApplication.java
│   └── resources/
│       ├── application.yaml    # Application configuration
│       ├── schema-h2.sql       # H2 database schema (users, todos)
│       └── schema-mysql.sql    # MySQL database schema (users, todos)
└── test/
    └── java/com/swiftbeard/web_mysqldemo/
        └── service/        # Unit tests (29 tests)
```

## Seed Data

The application includes sample data that is automatically loaded on startup for testing purposes:

### Users (5)
1. **John Doe** - Engineering (3 todos)
2. **Jane Smith** - Marketing (3 todos)
3. **Bob Johnson** - Engineering (3 todos)
4. **Alice Williams** - Sales (3 todos)
5. **Charlie Brown** - HR (2 todos)

### Todos (16)
- 14 todos assigned to various users
- 2 unassigned todos (userId = null)
- Mix of completed and incomplete tasks

The seed data is defined in:
- `src/main/resources/data-h2.sql` for H2 database
- `src/main/resources/data-mysql.sql` for MySQL database

## Database Configuration

The application supports two database profiles:

- **h2** (default): In-memory database, perfect for development and testing
- **mysql**: MySQL database via Docker, for production-like environment

Switch profiles using:
```bash
--spring.profiles.active=mysql
```

Or set in `application.yaml`:
```yaml
spring:
  profiles:
    active: mysql
```

## Technology Stack

- Spring Boot 3.5.7
- Spring JDBC (JdbcTemplate)
- H2 Database
- MySQL 8.0
- Maven
- JUnit 5 & Mockito

## Architecture

This application uses **Spring JDBC** instead of JPA/Hibernate:

### Data Model
- **User**: firstName, lastName, email (unique), department
- **Todo**: title, description, completed, userId (foreign key)
- **Relationship**: One User has many Todos (one-to-many)

### Implementation Details
- **UserDao & TodoDao**: Data access using `JdbcTemplate` for SQL execution
- **UserRowMapper & TodoRowMapper**: Implement `org.springframework.jdbc.core.RowMapper` for mapping ResultSet to objects
- **No JPA annotations**: Entities are plain POJOs without `@Entity`, `@Table`, or `@Column`
- **SQL Schema Files**: Database schema with foreign keys managed via `schema-h2.sql` and `schema-mysql.sql`
- **Manual timestamp management**: Created and updated timestamps are handled in the DAO layer
- **Email validation**: Regex-based email validation in UserService
- **Duplicate prevention**: Email uniqueness enforced at database and service layers
