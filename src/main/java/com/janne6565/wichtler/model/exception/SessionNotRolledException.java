package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class SessionNotRolledException extends BaseException {

    public SessionNotRolledException() {
        super(HttpStatus.CONFLICT, "SESSION_NOT_ROLLED", "Only possible after the roll");
    }
}
