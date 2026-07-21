# Java Spring service with authentication, Authorization, OAuth 2.0, OIDC

Full-stack authentication and authorization demo with Spring Boot 4, Angular, PostgreSQL, Flyway, and Docker Compose.

## Stack

- **Backend**: Spring Boot 4.1, Spring Security 7, OAuth 2.0 / OIDC, JWT, Flyway, PostgreSQL
- **Frontend**: Angular 22 SPA
- **Runtime**: Docker Compose (`postgres`, `backend`, `frontend`)

## Quick start

```bash
cp .env.example .env
docker compose up --build
```

- Frontend: http://localhost:4200
- Backend API: http://localhost:8080

## Default accounts (Flyway seed)

| Username   | Password   | Role        |
|------------|------------|-------------|
| `admin`    | `admin` | ADMIN (+ MEMBER)       |
| `super` | `super` | SUPER_ADMIN (+ ADMIN, MEMBER) |

Members are **not** seeded. They are created on first Google or Facebook SSO login.

## Login rules

- **Admin / super-admin**: username + password only
- **Members**: Google or Facebook SSO only

## OAuth provider setup

Register these redirect URIs in your provider consoles:

- Google / Facebook callback: `http://localhost:8080/login/oauth2/code/google` and `http://localhost:8080/login/oauth2/code/facebook`

Set credentials in `.env`:

```env
GOOGLE_CLIENT_ID=...
GOOGLE_CLIENT_SECRET=...
FACEBOOK_CLIENT_ID=...
FACEBOOK_CLIENT_SECRET=...
```

Without OAuth credentials, username/password login still works for admin users.

## API endpoints

| Endpoint | Method | Auth | Role required |
|----------|--------|------|---------------|
| `/api/auth/login` | POST | Public | ADMIN or SUPER_ADMIN (local) |
| `/api/actions/admin` | POST | Bearer JWT | ADMIN (or higher) |
| `/api/actions/member` | POST | Bearer JWT | MEMBER (or higher) |
| `/api/actions/super-admin` | POST | Bearer JWT | SUPER_ADMIN |
| `/oauth2/authorization/google` | GET | Public | Member SSO |
| `/oauth2/authorization/facebook` | GET | Public | Member SSO |
| `/.well-known/openid-configuration` | GET | Public | OIDC discovery |

## Manual test checklist

1. `admin` / `admin` → Admin **200**, Member **200**, Super Admin **403**
2. `super` / `super` → Super Admin **200**, Admin **200**, Member **200**
3. Google login (member) → Member **200**, Admin **403**, Super Admin **403**
4. Facebook login (member) → same as Google
5. Wrong password → login error, stay on login page
6. Member attempting username/password → rejection message

## Local development (without Docker)

### Backend

```bash
cd backend
./gradlew bootRun
```

Requires PostgreSQL running with credentials from `application.yml`.

### Frontend

```bash
cd frontend
npm install
npm start
```

Uses `http://localhost:8080` as API base URL in development.

## Database migrations

Flyway migrations live in `backend/src/main/resources/db/migration/`:

- `V1__create_schema.sql` — users and roles tables
- `V2__seed_admin_users.sql` — default admin and super-admin

Schema is managed exclusively by Flyway (`spring.jpa.hibernate.ddl-auto=validate`).
