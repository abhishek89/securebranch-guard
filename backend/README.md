# SecureBranch-Guard — Biometric + Spring AI POC (no Docker)

This package extends the original Spring AI investigation demo with a local Python DeepFace service and a Spring Boot biometric workflow. It is designed for a laptop demo with PostgreSQL installed locally. No Docker or vector database is required.

## Architecture

- **Postman** submits a reference image or authentication image to Spring Boot.
- **Spring Boot** proxies the image to the local Python service, applies deterministic decision logic, and writes an authentication event to PostgreSQL.
- **Python / DeepFace** detects one face and compares the submitted face with the locally registered reference image.
- **Spring AI** is used only after an authentication event exists, to investigate failure/duress events using Java tools. It never receives images or embeddings and never decides whether authentication succeeds.

The local Python service stores reference images in `biometric-service/data/faces/`. PostgreSQL stores authentication metadata, policy, incidents, and agent tool audit records. No face images or embeddings are stored in PostgreSQL by this demo.

## Prerequisites

1. Java 21
2. Maven 3.9+
3. PostgreSQL 15 or 16, running locally
4. Python **3.11** recommended for DeepFace/TensorFlow wheel compatibility
5. A Groq API key for the agent-investigation requests (the biometric matching endpoints do not need an LLM key)

No Docker is used.

## 1. PostgreSQL setup

Use pgAdmin or `psql`:

```sql
CREATE USER securebranch WITH PASSWORD 'change-this-password';
CREATE DATABASE securebranch OWNER securebranch;
```

If the user/database already exist, reset the password instead:

```sql
ALTER USER securebranch WITH PASSWORD 'change-this-password';
```

Set `DB_PASSWORD` to the same password when starting Spring Boot. Flyway creates the tables and seeds branch policies plus three synthetic events on the first startup. Existing V1 migration history is not rewritten by this package.

## 2. Start Python DeepFace service

Open a terminal in `biometric-service`.

### macOS/Linux

```bash
python3.11 -m venv .venv
source .venv/bin/activate
python -m pip install --upgrade pip
pip install -r requirements.txt
uvicorn main:app --host 127.0.0.1 --port 8000
```

### Windows PowerShell

```powershell
py -3.11 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r requirements.txt
uvicorn main:app --host 127.0.0.1 --port 8000
```

First startup can take time because DeepFace downloads/initializes model weights. Keep this terminal running. Check:

- http://localhost:8000/health
- http://localhost:8000/docs

Python service endpoints:

- `GET /health`
- `POST /api/biometric/register` — `customerId` + `image` multipart fields
- `POST /api/biometric/verify` — `customerId` + `image` multipart fields

The service accepts JPEG/PNG up to 5 MB and requires exactly one detectable face. It uses Facenet512, OpenCV face detection, and cosine distance by default. These are demo defaults, not calibrated banking thresholds.

## 3. Configure and start Spring Boot

Open a second terminal in the project root (the directory containing `pom.xml`). Set environment variables.

### macOS/Linux

```bash
export DB_URL='jdbc:postgresql://localhost:5432/securebranch'
export DB_USERNAME='securebranch'
export DB_PASSWORD='change-this-password'
export GROQ_API_KEY='gsk_your_key'
export AI_BASE_URL='https://api.groq.com/openai'
export AI_MODEL='openai/gpt-oss-20b'
export BIOMETRIC_SERVICE_URL='http://localhost:8000'
mvn clean test
mvn spring-boot:run
```

### Windows PowerShell

```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/securebranch'
$env:DB_USERNAME='securebranch'
$env:DB_PASSWORD='change-this-password'
$env:GROQ_API_KEY='gsk_your_key'
$env:AI_BASE_URL='https://api.groq.com/openai'
$env:AI_MODEL='openai/gpt-oss-20b'
$env:BIOMETRIC_SERVICE_URL='http://localhost:8000'
mvn clean test
mvn spring-boot:run
```

