# MateMatch

MateMatch is a roommate and flatmate discovery MVP based on the supplied project development blueprint.

## Projects

- `frontend/` — React + TypeScript responsive discovery dashboard
- `backend/` — Java 21 + Spring Boot REST API

## Run locally

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

### Backend

Set Java 21 as `JAVA_HOME`, then run:

```powershell
cd backend
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

## API endpoints

- `GET /api/health`
- `GET /api/listings`
- `GET /api/listings?area=Koramangala`
- `GET /api/listings?maxRent=20000`

Set `MONGODB_URI` to connect the Spring application to MongoDB. The included listing endpoint uses sample data and can be extended with MongoDB repositories.

## Demo credentials

- Email: `priya@matematch.demo`
- Password: `Demo1234`

The frontend uses this demo account for profile, listing, notification and interest actions.

## Implemented MVP features

- BCrypt password hashing and HTTP Basic authentication
- MongoDB-backed users and profiles
- Profile create/update
- Listing create/update/deactivate/delete
- Listing search by area, budget and room type
- Hard-filter discovery plus weighted compatibility score
- Interest send, accept, reject and withdraw workflows
- User notifications
- Listing/report and user-block safety endpoints
- Responsive discovery, matches, profile and listing-management UI

## API groups

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET|PUT /api/profile`
- `GET|POST /api/listings`
- `GET|PUT|DELETE /api/listings/{id}`
- `PATCH /api/listings/{id}/deactivate`
- `GET /api/listings/mine`
- `POST|GET /api/interests`
- `PATCH /api/interests/{id}/accept|reject|withdraw`
- `GET|PATCH /api/notifications`
- `POST /api/safety/reports`
- `POST|DELETE /api/safety/blocks/{blockedId}`
