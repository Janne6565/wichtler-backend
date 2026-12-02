package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class SessionNotOpenException extends BaseException {

    public SessionNotOpenException() {
        super(HttpStatus.CONFLICT, "SESSION_NOT_OPEN", "Only possible before the roll");
    }
}
