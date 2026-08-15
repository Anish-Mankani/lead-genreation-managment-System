# LGMS — Lead Generation & Management System

A centralized platform to collect, organize, and manage business leads across multiple countries and categories — built to replace manual spreadsheet-based lead tracking.

## Tech Stack

- **Backend:** Spring Boot 3, Spring Security (JWT-based auth, RBAC), JdbcTemplate (raw SQL, no ORM)
- **Database:** PostgreSQL
- **Cache / Sessions:** Redis (OTP for password reset, caching for master data)
- **File handling:** Apache POI (Excel), OpenCSV (CSV), iText (PDF reports)
- **Frontend:** Single-file React app (`lgms-frontend.html`) — no build step, runs directly in the browser

## Features

- JWT authentication with role-based access control (`ADMIN`, `MANAGER`, `AGENT`, `VIEWER`)
- Full CRUD for Leads, Categories, Countries
- Lead filtering & full-text search
- Duplicate detection (flags, doesn't block)
- Lead activity timeline (status changes, assignments, notes)
- Multi-user lead assignment (several agents can collaborate on one lead)
- "My Leads" view for any role
- CSV & Excel bulk import (with automatic category/country creation) and export (filtered or full)
- Field-mapping import — map your file's actual columns to lead fields, no fixed format required
- Dashboard stats, agent performance reports, PDF/Excel exportable reports
- User management & role assignment (Admin only)
- Forgot password via OTP (stored in Redis, 5-minute expiry)

## Project Structure

```
src/main/java/com/lgms/leadmanagementsystem/
├── auth/            # Register, login, JWT, forgot/reset password
├── user/            # User model, DAO, admin user management
├── security/        # JWT filter, JwtUtil, CustomUserDetailsService
├── config/          # SecurityConfig, RedisConfig
├── lead/            # Leads, Categories, Countries, Import/Export, Reports
├── exception/        # Global exception handler
└── LeadManagementSystemApplication.java

lgms-frontend.html    # Single-file React frontend (open directly in a browser)
lgms-schema.sql       # Full database schema
```

## Environment Variables

The app reads all sensitive config from environment variables (with local dev fallbacks baked in). Set these in your deployment platform (e.g. Render) or in a local `.env` / shell profile:

| Variable | Description | Example |
|---|---|---|
| `SPRING_DATASOURCE_URL` | Postgres JDBC URL | `jdbc:postgresql://host:5432/dbname` |
| `SPRING_DATASOURCE_USERNAME` | Postgres username | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Postgres password | — |
| `JWT_SECRET` | Secret used to sign JWTs (32+ chars) | — |
| `JWT_EXPIRATION` | Token lifetime in ms | `900000` (15 min) |
| `SPRING_DATA_REDIS_HOST` | Redis host | `xxx.upstash.io` |
| `SPRING_DATA_REDIS_PORT` | Redis port | `6379` |
| `SPRING_DATA_REDIS_PASSWORD` | Redis password | — |

**Never commit real values for these into the repo.** `application.properties` only contains placeholder syntax (`${VAR:default}`) — real secrets live in your deployment platform's environment settings or an untracked local `.env` file.

## Running Locally

### Prerequisites
- Java 21
- Maven (or use the included `./mvnw` wrapper)
- PostgreSQL running locally
- Redis running locally (`brew install redis && brew services start redis` on Mac)

### Setup

1. Create a local Postgres database:
   ```sql
   CREATE DATABASE lgms;
   ```
2. Run the schema:
   ```bash
   psql -U postgres -d lgms -f lgms-schema.sql
   ```
3. Set your local environment variables (or rely on the defaults baked into `application.properties` for local dev)
4. Run the app:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Open `lgms-frontend.html` in your browser. If your backend isn't on `localhost:8080`, update the `API_BASE` constant near the top of the file's `<script>` section.

### First user

Register via the app (`POST /api/auth/register` or the Register screen) — new accounts default to the `AGENT` role. To promote the first user to `ADMIN`, run directly in the database:
```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your@email.com';
```
Log out and back in afterward so the new role is reflected in your session token.

## Deployment

This project is designed to run on free-tier hosting:
- **Backend:** Render (Web Service, connects to this GitHub repo)
- **Database:** Supabase (Postgres)
- **Redis:** Upstash
- **Frontend:** Netlify (static hosting for `lgms-frontend.html`)

Set the environment variables listed above in your Render service's dashboard — don't hardcode them anywhere in the repo.

## API Overview

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login, returns JWT |
| POST | `/api/auth/forgot-password` | Request password reset OTP |
| POST | `/api/auth/reset-password` | Reset password with OTP |
| GET/POST/DELETE | `/api/categories` | Manage categories (Admin only for write) |
| GET/POST/DELETE | `/api/countries` | Manage countries (Admin only for write) |
| GET/POST/PUT/DELETE | `/api/leads` | Lead CRUD |
| GET | `/api/leads/search` | Filtered lead search |
| GET | `/api/leads/my` | Leads assigned to the current user |
| PATCH | `/api/leads/{id}/status` | Change lead status |
| PATCH | `/api/leads/{id}/assign-multiple` | Assign one or more users to a lead |
| GET | `/api/leads/{id}/activity` | Lead activity timeline |
| POST | `/api/leads/{id}/notes` | Add a note to a lead |
| POST | `/api/leads/import` | Bulk import (CSV/Excel, fixed format) |
| POST | `/api/leads/import/preview` | Preview a file's columns before mapped import |
| POST | `/api/leads/import/mapped` | Bulk import with explicit column mapping |
| GET | `/api/leads/export` | Export leads (CSV or Excel, filtered or full) |
| GET | `/api/dashboard/stats` | Dashboard summary stats |
| GET | `/api/dashboard/agent-performance` | Agent performance report |
| GET/PATCH | `/api/users` | Admin user management |

## License

Internal project — Dexter Digitech.
