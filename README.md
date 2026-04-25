# Complaint Management System

I built this project to learn Spring Boot by creating something meaningful — 
a system where citizens can file complaints and track them, similar to how 
government portals like Lokpal work.

## What does it do?

Users can register, login, and file complaints about issues like corruption, 
road problems, harassment, etc. The system automatically figures out how 
urgent a complaint is based on the words used in it — no manual tagging needed.

For example if someone writes a complaint mentioning "bribe" or "corruption", 
the system automatically marks it as HIGH priority. A noise complaint would 
get LOW or MEDIUM priority. I built this scoring logic myself without using 
any AI libraries.

Admins can then manage these complaints — update their status, view analytics, 
and delete them if needed.

## Tech Stack

- Java 23 with Spring Boot 3.5.13
- MySQL for the database
- JWT for authentication
- Maven for build management
- Tested with Postman

## Features

- User registration and login with JWT tokens
- Role based access — USER and ADMIN have different permissions
- Smart priority engine that auto assigns HIGH, MEDIUM or LOW based on keywords
- Anonymous complaint filing option
- File upload to attach proof documents
- Filter complaints by priority or status
- Analytics summary for admins
- Clean error handling throughout

## How to run it locally

You will need Java 17 or above, MySQL, and Maven installed.

Clone the repo

    git clone https://github.com/kanhiyasingh03/complaint-management-system.git

Go into the folder

    cd complaint-management-system

Create a MySQL database

    CREATE DATABASE complaint_db;

Update the database password in src/main/resources/application.properties

    spring.datasource.password=your_password_here

Run the project

    mvn spring-boot:run

The server starts on http://localhost:8080

## API Overview

Auth routes are public. Everything else needs a JWT token in the 
Authorization header as Bearer token.

Register a new user

    POST /api/auth/register
    {
        "name": "Your Name",
        "email": "you@email.com",
        "password": "yourpassword"
    }

Login and get your token

    POST /api/auth/login
    {
        "email": "you@email.com",
        "password": "yourpassword"
    }

Create a complaint (needs token)

    POST /api/complaints
    {
        "title": "Complaint title",
        "description": "Detailed description",
        "category": "Category name",
        "isAnonymous": false
    }

Get all complaints

    GET /api/complaints

Filter complaints by priority

    GET /api/complaints/filter?priority=HIGH

Filter complaints by status

    GET /api/complaints/filter?status=PENDING

Get a single complaint

    GET /api/complaints/{id}

Update complaint status — admin only

    PUT /api/complaints/{id}/status?status=RESOLVED

Delete a complaint — admin only

    DELETE /api/complaints/{id}

Upload proof file to a complaint

    POST /api/complaints/{id}/upload

View analytics summary — admin only

    GET /api/analytics/summary

## Smart Priority Engine

This is the most interesting part of the project. Instead of asking users 
to manually select a priority, the system reads the complaint text and 
assigns priority automatically.

It works by scanning the title and description for specific keywords and 
adding up scores.

HIGH priority keywords score 3 points each — corruption, bribe, murder, 
rape, kidnap, fraud, scam, abuse, violence, terrorism, blackmail, weapon

MEDIUM priority keywords score 2 points each — theft, harassment, threat, 
assault, robbery, cheating, stalking, accident, injury

LOW priority keywords score 1 point each — noise, garbage, pothole, 
parking, complaint, issue, problem, delay, water, electricity

If the total score is 5 or above the complaint gets HIGH priority.
If the score is 2 or above it gets MEDIUM priority.
Anything below that gets LOW priority.

## Project Structure

    src/main/java/com/complaintmanagement/complaintsystem/
    │
    ├── entity/
    │   ├── User.java
    │   └── Complaint.java
    │
    ├── repository/
    │   ├── UserRepository.java
    │   └── ComplaintRepository.java
    │
    ├── service/
    │   ├── PriorityService.java
    │   ├── UserService.java
    │   ├── UserServiceImpl.java
    │   ├── ComplaintService.java
    │   ├── ComplaintServiceImpl.java
    │   └── FileStorageService.java
    │
    ├── controller/
    │   ├── AuthController.java
    │   ├── ComplaintController.java
    │   ├── FileController.java
    │   └── AnalyticsController.java
    │
    ├── security/
    │   ├── JwtUtil.java
    │   ├── JwtAuthFilter.java
    │   ├── CustomUserDetailsService.java
    │   └── SecurityConfig.java
    │
    ├── dto/
    │   ├── request/
    │   │   ├── ComplaintRequestDTO.java
    │   │   ├── RegisterRequestDTO.java
    │   │   └── LoginRequestDTO.java
    │   └── response/
    │       ├── ApiResponseDTO.java
    │       ├── AuthResponseDTO.java
    │       └── ComplaintResponseDTO.java
    │
    ├── enums/
    │   ├── Priority.java
    │   ├── ComplaintStatus.java
    │   └── Role.java
    │
    └── exception/
        ├── ComplaintNotFoundException.java
        ├── UserAlreadyExistsException.java
        ├── UnauthorizedException.java
        └── GlobalExceptionHandler.java

## What I learned

This was my first proper Spring Boot project. I learned how JPA works 
with MySQL, how JWT authentication fits into Spring Security, how to 
structure a real backend project, and how to test APIs with Postman.

The trickiest part was getting Spring Security configured correctly — 
especially making sure the JWT filter runs in the right order and that 
role based access works properly. I also ran into a LazyInitializationException 
which taught me how Hibernate handles database sessions and why @Transactional 
is important.

## Author

Kanhiya Singh — built this while learning Java backend development.
