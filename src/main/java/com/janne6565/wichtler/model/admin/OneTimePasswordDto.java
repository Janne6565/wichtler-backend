package com.janne6565.wichtler.model.admin;

import jakarta.validation.constraints.NotNull;

/** Shown to the organiser exactly once; only its hash is stored. */
public record OneTimePasswordDto(@NotNull String memberName, @NotNull String oneTimePassword) {}
