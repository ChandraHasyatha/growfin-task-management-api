# Task Management REST API

A RESTful Task Management API developed using Java and Spring Boot as part of the Growfin Internship Training – Mini Project 1.

The application allows users to manage their profiles and tasks through REST APIs. It supports CRUD operations, task searching, input validation, and centralized exception handling.

## 1. Project Overview

The Task Management API manages two main entities:

- **User:** Represents a user with an ID, name, and email.
- **Task:** Represents a task with an ID, title, description, status, and associated user ID.

A single user can have multiple tasks, establishing a **many-to-one relationship** between Task and User.

## 2. Project Objectives

- Develop RESTful APIs using Spring Boot.
- Implement CRUD operations for Users and Tasks.
- Establish a many-to-one relationship between Users and Tasks.
- Search tasks using status and user ID.
- Implement request validation.
- Handle exceptions centrally with meaningful HTTP responses.
- Follow layered architecture and maintain separation of concerns.
- Test API functionality using Postman.

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java | Programming language |
| Spring Boot | Backend application framework |
| Spring Web | REST API development |
| Jakarta Validation | Request validation |
| Maven | Dependency and build management |
| HashMap | In-memory data storage |
| Postman | API testing |
| IntelliJ IDEA | Development environment |

## 4. Project Architecture

The application follows a layered architecture.

**Request Flow:**

Controller → Service → Repository → HashMap

### Package Structure

```text
com.growfin.taskmanager
│
├── controller
│   ├── UserController.java
│   └── TaskController.java
│
├── dto
│   ├── UserRequest.java
│   ├── UserResponse.java
│   ├── TaskRequest.java
│   ├── TaskResponse.java
│   ├── TaskStatusRequest.java
│   └── ErrorResponse.java
│
├── exception
│   ├── DuplicateResourceException.java
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
│
├── model
│   ├── User.java
│   ├── Task.java
│   └── TaskStatus.java
│
├── repository
│   ├── UserRepository.java
│   └── TaskRepository.java
│
├── service
│   ├── UserService.java
│   └── TaskService.java
│
└── TaskmanagerApplication.java
```

### Responsibilities of Each Layer

**Controller Layer**
- Handles incoming HTTP requests.
- Maps API endpoints to Java methods.
- Accepts request data and returns HTTP responses.
- Delegates business operations to the service layer.

**Service Layer**
- Contains business logic.
- Checks whether users and tasks exist.
- Prevents duplicate email addresses.
- Validates user-task relationships.
- Converts model objects into response DTOs.

**Repository Layer**
- Manages in-memory data storage.
- Performs save, find, update, and delete operations.
- Uses HashMap to store User and Task objects.

**Model Layer**
- Defines the application's User and Task objects.
- Contains the TaskStatus enum.

**DTO Layer**
- Defines request and response data structures.
- Separates API data from internal model objects.
- Supports validation of incoming requests.

**Exception Layer**
- Contains custom exceptions.
- Handles errors centrally using `@RestControllerAdvice`.
- Returns consistent error responses.

## 5. Data Storage

The Week 1 implementation uses in-memory HashMap storage.

```java
Map<Long, User> users = new HashMap<>();
Map<Long, Task> tasks = new HashMap<>();
```

- Users are stored using their IDs as keys.
- Tasks are stored using their IDs as keys.
- AtomicLong generates unique IDs.
- Synchronized repository methods protect HashMap operations from concurrent access.
- Data remains available while the application is running.
- Data is lost when the application restarts.

**Note:** This Week 1 implementation does not use PostgreSQL, MySQL, JPA, or Hibernate.

## 6. Entity Relationship

**User**

| Field | Data Type | Description |
|---|---|---|
| id | Long | Unique user ID |
| name | String | User name |
| email | String | User email |

**Task**

| Field | Data Type | Description |
|---|---|---|
| id | Long | Unique task ID |
| title | String | Task title |
| description | String | Task description |
| status | TaskStatus | Current task status |
| userId | Long | ID of the associated user |

**Relationship:**

One User → Many Tasks

Each task belongs to one user through `userId`.

The service layer checks that the associated user exists before creating or updating a task.

## 7. Task Status

The application supports three task statuses:

- `TODO`
- `IN_PROGRESS`
- `DONE`

The default status for a newly created task is `TODO` when no status is provided.

## 8. API Endpoints

Base URL:

```text
http://localhost:8080
```

### 8.1 User APIs

| Operation | HTTP Method | Endpoint | Success |
|---|---|---|---|
| Create User | POST | `/api/users` | 201 Created |
| Get All Users | GET | `/api/users` | 200 OK |
| Get User by ID | GET | `/api/users/{id}` | 200 OK |
| Update User | PUT | `/api/users/{id}` | 200 OK |
| Delete User | DELETE | `/api/users/{id}` | 204 No Content |

### 8.2 Task APIs

