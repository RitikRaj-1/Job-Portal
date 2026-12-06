# Job Portal

A job marketplace split into Spring Boot services. Job seekers keep a resume, save openings, and apply. Employers register one company, post jobs, and move applications through review. The API gateway is the public entry point. Application emails go out through Kafka, not a direct call from the application service.

Java 21, Spring Boot 4.0.9, Spring Cloud 2025.1.1. Each business service has its own PostgreSQL database. Services find each other through Eureka and call each other with OpenFeign. Shared configuration comes from a Spring Cloud Config server.

## Architecture

Clients talk only to the gateway. The gateway checks the JWT, applies the Redis rate limit, and routes through Eureka. The application, job, and preferences services call other services with OpenFeign. Those calls sit behind a Resilience4j circuit breaker. Application emails are Kafka events, consumed by the notification service.

```mermaid
flowchart TB
  client[Browser or API client]

  subgraph edge [Edge]
    gateway[API gateway :5000<br/>JWT and Redis rate limit]
  end

  redis[(Redis :6379)]
  eureka[Eureka :8761]
  config[Config server :8888]
  kafka[(Kafka<br/>IDE :9094 / Compose :9092)]

  client --> gateway
  gateway --> redis
  gateway -.-> eureka
  gateway -.-> config

  subgraph feign [OpenFeign with circuit breaker]
    application[Application :5005]
    job[Job :5003]
    preferences[Preferences :5006]
  end

  subgraph direct [No outbound Feign calls]
    user[User :5001]
    company[Company :5002]
    resume[Resume :5004]
    ai[AI :5010]
    notification[Notification :5007]
  end

  gateway --> user
  gateway --> company
  gateway --> job
  gateway --> resume
  gateway --> application
  gateway --> preferences
  gateway --> ai
  gateway --> notification

  application --> user
  application --> company
  application --> job
  application --> resume
  application --> ai
  job --> company
  preferences --> job

  application --> kafka
  kafka --> notification
```

Every running service registers with Eureka and imports configuration from the config server. User, company, job, resume, application, preferences, and notification each have their own Postgres database, on host ports 5433 through 5439. The AI service has no database. The other AI routes, such as resume summaries and job descriptions, are called by the frontend through `/api/ai/**`. Only cover-letter generation and screening are called by the application service.

## Repository layout

| Path | What it is |
| --- | --- |
| `common-lib` | Shared DTOs, enums, Kafka event types, and the local `.env` loader |
| `clients` | One OpenFeign client module per service that other services call |
| `cloud` | Eureka registry, config server, and API gateway |
| `services` | User, company, job, resume, application, preferences, AI, and notification |
| `docker` | Compose file for Postgres, Kafka, and the service images |

## Services

Call the stack through the gateway on port **5000**. The other ports are the services themselves, useful when you run one module from the IDE.

| Service | Module | Eureka name | Port | Database |
| --- | --- | --- | --- | --- |
| API gateway | `cloud/job-portal-api-gateway` | `job-portal-api-gateway` | 5000 | — |
| User | `services/job-portal-user-service` | `job-portal-user-service` | 5001 | `localhost:5433` / `job-portal-service-user` |
| Company | `services/job-portal-company-service` | `job-portal-company-service` | 5002 | `localhost:5434` / `job-portal-service-company` |
| Job | `services/job-portal-job-service` | `job-portal-job-service` | 5003 | `localhost:5435` / `job-portal-service-job` |
| Resume | `services/job-portal-resume-service` | `job-portal-resume-service` | 5004 | `localhost:5436` / `job-portal-service-resume` |
| Application | `services/job-portal-application-service` | `job-portal-application-service` | 5005 | `localhost:5438` / `job-portal-service-application` |
| Preferences | `services/job-portal-preferences` | `job-portal-preferences` | 5006 | `localhost:5437` / `job-portal-service-preferences` |
| Notification | `services/job-portal-notification-service` | `job-portal-notification-service` | 5007 | `localhost:5439` / `job-portal-service-notification` |
| AI | `services/job-portal-ai-service` | `job-portal-ai-service` | 5010 | — |
| Eureka | `cloud/job-portal-service-registry` | `job-portal-service-registry` | 8761 | — |
| Config server | `cloud/job-portal-config-server` | `job-portal-config-server` | 8888 | — |

