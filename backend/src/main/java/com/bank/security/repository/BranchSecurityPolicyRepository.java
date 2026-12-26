package com.bank.security.repository;
import com.bank.security.model.BranchSecurityPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface BranchSecurityPolicyRepository extends JpaRepository<BranchSecurityPolicy,Long> { Optional<BranchSecurityPolicy> findByBranchIdAndActiveTrue(String branchId); }
