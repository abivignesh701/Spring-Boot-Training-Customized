# Spring Boot Training — Customized Multi-Module Workspace

A customized version of the public Spring Boot training repository originally created by **Divyesh57**, enhanced with bug fixes, input validation, structured error handling, automated tests, environment-based configuration support, and comprehensive documentation.

---

## Project Overview

This repository contains **three independent Spring Boot projects** spanning foundational Dependency Injection & REST APIs through database-backed MVC web applications and JWT-secured MongoDB microservices:

1. **Root Module (`student-management`)** — **StudentHub**: A full-stack Spring MVC + Thymeleaf + Spring Data JPA + MySQL Student Management web application with server-side validation and CRUD views.
2. **`Spring-Boot/` (`ioc`)**: A Spring Boot IoC (Inversion of Control) & Dependency Injection demonstration (`Writer`, `Pen`, `Pencil`, `Student`, `@Qualifier`) paired with an in-memory Student REST API.
3. **`Spring-Boot-Day-4/` (`student-management`)**: A stateless REST API powered by Spring Security, JWT authentication (`jjwt`), and Spring Data MongoDB with role-based access control (`ROLE_USER`, `ROLE_ADMIN`).

---

## Project Objective

- Demonstrate core Spring Boot concepts progressively across three self-contained modules.
- Provide clean, maintainable, and testable examples of REST controllers, MVC controllers, service layers, persistence with MySQL and MongoDB, and stateless JWT security.
- Preserve all original training features while resolving real edge-case bugs (such as silent fallback to index `0`, duplicate user registration, raw 500 error responses, and hardcoded configuration values).

---

## Features and Functionality

### 1. Root Module — StudentHub (Thymeleaf + MySQL)
- List all students and total student count on a responsive dashboard (`/`).
- Add, edit, and delete student records via HTML forms.
- Bean Validation (`@NotBlank`, `@Email`, `@Size`) with field-level error messages.
- Case-insensitive duplicate email protection on both create and update.
- Graceful redirect and flash error notifications for missing student IDs.

### 2. `Spring-Boot/` — IoC & In-Memory REST API
- Demonstrates Spring IoC container bean resolution and `@Qualifier("pen")` injection.
- Exposes `/hello` greeting endpoint and `/students` in-memory CRUD endpoints.
- Returns explicit HTTP `201 Created`, `404 Not Found`, `400 Bad Request`, and `409 Conflict` statuses instead of falling back to index `0` on missing roll numbers.

### 3. `Spring-Boot-Day-4/` — JWT Auth & MongoDB REST API
- User registration (`/api/auth/register`) with BCrypt password hashing, duplicate username prevention, and role validation (`ROLE_USER` / `ROLE_ADMIN`).
- User login (`/api/auth/login`) returning signed HMAC-SHA256 JWT tokens.
- Stateless `OncePerRequestFilter` (`JwtFilter`) validating `Bearer` tokens on protected routes.
- Role-based authorization on `/api/students/**` (`ROLE_USER` & `ROLE_ADMIN` for `GET`; `ROLE_ADMIN` only for `POST`, `PUT`, `DELETE`).
- Global JSON error handling via `@RestControllerAdvice`.

---

## Technologies, Java & Spring Boot Versions

| Module | Artifact ID | Java Version | Spring Boot Version | Key Technologies |
| :--- | :--- | :--- | :--- | :--- |
| Root (`./`) | `student-management` | Java 17 | `3.4.5` | Spring Web, Thymeleaf, Spring Data JPA, Validation, MySQL Connector/J, JUnit 5 / MockMvc |
| `Spring-Boot/` | `ioc` | Java 17 | `4.2.0` | Spring Boot Starter WebMVC, Lombok, Maven Wrapper (`mvnw`), JUnit 5 |
| `Spring-Boot-Day-4/` | `student-management` | Java 17 | `3.2.0` | Spring Web, Spring Security, Spring Data MongoDB, JJWT `0.11.5`, Lombok, Maven Wrapper (`mvnw`), JUnit 5 / Mockito |

---

## Project Architecture

Each module follows a standard layered Spring Boot architecture:

