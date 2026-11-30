package com.ecommerce.claimsmanagementapi.service;

import com.ecommerce.claimsmanagementapi.dto.ClaimResponse;
import com.ecommerce.claimsmanagementapi.dto.CreateClaimRequest;
import com.ecommerce.claimsmanagementapi.dto.UpdateClaimStatusRequest;
import com.ecommerce.claimsmanagementapi.entity.Claim;
import com.ecommerce.claimsmanagementapi.enums.ClaimStatus;
import com.ecommerce.claimsmanagementapi.exception.InvalidClaimStatusTransitionException;
import com.ecommerce.claimsmanagementapi.repository.ClaimRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @InjectMocks
    private ClaimService claimService;

    @Test
    void shouldThrowExceptionWhenClaimDoesNotExist() {
        UUID claimId = UUID.randomUUID();

        when(claimRepository.findById(claimId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> claimService.getClaimById(claimId)
        );

        verify(claimRepository).findById(claimId);
    }

    @Test
    void shouldCreateClaimSuccessfully() {
        CreateClaimRequest request = new CreateClaimRequest(
                "John Doe",
                "POL-12345",
                "Vehicle accident",
                new BigDecimal("50000.00")
        );

        when(claimRepository.save(any(Claim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ClaimResponse response = claimService.createClaim(request);

        assertNotNull(response);
        assertEquals("John Doe", response.customerName());
        assertEquals("POL-12345", response.policyNumber());
        assertEquals(new BigDecimal("50000.00"), response.claimAmount());
        assertEquals(ClaimStatus.SUBMITTED, response.status());

        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test
    void shouldReturnExistingClaimWhenIdempotencyKeyIsReused() {
        CreateClaimRequest request = new CreateClaimRequest(
                "John Doe",
                "POL-12345",
                "Vehicle accident",
                new BigDecimal("50000.00")
        );
        Claim existing = new Claim(
                "John Doe", "POL-12345", "Vehicle accident",
                new BigDecimal("50000.00"), "key-123"
        );

        when(claimRepository.findByIdempotencyKey("key-123"))
                .thenReturn(Optional.of(existing));

        ClaimResponse response = claimService.createClaim(request, "key-123");

        assertEquals("POL-12345", response.policyNumber());
        // Retry must not insert a second claim
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void shouldReturnAllClaims() {
        Claim claim1 = new Claim(
                "John Doe",
                "POL-12345",
                "Vehicle accident",
                new BigDecimal("50000.00")
        );

        Claim claim2 = new Claim(
                "Jane Doe",
                "POL-67890",
                "Property damage",
                new BigDecimal("30000.00")
        );

        when(claimRepository.findAll())
                .thenReturn(List.of(claim1, claim2));

        List<ClaimResponse> responses = claimService.getAllClaims();

        assertEquals(2, responses.size());
        assertEquals("John Doe", responses.get(0).customerName());
        assertEquals("Jane Doe", responses.get(1).customerName());

        verify(claimRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnClaimWhenItExists() {
        UUID claimId = UUID.randomUUID();

        Claim claim = new Claim(
                "John Doe",
                "POL-12345",
                "Vehicle accident",
                new BigDecimal("50000.00")
        );

        when(claimRepository.findById(claimId))
                .thenReturn(Optional.of(claim));

        ClaimResponse response = claimService.getClaimById(claimId);

        assertNotNull(response);
        assertEquals("John Doe", response.customerName());
        assertEquals("POL-12345", response.policyNumber());

        verify(claimRepository).findById(claimId);
    }

    @Test
    void shouldUpdateClaimStatusSuccessfully() {
        UUID claimId = UUID.randomUUID();

        Claim claim = new Claim(
                "John Doe",
                "POL-12345",
                "Vehicle accident",
                new BigDecimal("50000.00")
        );

        claim.changeStatus(ClaimStatus.UNDER_REVIEW);

        UpdateClaimStatusRequest request =
                new UpdateClaimStatusRequest(ClaimStatus.APPROVED);

        when(claimRepository.findById(claimId))
                .thenReturn(Optional.of(claim));

        ClaimResponse response =
                claimService.updateClaimStatus(claimId, request);

        assertEquals(ClaimStatus.APPROVED, response.status());

        verify(claimRepository).findById(claimId);
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        UUID claimId = UUID.randomUUID();

        Claim claim = new Claim(
                "John Doe",
                "POL-12345",
                "Vehicle accident",
                new BigDecimal("50000.00")
        );

        UpdateClaimStatusRequest request =
                new UpdateClaimStatusRequest(ClaimStatus.APPROVED);

        when(claimRepository.findById(claimId))
                .thenReturn(Optional.of(claim));

        assertThrows(
                InvalidClaimStatusTransitionException.class,
                () -> claimService.updateClaimStatus(claimId, request)
        );

        verify(claimRepository).findById(claimId);
    }
}