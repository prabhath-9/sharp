package com.sharp.common.exception;

/** Thrown on unique-constraint style conflicts. -> 409. */
public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String message) {
        super(ErrorCode.DUPLICATE_RESOURCE, message);
    }

    public DuplicateResourceException(String resource, String field, Object value) {
        super(ErrorCode.DUPLICATE_RESOURCE,
                "%s already exists with %s = '%s'".formatted(resource, field, value));
    }
}
