package com.janne6565.wichtler.model.action;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DevAdminLoginAction(@NotBlank @Size(max = 80) String displayName) {}
