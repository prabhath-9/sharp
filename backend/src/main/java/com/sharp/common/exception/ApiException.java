package com.sharp.common.exception;

import lombok.Getter;

/** Base type for all domain exceptions carrying a stable {@link ErrorCode}. */
@Getter
public abstract class ApiException extends RuntimeException {

    private final ErrorCode errorCode;

    protected ApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
