package com.janne6565.wichtler.model.core;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** What every participant may know about a round. */
public record SessionInfoDto(
        @NotNull UUID id,
        @NotNull String name,
        @NotNull String organiserName,
        @NotNull BigDecimal budget,
        @NotNull LocalDate giftDate,
        LocalTime giftTime,
        String location,
        String note,
        @NotNull SessionStatus status,
        Instant rolledAt,
        Instant revealedAt) {}
