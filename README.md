# Room Booking Management System — Backend

Spring Boot REST API for managing rooms and user bookings.

Base Java package: `com.roombooking`.

DEPLOYED BACKEND:(https://room-management-backend-ms2f.onrender.com)

## Technology

- Java 17 or later
- Spring Boot 3.5
- Spring Web
- Spring Security
- JWT authentication (JJWT)
- MongoDB / MongoDB Atlas
- Spring Data MongoDB
- Jakarta Bean Validation
- Swagger UI / OpenAPI
- Maven

## Implemented functionality

- User registration and login.
- BCrypt password hashing.
- JWT bearer-token authentication.
- Separate `USER` and `ADMIN` roles.
- Initial administrator creation and repair/update from configured admin settings.
- Admin room creation, room update, room deactivation and complete room listing.
- Authenticated room listing.
- User room booking, booking history, individual booking lookup and cancellation.
- Admin view of all bookings.
- Booking overlap detection for the same room and date.
- Request validation and consistent API error responses.
- Swagger bearer-token authorization for protected endpoints.

## MongoDB collections

The application uses these collections:

- `users`
- `rooms`
- `bookings`

MongoDB creates each collection when the first document is saved.

## Configuration

The application reads configuration from environment variables. For local development, it can also load a `.env` file from the project root.

1. In PowerShell, run `Copy-Item .env.example .env` from the project root.
2. Open `.env`.
3. Replace every placeholder with your own MongoDB and administrator settings.
4. Generate a new JWT secret as described below.
5. Do not upload `.env` to GitHub or share it in screenshots or chat.

Required settings:

| Variable | Purpose |
|---|---|
| `MONGODB_URI` | MongoDB connection string |
| `JWT_SECRET` | Base64-encoded random secret containing at least 32 random bytes |
| `ADMIN_NAME` | Initial administrator display name |
| `ADMIN_EMAIL` | Initial administrator email |
| `ADMIN_PASSWORD` | Initial administrator password |

Optional settings:

| Variable | Default | Purpose |
|---|---|---|
| `MONGODB_DATABASE` | `room_booking` | MongoDB database name |
| `JWT_EXPIRATION_MS` | `3600000` | Access-token lifetime in milliseconds |
| `PORT` | `8080` | HTTP server port |

### Generate a JWT secret in PowerShell

Run this in PowerShell. Copy the output into the `JWT_SECRET` value in `.env`.

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:JWT_SECRET
$rng.Dispose()
```

The secret must be generated locally and must not be committed to source control.

### Administrator account behavior

On application startup:

- If the configured administrator email does not exist, the application creates the administrator.
- If it already exists, the application ensures that the account has the `ADMIN` role and is enabled.
- The configured administrator password is stored as a BCrypt hash and synchronized with the configured password.
- Public registration always creates a `USER`; clients cannot choose their own role.

Changing `ADMIN_PASSWORD` in `.env` changes the configured administrator password at the next application startup.

## Run the application

Requirements:

- JDK 17 or later
- Maven
- MongoDB Atlas cluster or a local MongoDB server

From the project root (the folder containing `pom.xml`), run:

```powershell
mvn clean spring-boot:run
```

The application starts on port `8080` unless `PORT` is configured.

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

OpenAPI JSON:

`http://localhost:8080/v3/api-docs`

## API endpoints

### Authentication — public

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register a normal user |
| POST | `/api/auth/login` | Authenticate and receive a JWT |

### Authenticated USER and ADMIN

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/rooms` | List active rooms |
| GET | `/api/users/me` | Get the current user's profile |

### USER

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/bookings` | Create a room booking |
| GET | `/api/bookings/my` | View the current user's bookings |
| GET | `/api/bookings/{id}` | View one of the current user's bookings |
| PATCH | `/api/bookings/{id}/cancel` | Cancel one of the current user's bookings |

### ADMIN

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/admin/rooms` | Create a room |
| GET | `/api/admin/rooms` | List all rooms, including inactive rooms |
| PUT | `/api/admin/rooms/{id}` | Update a room |
| DELETE | `/api/admin/rooms/{id}` | Deactivate a room (soft delete) |
| GET | `/api/admin/bookings` | View all bookings |
| GET |  `/`

For protected endpoints, use the **Authorize** control in Swagger and provide the access token returned by login. Swagger's bearer authentication scheme accepts the token; do not include the word `Bearer` if Swagger adds it automatically.

## Booking rules

- The booking end time must be later than the start time.
- The booking date cannot be in the past.
- For a booking on the current date, the start time must be in the future.
- Inactive rooms cannot be booked.
- A booking conflicts with another non-cancelled booking for the same room and date when the requested time ranges overlap.
- Back-to-back bookings are allowed.
- A user can view and cancel only their own bookings.
- Cancelling a booking changes its status to `CANCELLED`; the booking record is retained.

## Error responses

The API uses these status codes:

- `400 Bad Request` — invalid request data or invalid booking times.
- `401 Unauthorized` — missing/invalid credentials or JWT.
- `403 Forbidden` — authenticated user does not have the required role.
- `404 Not Found` — requested room or booking does not exist or is not accessible to the user.
- `409 Conflict` — duplicate account/room number or overlapping booking.
- `500 Internal Server Error` — unexpected server-side failure. The detailed exception is written to the application log; sensitive details are not returned to the client.

## Security and deployment notes

- Never commit `.env`, passwords, MongoDB connection strings or JWT secrets.
- Rotate any database password that has been exposed.
- Use HTTPS in production.
- Restrict MongoDB Atlas network access to trusted addresses.
- Configure a strong unique administrator password.
- The overlap check is application-level. A production system with concurrent booking traffic should add a concurrency-safe reservation strategy and integration tests for simultaneous requests.
- This repository contains the backend only; it does not include a frontend.
