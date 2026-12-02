package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class NotRevealedException extends BaseException {

    public NotRevealedException() {
        super(HttpStatus.FORBIDDEN, "NOT_REVEALED", "Assignments are hidden until revealed");
    }
}
