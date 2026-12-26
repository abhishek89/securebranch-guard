package com.bank.security.repository;
import com.bank.security.model.AuthenticationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AuthenticationEventRepository extends JpaRepository<AuthenticationEvent,Long> {
 Optional<AuthenticationEvent> findByEventId(String eventId);
 List<AuthenticationEvent> findTop10ByCustomerIdOrderByOccurredAtDesc(String customerId);
 long countByCustomerIdAndOutcomeIgnoreCase(String customerId,String outcome);
}
