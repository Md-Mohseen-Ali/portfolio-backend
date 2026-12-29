# Portfolio Contact Backend

Spring Boot REST API that accepts contact form submissions from the portfolio and stores them in PostgreSQL. It can also send an email notification when a new message is saved.

## Technology

- Java 17
- Spring Boot 3.2.5
- Spring Web and Bean Validation
- Spring Data JPA / Hibernate
- Spring Boot Mail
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
  "message": "Your message",
  "website": ""
}
```

A valid request returns HTTP 201 with a JSON response. Name, email and message are validated on the server. The message limit is 2,000 characters. The optional `website` field is a honeypot: it must be left empty by real visitors.

Validation failures return HTTP 400 with a field-error map. Requests exceeding the rate limit receive HTTP 429 and a `Retry-After` header.

## Configuration

Copy `.env.example` as a starting point for your local environment, then set real local values. The application requires:

| Variable | Purpose |
|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `FRONTEND_ORIGIN` | Exact browser origin allowed by CORS |
| `PORT` | Optional HTTP port; defaults to 8080 |

Email notifications are optional and disabled by default:

| Variable | Purpose |
|---|---|
| `MAIL_HOST` | SMTP server hostname (defaults to Gmail SMTP) |
| `MAIL_PORT` | SMTP server port (defaults to 587) |
| `MAIL_USERNAME` | SMTP account username and sender address |
| `MAIL_PASSWORD` | SMTP password or provider-specific app password |
| `CONTACT_NOTIFICATION_EMAIL` | Inbox that receives new contact notifications |
| `CONTACT_EMAIL_ENABLED` | Set to `true` only after SMTP settings are configured |

For Gmail SMTP, use a Google App Password rather than your normal account password. Google requires 2-Step Verification to create an App Password. Other SMTP providers can be used by changing the host, port and credentials.

Never commit real database or email credentials. Configure them in your local environment or hosting provider's secret/environment settings. The default CORS origin is the deployed portfolio URL; override it when deploying a different frontend domain.

A message is saved to PostgreSQL before the notification email is attempted. If the mail provider is unavailable, the API still reports the successfully saved message to the visitor and logs the notification failure; the saved database record is not lost.

## Abuse protection

- Three contact submissions per visitor address in a rolling ten-minute window.
- A hidden honeypot field silently discards automated form submissions.
- The rate limiter is in-memory and intended for this single-instance portfolio service. Its counters reset when the process restarts and are not shared across multiple instances. Use a shared store or hosting-edge rate limiter if the service is scaled.

The API reads the visitor address from Render's `X-Forwarded-For` request header when available, falling back to the direct remote address.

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
ContactRateLimiter
      |
      v
ContactService
      |             \
      v              v
PostgreSQL     ContactNotificationService
```

## Database migration note

Hibernate schema auto-update is retained temporarily to avoid applying an unverified migration strategy to the existing production table. Before treating this as a hardened production service, baseline the existing schema with Flyway (or another migration tool), verify it against the live database, and then disable automatic schema updates.
