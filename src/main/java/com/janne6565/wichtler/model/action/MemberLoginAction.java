package com.janne6565.wichtler.model.action;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberLoginAction(
        @NotBlank @Size(max = 64) String inviteCode,
        @NotBlank @Size(max = 40) String displayName,
        @NotBlank @Size(max = 128) String password) {}
