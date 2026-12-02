package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class ExclusionNotFoundException extends BaseException {

    public ExclusionNotFoundException() {
        super(HttpStatus.NOT_FOUND, "EXCLUSION_NOT_FOUND", "Exclusion not found");
    }
}
