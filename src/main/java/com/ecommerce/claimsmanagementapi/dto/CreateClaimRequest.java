package com.ecommerce.claimsmanagementapi.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateClaimRequest(
        @NotBlank(message = "Customer name is required")
        String customerName,

        @NotBlank(message = "Policy number is requird")
        String policyNumber,

        @NotBlank(message = "Incident description is required")
        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String incidentDescription,

        @NotNull(message = "Claim amount is required")
        @DecimalMin(value = "0.01", message = "Claim amount must be greater than zero")
        BigDecimal claimAmount
){}