| Operation | HTTP Method | Endpoint | Success |
|---|---|---|---|
| Create Task | POST | `/api/tasks` | 201 Created |
| Get All Tasks | GET | `/api/tasks` | 200 OK |
| Get Task by ID | GET | `/api/tasks/{id}` | 200 OK |
| Update Task | PUT | `/api/tasks/{id}` | 200 OK |
| Update Task Status | PATCH | `/api/tasks/{id}/status` | 200 OK |
| Delete Task | DELETE | `/api/tasks/{id}` | 204 No Content |

### 8.3 Search APIs

Search tasks by status:

```http
GET /api/tasks?status=TODO
```

Search tasks by user ID:

```http
GET /api/tasks?userId=1
```

Search tasks by both status and user ID:

```http
GET /api/tasks?status=TODO&userId=1
```

Get all tasks without filters:

```http
GET /api/tasks
```

## 9. Sample API Requests

### Create User

**POST** `/api/users`

```json
{
  "name": "Asha",
  "email": "asha@gmail.com"
}
```

### Create Task

**POST** `/api/tasks`

```json
{
  "title": "Learn Spring Boot",
  "description": "Build a Task Management REST API",
  "status": "TODO",
  "userId": 1
}
```

### Update Task Status

**PATCH** `/api/tasks/1/status`

```json
{
  "status": "DONE"
}
```

### Update User

**PUT** `/api/users/1`

```json
{
  "name": "Asha Kumar",
  "email": "asha@gmail.com"
}
```

## 10. Validation

Jakarta Bean Validation is used to validate incoming request data.

The application includes:

- User name must not be blank.
- User name must not exceed 100 characters.
- Email must not be blank.
- Email must have a valid email format.
- Task title must not be blank.
- Task title must not exceed 150 characters.
- Task description must not exceed 1000 characters.
- User ID must be provided and must be positive.
- Task status must be provided when updating status.

The `@Valid` annotation triggers validation before the controller method executes.

## 11. Business Rules

- Email addresses must be unique, ignoring letter case.
- A task can only be assigned to an existing user.
- A newly created task defaults to `TODO` if status is omitted.
- Task results are sorted by ID.
- Deleting a user also deletes all tasks associated with that user.
- Updating a user or task requires the corresponding resource to exist.

## 12. Exception Handling

The application uses custom exceptions and centralized exception handling.

| Exception / Error | HTTP Status | Description |
|---|---|---|
| ResourceNotFoundException | 404 Not Found | Requested user or task does not exist |
| DuplicateResourceException | 409 Conflict | Email address already exists |
| MethodArgumentNotValidException | 400 Bad Request | Request validation failed |
| HttpMessageNotReadableException | 400 Bad Request | Invalid or missing request body |
| Unexpected exception | 500 Internal Server Error | Unexpected server-side error |

### Standard Error Response

```json
{
  "timestamp": "2026-12-07T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id 99",
  "path": "/api/users/99",
  "fieldErrors": null
}
```

The GlobalExceptionHandler returns a consistent JSON error structure for handled exceptions.

## 13. Running the Application

### Prerequisites

- Java Development Kit
- IntelliJ IDEA
- Maven Wrapper included in the project

### Step 1: Open the Project

Open the project in IntelliJ IDEA.

### Step 2: Run the Application

Run `TaskmanagerApplication.java` using IntelliJ IDEA.

Alternatively, on Windows, use:

```bash
.\mvnw.cmd spring-boot:run
```

### Step 3: Access the API

```text
http://localhost:8080
```

The application runs using the embedded Tomcat server.

### Step 4: Stop the Application

Stop the running application from IntelliJ IDEA.

**Important:** Restarting the application clears the in-memory HashMap data.

## 14. Testing

Postman is used to test the REST APIs.

Testing includes:

- Creating, retrieving, updating, and deleting users.
- Creating, retrieving, updating, and deleting tasks.
- Searching tasks by status.
- Searching tasks by user ID.
- Searching using multiple filters.
- Testing invalid input and validation errors.
- Testing duplicate email handling.
- Testing non-existing user and task IDs.
- Testing user-task relationship and deletion behavior.

### Automated Test

Run the following command:

```bash
.\mvnw.cmd test
```

Week 1 includes a Spring application context-load smoke test. More extensive service and controller unit tests are part of the subsequent training work.

## 15. Git and Pull Request Workflow

All project changes should be submitted through pull requests.

1. Create or use the assigned Git branch.
2. Make the required code changes.
3. Commit changes with meaningful commit messages.
4. Push the branch to the remote repository.
5. Create a pull request.
6. Add a description of the implemented features and tests.
7. Request review from the assigned reviewer.

## 16. Future Enhancements

Possible extensions for subsequent development include:

- Persistent database storage.
- PostgreSQL or MySQL integration.
- Repository implementation using JPA/Hibernate.
- Automated unit and integration testing.
- Improved API documentation.

---

**Project:** Task Management REST API  
**Training:** Growfin Internship – Mini Project 1  
**Week:** Week 1 – Backend Foundations  
**Reviewer:** Pavithra
## Project Status

Week 1 implementation completed.

- User and Task REST APIs implemented.
- In-memory HashMap storage implemented.
- Validation and centralized exception handling implemented.
- Maven tests and package build completed successfully.