# LMS Project Backend

Spring Boot backend for the online assignment submission and grading system.

## Stack
- Spring Boot
- Spring Security with JWT
- Spring Data JPA
- H2 database by default
- Maven

## What It Handles
- Authentication and registration
- Assignment creation and publishing
- Submission upload and resubmission tracking
- Grading, feedback, and rubric scoring
- Notifications and analytics
- Basic similarity checking

## Run
```bash
mvn spring-boot:run
```

Default backend URL: `http://localhost:8081`

The app now uses a local H2 file database by default, so no MySQL setup is required. Uploaded files are stored in `backend/uploads`.

## Seed Accounts
- `super@iawes.com / admin123`
- `teacher@iawes.com / teacher123`
- `student@iawes.com / student123`
- `ta@iawes.com / ta123`
