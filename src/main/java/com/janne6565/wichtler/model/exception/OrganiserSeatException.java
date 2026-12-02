package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class OrganiserSeatException extends BaseException {

    public OrganiserSeatException() {
        super(HttpStatus.CONFLICT, "ORGANISER_SEAT", "The organiser seat is managed through the participate setting");
    }
}
