package com.ecommerce.claimsmanagementapi.dto;

import com.ecommerce.claimsmanagementapi.enums.ClaimStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimResponse(
        UUID id,
        String customerName,
        String policyNumber,
        String incidentDescription,
        BigDecimal claimAmount,
        ClaimStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}