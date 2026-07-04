package com.sharp.common.exception;

/** Thrown when a requested entity does not exist. -> 404. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(ErrorCode.RESOURCE_NOT_FOUND, message);
    }

    public ResourceNotFoundException(String resource, String field, Object value) {
        super(ErrorCode.RESOURCE_NOT_FOUND,
                "%s not found with %s = '%s'".formatted(resource, field, value));
    }
}
