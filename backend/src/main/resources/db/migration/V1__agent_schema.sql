CREATE TABLE authentication_events (
 id BIGSERIAL PRIMARY KEY, event_id VARCHAR(80) NOT NULL UNIQUE,
 customer_id VARCHAR(80) NOT NULL, branch_id VARCHAR(80) NOT NULL,
 outcome VARCHAR(30) NOT NULL, reason VARCHAR(500),
 liveness_score NUMERIC(6,5), match_distance NUMERIC(10,7),
 duress_detected BOOLEAN NOT NULL DEFAULT FALSE,
 occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_auth_customer_time ON authentication_events(customer_id, occurred_at DESC);
CREATE TABLE branch_security_policies (
 id BIGSERIAL PRIMARY KEY, branch_id VARCHAR(80) NOT NULL UNIQUE,
 max_failed_attempts INTEGER NOT NULL DEFAULT 3,
 incident_on_duress BOOLEAN NOT NULL DEFAULT TRUE,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE security_incidents (
 id BIGSERIAL PRIMARY KEY, incident_id VARCHAR(80) NOT NULL UNIQUE,
 event_id VARCHAR(80) NOT NULL UNIQUE, customer_id VARCHAR(80) NOT NULL,
 branch_id VARCHAR(80) NOT NULL, reason VARCHAR(1000) NOT NULL,
 status VARCHAR(30) NOT NULL DEFAULT 'OPEN', created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE agent_audit_log (
 id BIGSERIAL PRIMARY KEY, event_id VARCHAR(80) NOT NULL,
 tool_name VARCHAR(100) NOT NULL, detail VARCHAR(2000),
 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
INSERT INTO branch_security_policies(branch_id,max_failed_attempts,incident_on_duress,active)
VALUES ('BR-001',3,TRUE,TRUE),('BR-002',3,TRUE,TRUE) ON CONFLICT DO NOTHING;
INSERT INTO authentication_events(event_id,customer_id,branch_id,outcome,reason,liveness_score,match_distance,duress_detected,occurred_at) VALUES
('EVT-1001','CUST-1001','BR-001','FAILED','Face match below configured threshold',0.99000,0.3100000,FALSE,CURRENT_TIMESTAMP-INTERVAL '2 minutes'),
('EVT-1002','CUST-1002','BR-001','FAILED','Face match below configured threshold',0.98000,0.2800000,FALSE,CURRENT_TIMESTAMP-INTERVAL '1 minute'),
('EVT-1003','CUST-1003','BR-001','DURESS','Duress signal from deterministic biometric workflow',0.99000,0.0500000,TRUE,CURRENT_TIMESTAMP)
ON CONFLICT(event_id) DO NOTHING;
