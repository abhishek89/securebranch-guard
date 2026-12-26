package com.bank.security.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
@Entity @Table(name="authentication_events")
public class AuthenticationEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="event_id",nullable=false,unique=true) private String eventId;
 @Column(name="customer_id",nullable=false) private String customerId;
 @Column(name="branch_id",nullable=false) private String branchId;
 @Column(nullable=false) private String outcome;
 private String reason;
 @Column(name="liveness_score") private BigDecimal livenessScore;
 @Column(name="match_distance") private BigDecimal matchDistance;
 @Column(name="duress_detected",nullable=false) private boolean duressDetected;
 @Column(name="occurred_at",nullable=false) private OffsetDateTime occurredAt;
 protected AuthenticationEvent() {}
 public AuthenticationEvent(String eventId,String customerId,String branchId,String outcome,String reason,BigDecimal live,BigDecimal distance,boolean duress) {
  this.eventId=eventId; this.customerId=customerId; this.branchId=branchId; this.outcome=outcome; this.reason=reason; this.livenessScore=live; this.matchDistance=distance; this.duressDetected=duress; this.occurredAt=OffsetDateTime.now();
 }
 public String getEventId(){return eventId;} public String getCustomerId(){return customerId;} public String getBranchId(){return branchId;} public String getOutcome(){return outcome;} public String getReason(){return reason;} public boolean isDuressDetected(){return duressDetected;} public OffsetDateTime getOccurredAt(){return occurredAt;}
}
