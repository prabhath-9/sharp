package com.sharp.common.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** A single field-level validation/error detail. */
@Getter
@AllArgsConstructor
public class ApiError {
    private final String field;
    private final String message;
}
