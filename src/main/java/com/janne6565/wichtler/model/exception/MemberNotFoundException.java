package com.janne6565.wichtler.model.exception;

import org.springframework.http.HttpStatus;

public class MemberNotFoundException extends BaseException {

    public MemberNotFoundException() {
        super(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Member not found");
    }
}
