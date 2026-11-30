package com.ecommerce.claimsmanagementapi.service;

import com.ecommerce.claimsmanagementapi.dto.ClaimResponse;
import com.ecommerce.claimsmanagementapi.dto.CreateClaimRequest;
import com.ecommerce.claimsmanagementapi.dto.UpdateClaimStatusRequest;
import com.ecommerce.claimsmanagementapi.entity.Claim;
import com.ecommerce.claimsmanagementapi.repository.ClaimRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Transactional
public class ClaimService {
    private final ClaimRepository claimRepository;

//    Register a new claim
    public ClaimResponse createClaim(CreateClaimRequest claimRequest) {
        return createClaim(claimRequest, null);
    }

    // Register a new claim idempotently: a retry with the same key returns the original claim
    public ClaimResponse createClaim(CreateClaimRequest claimRequest, String idempotencyKey) {
        if (idempotencyKey != null && idempotencyKey.isBlank()) {
            idempotencyKey = null; // treat empty header as "no key"
        }

        if (idempotencyKey != null) {
            var existing = claimRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return mapToResponse(existing.get());
            }
        }

        Claim claim = new Claim(
                claimRequest.customerName(),
                claimRequest.policyNumber(),
                claimRequest.incidentDescription(),
                claimRequest.claimAmount(),
                idempotencyKey
        );

        Claim createdClaim = claimRepository.save(claim);
        return mapToResponse(createdClaim);
    }

    // Retrieve all claims
    @Transactional(readOnly = true)
    public List<ClaimResponse> getAllClaims() {
        return claimRepository.findAll()
                .stream()
                .map(this::mapToResponse).toList();
    }

    // Retrieve claim by ID
    @Transactional(readOnly = true)
    public ClaimResponse getClaimById(UUID id) {
        Claim claim = findClaimById(id);
        return mapToResponse(claim);
    }

    // Update claim status
    public ClaimResponse updateClaimStatus(UUID id, UpdateClaimStatusRequest claimRequest) {
        Claim claim = findClaimById(id);
        claim.changeStatus(claimRequest.status());
        return mapToResponse(claim);
    }

    // Find claim or throw exception
    private Claim findClaimById(UUID id) {
        return claimRepository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("Claim not found with ID: " + id));
    }

    // Map entity to response DTO
    private ClaimResponse mapToResponse(Claim claim) {

        return new ClaimResponse(
                claim.getId(),
                claim.getCustomerName(),
                claim.getPolicyNumber(),
                claim.getIncidentDescription(),
                claim.getClaimAmount(),
                claim.getStatus(),
                claim.getCreatedAt(),
                claim.getUpdatedAt()
        );
    }
}
