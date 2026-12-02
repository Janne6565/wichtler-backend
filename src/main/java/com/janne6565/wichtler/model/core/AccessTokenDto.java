package com.janne6565.wichtler.model.core;

import jakarta.validation.constraints.NotNull;

/** A fresh access token. The refresh token travels separately, as an httpOnly cookie. */
public record AccessTokenDto(@NotNull String accessToken) {}
