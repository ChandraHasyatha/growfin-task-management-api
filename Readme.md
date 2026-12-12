# Growfin Task Management API

A RESTful Task Management application developed using **Java and Spring Boot** as part of the Growfin Internship Training Program.

The project started as **Mini Project 1 – Task Management API**, using Java `HashMap` for in-memory storage. It was subsequently extended with database persistence, automated testing, containerization, code quality analysis, and CI/CD deployment.

**Live API:** https://growfin-task-management-api.onrender.com  
**GitHub Repository:** https://github.com/ChandraHasyatha/growfin-task-management-api  
**Docker Hub:** https://hub.docker.com/r/hasyatha/taskmanager-api

---

## 1. Project Overview

The Task Management API provides REST endpoints to manage users and their tasks.

The application supports:

- User and Task CRUD operations.
- Task assignment to users.
- Task status management.
- Searching tasks using status and user ID.
- Request validation.
- Centralized exception handling.
- Persistent database storage in the deployed version.
- Automated testing and code coverage.
- Docker-based containerization.
- Automated CI/CD deployment.

## 2. Project Development Journey

The project was developed in multiple stages.

### Stage 1 – Mini Project 1: In-Memory Task Management API

The initial implementation focused on backend fundamentals.

- Developed REST APIs using Spring Boot.
- Implemented Controller, Service, Repository, Model, and DTO layers.
- Used `HashMap<Long, User>` to store users.
- Used `HashMap<Long, Task>` to store tasks.
- Used `AtomicLong` for ID generation.
- Implemented CRUD operations.
- Added request validation and exception handling.
- Tested endpoints using Postman.

**Storage:** In-memory HashMap.

**Important:** Data was available only while the application was running and was cleared when the application restarted. No database, JPA, or Hibernate was used in this initial stage.

### Stage 2 – Database Integration

Extended the application to support persistent storage.

- Integrated a MySQL-compatible database.
- Configured TiDB Cloud for the deployed application.
- Implemented persistent storage for users and tasks.
- Verified that records remained available after application restarts.
- Tested database connectivity through the deployed API.

### Stage 3 – Testing and Code Quality

Improved application reliability and maintainability.

- Created automated tests using JUnit.
- Used JaCoCo for code coverage measurement.
- Configured minimum 100% line and branch coverage checks.
- Integrated SonarQube Cloud for static code analysis.
- Configured the SonarQube Quality Gate in the CI pipeline.

### Stage 4 – Docker and Deployment

Containerized and deployed the application.

- Created a Dockerfile.
- Created Docker Compose configuration for the application and MySQL.
- Built and tested Docker images.
- Published Docker images to Docker Hub.
- Deployed the application on Render.
- Connected the deployed application to TiDB Cloud.

### Stage 5 – CI/CD Automation

Implemented an automated GitHub Actions workflow.

The workflow performs:

1. Source code checkout.
2. Java environment setup.
3. Maven build.
4. Automated test execution.
5. JaCoCo coverage verification.
6. SonarQube analysis and Quality Gate verification.
7. Docker image build.
8. Docker image publishing to Docker Hub.
9. Render deployment trigger.

---

## 3. Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot |
| API Development | Spring Web, REST |
| Validation | Jakarta Bean Validation |
| Build Tool | Maven |
| Initial Storage | Java HashMap |
| Database | MySQL-compatible TiDB Cloud |
| Automated Testing | JUnit |
| Code Coverage | JaCoCo |
| Code Quality | SonarQube Cloud |
| Containerization | Docker |
| Container Orchestration | Docker Compose |
| CI/CD | GitHub Actions |
| Container Registry | Docker Hub |
| Deployment | Render |
| API Testing | Postman |
| IDE | IntelliJ IDEA |
| Version Control | Git and GitHub |

---

## 4. Application Architecture

The application follows a layered architecture to maintain separation of concerns.

### Request Flow

`Client → Controller → Service → Repository → Storage`

### Layer Responsibilities

**Controller Layer**
- Handles incoming HTTP requests.
- Defines REST API endpoints.
- Accepts request data.
- Returns appropriate HTTP responses.

**Service Layer**
- Contains business logic.
- Validates user and task relationships.
- Prevents duplicate email addresses.
- Handles task assignment and status updates.

**Repository Layer**
- Manages data access.
- Performs save, find, update, and delete operations.
- The initial implementation uses HashMap storage; the extended implementation uses persistent database storage.

**Model Layer**
- Defines User and Task objects.
- Contains the TaskStatus enum.

**DTO Layer**
- Defines request and response structures.
- Separates API data from internal models.
- Supports request validation.

**Exception Layer**
- Contains custom exceptions.
- Handles errors centrally using `@RestControllerAdvice`.
- Returns consistent error responses.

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

---

## 5. Data Model and Relationships

### User

| Field | Data Type | Description |
|---|---|---|
| id | Long | Unique user ID |
| name | String | User name |
| email | String | User email |

