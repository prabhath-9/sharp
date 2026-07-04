package com.sharp.common.exception;

/** Thrown when a domain invariant is violated (e.g. bed already occupied). -> 422. */
public class BusinessRuleException extends ApiException {

    public BusinessRuleException(String message) {
        super(ErrorCode.BUSINESS_RULE, message);
    }
}
