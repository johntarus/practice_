package com.ecommerce.claimsmanagementapi.entity;

import com.ecommerce.claimsmanagementapi.enums.ClaimStatus;
import com.ecommerce.claimsmanagementapi.exception.InvalidClaimStatusTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ClaimTest {

    private Claim createClaim() {
        return new Claim(
                "John Doe",
                "POL-12345",
                "Vehicle accident",
                new BigDecimal("50000.00")
        );
    }

    @Test
    void shouldAllowTransitionFromSubmittedToUnderReview() {
        Claim claim = createClaim();

        claim.changeStatus(ClaimStatus.UNDER_REVIEW);

        assertEquals(ClaimStatus.UNDER_REVIEW, claim.getStatus());
    }

    @Test
    void shouldAllowTransitionFromUnderReviewToApproved() {
        Claim claim = createClaim();
        claim.changeStatus(ClaimStatus.UNDER_REVIEW);

        claim.changeStatus(ClaimStatus.APPROVED);

        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
    }

    @Test
    void shouldAllowTransitionFromUnderReviewToRejected() {
        Claim claim = createClaim();
        claim.changeStatus(ClaimStatus.UNDER_REVIEW);

        claim.changeStatus(ClaimStatus.REJECTED);

        assertEquals(ClaimStatus.REJECTED, claim.getStatus());
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        Claim claim = createClaim();

        assertThrows(
                InvalidClaimStatusTransitionException.class,
                () -> claim.changeStatus(ClaimStatus.APPROVED)
        );
    }

    @Test
    void shouldNotAllowStatusChangeAfterRejection() {
        Claim claim = createClaim();
        claim.changeStatus(ClaimStatus.UNDER_REVIEW);
        claim.changeStatus(ClaimStatus.REJECTED);

        assertThrows(
                InvalidClaimStatusTransitionException.class,
                () -> claim.changeStatus(ClaimStatus.APPROVED)
        );
    }
}