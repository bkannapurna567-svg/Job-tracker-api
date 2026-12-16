# Job Application Tracker API

A small Spring Boot REST API for tracking job applications — built as a
portfolio project for a Junior Java Developer role (Java / Spring Boot,
SQL, plus a NoSQL-style store).

## What it demonstrates

- **Spring Boot 3, Java 17** — REST controllers, service layer, validation
- **SQL via JPA / Hibernate + H2** — `JobApplication` entity, Spring Data
  repository with derived queries (`findByStatus`, `findByCompany…`,
  `findByVisaSponsorshipTrue`)
- **NoSQL-style document store** — free-form notes are stored in a
  thread-safe in-memory `ConcurrentHashMap` document store
  (`notes/InMemoryNoteStore`), separate from the relational side.
  Documents carry arbitrary string fields, like a MongoDB document.
  Data is lost on restart — stated openly, and the class is written so
  it can be swapped for a real document store later.
- **Validation and error handling** — Bean Validation on the entity,
  a salary rule in the service (`salaryMin <= salaryMax`), and a
  `@RestControllerAdvice` returning 400 / 404 JSON errors
- **Tests** — service tests and MockMvc controller tests

## How to run

Requires Java 17+ and Maven.

```bash
cd job-tracker-api
./mvnw spring-boot:run
# or, if Maven is installed:
mvn spring-boot:run
```

The API runs on `http://localhost:8080`.
The H2 console is at `http://localhost:8080/h2-console`
(JDBC URL `jdbc:h2:mem:jobtracker`, user `sa`, empty password).

> Note: this project ships without a Maven wrapper (`mvnw`). Use a
> locally installed Maven, or generate one with `mvn wrapper:wrapper`.

## API

| Method | Path | What it does |
|---|---|---|
| POST | `/api/applications` | Create an application |
| GET | `/api/applications` | List all, or filter with `?status=APPLIED`, `?company=BeaconFire`, `?visaSponsorship=true` |
| GET | `/api/applications/{id}` | Get one |
| PUT | `/api/applications/{id}` | Replace one |
| PATCH | `/api/applications/{id}/status` | Change status, body `{"status": "INTERVIEW"}` |
| DELETE | `/api/applications/{id}` | Delete one |
| POST | `/api/applications/{id}/notes` | Add a free-form note document |
| GET | `/api/applications/{id}/notes` | List notes for an application |
| DELETE | `/api/applications/{id}/notes/{noteId}` | Delete a note |

Statuses: `APPLIED`, `INTERVIEW`, `OFFER`, `REJECTED`, `WITHDRAWN`.

## Example

```bash
curl -X POST http://localhost:8080/api/applications \
  -H 'Content-Type: application/json' \
  -d '{"company": "BeaconFire", "roleTitle": "Junior Java Developer",
       "location": "Central NJ, USA", "status": "APPLIED",
       "remoteType": "HYBRID", "visaSponsorship": true, "currency": "USD"}'

curl 'http://localhost:8080/api/applications?visaSponsorship=true'

curl -X POST http://localhost:8080/api/applications/1/notes \
  -H 'Content-Type: application/json' \
  -d '{"title": "Recruiter call", "body": "Asked about Spring Boot and SQL.",
       "fields": {"contact": "recruiter", "followUp": "2026-12-20"}}'
```

## Tests

```bash
mvn test
```

Verified 16 Dec 2026: **6/6 tests pass** (service + MockMvc
controller tests), and the app boots on port 8080 and serves the API
over real HTTP (create → 201, list, unknown id → 404). See the
parent README for how this was verified in a sandbox where Maven
itself could not download dependencies.

## What a reviewer should look at

1. `service/JobApplicationService.java` — business rules, kept out of the controller
2. `notes/InMemoryNoteStore.java` — the NoSQL-style document store and why it is separate from JPA
3. `exception/GlobalExceptionHandler.java` — consistent 400 / 404 responses
4. `src/test/java/com/nandish/jobtracker/` — service and MockMvc tests, including the salary validation rule
