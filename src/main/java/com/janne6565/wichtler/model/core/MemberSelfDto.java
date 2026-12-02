package com.janne6565.wichtler.model.core;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record MemberSelfDto(
        @NotNull UUID id,
        @NotNull String displayName,
        String wish,
        Instant wishUpdatedAt,
        Instant envelopeOpenedAt,
        @NotNull Boolean organiser) {}
