package com.bank.security.service;
import com.bank.security.model.SecurityIncident;
import com.bank.security.repository.SecurityIncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class SecurityIncidentService {
 private final AuthenticationHistoryService history; private final BranchPolicyService policy; private final SecurityIncidentRepository incidents;
 public SecurityIncidentService(AuthenticationHistoryService h,BranchPolicyService p,SecurityIncidentRepository i){history=h;policy=p;incidents=i;}
 @Transactional public String createIfEligible(String eventId,String reason){
  var existing=incidents.findByEventId(eventId); if(existing.isPresent())return "Existing incident "+existing.get().getIncidentId()+"; duplicate not created.";
  if(!policy.eligible(eventId))return "Incident not created: deterministic policy escalation criteria not met.";
  var e=history.requireEvent(eventId);String safe=(reason==null||reason.isBlank())?"Escalated by branch policy":reason.substring(0,Math.min(reason.length(),900));
  var saved=incidents.save(new SecurityIncident("INC-"+UUID.randomUUID(),eventId,e.getCustomerId(),e.getBranchId(),safe));
  return "Created incident "+saved.getIncidentId()+" status OPEN.";
 }
}