### Task

| Field | Data Type | Description |
|---|---|---|
| id | Long | Unique task ID |
| title | String | Task title |
| description | String | Task description |
| status | TaskStatus | Current task status |
| userId | Long | Associated user ID |

### Relationship

**One User → Many Tasks**

A user can have multiple tasks, but each task belongs to one user.

The service layer checks that the associated user exists before assigning a task.

### Task Status

The application supports three task statuses:

- `TODO`
- `IN_PROGRESS`
- `DONE`

New tasks default to `TODO` when a status is not provided.

---

## 6. REST API Endpoints

**Production Base URL**

```text
https://growfin-task-management-api.onrender.com
```

### User APIs

| Operation | Method | Endpoint | Success Response |
|---|---|---|---|
| Create User | POST | `/api/users` | 201 Created |
| Get All Users | GET | `/api/users` | 200 OK |
| Get User by ID | GET | `/api/users/{id}` | 200 OK |
| Update User | PUT | `/api/users/{id}` | 200 OK |
| Delete User | DELETE | `/api/users/{id}` | 204 No Content |

### Task APIs

| Operation | Method | Endpoint | Success Response |
|---|---|---|---|
| Create Task | POST | `/api/tasks` | 201 Created |
| Get All Tasks | GET | `/api/tasks` | 200 OK |
| Get Task by ID | GET | `/api/tasks/{id}` | 200 OK |
| Update Task | PUT | `/api/tasks/{id}` | 200 OK |
| Update Task Status | PATCH | `/api/tasks/{id}/status` | 200 OK |
| Delete Task | DELETE | `/api/tasks/{id}` | 204 No Content |

### Task Search APIs

Search by status:

```http
GET /api/tasks?status=TODO
```

Search by user ID:

```http
GET /api/tasks?userId=2
```

Search by both status and user ID:

```http
GET /api/tasks?status=TODO&userId=2
```

---

## 7. Sample API Requests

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
  "userId": 2
}
```

### Update Task

**PUT** `/api/tasks/30001`

```json
{
  "title": "Final Deployment Testing - Updated",
  "description": "Testing the deployed Task Management API",
  "status": "IN_PROGRESS",
  "userId": 2
}
```

### Update Task Status

**PATCH** `/api/tasks/30001/status`

```json
{
  "status": "DONE"
}
```

### Delete Task

**DELETE** `/api/tasks/30001`

---

## 8. Validation and Business Rules

Jakarta Bean Validation is used to validate incoming request data.

Validation includes:

- User name must not be blank.
- User name must not exceed 100 characters.
- Email must have a valid format.
- Task title must not be blank.
- Task title must not exceed 150 characters.
- Task description must not exceed 1000 characters.
- User ID must be provided and positive.
- Task status must be valid.

### Business Rules

- Email addresses must be unique, ignoring letter case.
- A task can only be assigned to an existing user.
- A new task defaults to `TODO`.
- Updating a user or task requires the resource to exist.
- Deleting a user also deletes associated tasks.

---

## 9. Exception Handling

Custom exceptions and centralized exception handling provide consistent API error responses.

| Exception | HTTP Status | Description |
|---|---|---|
| ResourceNotFoundException | 404 | Requested resource does not exist |
| DuplicateResourceException | 409 | Duplicate email address |
| MethodArgumentNotValidException | 400 | Request validation failed |
| HttpMessageNotReadableException | 400 | Invalid request body |
| Unexpected Exception | 500 | Internal server error |

---

## 10. Testing and Code Coverage

Testing was performed at both application and deployed API levels.

### Automated Testing

- JUnit test cases.
- Controller and service testing.
- Repository testing.
- Exception handling tests.
- Validation tests.
- Application integration testing.

### JaCoCo

JaCoCo measures code coverage and enforces:

- 100% Line Coverage.
- 100% Branch Coverage.

The Maven verification process fails if the configured coverage requirements are not met.

Run tests:

```bash
.\mvnw.cmd test
```

Run full verification:

```bash
.\mvnw.cmd clean verify
```

### Postman API Testing

The deployed API was tested using Postman.

Verified operations:

- Create User.
- Retrieve Users.
- Create Task.
- Retrieve Tasks.
- Update Task.
- Update Task Status.
- Delete Task.
- Verify the deleted task is no longer returned.

---

## 11. Docker and Containerization

Docker was used to package the application into a portable container.

### Docker Components

- Dockerfile for building the application image.
- Docker Compose for running the API and MySQL services.
- Docker volumes for database persistence.
- Container networking for communication between services.
- Docker Hub for storing and distributing the image.

### Docker Hub Image

```text
hasyatha/taskmanager-api:optimized
```

Docker Hub repository:

https://hub.docker.com/r/hasyatha/taskmanager-api

---

## 12. CI/CD Pipeline – GitHub Actions

GitHub Actions automates the application's build, testing, quality analysis, and deployment process.

### Pipeline Workflow

```text
        Developer Push
               |
               v
          GitHub Repo
               |
               v
       GitHub Actions CI
               |
               v
        Java Setup
               |
               v
         Maven Build
               |
               v
        JUnit Testing
               |
               v
      JaCoCo Verification
               |
               v
       SonarQube Analysis
               |
               v
        Quality Gate
               |
               v
       Docker Image Build
               |
               v
       Push to Docker Hub
               |
               v
      Trigger Render Deploy
               |
               v
       Live Application
