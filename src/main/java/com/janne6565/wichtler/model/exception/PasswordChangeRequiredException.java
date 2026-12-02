package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class PasswordChangeRequiredException extends BaseException {

    public PasswordChangeRequiredException() {
        super(HttpStatus.FORBIDDEN, "PASSWORD_CHANGE_REQUIRED", "Set a new password before continuing");
    }
}
