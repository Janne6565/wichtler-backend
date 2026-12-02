package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class SessionNotFoundException extends BaseException {

    public SessionNotFoundException() {
        super(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Session not found");
    }
}
