package com.janne6565.wichtler.services.auth;

/** An access token for the response body and a refresh token for the cookie. */
public record IssuedTokens(String accessToken, String refreshToken) {}
