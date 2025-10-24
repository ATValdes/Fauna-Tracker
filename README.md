# Fauna-Tracker — Backend Service

Fauna-Tracker is a production-ready backend service implemented with Java and Spring Boot. It provides a secure REST API to register and manage users, record wildlife observations (with image uploads), and query similar observations from the public iNaturalist API. The project illustrates competencies required for a backend engineering role: API design, authentication & authorization, data modelling, persistence, external API integration, file handling, automated testing and deployment considerations.

---

## One-line summary

Spring Boot REST API with JWT authentication, role-based authorization, image uploads, flexible search using JPA Specifications, iNaturalist integration, and Testcontainers-based integration tests.

---

## Highlights

- Designed and implemented a layered backend (Controller → Service → Repository) using Spring Boot and Spring Data JPA.
- Implemented stateless authentication with JWT and role-based access control (ROLE_USER, ROLE_ADMIN).
- Built secure file upload flow for observation images and an image metadata model.
- Implemented advanced search with Spring Data JPA Specifications (filter by species and date range) and pageable results.
- Integrated third-party REST API (iNaturalist), mapping external data to internal DTOs.
- Wrote integration tests with Testcontainers (PostgreSQL) to ensure production-like DB behavior.
- Applied DTOs and mappers to decouple API contract from persistence model, improving maintainability and testability.

---

## Table of contents

- Quickstart
- Architecture & modules
- Data model
- Security
- API reference (selected)
- Search, filtering & pagination
- File storage & handling
- External integration — iNaturalist
- Validation & error handling
- Testing strategy
- Environment variables
- Design trade-offs & future improvements

---

## Quickstart

Prerequisites:
- Java 17+
- Maven
- Docker (required for Testcontainers integration tests)

Local run:
1. Set environment properties (or edit src/main/resources/application.properties).
2. Build and run:
   - mvn clean package
   - mvn spring-boot:run
   - or: java -jar target/*.jar
3. API base: http://localhost:8080

Run tests:
- mvn test
(Testcontainers integration tests require Docker daemon)

---

## Architecture & modules

- `controller/` — REST controllers (AuthController, UserController, ObservationController)
- `service/` — Business logic (UserService, ObservationService, INaturalistService, ObservationImageService)
- `repository/` — Spring Data JPA repositories
- `model/` — JPA entities (User, Role, Observation, ObservationImage)
- `dto/` — Request and response DTOs (ObservationRequestDTO, ObservationResponseDTO, UserRequestDTO, INaturalistObservationDTO)
- `mapper/` — Entity ↔ DTO mappers
- `specification/` — Spring Data Specifications for flexible queries
- `security/` — JWT provider, filters, and security configuration
- `exception/` — Global exception handling

Patterns:
- DTOs and mappers for clear API contracts.
- Service layer encapsulates business rules and transactions.
- Specifications for composable query filters.
- Passwords encoded and tokens signed securely for stateless auth.

---

## Data model (concise)

- User: id, username, email, password (encoded), roles (Set<Role>)
- Role: id, name (ROLE_USER, ROLE_ADMIN)
- Observation: id, species, notes, observedAt (LocalDate), latitude, longitude, isPublic, user (owner)
- ObservationImage: id, imageUrl (path or URL), observation

Notes:
- DTOs hide internal fields (e.g., password) from API responses.
- Mappers centralize field conversions and nested DTO population.

![DB Diagram](./database.png)

---

## Security

- Authentication: JWT (HMAC) tokens issued at login.
- Authorization: method-level with @PreAuthorize and role checks.
- Password storage: Spring Security PasswordEncoder (bcrypt recommended).
- Token lifecycle: configurable TTL via jwt.expirationMs.
- Seeded roles and sample admin/user at startup if DB empty.

Security improvements to consider (production):
- Use strong jwt.secret managed by a secrets manager.
- Use HTTPS; set secure cookie flags where applicable.
- Implement refresh tokens or short TTL + refresh endpoint.
- Consider token revocation strategy or allowlist for logout.

---

## Selected API endpoints

Auth
- POST /auth/login
  - Body: { "username": "", "password": "" }
  - Response: { "token": "<JWT>" }

Users
- POST /api/users — Register (open)
- GET /api/users — List (ADMIN)
- GET /api/users/{id} — Get (ADMIN)
- DELETE /api/users/{id} — Delete (ADMIN)

Observations (authenticated)
- GET /api/observations
  - Query params: species (partial), from (yyyy-MM-dd), to (yyyy-MM-dd), pageable params
- POST /api/observations (multipart/form-data)
  - Part `observation`: JSON ObservationRequestDTO
  - Part `images`: files
- GET /api/observations/{id}
- DELETE /api/observations/{id}
- GET /api/observations/{id}/similar — returns mapped iNaturalist results

Example cURL (create observation):
curl -X POST http://localhost:8080/api/observations \
  -H "Authorization: Bearer <token>" \
  -F 'observation={"species":"Fox","latitude":-38,"longitude":-57,"isPublic":true};type=application/json' \
  -F "images=@/path/to/photo.jpg"

---

## Search, filtering & pagination

- Implemented with Spring Data JPA Specifications:
  - speciesContains(species) — substring search
  - dateBetween(from, to) — inclusive date range
  - belongsToUserOrPublic(userId) — visibility rule
- Controller accepts Pageable to return Page<ObservationResponseDTO>.

Benefits:
- Minimal repository methods, high flexibility, composable predicates.

---

## File storage & handling

- Multipart uploads accepted in observation create endpoint.
- Image metadata stored in ObservationImage, file stored in local directory (app.upload.dir).
- Production: replace local storage with S3/GCS; serve via CDN; store stable publicly accessible URLs.
- 
---

## External integration — iNaturalist

- INaturalistService queries https://api.inaturalist.org/v1/observations with taxon_name and photos=true.
- Results mapped to INaturalistObservationDTO using Jackson.

Possible Upgrades:
- Add caching, retry/backoff, and rate-limit handling.

---

## Validation & error handling

- Request DTOs annotated with Jakarta Validation annotations.
- GlobalExceptionHandler returns consistent error responses with HTTP status and message.

---

## Testing strategy

- Integration tests with SpringBootTest and Testcontainers (PostgreSQL) to validate repository queries.
- Run tests: mvn test

---

## Environment variables / properties (important)

- spring.datasource.url
- spring.datasource.username
- spring.datasource.password
- jwt.secret
- jwt.expirationMs
- app.upload.dir
- cors.allowedOrigins

---

## Design trade-offs & future improvements

- Local file storage chosen for simplicity → migrate to cloud object storage for production.
- JWT stateless approach is scalable but needs revocation strategy for session invalidation.
- (Implement refresh tokens and token blacklisting if logout/revocation is required.)
- Add OpenAPI documentation and request/response examples.
- Add caching for iNaturalist results and heavy queries.
- Add role/permission management UI or admin endpoints.
- Migrate to PostgreSQL instead of MySQL in production.
- Add monitoring/metrics (Micrometer), tracing (OpenTelemetry), and centralized logs.
- Add endpoint to export user data as CSV or JSON for Data Analysis.

---