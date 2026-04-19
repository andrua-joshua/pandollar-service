package com.pandollar.lead_management.dto;

import com.pandollar.lead_management.enums.LeadStatus;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateLeadRequest {

    private String name;

    @Email(message = "Email must be a valid format")
    private String email;

    private String phone;

    private LeadStatus status;
}
