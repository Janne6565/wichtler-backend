package com.janne6565.wichtler.model.action;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinAction(
        @NotBlank @Size(max = 40) String displayName,
        @NotBlank @Size(min = 8, max = 128) String password) {}
