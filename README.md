# Pandollar Lead Management API

A CRM Lead Management backend built with Java 17 and Spring Boot 3.

## Tech Stack

- Java 17
- Spring Boot 3.4.2
- Spring Data JPA / Hibernate
- MySQL
- Lombok
- Bean Validation (Jakarta)

---

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

---

## Database Setup

1. Make sure MySQL is running on your machine.
2. Create the database (the app can also do this automatically via `createDatabaseIfNotExist=true`):

```sql
CREATE DATABASE pandollar_leads;
```

3. Open `src/main/resources/application.yml` and update your credentials:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pandollar_leads?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: your_password   # <-- change this
```

---

## Running the Application

```bash
./mvnw spring-boot:run
```

The server starts on **http://localhost:8080**

> Hibernate is configured with `ddl-auto: update`, so all tables are created automatically on first run.

---

## API Endpoints

### Leads

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/leads` | Create a new lead |
| GET | `/api/leads` | Get all leads |
| GET | `/api/leads/{id}` | Get a single lead |
| PUT | `/api/leads/{id}` | Update a lead |
| POST | `/api/leads/{id}/convert` | Convert lead to customer |

### Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get a single customer |

---

## Example Requests

### Create a Lead
```bash
curl -X POST http://localhost:8080/api/leads \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice Smith", "email": "alice@example.com", "phone": "+256700123456"}'
```

### Update a Lead
```bash
curl -X PUT http://localhost:8080/api/leads/1 \
  -H "Content-Type: application/json" \
  -d '{"status": "CONTACTED"}'
```

### Convert a Lead to Customer
```bash
curl -X POST http://localhost:8080/api/leads/1/convert
```

---

## Lead Statuses

| Status | Description |
|--------|-------------|
| `NEW` | Default on creation |
| `CONTACTED` | Lead has been contacted |
| `QUALIFIED` | Lead has been qualified |
| `CONVERTED` | Lead converted to a customer (terminal — set only via /convert) |

---

## Running Tests

```bash
./mvnw test
```

---

## Assumptions

- MySQL is the database. Credentials must be configured in `application.yml` before running.
- `ddl-auto: update` means Hibernate manages the schema automatically — no manual SQL migrations needed.
- A lead's email must be unique across all leads.
- Once a lead is `CONVERTED`, it cannot be updated or converted again.
- The `CONVERTED` status cannot be set manually via the update endpoint — only through the `/convert` action.
- Customers are read-only records derived from leads; they are created only via the conversion flow.
