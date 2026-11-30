package com.ecommerce.claimsmanagementapi.entity;

import com.ecommerce.claimsmanagementapi.enums.ClaimStatus;
import com.ecommerce.claimsmanagementapi.exception.InvalidClaimStatusTransitionException;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Entity
@Table(name = "claims")
public class Claim {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String policyNumber;

    @Column(nullable = false, length = 1000)
    private String incidentDescription;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal claimAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Client-generated key so retried offline submissions don't create duplicates
    @Column(unique = true, updatable = false)
    private String idempotencyKey;

    protected Claim() {}

    public Claim(String customerName, String policyNumber, String incidentDescription, BigDecimal claimAmount) {
        this.customerName = customerName;
        this.policyNumber = policyNumber;
        this.incidentDescription = incidentDescription;
        this.claimAmount = claimAmount;
        this.status = ClaimStatus.SUBMITTED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Claim(String customerName, String policyNumber, String incidentDescription, BigDecimal claimAmount, String idempotencyKey) {
        this(customerName, policyNumber, incidentDescription, claimAmount);
        this.idempotencyKey = idempotencyKey;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void changeStatus(ClaimStatus newStatus) {

        boolean validTransition = switch (this.status) {

            case SUBMITTED ->
                    newStatus == ClaimStatus.UNDER_REVIEW;

            case UNDER_REVIEW ->
                    newStatus == ClaimStatus.APPROVED
                            || newStatus == ClaimStatus.REJECTED;

            case APPROVED ->
                    newStatus == ClaimStatus.SETTLED;

            case REJECTED, SETTLED -> false;
        };

        if (!validTransition) {
            throw new InvalidClaimStatusTransitionException(
                    "Cannot change claim status from "
                            + this.status + " to " + newStatus
            );
        }

        this.status = newStatus;
    }
}
