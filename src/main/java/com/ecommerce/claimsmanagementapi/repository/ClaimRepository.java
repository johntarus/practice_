package com.ecommerce.claimsmanagementapi.repository;

import com.ecommerce.claimsmanagementapi.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {
    Optional<Claim> findByIdempotencyKey(String idempotencyKey);
}
