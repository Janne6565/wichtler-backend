package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class SessionFullException extends BaseException {

    public SessionFullException() {
        super(HttpStatus.CONFLICT, "SESSION_FULL", "The session has reached its member limit");
    }
}
