package com.bank.security.model;
import jakarta.persistence.*;
@Entity @Table(name="branch_security_policies")
public class BranchSecurityPolicy {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="branch_id",nullable=false,unique=true) private String branchId;
 @Column(name="max_failed_attempts",nullable=false) private int maxFailedAttempts;
 @Column(name="incident_on_duress",nullable=false) private boolean incidentOnDuress;
 @Column(nullable=false) private boolean active;
 protected BranchSecurityPolicy() {}
 public String getBranchId(){return branchId;} public int getMaxFailedAttempts(){return maxFailedAttempts;} public boolean isIncidentOnDuress(){return incidentOnDuress;} public boolean isActive(){return active;}
}
