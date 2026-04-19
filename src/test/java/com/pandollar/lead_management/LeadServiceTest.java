package com.pandollar.lead_management;

import com.pandollar.lead_management.dto.CreateLeadRequest;
import com.pandollar.lead_management.dto.LeadResponse;
import com.pandollar.lead_management.enums.LeadStatus;
import com.pandollar.lead_management.exception.DuplicateEmailException;
import com.pandollar.lead_management.exception.LeadAlreadyConvertedException;
import com.pandollar.lead_management.exception.ResourceNotFoundException;
import com.pandollar.lead_management.model.Customer;
import com.pandollar.lead_management.model.Lead;
import com.pandollar.lead_management.repository.CustomerRepository;
import com.pandollar.lead_management.repository.LeadRepository;
import com.pandollar.lead_management.service.LeadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeadServiceTest {

    @Mock
    private LeadRepository leadRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private LeadService leadService;

    private Lead sampleLead;

    @BeforeEach
    void setUp() {
        sampleLead = Lead.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .phone("+256700000000")
                .status(LeadStatus.NEW)
                .build();
    }

    @Test
    void createLead_success() {
        CreateLeadRequest request = new CreateLeadRequest();
        request.setName("John Doe");
        request.setEmail("john@example.com");
        request.setPhone("+256700000000");

        when(leadRepository.existsByEmail(anyString())).thenReturn(false);
        when(leadRepository.save(any(Lead.class))).thenReturn(sampleLead);

        LeadResponse response = leadService.createLead(request);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("john@example.com");
        assertThat(response.getStatus()).isEqualTo(LeadStatus.NEW);
        verify(leadRepository).save(any(Lead.class));
    }

    @Test
    void createLead_duplicateEmail_throwsException() {
        CreateLeadRequest request = new CreateLeadRequest();
        request.setName("Jane");
        request.setEmail("john@example.com");

        when(leadRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThatThrownBy(() -> leadService.createLead(request))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void getLeadById_notFound_throwsException() {
        when(leadRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leadService.getLeadById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void convertLead_success() {
        when(leadRepository.findById(1L)).thenReturn(Optional.of(sampleLead));
        when(customerRepository.existsByLeadId(1L)).thenReturn(false);
        when(leadRepository.save(any(Lead.class))).thenReturn(sampleLead);

        Customer customer = Customer.builder()
                .id(1L)
                .name(sampleLead.getName())
                .email(sampleLead.getEmail())
                .phone(sampleLead.getPhone())
                .lead(sampleLead)
                .build();
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        var result = leadService.convertLead(1L);

        assertThat(result).isNotNull();
        assertThat(result.getLeadId()).isEqualTo(1L);
        assertThat(sampleLead.getStatus()).isEqualTo(LeadStatus.CONVERTED);
    }

    @Test
    void convertLead_alreadyConverted_throwsException() {
        sampleLead.setStatus(LeadStatus.CONVERTED);
        when(leadRepository.findById(1L)).thenReturn(Optional.of(sampleLead));

        assertThatThrownBy(() -> leadService.convertLead(1L))
                .isInstanceOf(LeadAlreadyConvertedException.class);
    }
}
