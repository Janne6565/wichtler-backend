package com.janne6565.wichtler.configuration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "wichtler")
public record WichtlerProperties(
        @NotBlank String frontendUrl,
        @Valid @NotNull Jwt jwt,
        @Valid @NotNull Cookie cookie,
        @Valid @NotNull RateLimit rateLimit,
        @Valid @NotNull Limits limits,
        @Valid @NotNull OAuth oauth,
        @Valid @NotNull InviteWords inviteWords,
        @NotEmpty List<String> oneTimePasswordWords) {

    public record Jwt(
            /* HMAC key. No default anywhere: the service fails to start without one. */
            @NotBlank @Size(min = 32, message = "The JWT secret must be at least 32 characters") String secret,
            @NotNull Duration accessTokenTtl,
            @NotNull Duration refreshTokenTtl) {}

    public record Cookie(boolean secure) {}

    public record RateLimit(@Min(1) int authAttemptsPerHour, @Min(1) int inviteLookupsPerHour) {}

    public record Limits(@Min(3) int maxMembersPerSession) {}

    /**
     * Authentik OIDC client for the organiser sign-in. Client id and secret may be empty so the
     * app still boots locally; the SSO endpoints then fail and the dev sign-in is used instead.
     */
    public record OAuth(
            @NotBlank String adminGroup,
            String clientId,
            String clientSecret,
            @NotBlank String authorizationUri,
            @NotBlank String tokenUri,
            @NotBlank String userInfoUri,
            @NotBlank String scope,
            @NotBlank String callbackUri) {}

    public record InviteWords(@NotEmpty List<String> adjectives, @NotEmpty List<String> nouns) {}
}