- **Controller Layer** (`@Controller` / `@RestController`): Handles HTTP requests, validation bindings, and response codes.
- **Service Layer** (`@Service`): Encapsulates business logic, uniqueness checks, input normalization, and domain errors (`Spring-Boot/` and `Spring-Boot-Day-4/`).
- **Repository Layer** (`JpaRepository` / `MongoRepository`): Abstracts MySQL and MongoDB persistence.
- **Security Layer** (`Spring-Boot-Day-4/`): `SecurityConfig`, `JwtFilter`, and `JwtUtil` enforce stateless JWT authentication and method/path authorization.
- **View Layer** (Root module): Server-rendered Thymeleaf templates (`students.html`, `student-form.html`) styled with `style.css`.

---

## Folder Structure

```text
spring-boot/
├── .gitignore
├── pom.xml                                      # Root StudentHub (Spring Boot 3.4.5, MySQL)
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/example/studentmanagement/
│   │   │   ├── StudentManagementApplication.java
│   │   │   ├── controller/StudentController.java
│   │   │   ├── model/Student.java
│   │   │   └── repository/StudentRepository.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/css/style.css
│   │       └── templates/
│   │           ├── student-form.html
│   │           └── students.html
│   └── test/java/com/example/studentmanagement/
│       └── controller/StudentControllerTest.java
├── Spring-Boot/                                 # IoC & In-Memory REST API (Spring Boot 4.2.0)
│   ├── mvnw / mvnw.cmd
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/example/ioc/
│       │   ├── IocApplication.java
│       │   ├── IocController.java
│       │   ├── IocService.java
│       │   ├── Pen.java / Pencil.java / Writer.java / Student.java
│       │   ├── Controller/StudentController.java
│       │   ├── Model/Student.java
│       │   └── Service/StudentService.java
│       └── test/java/com/example/ioc/
│           ├── IocApplicationTests.java
│           └── Service/StudentServiceTest.java
└── Spring-Boot-Day-4/                           # JWT + MongoDB REST API (Spring Boot 3.2.0)
    ├── .mvn/wrapper/maven-wrapper.properties
    ├── mvnw / mvnw.cmd
    ├── pom.xml
    └── src/
        ├── main/java/com/example/student/
        │   ├── StudentManagementApplication.java
        │   ├── Config/GlobalExceptionHandler.java
        │   ├── Config/SecurityConfig.java
        │   ├── Controller/AuthController.java
        │   ├── Controller/StudentController.java
        │   ├── Model/Student.java / User.java
        │   ├── Repository/StudentRepository.java / UserRepository.java
        │   ├── Security/JwtFilter.java / JwtUtil.java
        │   └── Service/AuthService.java / StudentService.java
        └── test/java/com/example/student/
            ├── StudentManagementApplicationTests.java
            └── Service/AuthAndStudentServiceTest.java
```

---

## Prerequisites

- **JDK 17** or later
- **Maven 3.6+** (or use the included `./mvnw` / `mvnw.cmd` wrappers in `Spring-Boot/` and `Spring-Boot-Day-4/`)
- **MySQL 8+** (required only for running the root `StudentHub` module against a live database)
- **MongoDB** running on `localhost:27017` (required for running `Spring-Boot-Day-4/` against a live database)

---

## Installation & Build Instructions

1. Clone the repository:
   ```bash
   git clone https://github.com/abivignesh701/Spring-Boot-Training-Customized.git
   cd Spring-Boot-Training-Customized
   ```

2. Build and run automated tests for each module:

   - **Root Module (`StudentHub`)**:
     ```bash
     mvn test
     ```
   - **IoC Module (`Spring-Boot/`)**:
     ```bash
     cd Spring-Boot
     ./mvnw test        # Windows: mvnw.cmd test
     ```
   - **JWT + MongoDB Module (`Spring-Boot-Day-4/`)**:
     ```bash
     cd Spring-Boot-Day-4
     ./mvnw test        # Windows: mvnw.cmd test
     ```

---

## How to Run Each Application

### 1. Root Module — StudentHub (Port `8080`)
Configure MySQL credentials via environment variables (recommended) or `src/main/resources/application.properties`:
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
mvn spring-boot:run
```
Open `http://localhost:8080` in your browser.

### 2. `Spring-Boot/` — IoC & In-Memory API (Port `8081`)
No external database required:
```bash
cd Spring-Boot
./mvnw spring-boot:run
```

### 3. `Spring-Boot-Day-4/` — JWT + MongoDB API (Port `8084`)
Ensure MongoDB is running, optionally set `JWT_SECRET` and `MONGODB_URI`, and run:
```bash
cd Spring-Boot-Day-4
./mvnw spring-boot:run
```

---

## API Endpoints