```

### Pipeline Responsibilities

| Stage | Purpose |
|---|---|
| Checkout | Retrieves source code |
| Java Setup | Configures Java environment |
| Maven Build | Compiles the application |
| JUnit | Executes automated tests |
| JaCoCo | Verifies code coverage |
| SonarQube | Performs static code analysis |
| Quality Gate | Checks quality requirements |
| Docker Build | Creates container image |
| Docker Hub Push | Publishes container image |
| Render Deploy | Triggers application deployment |

The workflow is configured to run on pushes to `main` and feature branches, and on pull requests targeting `main`. Docker publishing and deployment are configured for successful pushes to `main`.

---

## 13. SonarQube Code Quality

SonarQube Cloud was integrated into the CI/CD pipeline to analyze code quality.

It helps identify:

- Bugs.
- Code smells.
- Security vulnerabilities.
- Maintainability issues.
- Code quality problems.

The pipeline waits for the SonarQube Quality Gate result before proceeding to the Docker publishing and deployment stages.

---

## 14. Cloud Deployment

The application is deployed on Render and uses TiDB Cloud for persistent database storage.

### Deployment Architecture

```text
        Client / Postman
               |
               v
        Render Application
               |
               v
       Spring Boot REST API
               |
               v
          TiDB Cloud
          Database
```

### Deployment Details

| Component | Service |
|---|---|
| Application Hosting | Render |
| Database Hosting | TiDB Cloud |
| Container Registry | Docker Hub |
| CI/CD Automation | GitHub Actions |
| Code Repository | GitHub |

### Live API

https://growfin-task-management-api.onrender.com

Example endpoints:

- https://growfin-task-management-api.onrender.com/api/users
- https://growfin-task-management-api.onrender.com/api/tasks

The deployed application was tested successfully, including database persistence after an application restart.

---

## 15. Running the Application Locally

### Prerequisites

- Java Development Kit.
- IntelliJ IDEA.
- Git.
- Maven Wrapper included in the project.
- Docker Desktop (for Docker-based execution).
- MySQL-compatible database configuration for the database-backed version.

### Clone the Repository

```bash
git clone https://github.com/ChandraHasyatha/growfin-task-management-api.git
```

### Navigate to the Project

```bash
cd growfin-task-management-api
```

### Build the Application

```bash
.\mvnw.cmd clean package
```

### Run Tests

```bash
.\mvnw.cmd test
```

### Run the Application

```bash
.\mvnw.cmd spring-boot:run
```

Configure the required database connection properties before running the database-backed version. Never commit database passwords, API tokens, or other secrets to GitHub.

Local API base URL:

```text
http://localhost:8080
```

---

## 16. Git and GitHub Workflow

Git and GitHub were used for source code management and collaboration.

The development workflow includes:

1. Create or use a feature branch.
2. Implement the required changes.
3. Commit changes with meaningful messages.
4. Push the branch to GitHub.
5. Create a Pull Request.
6. Run automated CI checks.
7. Review and merge approved changes into `main`.

---

## 17. Key Learnings

Through this project, I gained practical experience in:

- Developing RESTful APIs using Java and Spring Boot.
- Understanding layered architecture and separation of concerns.
- Implementing CRUD operations.
- Understanding HashMap internals and in-memory storage.
- Implementing database persistence.
- Writing automated tests using JUnit.
- Measuring code coverage using JaCoCo.
- Performing static code analysis using SonarQube.
- Containerizing applications using Docker.
- Managing multi-container applications using Docker Compose.
- Automating build and deployment using GitHub Actions.
- Publishing Docker images to Docker Hub.
- Deploying backend applications on Render.
- Connecting cloud applications to managed databases.
- Testing deployed APIs using Postman.

---

## 18. Project Status

**Growfin Internship Training – Mini Project 1: Task Management API**

The initial Week 1 in-memory implementation was completed and subsequently extended into a database-backed, containerized, and deployed application with automated CI/CD.

Key deliverables:

- User and Task REST APIs.
- Layered Spring Boot architecture.
- Validation and exception handling.
- In-memory HashMap implementation in the initial stage.
- Persistent database integration in the extended version.
- Automated testing and JaCoCo coverage enforcement.
- SonarQube quality analysis.
- Docker containerization.
- GitHub Actions CI/CD pipeline.
- Docker Hub image publishing.
- Render cloud deployment.
- Production API verification.

---

**Developed as part of the Growfin Internship Training Program.**