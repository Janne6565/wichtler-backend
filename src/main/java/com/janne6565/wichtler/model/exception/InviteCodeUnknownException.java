package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class InviteCodeUnknownException extends BaseException {

    public InviteCodeUnknownException() {
        super(HttpStatus.NOT_FOUND, "INVITE_UNKNOWN", "No session with this invite code");
    }
}
