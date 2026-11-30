package com.ecommerce.claimsmanagementapi.controller;

import com.ecommerce.claimsmanagementapi.dto.ClaimResponse;
import com.ecommerce.claimsmanagementapi.dto.CreateClaimRequest;
import com.ecommerce.claimsmanagementapi.dto.UpdateClaimStatusRequest;
import com.ecommerce.claimsmanagementapi.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/claims")
public class ClaimController {
    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // Register a new claim
    @PostMapping
    public ResponseEntity<ClaimResponse> createClaim(
            @Valid @RequestBody CreateClaimRequest claimRequest,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        ClaimResponse claimResponse = claimService.createClaim(claimRequest, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(claimResponse);
    }

    @GetMapping
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    // Retrieve claim by ID
    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponse> getClaimById(@Valid @PathVariable UUID id) {
        return ResponseEntity.ok(claimService.getClaimById(id));
    }

    // Update claim status
    @PatchMapping("/{id}/status")
    public ResponseEntity<ClaimResponse> updateClaimStatus(@Valid @PathVariable UUID id, @RequestBody UpdateClaimStatusRequest updateClaimStatusRequest ) {
        return ResponseEntity.ok(claimService.updateClaimStatus(id, updateClaimStatusRequest));
    }
}
