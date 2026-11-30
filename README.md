# StackLab Talent Assessment – Project Management Backend

> Java 21 · Spring Boot 3 · PostgreSQL · JWT · Flyway · Docker

---

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Quick Start with Docker](#quick-start-with-docker)
3. [Local Development Setup](#local-development-setup)
4. [Database Migrations](#database-migrations)
5. [Sample Data](#sample-data)
6. [API Documentation](#api-documentation)
7. [Test Execution](#test-execution)
8. [Architectural Decisions](#architectural-decisions)
9. [Concurrency & Optimistic Locking](#concurrency--optimistic-locking)
10. [Scalability for 1,000 Concurrent Users](#scalability-for-1000-concurrent-users)
11. [Assumptions & Known Issues](#assumptions--known-issues)

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 21+ |
| Maven | 3.9+ |
| PostgreSQL | 15+ (or Docker) |
| Docker + Compose | v2 (optional) |

---

## Quick Start with Docker

```bash
# 1. Clone the repository
git clone <repo-url> && cd stacklab-assessment

# 2. Copy and edit environment variables (optional – defaults work for Docker)
cp .env.example .env

# 3. Start PostgreSQL + app
docker compose up --build

# 4. API is available at:
#    http://localhost:8080
#    Swagger UI: http://localhost:8080/swagger-ui.html
```

---

## Local Development Setup

```bash
# 1. Create PostgreSQL database
createdb -U postgres stacklab
psql -U postgres -c "CREATE USER stacklab WITH PASSWORD 'stacklab';"
psql -U postgres -c "GRANT ALL PRIVILEGES ON DATABASE stacklab TO stacklab;"

# 2. Configure environment
cp .env.example .env
# Edit .env to match your local DB credentials

# 3. Export variables (Linux/macOS)
export $(cat .env | xargs)

# Windows PowerShell:
# Get-Content .env | ForEach-Object { if ($_ -match '^\w') { $kv = $_ -split '=',2; [System.Environment]::SetEnvironmentVariable($kv[0], $kv[1]) } }

# 4. Build and run
mvn spring-boot:run
```

---

## Database Migrations

Flyway runs automatically on startup. Migration files are in:
```
src/main/resources/db/migration/
├── V1__init_schema.sql   – Creates all tables, indexes, constraints
└── V2__seed_admin.sql    – Seeds the default admin user
```

**Default admin credentials:**
- Email: `admin@stacklab.com`
- Password: `Admin@123`

> ⚠️ Change the admin password immediately in any non-local environment.

To run migrations manually:
```bash
mvn flyway:migrate -Dflyway.url=jdbc:postgresql://localhost:5432/stacklab \
    -Dflyway.user=stacklab -Dflyway.password=stacklab
```

---

## Sample Data

After starting the app, use the Swagger UI or Postman to:

```
1. POST /api/v1/auth/login          → login as admin@stacklab.com / Admin@123
2. POST /api/v1/users               → create a MANAGER and an EMPLOYEE (Admin token)
3. POST /api/v1/auth/login          → login as the Manager
4. POST /api/v1/projects            → create a project, assign manager
5. POST /api/v1/tasks               → create tasks assigned to the employee
6. POST /api/v1/auth/login          → login as the Employee
7. PUT  /api/v1/tasks/{uuid}        → update task status (send version field!)
8. GET  /api/v1/notifications       → see assignment notification
9. GET  /api/v1/analytics/summary   → (admin/manager) view reporting dashboard
```

---

## API Documentation

**Swagger UI:** http://localhost:8080/swagger-ui.html  
**OpenAPI JSON:** http://localhost:8080/api-docs

### Endpoint Summary

| Method | Path | Role | Description |
|--------|------|------|-------------|
| POST | `/api/v1/auth/register` | Public | Register (creates EMPLOYEE) |
| POST | `/api/v1/auth/login` | Public | Login, receive JWT |
| POST | `/api/v1/users` | Admin | Create user with role |
| GET | `/api/v1/users` | Admin/Manager | List users (paginated) |
| GET | `/api/v1/users/{uuid}` | Admin/Manager | Get user |
| PUT | `/api/v1/users/{uuid}` | Admin | Update user |
| DELETE | `/api/v1/users/{uuid}/deactivate` | Admin | Deactivate user |
| POST | `/api/v1/projects` | Admin/Manager | Create project |
| GET | `/api/v1/projects` | All | List projects |
| GET | `/api/v1/projects/{uuid}` | All | Get project |
| PUT | `/api/v1/projects/{uuid}` | Admin/Manager | Update project |
| PATCH | `/api/v1/projects/{uuid}/archive` | Admin/Manager | Archive project |
| POST | `/api/v1/tasks` | Admin/Manager | Create task |
| GET | `/api/v1/tasks` | All* | List tasks (filtered) |
| GET | `/api/v1/tasks/{uuid}` | All* | Get task |
| PUT | `/api/v1/tasks/{uuid}` | All* | Update task (requires `version`) |
| DELETE | `/api/v1/tasks/{uuid}` | Admin/Manager | Delete task |
| GET | `/api/v1/notifications` | Authenticated | My notifications |
| GET | `/api/v1/notifications/unread-count` | Authenticated | Unread count |
| PATCH | `/api/v1/notifications/{uuid}/read` | Authenticated | Mark read |
| PATCH | `/api/v1/notifications/read-all` | Authenticated | Mark all read |
| GET | `/api/v1/analytics/summary` | Admin/Manager | Overall stats |
| GET | `/api/v1/analytics/tasks-by-status` | Admin/Manager | Task counts by status |
| GET | `/api/v1/analytics/tasks-by-priority` | Admin/Manager | Task counts by priority |
| GET | `/api/v1/analytics/tasks-by-employee` | Admin/Manager | Tasks per employee |
| GET | `/api/v1/analytics/completion-performance` | Admin/Manager | Completed tasks per employee |
| GET | `/api/v1/activity` | Admin/Manager | Activity log for entity |

> *Employees see only their own tasks.

**Pagination:** All list endpoints accept `?page=0&size=20&sort=createdAt&direction=DESC`

**Task Filters:** `?project={uuid}&assignee={uuid}&status=IN_PROGRESS&priority=HIGH`

---

## Test Execution

```bash
# Unit tests only (no DB required)
mvn test -Dtest="**/unit/**"

# All tests including integration (requires Docker for Testcontainers)
mvn verify

# Generate coverage report
mvn jacoco:report
# View: target/site/jacoco/index.html
```

---

## Architectural Decisions

### Technology Choices

| Decision | Choice | Justification |
|----------|--------|---------------|
| Language | Java 21 | LTS, virtual threads (future-ready), strong ecosystem |
| Framework | Spring Boot 3 | Production-grade, comprehensive, opinionated defaults |
| Auth | JWT + BCrypt | Stateless, horizontally scalable; BCrypt strength 12 |
| Database | PostgreSQL | ACID, JSONB, row-level locks, mature; best for relational data |
| Migrations | Flyway | Versioned, reproducible, CI-friendly |
| ORM | Spring Data JPA / Hibernate | Reduces boilerplate; JPQL for complex analytics queries |
| Scheduler | Spring `@Scheduled` | Built-in, sufficient for single-node; see scalability notes |
| Docs | SpringDoc OpenAPI 3 | Auto-generated from annotations, Swagger UI |
| Testing | JUnit 5 + Mockito + Testcontainers | Real DB integration tests without mocking the DB |

### Database Design Highlights
- **UUIDs as public identifiers** – internal `id` (bigserial) for FK performance; `uuid` for API exposure
- **`@Version` field** on `Task` – Hibernate optimistic locking, single extra column, zero DB-lock overhead
- **Composite indexes** – `(assignee_id, status)` and `(project_id, status)` for the most common filter patterns
- **`is_overdue` flag** – bulk-updated by scheduler in a single SQL UPDATE; also computable on read
- **Activity log** – append-only, never updated; indexed on `(entity_type, entity_id)` and `created_at DESC`

### Role Authorization
- Enforced server-side via Spring `@PreAuthorize` and business logic
- Employees: read + update **only their own** assigned tasks
- Managers: manage projects and all tasks within them
- Admins: full access to all resources including user management

---

## Concurrency & Optimistic Locking

### How It Works
Every `Task` row has a `version BIGINT DEFAULT 0`. Hibernate's `@Version` annotation tells JPA to:
1. Include `WHERE version = :expected` in every UPDATE statement
2. Increment the column on each write
3. Throw `ObjectOptimisticLockingFailureException` if 0 rows were affected

### Client Protocol
```json
// 1. GET /api/v1/tasks/{uuid} → note the version field:
{ "uuid": "...", "title": "Fix Bug", "version": 3 }

// 2. PUT /api/v1/tasks/{uuid} → echo the version back:
{ "status": "COMPLETED", "version": 3 }

// If another user already updated the task (version is now 4):
// → HTTP 409 Conflict
{ "success": false, "message": "Task version mismatch. Expected version 4 but received 3. Please reload and retry." }
```

### Expected Conflict Behavior
- Two users load a task at version 3
- User A saves first → task becomes version 4
- User B saves with version 3 → receives HTTP 409
- User B must re-fetch (GET), review the latest state, and re-submit

---

## Scalability for 1,000 Concurrent Users

### Database Improvements
- **Connection pooling** – HikariCP configured with `max-pool-size: 20`; for 1k users, deploy multiple app instances each with its own pool
- **Read replicas** – Route `@Transactional(readOnly = true)` queries to a PG replica
- **Additional indexes** – Add partial index `WHERE status <> 'COMPLETED'` for overdue queries
- **Statement caching** – Hibernate uses prepared statement cache by default

### API Improvements
- **Stateless JWT** – No session affinity needed; any instance can handle any request
- **Pagination enforced** – All list endpoints paginate, preventing large result sets
- **HTTP caching** – Add `Cache-Control` headers for analytics endpoints (tolerate minutes of staleness)

### Deployment Improvements
- **Horizontal scaling** – Run 3+ app replicas behind a load balancer (Nginx, ALB)
- **Scheduler locking** – Replace `@Scheduled` with [ShedLock](https://github.com/lukas-krecan/ShedLock) or Quartz cluster to prevent duplicate scheduler runs across instances
- **Container readiness probe** – `/actuator/health` → Kubernetes readiness/liveness
- **JVM tuning** – `-XX:MaxRAMPercentage=75` already set in Dockerfile; consider G1GC heap sizing

---

## Assumptions & Known Issues

### Assumptions
- Self-registration (`POST /auth/register`) always creates an `EMPLOYEE`; Admins create Managers
- Task filtering is single-filter per request (combine filters via JPA Specification for multi-filter needs)
- Notifications are in-app only; no email/SMS integration required
- Overdue flag is set by the hourly scheduler; until then, tasks past deadline show `isOverdue: false`

### Known Limitations
- The `@Scheduled` jobs are single-node; must add ShedLock for multi-instance deployments
- No refresh token endpoint (extend `AuthService` to add one)
- No file attachment support for tasks
- Analytics queries use JPQL; migrate to native SQL or a dedicated view for very high data volumes

### Incomplete Scope
- No pagination on activity logs by user (by entity is supported)
- No bulk task creation endpoint
