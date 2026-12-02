package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class ExclusionInvalidException extends BaseException {

    public ExclusionInvalidException(String detail) {
        super(HttpStatus.BAD_REQUEST, "EXCLUSION_INVALID", detail);
    }
}
