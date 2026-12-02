package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class PasswordUnchangedException extends BaseException {

    public PasswordUnchangedException() {
        super(HttpStatus.BAD_REQUEST, "PASSWORD_UNCHANGED", "The new password must differ from the one-time password");
    }
}