The Groq key is only needed for `/api/agent/investigate/...`. Do not commit keys/passwords. Swagger: http://localhost:8080/swagger-ui.html. OpenAPI JSON: http://localhost:8080/v3/api-docs.

## 4. Postman sequence

Import `postman/SecureBranch-Guard.postman_collection.json`. Set collection variables if desired:

- `baseUrl` = `http://localhost:8080`
- `demoCustomerId` = `CUST-POSTMAN-1001`
- `demoBranchId` = `BR-001`

For the file fields, choose two test images from your computer:

- **Person A**: one clear face; use as the registered reference and successful verification image.
- **Person B**: a different consenting test subject; use as the failed verification image.

Run in this order:

1. Python service health (optional)
2. Register Person A for `CUST-POSTMAN-1001`
3. Verify Person A — expected `SUCCESS`, `authenticationGranted: true`
4. Verify Person B — expected `FAILED`, `authenticationGranted: false`; response returns an `eventId`
5. Investigate the latest failed event using `POST /api/agent/investigate/{eventId}`. Incident creation depends on the branch policy threshold and the agent's tool use.
6. Verify Person A with `duressDetected=true` — expected `DURESS`, `authenticationGranted: false`
7. Investigate the duress event — deterministic policy permits incident creation for duress on BR-001
8. Repeat the duress investigation — verify no duplicate incident is created

For the three-failed-attempt policy test, submit Person B three times for the same customer and branch, then investigate the third failed event. The demo policy counts all `FAILED` events for the customer; it does not currently apply a rolling time window.

Important: In Postman use **Body → form-data**. `image` must be type **File**. Other fields are type **Text**. Do not send JSON for the multipart image endpoints.

## 5. Spring Boot API reference

### Register a reference face

`POST http://localhost:8080/api/authentication/register`

Body → form-data:

| Key | Type | Value |
|---|---|---|
| `customerId` | Text | `CUST-POSTMAN-1001` |
| `image` | File | Person A photo |

### Verify a face

`POST http://localhost:8080/api/authentication/verify`

Body → form-data:

| Key | Type | Value |
|---|---|---|
| `customerId` | Text | `CUST-POSTMAN-1001` |
| `branchId` | Text | `BR-001` |
| `duressDetected` | Text | `false` |
| `image` | File | Person A or Person B photo |

The API returns `eventId`, `authenticationDecision` (`SUCCESS`, `FAILED`, or `DURESS`), `faceMatched`, `authenticationGranted`, match distance/threshold, and the next step. Successful events are recorded too. For non-success outcomes, call the agent endpoint separately.

### Existing event and agent endpoints

- `GET /api/events/{eventId}`
- `POST /api/events` (synthetic event creation; does not perform image matching)
- `POST /api/agent/investigate/{eventId}`

## 6. Verify PostgreSQL

```sql
SELECT event_id, customer_id, branch_id, outcome, reason, match_distance, duress_detected, occurred_at
FROM authentication_events
ORDER BY occurred_at DESC;

SELECT incident_id, event_id, customer_id, branch_id, reason, status, created_at
FROM security_incidents
ORDER BY created_at DESC;

SELECT event_id, tool_name, detail, created_at
FROM agent_audit_log
ORDER BY created_at DESC;
```

## Important POC limitations

- **Face match is not liveness detection.** A photo or replay attack may pass face matching. The `duressDetected` field is a synthetic demo signal supplied by the caller; it is not a real duress detector.
- The demo registration endpoint can replace a customer's local reference image. It has no identity-proofing or authorization and must only be used with synthetic/consenting test subjects on localhost.
- Images are stored unencrypted in a local folder for this demo. Do not use real customer biometric data.
- Face distance thresholds and model settings require validation/calibration for the intended population, camera, environment, and risk requirements. Do not use these defaults for real access decisions.
- The endpoints have no authentication/authorization, TLS, branch access control, rate limiting, or production-grade biometric protections.
- The agent receives event metadata only. It must not approve/reject authentication, lock/unlock accounts, or override deterministic decisions.
- The incident table has a unique constraint on `event_id`; duplicate incident creation is prevented at the database level for this demo.
