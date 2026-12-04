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

Copy `.env.example` as a starting point for your local environment, then set real local values. The application requires:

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
3. Set the database variables from `.env.example` in your shell or IDE run configuration. Spring Boot does not automatically load a dotenv file.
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

The API stores contact messages; it does not currently send email notifications. The endpoint does not yet implement rate limiting; configure throttling at the hosting platform, reverse proxy or WAF.

## Database migration note

Hibernate schema auto-update is retained temporarily to avoid applying an unverified migration strategy to the existing production table. Before treating this as a hardened production service, baseline the existing schema with Flyway (or another migration tool), verify it against the live database, and then disable automatic schema updates.
