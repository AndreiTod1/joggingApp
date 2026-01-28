# RouteSeeker (JoggingApp)

Java web application to find jogging and walking routes in a city.

## What it does

A Spring Boot backend that helps users discover optimal running/walking routes. Users can save their favorite routes, track their workouts, and compete with others on the leaderboard.

## Features

- **Route Finding** - Uses JGraphT to calculate routes between city locations
- **User Authentication** - JWT-based login and registration
- **Workout Tracking** - Log your runs with distance, time, and route
- **Leaderboards** - Compete with other users
- **Save & Share Routes** - Save your favorite routes and share them

## Tech Stack

- Java 21
- Spring Boot 3.5
- Spring Security (JWT)
- PostgreSQL
- JGraphT (graph algorithms)
- Swagger/OpenAPI for documentation

## API Endpoints

- `/api/auth` - Login and registration
- `/api/routes` - Route finding and saving
- `/api/workouts` - Workout tracking
- `/api/leaderboard` - User rankings
- `/api/cities` - City and location data

## Running

```bash
./mvnw spring-boot:run
```

API docs available at `/swagger-ui.html`

## Developed with

Collaborated with a colleague on this project.
