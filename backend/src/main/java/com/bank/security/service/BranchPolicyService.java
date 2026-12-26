package com.bank.security.service;
import com.bank.security.model.*;
import com.bank.security.repository.*;
import org.springframework.stereotype.Service;
@Service
public class BranchPolicyService {
 private final AuthenticationHistoryService history; private final BranchSecurityPolicyRepository policies; private final AuthenticationEventRepository events;
 public BranchPolicyService(AuthenticationHistoryService h,BranchSecurityPolicyRepository p,AuthenticationEventRepository e){history=h;policies=p;events=e;}
 public BranchSecurityPolicy requirePolicy(String eventId){var e=history.requireEvent(eventId);return policies.findByBranchIdAndActiveTrue(e.getBranchId()).orElseThrow(()->new IllegalStateException("No active policy for branch "+e.getBranchId()));}
 public String policyText(String eventId){var e=history.requireEvent(eventId);var p=requirePolicy(eventId);long failed=events.countByCustomerIdAndOutcomeIgnoreCase(e.getCustomerId(),"FAILED");return "branch="+p.getBranchId()+", maxFailedAttempts="+p.getMaxFailedAttempts()+", failedAttempts="+failed+", incidentOnDuress="+p.isIncidentOnDuress()+", active="+p.isActive()+", currentEventDuress="+e.isDuressDetected();}
 public boolean eligible(String eventId){var e=history.requireEvent(eventId);var p=requirePolicy(eventId);long failed=events.countByCustomerIdAndOutcomeIgnoreCase(e.getCustomerId(),"FAILED");return e.isDuressDetected()?p.isIncidentOnDuress():failed>=p.getMaxFailedAttempts();}
}
