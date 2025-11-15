# Task Management System

A RESTful API for managing tasks, categories, and users built with Spring Boot.

## Features

- **Complete CRUD operations** for Tasks, Categories, and Users
- **Input validation** with Jakarta Bean Validation
- **Global exception handling** with custom error responses
- **API documentation** with Swagger/OpenAPI
- **Comprehensive testing** with unit and integration tests
- **Docker support** for easy deployment
- **PostgreSQL database** support for production
- **H2 in-memory database** for development

## Technologies

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (Development)
- **PostgreSQL** (Production)
- **ModelMapper** for DTO mapping
- **Springdoc OpenAPI** for API documentation
- **JUnit 5 & Mockito** for testing
- **Docker & Docker Compose**
- **Maven** for dependency management

## Project Structure

```
task-management/
├── src/
│   ├── main/
│   │   ├── java/org/example/taskmanagement/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── exception/       # Custom exceptions & handlers
│   │   │   ├── repository/      # Spring Data repositories
│   │   │   ├── service/         # Business logic
│   │   │   └── TaskManagementApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-prod.properties
│   └── test/
│       └── java/org/example/taskmanagement/
│           ├── controller/      # Integration tests
│           └── service/         # Unit tests
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker & Docker Compose (optional)

### Running Locally

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd task-management
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

### Running with Docker

1. **Build and run with Docker Compose**
   ```bash
   docker-compose up --build
   ```

This will start:
- PostgreSQL database on port 5432
- Application on port 8080

## API Documentation

Once the application is running, access the Swagger UI at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs JSON**: http://localhost:8080/api-docs

## API Endpoints

### Users
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/username/{username}` - Get user by username
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Categories
- `GET /api/categories` - Get all categories
- `GET /api/categories/{id}` - Get category by ID
- `POST /api/categories` - Create new category
- `PUT /api/categories/{id}` - Update category
- `DELETE /api/categories/{id}` - Delete category

### Tasks
- `GET /api/tasks` - Get all tasks
- `GET /api/tasks/{id}` - Get task by ID
- `GET /api/tasks/user/{userId}` - Get tasks by user
- `GET /api/tasks/category/{categoryId}` - Get tasks by category
- `GET /api/tasks/status/{status}` - Get tasks by status
- `POST /api/tasks` - Create new task
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task

## Example Requests

### Create a User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### Create a Category
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Work",
    "description": "Work related tasks",
    "color": "#FF5733"
  }'
```

### Create a Task
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete project documentation",
    "description": "Write comprehensive README",
    "status": "TODO",
    "priority": "HIGH",
    "userId": 1,
    "categoryId": 1
  }'
```

## Database Configuration

### Development (H2)
The application uses H2 in-memory database by default:
- **Console**: http://localhost:8080/h2-console
- **JDBC URL**: jdbc:h2:mem:taskdb
- **Username**: sa
- **Password**: (empty)

### Production (PostgreSQL)
Set the profile to `prod`:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Or with Docker (already configured in docker-compose.yml).

## Testing

### Run all tests
```bash
mvn test
```

### Run specific test class
```bash
mvn test -Dtest=UserServiceTest
```

### Test Coverage
The project includes:
- **Unit tests** for service layer with Mockito
- **Integration tests** for controllers with MockMvc

## Validation

All DTOs include validation constraints:
- **User**: username (3-50 chars), valid email, password (min 6 chars)
- **Category**: name (2-100 chars), color (hex format)
- **Task**: title (3-200 chars), required status and userId

## Error Handling

The API returns standardized error responses:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id : '123'",
  "path": "/api/users/123"
}
```

For validation errors:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed",
  "path": "/api/users",
  "validationErrors": {
    "email": "Email should be valid",
    "username": "Username must be between 3 and 50 characters"
  }
}
```

## Task Status & Priority

### Task Status
- `TODO` - Not started
- `IN_PROGRESS` - Currently working on
- `DONE` - Completed
- `CANCELLED` - Cancelled

### Task Priority
- `LOW`
- `MEDIUM`
- `HIGH`
- `URGENT`

## License

This project is licensed under the Apache License 2.0.

## Author

Task Management Team
