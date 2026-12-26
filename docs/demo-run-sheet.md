# SecureBranch-Guard business demo run sheet

## Before the meeting
- Start PostgreSQL.
- Start Python DeepFace on port 8000 and confirm `/health`.
- Start Spring Boot on port 8080 with `BIOMETRIC_SERVICE_URL=http://localhost:8000` and the Groq key configured.
- Start React on port 5173.
- Confirm the three dashboard list APIs return JSON.
- Prepare two separate, consenting, clear single-face test photos.

## Presentation flow
1. Executive overview: explain branch-wide visibility; metrics are from latest 100 records.
2. Customer authentication: register Person A; verify Person A; verify Person B against Person A's customer ID.
3. Security monitoring: show the resulting SUCCESS and FAILED records.
4. AI investigator: select a failed event and trigger the agent. Explain the history, policy, and incident tools.
5. Duress: use the demo-only toggle and show DURESS handling.
6. Audit & incidents: show persisted incident and tool audit rows.

## Message to business leaders
SecureBranch-Guard combines biometric comparison, deterministic authentication policy, and AI-assisted investigation. The agent investigates events and invokes permitted tools; it does not make the biometric match decision.
