package com.pandollar.lead_management.service;

import com.pandollar.lead_management.dto.*;
import com.pandollar.lead_management.enums.LeadStatus;
import com.pandollar.lead_management.exception.DuplicateEmailException;
import com.pandollar.lead_management.exception.LeadAlreadyConvertedException;
import com.pandollar.lead_management.exception.ResourceNotFoundException;
import com.pandollar.lead_management.model.Customer;
import com.pandollar.lead_management.model.Lead;
import com.pandollar.lead_management.repository.CustomerRepository;
import com.pandollar.lead_management.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public LeadResponse createLead(CreateLeadRequest request) {
        log.info("Creating lead with email: {}", request.getEmail());

        if (leadRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("A lead with email '" + request.getEmail() + "' already exists");
        }

        Lead lead = Lead.builder()
                .name(request.getName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone())
                .status(LeadStatus.NEW)
                .build();

        Lead saved = leadRepository.save(lead);
        log.info("Lead created with id: {}", saved.getId());
        return mapToLeadResponse(saved);
    }

    @Transactional
    public LeadResponse updateLead(Long id, UpdateLeadRequest request) {
        log.info("Updating lead with id: {}", id);

        Lead lead = findLeadById(id);

        if (lead.getStatus() == LeadStatus.CONVERTED) {
            throw new LeadAlreadyConvertedException("Cannot update a converted lead");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            lead.setName(request.getName().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = request.getEmail().trim().toLowerCase();
            if (!newEmail.equals(lead.getEmail()) && leadRepository.existsByEmail(newEmail)) {
                throw new DuplicateEmailException("A lead with email '" + newEmail + "' already exists");
            }
            lead.setEmail(newEmail);
        }
        if (request.getPhone() != null) {
            lead.setPhone(request.getPhone());
        }
        if (request.getStatus() != null && request.getStatus() != LeadStatus.CONVERTED) {
            lead.setStatus(request.getStatus());
        }

        Lead updated = leadRepository.save(lead);
        log.info("Lead updated: {}", updated.getId());
        return mapToLeadResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> getAllLeads() {
        log.info("Fetching all leads");
        return leadRepository.findAll().stream()
                .map(this::mapToLeadResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LeadResponse getLeadById(Long id) {
        log.info("Fetching lead with id: {}", id);
        return mapToLeadResponse(findLeadById(id));
    }

    @Transactional
    public CustomerResponse convertLead(Long leadId) {
        log.info("Converting lead with id: {}", leadId);

        Lead lead = findLeadById(leadId);

        if (lead.getStatus() == LeadStatus.CONVERTED) {
            throw new LeadAlreadyConvertedException("Lead with id " + leadId + " has already been converted");
        }

        if (customerRepository.existsByLeadId(leadId)) {
            throw new LeadAlreadyConvertedException("A customer record already exists for lead id " + leadId);
        }

        // Update lead status
        lead.setStatus(LeadStatus.CONVERTED);
        leadRepository.save(lead);

        // Create customer from lead
        Customer customer = Customer.builder()
                .name(lead.getName())
                .email(lead.getEmail())
                .phone(lead.getPhone())
                .lead(lead)
                .build();

        Customer saved = customerRepository.save(customer);
        log.info("Lead {} converted to customer {}", leadId, saved.getId());
        return mapToCustomerResponse(saved);
    }

    private Lead findLeadById(Long id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + id));
    }

    private LeadResponse mapToLeadResponse(Lead lead) {
        return LeadResponse.builder()
                .id(lead.getId())
                .name(lead.getName())
                .email(lead.getEmail())
                .phone(lead.getPhone())
                .status(lead.getStatus())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt())
                .build();
    }

    private CustomerResponse mapToCustomerResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .leadId(customer.getLead().getId())
                .convertedAt(customer.getConvertedAt())
                .build();
    }
}
