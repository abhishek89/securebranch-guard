package com.bank.security.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
@Service
public class AgentAuditService {
 private final JdbcTemplate jdbc; public AgentAuditService(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public void record(String eventId,String tool,String detail){String d=detail==null?"":detail.substring(0,Math.min(1900,detail.length()));jdbc.update("INSERT INTO agent_audit_log(event_id,tool_name,detail) VALUES (?,?,?)",eventId,tool,d);}
}
