# SecureBranch-Guard Executive UI

A React + Vite + TypeScript executive demo portal for the existing SecureBranch-Guard Spring Boot application.

## Included screens

1. Executive overview — live event metrics, seven-day activity chart, incidents, recent events.
2. Customer authentication — customer registration and biometric verification using the existing Spring Boot multipart APIs; displays the real API response.
3. Security monitoring — event filters, search, incident list, and handoff to the investigator.
4. AI security investigator — invokes the existing `/api/agent/investigate/{eventId}` endpoint and shows the agent response and tool audit entries.
5. Audit & incidents — incident register, agent audit trail, and demo governance notes.

The UI does not use fabricated dashboard records. If the database has no events, the screens show empty states. Summary counts are calculated from the latest 100 records returned by the backend.

## Architecture

Browser (React on port 5173) -> Spring Boot (port 8080) -> Python DeepFace (your current port 8000) and PostgreSQL. The browser never calls Python or PostgreSQL directly.

## Prerequisites

- Node.js 20.19+ or 22.12+ and npm.
- Existing SecureBranch-Guard Spring Boot app.
- Python DeepFace service running on `http://localhost:8000`.
- PostgreSQL and the existing Spring AI/Groq configuration.

## Step 1 — Backend

The list endpoints and CORS settings are already in `../backend`.

## Step 2 — Restart Spring Boot

From the existing backend project root (the directory containing `pom.xml`):

```bash
mvn clean test
mvn spring-boot:run
```

Keep the Python service running separately on port 8000.

## Step 3 — Verify the dashboard APIs

Open these URLs in a browser. They should return JSON (empty arrays are valid if there are no records yet):

- `http://localhost:8080/api/events?limit=100`
- `http://localhost:8080/api/incidents?limit=100`
- `http://localhost:8080/api/agent/audit?limit=100`

Also verify the existing endpoints through Swagger:

- `http://localhost:8080/swagger-ui/index.html`
- Existing registration: `POST /api/authentication/register`
- Existing verification: `POST /api/authentication/verify`
- Existing investigation: `POST /api/agent/investigate/{eventId}`

If the first three list endpoints return 404, the patch was not copied to the correct Java package path or Spring Boot was not restarted.

## Step 4 — Start the React UI

Open a new Git Bash window:

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open `http://localhost:5173`.

If `cp` is inconvenient on Windows, create a `.env` file in the frontend folder containing:

```text
VITE_API_BASE_URL=http://localhost:8080
```

Restart `npm run dev` after changing `.env`.

## Step 5 — Demo sequence

1. Open **Customer authentication**.
2. Register a consenting test subject's clear single-face photo against a demo customer ID.
3. Verify the same person's photo — expect a successful match.
4. Verify a different consenting person's clear single-face photo against the same customer ID — expect a normal FAILED biometric outcome (HTTP 200 with `authenticationGranted: false`, not a 422 image-validation error).
5. Repeat failed attempts as needed to reach the branch policy threshold.
6. Open **Security monitoring**, select the failed event, and choose **Investigate**.
7. In **AI security investigator**, run the agent investigation and review the result/tool audit entries.
8. Use the authentication screen's **Simulate duress signal** switch to demonstrate a DURESS event. This is a synthetic demo input, not automatic duress detection.
9. Open **Audit & incidents** to show persisted incident and agent audit records.

## Important implementation notes

- The UI displays the real Spring Boot API response. It does not simulate biometric success/failure.
- Dashboard counts are based on the latest 100 events returned by the API; they are not lifetime totals.
- The chart groups those loaded records by their timestamps over the last seven calendar days.
- A multi-face or invalid image rejected by Python is an input-validation error (often HTTP 422), not a biometric mismatch. Use a clear single-face image for the FAILED-match scenario.
- Face matching is not liveness detection. The current duress switch is a synthetic demo flag.
- This is a local demonstration, not a production banking application. Do not use real customer biometric data. The Python service stores reference images locally and the current demo lacks production authentication, authorization, encryption-at-rest, retention controls, liveness detection, and security hardening.

## Build a production frontend bundle

```bash
npm run build
```

The output is written to `frontend/dist/`.
