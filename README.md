# Job Portal

A multi-service job marketplace. Job seekers keep resumes and apply to openings. Employers manage a company and its jobs. An API gateway checks JWTs, and a notification service emails candidates when an application is submitted or its status changes.

The backend is Java 21, Spring Boot 4, and Spring Cloud. Each business service has its own PostgreSQL database. Services call each other with OpenFeign through Eureka. Application emails are published to Kafka.

## Services

| Service | Port | Responsibility |
| --- | --- | --- |
| API gateway | 5000 | Routes and JWT checks |
| User | 5001 | Signup, login, profiles |
| Company | 5002 | One company per employer |
| Job | 5003 | Draft, publish, search |
| Resume | 5004 | Resumes and their sections |
| Application | 5005 | Apply, withdraw, status, notes |
| Preferences | 5006 | Saved jobs |
| Notification | 5007 | Email from Kafka events |
| AI | 5010 | Gemini helpers for resumes, jobs, and applications |
| Eureka | 8761 | Service discovery |
| Config server | 8888 | Central configuration |

PostgreSQL host ports are 5433 through 5439. Kafka is on 9092.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker, for the full stack

The default `JAVA_HOME` on this machine may be JDK 17. Point Maven at JDK 21 before building:

```powershell
$env:JAVA_HOME = "C:\Users\ritikrp\.jdks\ms-21.0.13.1"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
```

## Local secrets

Passwords and API keys are not stored in Git. Copy the template and fill in your own values:

```powershell
copy .env.example .env
copy .env.example docker\.env
```

`docker/.env` in this working copy already has the local values used for development. Spring Boot finds the root `.env` by walking up from the module directory, so running a service from the IDE keeps working. Existing environment variables win over the file.

| Variable | Used by |
| --- | --- |
| `DB_PASSWORD` | Postgres containers and service datasources |
| `JWT_SECRET` | User service, when signing tokens, and the gateway, when checking them |
| `GEMINI_API_KEY` | AI service |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Notification service |

## Run the stack

Build the images once, from the repository root:

```powershell
mvn clean install -DskipTests
mvn jib:dockerBuild -pl cloud/job-portal-service-registry,cloud/job-portal-config-server,cloud/job-portal-api-gateway,services/job-portal-user-service,services/job-portal-company-service,services/job-portal-job-service,services/job-portal-resume-service,services/job-portal-application-service,services/job-portal-preferences,services/job-portal-ai-service,services/job-portal-notification-service
```

Then start Compose from `docker`. That directory's `.env` supplies `DB_PASSWORD` and the other secrets:

```powershell
cd docker
docker compose up
```

The gateway is at `http://localhost:5000`. Signup and login are `POST /auth/signup` and `POST /auth/login`. Every other route expects `Authorization: Bearer <token>`.

## Run one service from the IDE

Start Eureka and the config server first, then the service you are working on. The config server clones `https://github.com/RitikRaj-1/job-portal-config`. The root `.env` is picked up automatically.

## How the services talk

OpenFeign clients live under `clients/` and use the Eureka service name. The application service loads the job, resume, candidate, and company while an application is created. If the cover letter is empty, it asks the AI service for one. Screening runs after the save and stores a score.

Kafka topics:

- `application.submitted`
- `application.status.changed`

The notification service consumes both. A processed event id is stored so a redelivery does not send the same email twice.

## Roles

- `ROLE_JOB_SEEKER` and `ROLE_EMPLOYER` can self-register.
- `ROLE_ADMIN` cannot self-register.
- An employer can own one company. A job is created as a draft and can be published or closed by that employer.
- A seeker can apply once per open job, using a resume they own.

## Tests

```powershell
mvn test
```

The notification tests use an embedded Kafka broker and an in-memory database. They do not send real email.
