# 🔒 Minion Locker API

Minion is a robust, secure, and scalable backend API built with Kotlin and Ktor. It provides a comprehensive set of RESTful endpoints for managing user data, authentication, and application resources.

## 📂 Project Structure

The project follows a layered architecture (Domain, Data, Presentation) to ensure clean separation of concerns.

```
.
├── README.md
├── gradle/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   ├── Application.kt             # Main application entry point and module configuration
│   │   │   ├── constant/                  # Global constants (e.g., API prefixes)
│   │   │   ├── data/                      # Data layer (Database interaction and DTOs)
│   │   │   │   ├── datasource/             # Database connection logic (e.g., UserDataSource)
│   │   │   │   ├── dto/                    # Data Transfer Objects (e.g., CreateUserRequest)
│   │   │   │   ├── mapper/                 # Mappers between DB/Domain models
│   │   │   │   └── repository/             # Repository implementations (e.g., UserRepositoryImpl)
│   │   │   ├── domain/                    # Business logic layer (Models and Use Cases)
│   │   │   │   ├── model/                  # Core domain entities (e.g., User, UserRole)
│   │   │   │   └── usecase/               # Business logic executors (e.g., CreateUserUseCase)
│   │   │   ├── exception/                 # Custom application exceptions (e.g., AppException)
│   │   │   ├── plugin/                    # Ktor application plugins (e.g., configureCORS, configureKoin)
│   │   │   ├── presentation/              # Routing and API endpoints (e.g., UserRoutes)
│   │   │   └── utils/                     # Utility functions (e.g., ApiResponse, Validation)
│   │   └── resources/                     # Configuration files (application.yaml, logback.xml)
│   └── test/
│       └── kotlin/                        # Unit and integration tests
└── build.gradle.kts
```

## 🚀 Features

Minion is designed with a clean separation of concerns (Domain, Data, Presentation) and includes the following core features:

| Feature | Description |
| :--- | :--- |
| **User Management** | Full CRUD operations for user accounts (Create, Read, Update, Delete). |
| **Authentication** | Provides extension points for handling the Authorization header. |
| **JWT Authentication** | Implements JSON Web Token (JWT) bearer authentication scheme for secure access. |
| **Validation** | Comprehensive data validation using a custom `Validatable` system, mapping errors to HTTP 422. |
| **Pagination** | Supports paginated retrieval of resources with configurable limits and offsets. |

## 🛠️ Tech Stack

*   **Language:** Kotlin
*   **Framework:** Ktor (Server)
*   **Database:** Exposed SQL (Supports MySQL and SQLite)
*   **Dependency Injection:** Koin
*   **Serialization:** Kotlinx Serialization (JSON)

## ⚙️ Getting Started

### Prerequisites

Ensure you have the following installed:
*   Java Development Kit (JDK)
*   Gradle

### Configuration

The application uses `application.yaml` for configuration. You can override database settings using environment variables:

| Variable | Description | Default |
| :--- | :--- | :--- |
| `DB_DRIVER` | Database driver (`mysql` or `sqlite`). | `mysql` |
| `DB_HOST` | Database host address. | `localhost` |
| `DB_PORT` | Database port. | `3306` |
| `DB_NAME` | Database name. | `db_locker` |
| `DB_USER` | Database username. | `root` |
| `DB_PASSWORD` | Database password. | (Empty) |
| `SQLITE_PATH` | Path to the SQLite database file. | `./data/app.db` |

## 🏃 Building & Running

To build or run the project, use one of the following Gradle tasks:

| Task              | Description                                |
|:------------------|:-------------------------------------------|
| `./gradlew clean` | Clean the project.                         |
| `./gradlew test`  | Run all unit and integration tests.        |
| `./gradlew build` | Compile and package the project artifacts. |
| `./gradlew run`   | Run the server application.                |

If the server starts successfully, you'll see the following output:

```
2024-12-04 14:32:45.584 [main] INFO  Application - Application started in 0.303 seconds.
2024-12-04 14:32:45.682 [main] INFO  Application - Responding at http://0.0.0.0:8080
```

## 🌐 API Endpoints Reference

All API endpoints are prefixed with `/api/v1`.

| Method | Endpoint | Description | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/users` | Retrieves a list of all users. | None | `List<UserResponse>` |
| `GET` | `/users/paged` | Retrieves a paginated list of users. | None | `PagedResponse<UserResponse>` |
| `GET` | `/users/{id}` | Retrieves a single user by ID. | None | `UserResponse` |
| `POST` | `/users` | Creates a new user. | `CreateUserRequest` | `UserResponse` (201 Created) |
| `PUT` | `/users/{id}` | Updates an existing user's details. | `UpdateUserRequest` | `UserResponse` |
| `DELETE` | `/users/{id}` | Deletes a user by ID. | None | Success (200 OK) |