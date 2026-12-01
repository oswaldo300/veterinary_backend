# Veterinary Backend — Pet and Medical Appointment Management

A secure, documented REST API for veterinary management (pets and medical
appointments), built with Spring Boot.

## Overview

The API manages owners, pets, veterinarians, services and appointments.

- **Owners, pets, veterinarians and services** are catalog resources with
  full CRUD (create, read, update, delete).
- **Appointments are master-detail**: one appointment groups one or more
  services. Prices are always taken from the service catalog and the
  `total` is computed server-side; the client never sends totals.
- **Security**: JWT authentication (HS256, 24 h) with BCrypt password
  hashing and stateless sessions.
- **Documentation**: OpenAPI/Swagger UI with a security scheme, operation
  summaries and documented responses for every endpoint.

## Tech stack

- Spring Boot 4.1.1, Java 25, Gradle
- Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation
- JWT (jjwt 0.12.6, HS256) + BCrypt
- MapStruct 1.6.3
- springdoc-openapi 3.2.0 (Swagger UI)
- PostgreSQL (development/production), H2 (tests)

## Getting started

Requirements: Java 25 and PostgreSQL.

```bash
# 1. Create the database (PostgreSQL)
CREATE DATABASE veterinary;

# 2. Copy the config template and fill in your own values
cp src/main/resources/application.properties.example src/main/resources/application.properties

# 3. Set the required environment variables (no defaults on purpose)
export DB_URL=jdbc:postgresql://localhost:5432/veterinary
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=your_secret_of_at_least_64_characters

# 4. Run
./gradlew bootRun
```

Swagger UI: http://localhost:8080/swagger-ui.html

> `application.properties` is gitignored and must never be committed.
> It holds real credentials. Only `application.properties.example` lives in
> the repository.

On first run, Hibernate creates the tables (`ddl-auto=update`) and the
application seeds demo data: one owner, one veterinarian, five services
and one pet.

### Demo data (seeded on first run)

| Resource | Identifier |
|----------|------------|
| Owner | `OWN-001` — Carlos Mendoza |
| Veterinarian | `VET-1001` — Ana García |
| Pet | Firulais (Labrador, 3 years, 22.5 kg) |
| Services | Consulta general 350, Vacunación 450, Desparasitación 250, Análisis de laboratorio 800, Cirugía menor 2500 |

Demo login: `{"clientId": "OWN-001", "password": "Vet1234!"}`

## Authentication

`POST /auth/login` with a `clientId` and `password` returns a JWT
(`token`, `type: Bearer`, `clientId`). The token is valid for 24 hours
and must be sent in the `Authorization: Bearer <token>` header on every
protected endpoint. In Swagger UI, click **Authorize** and paste only the
token (Swagger adds the `Bearer ` prefix).

The API implements authentication only; no role-based access control is
defined, so requests without a valid token are rejected with `401`.

## Project structure

```
src/main/java/com/tecnm/veterinary/
├── config/            # DataSeeder (demo data on first run)
├── domain/
│   ├── dto/           # Data transfer objects
│   └── service/       # Business rules (appointment creation, totals)
├── persistence/
│   ├── entity/        # JPA entities (6 tables)
│   └── repository/    # Spring Data repositories
└── web/
    ├── controller/    # REST endpoints (one controller per resource)
    ├── dto/           # Request/response models
    └── security/      # SecurityConfig, JwtFilter, JwtUtil
```

