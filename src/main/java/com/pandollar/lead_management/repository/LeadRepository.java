package com.pandollar.lead_management.repository;

import com.pandollar.lead_management.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    Optional<Lead> findByEmail(String email);
    boolean existsByEmail(String email);
}
