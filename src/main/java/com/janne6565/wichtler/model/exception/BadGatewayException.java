package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class BadGatewayException extends BaseException {

    public BadGatewayException(String detail) {
        super(HttpStatus.BAD_GATEWAY, "BAD_GATEWAY", detail);
    }
}
