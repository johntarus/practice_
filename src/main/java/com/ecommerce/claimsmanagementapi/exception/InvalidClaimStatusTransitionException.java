package com.ecommerce.claimsmanagementapi.exception;

public class InvalidClaimStatusTransitionException
        extends RuntimeException {

    public InvalidClaimStatusTransitionException(String message) {
        super(message);
    }
}