## API endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /auth/login | Login, returns JWT | Public |
| GET | /owners | List all owners (paged) | Bearer |
| GET | /owners/{id} | Get owner by id | Bearer |
| POST | /owners | Create owner (201) | Bearer |
| PUT | /owners/{id} | Update owner | Bearer |
| DELETE | /owners/{id} | Delete owner (204; 409 if it has pets) | Bearer |
| GET | /pets | List all pets (paged) | Bearer |
| GET | /pets/{id} | Get pet by id | Bearer |
| POST | /pets | Create pet (201) | Bearer |
| PUT | /pets/{id} | Update pet | Bearer |
| DELETE | /pets/{id} | Delete pet (204; 409 if it has appointments) | Bearer |
| GET | /veterinarians | List all veterinarians (paged) | Bearer |
| GET | /veterinarians/{id} | Get veterinarian by id | Bearer |
| POST | /veterinarians | Create veterinarian (201) | Bearer |
| PUT | /veterinarians/{id} | Update veterinarian | Bearer |
| DELETE | /veterinarians/{id} | Delete veterinarian (204; 409 if it has appointments) | Bearer |
| GET | /services | List all services (paged) | Bearer |
| GET | /services/{id} | Get service by id | Bearer |
| POST | /services | Create service (201) | Bearer |
| PUT | /services/{id} | Update service | Bearer |
| DELETE | /services/{id} | Delete service (204; 409 if used in an appointment) | Bearer |
| GET | /appointments | List all appointments (paged) | Bearer |
| GET | /appointments/{id} | Get appointment by id (with details) | Bearer |
| GET | /appointments/pet/{petId} | List appointments of a pet (paged) | Bearer |
| GET | /appointments/status/{status} | List appointments by status, e.g. SCHEDULED (paged) | Bearer |
| POST | /appointments | Create appointment with services (201) | Bearer |
| PUT | /appointments/{id} | Update appointment | Bearer |
| DELETE | /appointments/{id} | Delete appointment (204) | Bearer |

### Pagination

Every list endpoint returns a Spring `Page`: `content` holds the items and
`totalElements`, `totalPages`, `number` and `size` describe the page.
Use `?page=0&size=10&sort=name,asc` — `sort` accepts the JSON field names
(`price`, `dateTime`, `status`, ...) and defaults to page 0, size 20.
`GET /appointments/status/{status}` returns an empty page (200) for an
unknown status; `GET /appointments/pet/{petId}` returns 404 for an
unknown pet.

### Create appointment (master-detail, nested JSON)

`POST /appointments` — `unitPrice` and `subtotal` are computed server-side
from the service price; the client never sends totals. The appointment and
its details are persisted in a single transaction (`@Transactional` with
`CascadeType.ALL`): if any service is missing, nothing is saved.

```json
{
  "petId": 1,
  "veterinarianId": 1,
  "dateTime": "2026-12-01T10:00:00",
  "reason": "Vacunación anual",
  "status": "SCHEDULED",
  "services": [
    { "serviceId": 2, "quantity": 1 }
  ]
}
```

## Error handling

| Status | Meaning |
|--------|---------|
| 400 | Validation error or malformed JSON |
| 401 | Missing, invalid or expired token |
| 404 | Resource not found (owner, pet, veterinarian, service, appointment) |
| 409 | Conflict — the record is referenced by other data (foreign key) |
| 500 | Unexpected server error |

Deleting an owner with pets, a pet with appointments, a veterinarian with
appointments, or a service used in an appointment returns `409`, never
`500`: the database protects referential integrity.

## Tests

```bash
./gradlew test
```

28 integration tests (H2 in-memory, `VeterinaryApiIntegrationTest`) cover:

- Login OK / wrong credentials 401 / unknown owner 401; the owner response
  never leaks the password hash.
- Full CRUD cycle for every catalog: owners (including "update without a
  password keeps the stored hash and login still works"), pets,
  veterinarians and services — create 201, get, update, delete 204,
  get after delete 404.
- Appointment lifecycle: create with nested services (server-computed
  total), get with details, update status to COMPLETED keeping the booked
  services and the total, delete 204 and get 404 afterwards.
- Security: `GET` without a token returns 401 on every protected group
  (`/owners`, `/pets`, `/veterinarians`, `/services`, `/appointments`).
- Cascade: creating an appointment persists its details; deleting an
  appointment removes its details (the freed service can then be deleted).
- Error contract: 404 on missing ids, 400 on invalid bodies and malformed
  JSON, 409 (not 500) when deleting an owner with pets, a pet with
  appointments, a veterinarian with appointments, or a service used in an
  appointment.
- Seeded demo data: the list endpoints return the demo owner `OWN-001`,
  veterinarian `VET-1001`, the 5 seeded services and the pet Firulais.
- Pagination and filters: list endpoints return a `Page` (`content`,
  `totalElements`, `totalPages`); `?page=1&size=2` and `?sort=price,desc`
  work on the JSON field names; `/appointments/status/{status}` returns
  only that status (empty page for an unknown status) and
  `/appointments/pet/{petId}` is paged and still 404s for an unknown pet.

## Author

Oswaldo Carrillo Moreno — Ingeniería en Sistemas, Instituto Tecnológico
de Mérida. Academic project, Desarrollo Back-end.
