package com.bank.security.repository;
import com.bank.security.model.SecurityIncident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface SecurityIncidentRepository extends JpaRepository<SecurityIncident,Long> { Optional<SecurityIncident> findByEventId(String eventId); }
