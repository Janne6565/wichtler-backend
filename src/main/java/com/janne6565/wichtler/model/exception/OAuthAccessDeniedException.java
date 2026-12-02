package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

/** The SSO identity is valid but not in the organiser group. */
public class OAuthAccessDeniedException extends BaseException {

    public OAuthAccessDeniedException(String detail) {
        super(HttpStatus.FORBIDDEN, "OAUTH_NO_ACCESS", detail);
    }
}
