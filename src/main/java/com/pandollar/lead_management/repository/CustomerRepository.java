package com.pandollar.lead_management.repository;

import com.pandollar.lead_management.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByLeadId(Long leadId);
}
