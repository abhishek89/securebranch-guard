package com.bank.security.agent;
import com.bank.security.service.*;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;
@Component
public class SecurityInvestigationTools {
 private final AuthenticationHistoryService history; private final BranchPolicyService policy; private final SecurityIncidentService incidents; private final AgentAuditService audit;
 public SecurityInvestigationTools(AuthenticationHistoryService h,BranchPolicyService p,SecurityIncidentService i,AgentAuditService a){history=h;policy=p;incidents=i;audit=a;}
 @Tool(description="Get up to ten recent authentication events for the customer associated with an event ID. Returns metadata only, never biometric data.")
 public String getAuthenticationHistory(String eventId){String r=history.historyText(eventId);audit.record(eventId,"getAuthenticationHistory","History retrieved");return r;}
 @Tool(description="Get the active branch security policy and relevant failure/duress facts for an event ID.")
 public String getBranchSecurityPolicy(String eventId){String r=policy.policyText(eventId);audit.record(eventId,"getBranchSecurityPolicy","Policy retrieved");return r;}
 @Tool(description="Request incident creation. Application independently enforces deterministic policy eligibility and prevents duplicate incidents.")
 public String createSecurityIncident(String eventId,String reason){String r=incidents.createIfEligible(eventId,reason);audit.record(eventId,"createSecurityIncident",r);return r;}
}
