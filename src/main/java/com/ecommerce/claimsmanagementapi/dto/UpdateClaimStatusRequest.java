package com.ecommerce.claimsmanagementapi.dto;

import com.ecommerce.claimsmanagementapi.enums.ClaimStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateClaimStatusRequest(

        @NotNull(message = "Claim status is required")
        ClaimStatus status

) {}