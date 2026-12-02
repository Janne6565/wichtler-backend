package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class ExclusionExistsException extends BaseException {

    public ExclusionExistsException() {
        super(HttpStatus.CONFLICT, "EXCLUSION_EXISTS", "These two are already excluded from each other");
    }
}
