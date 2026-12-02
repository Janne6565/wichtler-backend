package com.janne6565.wichtler.model.admin;

import com.janne6565.wichtler.model.core.SessionStatus;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AdminSessionSummaryDto(
        @NotNull UUID id,
        @NotNull String name,
        @NotNull SessionStatus status,
        @NotNull String inviteCode,
        @NotNull BigDecimal budget,
        @NotNull LocalDate giftDate,
        @NotNull Integer memberCount,
        /* Most recent member who joined by link, for "Neu: Kalle ist beigetreten". */
        String lastJoinedName,
        Instant rolledAt) {}
