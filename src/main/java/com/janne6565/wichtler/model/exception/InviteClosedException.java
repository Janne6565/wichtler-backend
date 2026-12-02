package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class InviteClosedException extends BaseException {

    public InviteClosedException() {
        super(HttpStatus.GONE, "INVITE_CLOSED", "This session has already been rolled; joining is closed");
    }
}
