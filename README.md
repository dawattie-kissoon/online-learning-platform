# Online Learning Platform

## Web Application Development

**Group Name:** The Dev Duo

### Group Members
- **Great Opiti:** Computer Programming student interested in web development and new technologies.
- **Dawattie Kissoon:** Computer Programming student interested in building useful applications and improving programming skills.

## Project Category
Online Learning Platform

## Project Description

Our project is an Online Learning Platform where students can enroll in courses and view assignments. Instructors and administrators can manage courses and assignments. The platform also provides messaging, notifications, scheduling, and a points-based leaderboard.

The project demonstrates the use of Spring Boot, Thymeleaf, Spring Security, databases, REST APIs, and microservices.

## Technologies Used

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Thymeleaf
- HTML and CSS
- H2 Database
- PostgreSQL
- Docker and Docker Compose
- REST API
- RestTemplate

## Main Application Features

### User Management
- User registration and login.
- Password encryption using BCrypt.
- Role-based access for administrators, instructors, and students.
- Profile settings.

### Course Management
- Course creation and management.
- Course searching and filtering.
- Sorting and pagination.
- Student course enrollment.
- Student dashboard displaying enrolled courses.

### Assignment Management
- Administrators can create assignments.
- Assignments are associated with courses.
- Students can view assignments for courses they have enrolled in.

### Communication and Scheduling
- Messaging between users.
- Notifications when messages are received.
- Schedule management.
- Interactive dashboard calendar.

### Points and Leaderboard
- Students receive 50 points when completing a course.
- A leaderboard displays students ranked by total points.
- The primary application communicates with a separate points microservice.

## Microservice Architecture

The project uses two separate Spring Boot applications.

### 1. Online Learning Platform (Primary Application)
- Runs on port `8082`.
- Manages users, courses, enrollments, assignments, messaging, notifications, and scheduling.
- Uses an H2 database.
- Communicates with the points microservice using RestTemplate.

### 2. Points and Leaderboard Service
- Runs on port `8081`.
- Uses its own H2 database.
- Manages student points records.
- Provides REST API operations: GET, POST, PUT, and DELETE.
- Provides a custom leaderboard endpoint that calculates total points and student rankings.
- Includes startup sample data.

### Communication Between Applications

The primary application sends points information to the microservice when a student completes a course.

The primary application also retrieves leaderboard information and displays it on a dedicated leaderboard page.

If the microservice is unavailable, the primary application handles the connection error and displays an appropriate warning instead of crashing.

## Database Configuration

### Primary Application
The primary application uses an H2 database for its application data.

### Points Microservice
The points microservice has its own H2 database for storing points records.

### PostgreSQL QA Database

PostgreSQL is configured separately using Docker Compose for QA/testing purposes.

The configuration uses:

- PostgreSQL version: 16
- Database: `onlinelearning_qa`
- Username: `onlinelearning`
- Host port: `5433`
- Container port: `5432`

The database uses a persistent Docker volume.

#### Start PostgreSQL

Navigate to the directory containing `docker-compose.yml` and run:

```bash
docker compose up -d
```

#### Check PostgreSQL Status

```bash
docker compose ps
```

#### Stop PostgreSQL

```bash
docker compose down
```

The PostgreSQL QA database is separate from the H2 databases used by the applications.

## How to Run the Applications

Both Spring Boot applications must be running to use the complete integrated system.

### Step 1: Start PostgreSQL (QA)

From the primary application directory, run:

```bash
docker compose up -d
```

### Step 2: Start the Points Microservice

Open the `points-leaderboard-service` project in IntelliJ IDEA.

Run the Spring Boot application.

The microservice runs on:

`http://localhost:8081`

### Step 3: Start the Primary Application

Open the `online-learning-platform` project in IntelliJ IDEA.

Run the main Spring Boot application.

The primary application runs on:

`http://localhost:8082`

### Step 4: Open the Application

Visit:

`http://localhost:8082`

### REST API Endpoints

Points records:

`http://localhost:8081/api/points`

Leaderboard:

`http://localhost:8081/api/points/leaderboard`

## Team Contributions

### Great Opiti
- Front-end development using HTML, CSS, and Thymeleaf.
- Dashboard layout and user interface.
- Course management and course listing features.
- Course searching, filtering, sorting, and pagination.
- Schedule and calendar functionality.
- UI improvements and testing.

### Dawattie Kissoon
- Spring Boot backend development.
- Spring Security, authentication, password encryption, and role-based access.
- Student enrollment and assignment management.
- Points and Leaderboard microservice.
- REST API development and RestTemplate integration.
- Messaging and notifications.
- Docker Compose and PostgreSQL QA configuration.
- Testing, debugging, and application integration.

### Shared Responsibilities
- Project planning and design.
- Database design and integration.
- Testing and debugging.
- Documentation and final project preparation.

## Design

Our project includes an ER diagram and UI wireframes.

## Project Purpose

This project demonstrates our understanding of web application development, database integration, application security, REST APIs, microservices, and containerization using Docker.
