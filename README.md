# Kamvithy - Event Platform

## Database (PostgreSQL)

Set environment variables (do not commit secrets):

- SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/kamvithy
- SPRING_DATASOURCE_USERNAME=postgres
- SPRING_DATASOURCE_PASSWORD=postgres

Create DB:

```sql
CREATE DATABASE kamvithy;
```

Schema file (DDL + triggers):

- See `src/main/resources/db/postgresql/kamvithy_schema.sql`

Recommended:
- For fresh setups, run the SQL file against the `kamvithy` database.
- For production, manage schema with Flyway (already configured).

## File uploads

Images are stored on disk under `uploads/` by default (configurable via `UPLOAD_DIR`). Files are served at `/files/{filename}`.

## Quick start

1. Install PostgreSQL and create the database.
2. Set env vars (SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD). Optionally set `UPLOAD_DIR`.

Security note:
- Never commit `.env` files or credentials to Git. Use environment variables or your CI/CD secrets store.

## Deployment (Docker Compose + Caddy)

1. Copy `.env.example` to `.env` (or `.env.prod`) and fill in values.
2. For local dev (no TLS):
	- `docker compose up -d --build`
3. For prod with TLS via Caddy (uses `docker-compose.prod.yml`):
	- `cp .env.prod .env` (ensure populated with real values)
	- `docker compose -f docker-compose.prod.yml up -d --build`
4. Health check:
	- Visit `https://<your-domain>/actuator/health`

Git hygiene:
- `.env`, `.env.*` are ignored via `.gitignore`.
- If you previously committed a `.env` file, untrack it: `git rm --cached .env .env.prod` and re-commit.
3. Run the app with Maven or your IDE.
