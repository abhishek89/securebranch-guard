package com.bank.security.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
@Entity @Table(name="security_incidents")
public class SecurityIncident {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="incident_id",nullable=false,unique=true) private String incidentId;
 @Column(name="event_id",nullable=false,unique=true) private String eventId;
 @Column(name="customer_id",nullable=false) private String customerId;
 @Column(name="branch_id",nullable=false) private String branchId;
 @Column(nullable=false,length=1000) private String reason;
 @Column(nullable=false) private String status;
 @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
 protected SecurityIncident() {}
 public SecurityIncident(String incidentId,String eventId,String customerId,String branchId,String reason) { this.incidentId=incidentId;this.eventId=eventId;this.customerId=customerId;this.branchId=branchId;this.reason=reason;this.status="OPEN";this.createdAt=OffsetDateTime.now(); }
 public String getIncidentId(){return incidentId;} public String getStatus(){return status;}
}
