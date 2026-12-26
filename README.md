# SecureBranch-Guard

Proof of concept: face verification with AI-assisted investigation of security events. Local demo only, not for real customer data.

| Folder | What it is | Port |
|---|---|---|
| `backend/` | Java 21, Spring Boot, Spring AI, Flyway | 8080 |
| `biometric-service/` | Python 3.11, FastAPI, DeepFace | 8000 |
| `frontend/` | React, Vite, TypeScript | 5173 |

## Run locally

1. Once only, create the PostgreSQL user and database: `psql -U postgres -f db/init.sql` (change the placeholder password first, and don't commit the real one). Flyway creates the tables when the backend starts.
2. Set the variables listed in `.env.example` in your terminal or IDE. `GROQ_API_KEY` and `DB_PASSWORD` are needed; Spring Boot does not read `.env` by itself.
3. Start each part in its own terminal, from the repo root:

```bash
cd biometric-service && pip install -r requirements.txt && uvicorn main:app --port 8000
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev
```

Use a Python virtual environment for step one.
