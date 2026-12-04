# Portfolio Contact Backend

Spring Boot REST API that accepts contact form submissions from the portfolio and stores them in PostgreSQL.

## Technology

- Java 17
- Spring Boot 3.2.5
- Spring Web and Bean Validation
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven and Docker

## API

### Create a contact message

`POST /api/contact`

Content-Type: `application/json`

```json
{
  "name": "Your Name",
  "email": "you@example.com",
  "message": "Your message"
}
```

A valid request returns HTTP 201 with a JSON response. Name, email and message are validated on the server. The message limit is 2,000 characters.

Validation failures return HTTP 400 with a field-error map.

## Configuration

The application requires these environment variables:

| Variable | Purpose |
|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `FRONTEND_ORIGIN` | Exact browser origin allowed by CORS |
| `PORT` | Optional HTTP port; defaults to 8080 |

Never commit real database credentials. Configure them in your local environment or hosting provider's secret/environment settings. The default CORS origin is the deployed portfolio URL; override it when deploying a different frontend domain.

## Run locally

1. Install JDK 17 and Maven.
2. Create a PostgreSQL database.
3. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `FRONTEND_ORIGIN`.
4. Run `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

Run tests with `./mvnw test`.

## Architecture

```text
ContactController
      |
      v
ContactService
      |
      v
ContactRepository
      |
      v
PostgreSQL
```

The API stores contact messages; it does not currently send email notifications.