From the IDE, Kafka is `localhost:9094`. Containers still use `kafka:9092`. Postgres user is `postgres`. The config server reads [job-portal-config](https://github.com/RitikRaj-1/job-portal-config).

## Prerequisites

- JDK 21 (`java -version` must report 21 before Maven runs)
- Maven 3.9 or newer
- Docker, when you want the full stack

## Configuration

Secrets stay out of Git. `.env` and `docker/.env` are gitignored. Copy the template twice and fill in both copies:

```powershell
copy .env.example .env
copy .env.example docker\.env
```

Each service `main` method calls `LocalDotenvLoader.load()` before Spring starts. The loader walks up from the working directory and reads the root `.env`, including when IntelliJ runs the service with DevTools. Compose reads `docker/.env`. A non-blank environment variable or system property wins over the file.

| Variable | Purpose |
| --- | --- |
| `DB_PASSWORD` | Password for every Postgres container and service datasource |
| `JWT_SECRET` | Secret the user service uses to sign tokens and the gateway uses to check them |
| `GEMINI_API_KEY` | Key for the AI service |
| `GEMINI_MODEL` | Gemini model. The template defaults to `gemini-3.5-flash-lite` |
| `MAIL_HOST`, `MAIL_PORT` | SMTP server. The template uses `smtp.gmail.com` on port `587` |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Mail account used by the notification service. Leave them empty if you do not need real email |

Use a Gmail app password for `MAIL_PASSWORD` if you send through Gmail. The notification service still starts without mail credentials; it only fails when it tries to send.

## Run the full stack

From the repository root, with JDK 21 on `PATH`:

```powershell
mvn clean install -DskipTests
mvn jib:dockerBuild -pl cloud/job-portal-service-registry,cloud/job-portal-config-server,cloud/job-portal-api-gateway,services/job-portal-user-service,services/job-portal-company-service,services/job-portal-job-service,services/job-portal-resume-service,services/job-portal-application-service,services/job-portal-preferences,services/job-portal-ai-service,services/job-portal-notification-service
```

`jib:dockerBuild` loads local images named `ritikraj1/<service>:latest`, which is what Compose expects. Leave `-am` off that second command. It would also try to build the library modules, and those have no image.

Then start the stack:

```powershell
cd docker
docker compose up
```

| URL | What you get |
| --- | --- |
| http://localhost:5000 | API gateway |
| http://localhost:8761 | Eureka dashboard |

Signup and login are open:

- `POST /auth/signup`
- `POST /auth/login`

Other gateway routes expect `Authorization: Bearer <token>`. The gateway forwards the user id and role as `X-User-Id` and `X-User-Role`.

| Gateway path | Service |
| --- | --- |
| `/auth/**`, `/api/users/**`, `/api/admin/**` | User |
| `/api/companies/**` | Company |
| `/api/jobs/**` | Job |
| `/api/resumes/**` | Resume |
| `/api/applications/**` | Application |
| `/api/preferences/**` | Preferences |
| `/api/ai/**` | AI |
| `/api/notification/**` | Notification |

`/api/admin/**` also requires `ROLE_ADMIN`.

## Rate limiting

The gateway limits requests with Bucket4j, and the buckets are stored in Redis. Every gateway instance that uses the same Redis shares one counter per caller. A rejected request returns **429** with `X-RateLimit-Remaining` and is not forwarded.

| Route | Limit | Redis key |
| --- | --- | --- |
| `/auth/**` | 10 requests per minute | `auth:` plus the client IP |
| Every other gateway route | 60 requests per minute | `user:` plus the user id from a valid token, otherwise `ip:` plus the client IP |

From the IDE, the gateway uses `redis://localhost:6379`. Compose sets `RATE_LIMIT_REDIS_URI=redis://redis:6379` and starts Redis 7 on port 6379. Start Redis before the gateway:

```powershell
cd docker
docker compose up redis
```

## Run one service from the IDE

Start the registry, then the config server, then the service you are changing. Restart the service after a `.env` change so `LocalDotenvLoader.load()` runs again. For the gateway, Redis must be running. For the application or notification service, Kafka must be running. Use `localhost:9094` from the IDE. For anything that stores data, that service's Postgres database must be running. `docker compose up` on just those containers is enough when you do not want the whole stack.

## How requests move

OpenFeign clients live in `clients/` and use the Eureka name. A service depends only on the clients it calls.

- The application service loads the job, the candidate's resume, the candidate, and the company while an application is created.
- If the cover letter is blank, it asks the AI service for one. A failure there does not reject the application.
- Screening runs after the application is saved and stores a score.
- The job service checks that the employer already has a company before a job can be created.
- The preferences service checks that the job exists before it is saved.

Those calls time out rather than hang: 3 seconds to connect and 10 seconds to read, with 20 seconds for the AI client. The same three services enable `spring.cloud.openfeign.circuitbreaker.enabled` and depend on `spring-cloud-starter-circuitbreaker-resilience4j`. After repeated failures, Resilience4j opens the circuit and later calls fail fast instead of waiting on the down service. If a downstream call fails while reading an application back, the response still returns, with only the id filled in for the missing piece.

Application events are published to Kafka:

- `application.submitted`
- `application.status.changed`

The notification service consumes both in the group `job-portal-notification`. It records the event id before sending mail, so a redelivery does not send the same email again. A failed send removes that record so Kafka can retry. Star and hard delete do not send mail.

## Roles and main rules

`ROLE_JOB_SEEKER` and `ROLE_EMPLOYER` can sign up. `ROLE_ADMIN` cannot.

An employer owns one company. A new job is a draft. That employer can publish or close it. A seeker can apply once to an open, active job whose deadline has not passed, and only with a resume they own. Score bands after screening are `AUTO_SHORTLISTED` (80 and above), `REVIEW_RECOMMENDED` (60 and above), `PENDING_REVIEW` (40 and above), and `LOW_MATCH` below that.

## Tests

From the repository root, still on JDK 21:

```powershell
mvn test
```

Notification tests use an embedded Kafka broker and an in-memory database. They do not send real email.