### `Spring-Boot/` (Port `8081`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/hello` | Returns greeting from `IocService` |
| `GET` | `/students` | List all in-memory students |
| `GET` | `/students/{rno}` | Get student by roll number (`404` if missing) |
| `POST` | `/students` | Add a new student (`201 Created`, `409` on duplicate roll number) |
| `PUT` | `/students` | Update an existing student by `rno` (`404` if missing) |
| `DELETE` | `/students/{rno}` | Delete student by roll number (`404` if missing) |

### `Spring-Boot-Day-4/` (Port `8084`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a user (`username`, `password`, optional `role`) |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT token |
| `GET` | `/api/students` | `ROLE_USER`, `ROLE_ADMIN` | List all students |
| `GET` | `/api/students/{id}` | `ROLE_USER`, `ROLE_ADMIN` | Get student by ID |
| `GET` | `/api/students/course/{course}` | `ROLE_USER`, `ROLE_ADMIN` | Filter students by course |
| `POST` | `/api/students` | `ROLE_ADMIN` | Create a student |
| `PUT` | `/api/students/{id}` | `ROLE_ADMIN` | Update a student |
| `DELETE` | `/api/students/{id}` | `ROLE_ADMIN` | Delete a student |

### Root Module — StudentHub MVC Routes (Port `8080`)

| Method | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Render student dashboard |
| `GET` | `/students/new` | Render create student form |
| `POST` | `/students` | Validate and save new student |
| `GET` | `/students/edit/{id}` | Render edit form for existing student |
| `POST` | `/students/update/{id}` | Validate and update student |
| `POST` | `/students/delete/{id}` | Delete student by ID |

---

## Database Configuration

- **MySQL (Root Module)**: Configured in `src/main/resources/application.properties` using `${DB_URL}`, `${DB_USERNAME}`, and `${DB_PASSWORD}` placeholders. Default URL: `jdbc:mysql://localhost:3306/student_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`. Hibernate (`spring.jpa.hibernate.ddl-auto=update`) manages the `students` table (`id`, `name`, `email`, `course`).
- **MongoDB (`Spring-Boot-Day-4/`)**: Configured in `Spring-Boot-Day-4/src/main/resources/application.properties` using `${MONGODB_URI:mongodb://localhost:27017/studentdb_day4}`. Collections used: `users` and `students`.

---

## Modifications Made

1. **Fixed In-Memory Lookup/Update/Delete Bugs (`Spring-Boot/`)**: Replaced the default `int in = 0` loop fallback in `StudentService` (which previously returned, overwrote, or deleted the first student when a roll number was missing) with explicit `404 Not Found` and `409 Conflict` responses, switched controllers to constructor injection, and returned proper `ResponseEntity` status codes.
2. **Hardened JWT Auth, Validation & Error Responses (`Spring-Boot-Day-4/`)**: Added duplicate-username rejection, blank input validation, role normalization (`ROLE_USER` / `ROLE_ADMIN`), UTF-8 HMAC key handling in `JwtUtil`, safer claim checks in `JwtFilter`, existence validation on delete, and a `GlobalExceptionHandler` returning structured JSON errors.
3. **Improved MVC Validation & Error Handling (Root Module)**: Leveraged `StudentRepository` case-insensitive email checks (`existsByEmailIgnoreCase`, `existsByEmailIgnoreCaseAndIdNot`), added input trimming, verified record existence before update/delete, and added an `@ExceptionHandler(IllegalArgumentException.class)` redirect with flash error feedback in `students.html`.
4. **Standardized Configuration, Java Version & Maven Wrapper**: Aligned `Spring-Boot/pom.xml` and `Spring-Boot-Day-4/pom.xml` to Java 17 LTS, externalized database/JWT properties with environment-variable placeholders, added `Spring-Boot-Day-4/.mvn/wrapper/maven-wrapper.properties`, and added a root `.gitignore`.
5. **Added Automated Unit & MockMvc Tests**: Added `StudentControllerTest` (root), `StudentServiceTest` (`Spring-Boot/`), and `AuthAndStudentServiceTest` (`Spring-Boot-Day-4/`), and updated `README.md`.

---

## Original Source Repository Attribution

This repository is customized from the original public repository by **Divyesh57**:
- Original Repository: https://github.com/Divyesh57/spring-boot

All original training code and structure belong to the original author (**Divyesh57**).

---

## License Information

No `LICENSE` file was present in the original upstream repository (`Divyesh57/spring-boot`). Please refer to the original author for licensing terms before redistributing or using in production.
