package com.janne6565.wichtler.model.admin;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record AdminMemberDto(
        @NotNull UUID id,
        @NotNull String displayName,
        @NotNull Instant joinedAt,
        @NotNull Boolean hasWish,
        @NotNull Boolean organiser,
        @NotNull Boolean envelopeOpened) {}
