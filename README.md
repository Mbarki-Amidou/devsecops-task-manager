# Task Board

Simple Java Spring Boot app for a DevOps / DevSecOps project.

- **Backend:** REST API (`/api/tasks`)
- **Frontend:** 2 pages — Tasks list + Stats dashboard
- **Storage:** In-memory (no database)

## Run locally

Requires Java 17+ and Maven.

```bash
mvn spring-boot:run
```

Open http://localhost:8080

## Run with Docker

```bash
docker build -t taskboard .
docker run -p 8080:8080 taskboard
```

## API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | List all tasks |
| POST | `/api/tasks` | Create task (`{"title","description"}`) |
| PATCH | `/api/tasks/{id}/toggle` | Mark done / undo |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/stats` | Total / done / pending counts |

## Pages

1. **/** — Create, list, toggle, and delete tasks
2. **/stats.html** — Dashboard with task statistics
