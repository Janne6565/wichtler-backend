package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class NameTakenException extends BaseException {

    public NameTakenException() {
        super(HttpStatus.CONFLICT, "NAME_TAKEN", "This name is already taken in the session");
    }
}
