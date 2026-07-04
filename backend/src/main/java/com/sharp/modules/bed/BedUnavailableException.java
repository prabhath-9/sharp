package com.sharp.modules.bed;

import com.sharp.common.exception.ApiException;
import com.sharp.common.exception.ErrorCode;

/** No vacant bed could be found for the request. -> 409. */
public class BedUnavailableException extends ApiException {

    public BedUnavailableException(String message) {
        super(ErrorCode.BED_UNAVAILABLE, message);
    }
}
